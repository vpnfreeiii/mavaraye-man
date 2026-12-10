package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * سرویس آنلاین داده‌های نجومی.
 *
 * منبع موقعیت اجرام: NASA JPL Horizons (افمریس DE441)
 * منبع لحظه فازهای ماه: USNO (رصدخانه نیروی دریایی آمریکا)
 *
 * هر دو رایگان و بدون کلید هستند.
 * اگر اینترنت نباشد یا سرور جواب ندهد، خطا برمی‌گردد و برنامه خودش
 * به محاسبه داخلی برمی‌گردد. هیچ اطلاعات شخصی ارسال نمی‌شود.
 */

/** یک سری زمانی از طول دایرةالبروجی یک جرم */
class BodySeries(
    val times: LongArray,
    val values: DoubleArray
) {

    private fun indexFor(millis: Long): Int {
        if (times.size < 2) return 0
        if (millis <= times[0]) return 0
        if (millis >= times[times.size - 1]) return times.size - 2

        var low = 0
        var high = times.size - 1

        while (high - low > 1) {
            val middle = (low + high) / 2
            if (times[middle] <= millis) low = middle else high = middle
        }

        return low
    }

    /** طول دایرةالبروجی در هر لحظه (با درون‌یابی خطی) */
    fun valueAt(millis: Long): Double {
        if (times.isEmpty()) return 0.0
        if (times.size == 1) return values[0]

        val i = indexFor(millis)
        val t0 = times[i]
        val t1 = times[i + 1]

        if (t1 == t0) return values[i]

        val fraction = (millis - t0).toDouble() / (t1 - t0).toDouble()
        return values[i] + (values[i + 1] - values[i]) * fraction
    }

    /** سرعت حرکت بر حسب درجه در روز؛ منفی یعنی رجعی */
    fun speedPerDay(millis: Long): Double {
        if (times.size < 2) return 0.0

        val i = indexFor(millis)
        val days = (times[i + 1] - times[i]).toDouble() / 86400000.0

        if (days == 0.0) return 0.0

        return (values[i + 1] - values[i]) / days
    }

    val isUsable: Boolean
        get() = times.size >= 2
}

data class OnlinePhase(
    val millis: Long,
    val name: String
)

class OnlineEphemeris(
    val series: List<BodySeries>,
    val startMillis: Long,
    val endMillis: Long,
    val phases: List<OnlinePhase>,
    val fetchedAt: Long
)

object AstroOnlineService {

    private const val HORIZONS = "https://ssd.jpl.nasa.gov/api/horizons.api"
    private const val USNO_PHASES = "https://aa.usno.navy.mil/api/moon/phases/date"

    private const val DAY_MS = 86_400_000L

