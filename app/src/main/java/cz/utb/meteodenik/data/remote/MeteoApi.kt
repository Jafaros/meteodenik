package cz.utb.meteodenik.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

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
