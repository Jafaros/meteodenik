package cz.utb.meteodenik.data

import android.util.Log
import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    SERVER_NEODPOVIDA,
    PRILIS_MNOHO_DOTAZU,
    CHYBA_POZADAVKU,
    CHYBA_SERVERU,
    NEPLATNA_ODPOVED,
    JINA_CHYBA_SITE
}

internal suspend fun <T> bezpecneVolani(
    jeBezSite: () -> Boolean,
    blok: suspend () -> T
): VysledekSite<T> = try {
    VysledekSite.Uspech(blok())
} catch (e: CancellationException) {
    throw e
} catch (e: UnknownHostException) {
    selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
} catch (e: NoRouteToHostException) {
    selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
} catch (e: InterruptedIOException) {
    // OkHttp používá také InterruptedIOException při překročení celkového callTimeout.
    selhani(DuvodSelhani.SERVER_NEODPOVIDA, e)
} catch (e: HttpException) {
    val duvod = when (e.code()) {
        429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
        in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
        in 500..599 -> DuvodSelhani.CHYBA_SERVERU
        else -> DuvodSelhani.JINA_CHYBA_SITE
    }
    selhani(duvod, e)
} catch (e: SerializationException) {
    selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)
} catch (e: IOException) {
    // Při výpadku může Android při použití dříve přeložené adresy vrátit ConnectException.
    val duvod = if (jeBezSite()) DuvodSelhani.BEZ_PRIPOJENI else DuvodSelhani.JINA_CHYBA_SITE
    selhani(duvod, e)
}

private fun selhani(duvod: DuvodSelhani, vyjimka: Exception): VysledekSite.Selhani {
    if (BuildConfig.DEBUG) {
        Log.w("MeteoSit", "${duvod.name} (${vyjimka.javaClass.simpleName}): ${vyjimka.message}")
    }
    return VysledekSite.Selhani(duvod)
}
