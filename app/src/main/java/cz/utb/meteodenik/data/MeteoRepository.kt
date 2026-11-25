package cz.utb.meteodenik.data

import android.net.ConnectivityManager
import android.os.SystemClock
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface MeteoRepository {
    suspend fun pocasi(
        souradnice: Souradnice,
        vynutitObnovu: Boolean = false
    ): VysledekSite<MeteoZaznam>
}

private class SitoveMeteoRepository(
    private val api: MeteoApi,
    private val jeBezSite: () -> Boolean
) : MeteoRepository {
    private data class PolozkaCache(val pocasi: MeteoZaznam, val ulozenoMs: Long)

    private val zamek = Mutex()
    private val cache = mutableMapOf<Souradnice, PolozkaCache>()

    override suspend fun pocasi(
        souradnice: Souradnice,
        vynutitObnovu: Boolean
    ): VysledekSite<MeteoZaznam> = zamek.withLock {
        cache[souradnice]?.let { polozka ->
            if (!vynutitObnovu && SystemClock.elapsedRealtime() - polozka.ulozenoMs < 5 * 60_000L) {
                return@withLock VysledekSite.Uspech(polozka.pocasi)
            }
        }
        bezpecneVolani(jeBezSite) {
            val pocasi = api.aktualniPocasi(souradnice.sirka, souradnice.delka).current.toDomain(souradnice)
            cache[souradnice] = PolozkaCache(pocasi, SystemClock.elapsedRealtime())
            pocasi
        }
    }
}

class Repozitare internal constructor(private val pripojeni: ConnectivityManager) {
    val meteo: MeteoRepository by lazy {
        SitoveMeteoRepository(Sit.meteoApi) { pripojeni.activeNetwork == null }
    }
}
