package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import android.os.SystemClock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

interface MeteoRepository {
    suspend fun pocasi(souradnice: Souradnice, vynutitObnovu: Boolean = false): MeteoZaznam?
}

private class SitoveMeteoRepository(private val api: MeteoApi) : MeteoRepository {
    private data class PolozkaCache(val pocasi: MeteoZaznam, val ulozenoMs: Long)

    private val zamek = Mutex()
    private val cache = mutableMapOf<Souradnice, PolozkaCache>()

    override suspend fun pocasi(souradnice: Souradnice, vynutitObnovu: Boolean): MeteoZaznam? = zamek.withLock {
        cache[souradnice]?.let { polozka ->
            if (!vynutitObnovu && SystemClock.elapsedRealtime() - polozka.ulozenoMs < 5 * 60_000L) {
                return@withLock polozka.pocasi
            }
        }
        stahni(souradnice)?.also { cache[souradnice] = PolozkaCache(it, SystemClock.elapsedRealtime()) }
    }

    private suspend fun stahni(souradnice: Souradnice): MeteoZaznam? = try {
        api.aktualniPocasi(souradnice.sirka, souradnice.delka).current.toDomain(souradnice)
    } catch (_: HttpException) {
        null
    } catch (_: SerializationException) {
        null
    } catch (_: IOException) {
        null
    }
}

object Repozitare {
    val meteo: MeteoRepository by lazy { SitoveMeteoRepository(Sit.meteoApi) }
}
