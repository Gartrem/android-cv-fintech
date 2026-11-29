package ru.strebkov.fincalc.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

/** Публичное JSON-зеркало курсов ЦБ РФ: https://www.cbr-xml-daily.ru/daily_json.js */
interface CbrApi {
    @GET("daily_json.js")
    suspend fun daily(): DailyResponse
}

data class DailyResponse(
    @SerializedName("Date") val date: String,
    @SerializedName("Valute") val valute: Map<String, ValuteDto>,
)

data class ValuteDto(
    @SerializedName("CharCode") val charCode: String,
    @SerializedName("Nominal") val nominal: Int,
    @SerializedName("Name") val name: String,
    @SerializedName("Value") val value: Double,
    @SerializedName("Previous") val previous: Double,
)