    /**
     * شماره اجرام در سامانه Horizons و گام نمونه‌برداری هرکدام.
     * ترتیب: خورشید، ماه، عطارد، زهره، مریخ، مشتری، زحل، اورانوس، نپتون، پلوتو
     */
    private val BODY_REQUESTS = listOf(
        Triple(0, "10", "6 h"),
        Triple(1, "301", "1 h"),
        Triple(2, "199", "6 h"),
        Triple(3, "299", "6 h"),
        Triple(4, "499", "6 h"),
        Triple(5, "599", "12 h"),
        Triple(6, "699", "12 h"),
        Triple(7, "799", "12 h"),
        Triple(8, "899", "12 h"),
        Triple(9, "999", "12 h")
    )

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }

    private fun httpGet(address: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(address).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20000
                readTimeout = 30000
                setRequestProperty("Accept", "*/*")
                setRequestProperty("User-Agent", "MavarayeMan-Android")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                throw Exception("HTTP $code")
            }

            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection?.disconnect()
        }
    }

    private fun formatUtc(millis: Long): String {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = millis

        return String.format(
            Locale.US,
            "%04d-%02d-%02d %02d:%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE)
        )
    }

    private fun formatUtcDate(millis: Long): String {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = millis

        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun horizonsUrl(
        command: String,
        start: String,
        stop: String,
        step: String
    ): String {
        return HORIZONS +
            "?format=text" +
            "&COMMAND=" + encode("'$command'") +
            "&OBJ_DATA=" + encode("'NO'") +
            "&MAKE_EPHEM=" + encode("'YES'") +
            "&EPHEM_TYPE=" + encode("'OBSERVER'") +
            "&CENTER=" + encode("'500@399'") +
            "&START_TIME=" + encode("'$start'") +
            "&STOP_TIME=" + encode("'$stop'") +
            "&STEP_SIZE=" + encode("'$step'") +
            "&QUANTITIES=" + encode("'31'") +
            "&CSV_FORMAT=" + encode("'YES'") +
            "&CAL_FORMAT=" + encode("'JD'")
    }

    /**
     * خواندن جدول خروجی Horizons.
     * هر سطر: روز ژولین، ، ، طول دایرةالبروجی، عرض دایرةالبروجی
     *
     * مقادیر به شکل پیوسته ذخیره می‌شوند (بدون پرش ۳۶۰ درجه)
     * تا درون‌یابی و تشخیص رجعت درست انجام شود.
     */
    private fun parseSeries(body: String): BodySeries {
        val times = ArrayList<Long>()
        val values = ArrayList<Double>()

        var started = false
        var offset = 0.0
        var previous = Double.NaN

        val lines = body.split("\n")

        for (raw in lines) {
            val line = raw.trim()

            if (!started) {
                if (line.startsWith("\$\$SOE")) started = true
                continue
            }

            if (line.startsWith("\$\$EOE")) break
            if (line.isEmpty()) continue

            val parts = line.split(",")
            if (parts.size < 4) continue

            val julian = parts[0].trim().toDoubleOrNull() ?: continue
            val longitude = parts[3].trim().toDoubleOrNull() ?: continue

            if (!previous.isNaN()) {
                while (longitude + offset - previous > 180.0) offset -= 360.0
                while (longitude + offset - previous < -180.0) offset += 360.0
            }

            val continuous = longitude + offset
            previous = continuous

            times.add(((julian - 2440587.5) * 86400000.0).toLong())
            values.add(continuous)
        }

        return BodySeries(times.toLongArray(), values.toDoubleArray())
    }

    private fun parsePhases(body: String): List<OnlinePhase> {
        val root = JSONObject(body)
        val array = root.optJSONArray("phasedata") ?: return emptyList()

        val list = ArrayList<OnlinePhase>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue

            val year = item.optInt("year", 0)
            val month = item.optInt("month", 0)
            val day = item.optInt("day", 0)
            val name = item.optString("phase", "")

            if (year == 0 || month == 0 || day == 0 || name.isBlank()) continue

            val time = item.optString("time", "00:00").split(":")
            val hour = time.getOrNull(0)?.trim()?.toIntOrNull() ?: 0
            val minute = time.getOrNull(1)?.trim()?.toIntOrNull() ?: 0

            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.clear()
            calendar.set(year, month - 1, day, hour, minute, 0)

            list.add(OnlinePhase(calendar.timeInMillis, name))
        }

        return list
    }

    /**
     * دریافت کامل داده‌های آنلاین برای بازه خواسته‌شده.
     * درخواست‌ها سه‌تا سه‌تا و به‌صورت موازی ارسال می‌شوند تا سرور فشار نبیند.
     */
    suspend fun fetch(startMillis: Long, days: Int): Result<OnlineEphemeris> =
        withContext(Dispatchers.IO) {
            try {
                val safeDays = days.coerceIn(1, 60)
                val stopMillis = startMillis + safeDays * DAY_MS

                val start = formatUtc(startMillis)
                val stop = formatUtc(stopMillis)

                val collected = HashMap<Int, BodySeries>()

                for (group in BODY_REQUESTS.chunked(3)) {
                    val answers = coroutineScope {
                        group.map { request ->
                            async(Dispatchers.IO) {
                                val url = horizonsUrl(
                                    request.second,
                                    start,
                                    stop,
                                    request.third
                                )
                                request.first to parseSeries(httpGet(url))
                            }
                        }.map { it.await() }
                    }

                    answers.forEach { collected[it.first] = it.second }
                }

                val ordered = ArrayList<BodySeries>()
                for (i in 0..9) {
                    val item = collected[i]
                        ?: throw Exception("missing body $i")

                    if (!item.isUsable) {
                        throw Exception("empty series $i")
                    }

                    ordered.add(item)
                }

                val phases = runCatching {
                    parsePhases(
                        httpGet(
                            USNO_PHASES +
                                "?date=" + formatUtcDate(startMillis) +
                                "&nump=8"
                        )
                    )
                }.getOrDefault(emptyList())

                Result.success(
                    OnlineEphemeris(
                        series = ordered,
                        startMillis = startMillis,
                        endMillis = stopMillis,
                        phases = phases,
                        fetchedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
