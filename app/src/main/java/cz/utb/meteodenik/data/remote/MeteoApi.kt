package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.model.StavPocasi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query
import java.time.LocalDateTime
import java.time.format.DateTimeParseException
import kotlinx.serialization.SerializationException

internal interface MeteoApi {
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") polozky: String =
            "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("timezone") casovePasmo: String = "auto"
    ): MeteoOdpovedDto
}

@Serializable
internal data class MeteoOdpovedDto(val current: AktualniPocasiDto)

@Serializable
internal data class AktualniPocasiDto(
    val time: String,
    @SerialName("temperature_2m") val teplotaC: Double,
    @SerialName("relative_humidity_2m") val vlhkost: Int,
    @SerialName("weather_code") val kodPocasi: Int,
    @SerialName("wind_speed_10m") val vitrKmh: Double
)

internal fun AktualniPocasiDto.toDomain(souradnice: Souradnice): MeteoZaznam {
    val casMereni = try {
        LocalDateTime.parse(time)
    } catch (e: DateTimeParseException) {
        throw SerializationException("Neplatný čas měření Open-Meteo", e)
    }
    return MeteoZaznam(souradnice, teplotaC, StavPocasi.zWmo(kodPocasi), vlhkost, vitrKmh, casMereni)
}
