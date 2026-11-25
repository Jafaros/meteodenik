package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.model.Souradnice
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

interface MeteoRepository {
    suspend fun teplota(souradnice: Souradnice): Double?
}

private class SitoveMeteoRepository(private val api: MeteoApi) : MeteoRepository {
    override suspend fun teplota(souradnice: Souradnice): Double? = try {
        api.aktualniPocasi(souradnice.sirka, souradnice.delka).current.teplotaC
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
