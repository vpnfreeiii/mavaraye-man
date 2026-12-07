package com.example.data

import com.example.model.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.GregorianCalendar
import java.util.TimeZone

/**
 * جستجوی آنلاین شهرهای جهان از سرویس رایگان Open-Meteo Geocoding
 * بدون نیاز به کلید API و بدون کتابخانه اضافی.
 */
data class GeoCity(
    val name: String,
    val country: String,
    val admin1: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
) {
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

object GeoCityService {

    private const val BASE_URL = "https://geocoding-api.open-meteo.com/v1/search"
    private const val TIMEOUT_MS = 12000

    /** جستجوی شهر. در صورت قطعی اینترنت، خطا برمی‌گرداند و برنامه کرش نمی‌کند. */
    suspend fun search(query: String, isPersian: Boolean): Result<List<GeoCity>> =
        withContext(Dispatchers.IO) {
            try {
                val q = query.trim()
                if (q.length < 2) return@withContext Result.success(emptyList<GeoCity>())

                val lang = if (isPersian) "fa" else "en"
                val encoded = URLEncoder.encode(q, "UTF-8")
                val url = URL("$BASE_URL?name=$encoded&count=20&language=$lang&format=json")

                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                }

                try {
                    if (conn.responseCode !in 200..299) {
                        return@withContext Result.failure(Exception("HTTP ${conn.responseCode}"))
                    }

                    val body = BufferedReader(
                        InputStreamReader(conn.inputStream, "UTF-8")
                    ).use { it.readText() }

                    val json = JSONObject(body)
                    val arr = json.optJSONArray("results")
                        ?: return@withContext Result.success(emptyList<GeoCity>())

                    val out = ArrayList<GeoCity>()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val tz = o.optString("timezone", "")
                        if (tz.isBlank()) continue
                        out.add(
                            GeoCity(
                                name = o.optString("name", ""),
                                country = o.optString("country", ""),
                                admin1 = o.optString("admin1", ""),
                                latitude = o.optDouble("latitude", 0.0),
                                longitude = o.optDouble("longitude", 0.0),
                                timezoneId = tz
                            )
                        )
                    }
                    Result.success(out as List<GeoCity>)
                } finally {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /** تبدیل شهر آنلاین به مدل داخلی برنامه، با اختلاف ساعت دقیقِ همان تاریخ تولد. */
    fun toCityLocation(
        geo: GeoCity,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): CityLocation {
        val offset = offsetHoursFor(geo.timezoneId, year, month, day, hour, minute)
        return CityLocation(
            nameFa = geo.displayName,
            nameEn = geo.displayName,
            latitude = geo.latitude,
            longitude = geo.longitude,
            timezoneOffsetHours = offset
        )
    }

    /** اختلاف ساعت با گرینویچ، شامل ساعت تابستانی همان تاریخ. */
    fun offsetHoursFor(
        timezoneId: String,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Double {
        return try {
            val tz = TimeZone.getTimeZone(timezoneId)
            val cal = GregorianCalendar(tz)
            cal.clear()
            cal.set(year, month - 1, day, hour, minute, 0)
            tz.getOffset(cal.timeInMillis) / 3600000.0
        } catch (e: Exception) {
            0.0
        }
    }
}
