package com.example.data

import com.example.model.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import java.util.TimeZone

/**
 * یک شهر که از سرویس آنلاین Open-Meteo گرفته شده است.
 * هیچ شهر آفلاینی در برنامه وجود ندارد.
 */
data class GeoCity(
    val name: String,
    val admin1: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
) {
    /** نامی که به کاربر نشان داده می‌شود */
    val displayName: String
        get() = buildString {
            append(name)
            if (admin1.isNotBlank() && admin1 != name) {
                append(" - ")
                append(admin1)
            }
            if (country.isNotBlank()) {
                append(" (")
                append(country)
                append(")")
            }
        }
}

/**
 * جستجوی آنلاین شهر.
 * سرویس: Open-Meteo Geocoding (رایگان و بدون کلید).
 */
object GeoCityService {

    private const val ENDPOINT = "https://geocoding-api.open-meteo.com/v1/search"

    suspend fun search(query: String, isFa: Boolean): Result<List<GeoCity>> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val language = if (isFa) "fa" else "en"
                val address = ENDPOINT +
                    "?name=" + URLEncoder.encode(query, "UTF-8") +
                    "&count=10&language=" + language + "&format=json"

                connection = (URL(address).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 12000
                    setRequestProperty("Accept", "application/json")
                }

                val code = connection.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(Exception("HTTP $code"))
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(body)
                val array = root.optJSONArray("results")

                val list = ArrayList<GeoCity>()
                if (array != null) {
                    for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue
                        val timezone = item.optString("timezone", "")
                        val name = item.optString("name", "")
                        if (timezone.isBlank() || name.isBlank()) continue

                        list.add(
                            GeoCity(
                                name = name,
                                admin1 = item.optString("admin1", ""),
                                country = item.optString("country", ""),
                                latitude = item.optDouble("latitude", 0.0),
                                longitude = item.optDouble("longitude", 0.0),
                                timezoneId = timezone
                            )
                        )
                    }
                }

                Result.success(list)
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }

    /**
     * تبدیل شهر آنلاین به ورودی موتور نجومی.
     * اختلاف ساعت بر اساس همان تاریخ و ساعت تولد حساب می‌شود،
     * بنابراین ساعت تابستانی آن سال هم درست اعمال می‌شود.
     */
    fun toCityLocation(
        geo: GeoCity,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): CityLocation {
        val zone = TimeZone.getTimeZone(geo.timezoneId)
        val calendar = Calendar.getInstance(zone)
        calendar.clear()
        calendar.set(year, month - 1, day, hour, minute, 0)

        val offsetHours = zone.getOffset(calendar.timeInMillis) / 3600000.0

        return CityLocation(
            nameFa = geo.displayName,
            nameEn = geo.displayName,
            latitude = geo.latitude,
            longitude = geo.longitude,
            timezoneOffsetHours = offsetHours
        )
    }
}
