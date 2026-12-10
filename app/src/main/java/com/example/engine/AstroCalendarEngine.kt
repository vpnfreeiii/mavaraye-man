package com.example.engine

import com.example.data.AstroOnlineService
import com.example.data.OnlineEphemeris
import com.example.model.CityLocation
import com.example.model.PlanetPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * موتور تقویم نجومی.
 *
 * دو حالت دارد:
 *   آنلاین : موقعیت اجرام از NASA JPL Horizons و فازهای ماه از USNO
 *   آفلاین : همان موتور زایچه داخلی برنامه
 *
 * اگر حالت آنلاین شکست بخورد، خودکار آفلاین اجرا می‌شود و پیام آن برگردانده می‌شود.
 */

enum class AstroEventType {
    MOON_SIGN,
    MOON_SCORPIO_START,
    MOON_SCORPIO_END,
    NEW_MOON,
    FIRST_QUARTER,
    FULL_MOON,
    LAST_QUARTER,
    PLANET_SIGN,
    RETRO_START,
    RETRO_END
}

data class AstroEvent(
    val millis: Long,
    val type: AstroEventType,
    val symbol: String,
    val titleFa: String,
    val titleEn: String,
    val detailFa: String,
    val detailEn: String,
    val isApproximate: Boolean = false
)

data class MoonPhaseInfo(
    val nameFa: String,
    val nameEn: String,
    val symbol: String,
    val illuminationPercent: Int,
    val ageDays: Double,
    val elongation: Double
)

data class SkyNow(
    val nowMillis: Long,
    val planets: List<PlanetPosition>,
    val sun: PlanetPosition,
    val moon: PlanetPosition,
    val phase: MoonPhaseInfo,
    val mansionIndex: Int,
    val mansionNameFa: String,
    val mansionNameEn: String,
    val moonSignEndMillis: Long?,
    val isMoonInScorpio: Boolean,
    val scorpioEndMillis: Long?,
    val nextScorpioStartMillis: Long?,
    val nextScorpioEndMillis: Long?,
    val retrogrades: List<PlanetPosition>,
    val ayanamsa: Double,
    val siderealMoonSignFa: String,
    val siderealMoonSignEn: String,
    val siderealMoonSymbol: String
)

data class AstroCalendarData(
    val sky: SkyNow,
    val events: List<AstroEvent>,
    val isOnline: Boolean,
    val warningFa: String?,
    val warningEn: String?
)

// ======================================================================
//  جدول‌های ثابت
// ======================================================================

private val SIGN_LIST_FA = listOf(
    "حمل", "ثور", "جوزا", "سرطان", "اسد", "سنبله",
    "میزان", "عقرب", "قوس", "جدی", "دلو", "حوت"
)

private val SIGN_LIST_EN = listOf(
    "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
    "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
)

private val SIGN_LIST_SYMBOL = listOf(
    "♈", "♉", "♊", "♋", "♌", "♍",
    "♎", "♏", "♐", "♑", "♒", "♓"
)

private val MANSION_LIST_FA = listOf(
    "الشرطان", "البطین", "الثریا", "الدبران",
    "الهقعة", "الهنعة", "الذراع", "النثرة",
    "الطرف", "الجبهة", "الزبرة", "الصرفة",
    "العواء", "السماک", "الغفر", "الزبانا",
    "الإکلیل", "القلب", "الشولة", "النعائم",
    "البلدة", "سعد الذابح", "سعد بلع", "سعد السعود",
    "سعد الأخبیة", "الفرغ المقدم", "الفرغ المؤخر", "بطن الحوت"
)

private val MANSION_LIST_EN = listOf(
    "Al-Sharatan", "Al-Butayn", "Al-Thurayya", "Al-Dabaran",
    "Al-Haqah", "Al-Hanah", "Al-Dhira", "Al-Nathrah",
    "Al-Tarf", "Al-Jabhah", "Al-Zubrah", "Al-Sarfah",
    "Al-Awwa", "Al-Simak", "Al-Ghafr", "Al-Zubana",
    "Al-Iklil", "Al-Qalb", "Al-Shaulah", "Al-Naaim",
    "Al-Baldah", "Sad al-Dhabih", "Sad Bula", "Sad al-Suud",
    "Sad al-Akhbiyah", "Al-Fargh al-Muqaddam", "Al-Fargh al-Muakhkhar", "Batn al-Hut"
)

private val BODY_FA = listOf(
    "خورشید", "ماه", "عطارد", "زهره", "مریخ",
    "مشتری", "زحل", "اورانوس", "نپتون", "پلوتو", "رأس (گره شمالی)"
)

private val BODY_EN = listOf(
    "Sun", "Moon", "Mercury", "Venus", "Mars",
    "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto", "North Node"
)

private val BODY_SYMBOL = listOf(
    "☉", "☽", "☿", "♀", "♂", "♃", "♄", "♅", "♆", "♇", "☊"
)

private const val BODY_COUNT = 11
private const val SCORPIO = 7
private const val HOUR = 3_600_000L
private const val DAY = 86_400_000L
private const val SYNODIC = 29.530588853
private const val PRECISION = 60_000L

private val REFERENCE_FRAME = CityLocation(
    nameFa = "چارچوب مرجع جهانی",
    nameEn = "UTC Reference Frame",
    latitude = 0.0,
    longitude = 0.0,
    timezoneOffsetHours = 0.0
)

// ======================================================================
//  ابزارهای ریاضی
// ======================================================================

private fun norm360(value: Double): Double {
    var result = value % 360.0
    if (result < 0.0) result += 360.0
    return result
}

private fun signedDiff(value: Double): Double {
    return norm360(value + 180.0) - 180.0
}

private fun signOf(longitude: Double): Int {
    return (floor(norm360(longitude) / 30.0).toInt()).coerceIn(0, 11)
}

private fun julianDayOf(millis: Long): Double {
    return millis / 86400000.0 + 2440587.5
}

/** گره شمالی ماه، فرمول میانگین استاندارد */
private fun meanNode(millis: Long): Double {
    val t = (julianDayOf(millis) - 2451545.0) / 36525.0
    return norm360(
        125.0445479 -
            1934.1362891 * t +
            0.0020754 * t * t +
            t * t * t / 467441.0 -
            t * t * t * t / 60616000.0
    )
}

/** آیانامشا لاهیری، تقریب خطی برای تبدیل برج متحرک به برج ثابت */
private fun ayanamsaOf(millis: Long): Double {
    val years = (julianDayOf(millis) - 2451545.0) / 365.25
    return 23.85 + 0.0139694 * years
}

private fun makePosition(index: Int, longitude: Double, retro: Boolean): PlanetPosition {
    val lon = norm360(longitude)
    val signIndex = signOf(lon)
    val degreeInSign = lon % 30.0
    val degrees = degreeInSign.toInt()
    val minutes = ((degreeInSign - degrees) * 60.0).toInt()
    val mark = if (retro) " ℞" else ""

    return PlanetPosition(
        nameFa = BODY_FA[index],
        nameEn = BODY_EN[index],
        symbol = BODY_SYMBOL[index],
        longitude = lon,
        zodiacSignFa = SIGN_LIST_FA[signIndex],
        zodiacSignEn = SIGN_LIST_EN[signIndex],
        zodiacSymbol = SIGN_LIST_SYMBOL[signIndex],
        degreeInSign = degreeInSign,
        formattedDegree = String.format(
            Locale.US,
            "%02d° %02d' %s%s",
            degrees,
            minutes,
            SIGN_LIST_SYMBOL[signIndex],
            mark
        ),
        houseNumber = 0,
        isRetrograde = retro
    )
}

// ======================================================================
//  منبع داده آسمان
// ======================================================================

private class Snapshot(
    val longitudes: DoubleArray,
    val retrograde: BooleanArray
)

private interface SkyProvider {
    fun at(millis: Long): Snapshot
}

/** حالت آفلاین: همان موتور زایچه داخلی */
private object OfflineProvider : SkyProvider {
    override fun at(millis: Long): Snapshot {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = millis

        val chart = NatalChartEngine.calculateNatalChart(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            minute = calendar.get(Calendar.MINUTE),
            city = REFERENCE_FRAME
        )

        val longitudes = DoubleArray(BODY_COUNT)
        val retrograde = BooleanArray(BODY_COUNT)

        chart.planets.forEachIndexed { index, planet ->
            if (index < BODY_COUNT) {
                longitudes[index] = norm360(planet.longitude)
                retrograde[index] = planet.isRetrograde
            }
        }

        return Snapshot(longitudes, retrograde)
    }
}

/** حالت آنلاین: داده دانلودشده از NASA JPL Horizons */
private class OnlineProvider(
    private val ephemeris: OnlineEphemeris
) : SkyProvider {

    override fun at(millis: Long): Snapshot {
        val longitudes = DoubleArray(BODY_COUNT)
        val retrograde = BooleanArray(BODY_COUNT)

        for (i in 0..9) {
            val series = ephemeris.series[i]
            longitudes[i] = norm360(series.valueAt(millis))
            retrograde[i] = i >= 2 && series.speedPerDay(millis) < 0.0
        }

        longitudes[10] = meanNode(millis)
        retrograde[10] = true

        return Snapshot(longitudes, retrograde)
    }
}

// ======================================================================
//  موتور اصلی
// ======================================================================

object AstroCalendarEngine {

    val SIGNS_FA: List<String> = SIGN_LIST_FA
    val SIGNS_EN: List<String> = SIGN_LIST_EN
    val SIGN_SYMBOLS: List<String> = SIGN_LIST_SYMBOL
    val MANSIONS_FA: List<String> = MANSION_LIST_FA
    val MANSIONS_EN: List<String> = MANSION_LIST_EN

    /**
     * حافظه داده آنلاین. برای هر روز شروع یک کش جدا نگه داشته می‌شود تا
     * جابه‌جایی بین امروز و تاریخ‌های دلخواه بدون دانلود مجدد سریع باشد.
     */
    private val ephemerisCache = LinkedHashMap<String, OnlineEphemeris>()

    private val MAX_CACHE_ENTRIES = 6

    private fun cacheKeyFor(millis: Long): String {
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

    fun signIndexOf(longitude: Double): Int = signOf(longitude)

    fun mansionIndexOf(longitude: Double): Int {
        val span = 360.0 / 28.0
        return (floor(norm360(longitude) / span).toInt()).coerceIn(0, 27)
    }

    fun formatDegree(longitude: Double): String {
        val inSign = norm360(longitude) % 30.0
        val degrees = inSign.toInt()
        val minutes = ((inSign - degrees) * 60.0).toInt()
        return String.format(Locale.US, "%02d° %02d'", degrees, minutes)
    }

    fun moonPhaseOf(elongation: Double): MoonPhaseInfo {
        val index = (floor(norm360(elongation + 22.5) / 45.0).toInt()) % 8

        val namesFa = listOf(
            "محاق و ماه نو", "هلال فزاینده", "تربیع اول", "احدب فزاینده",
            "بدر کامل", "احدب کاهنده", "تربیع آخر", "هلال کاهنده"
        )

        val namesEn = listOf(
            "New Moon", "Waxing Crescent", "First Quarter", "Waxing Gibbous",
            "Full Moon", "Waning Gibbous", "Last Quarter", "Waning Crescent"
        )

        val symbols = listOf("🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘")

        val illumination = ((1.0 - cos(Math.toRadians(elongation))) / 2.0 * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        return MoonPhaseInfo(
            nameFa = namesFa[index],
            nameEn = namesEn[index],
            symbol = symbols[index],
            illuminationPercent = illumination,
            ageDays = norm360(elongation) / 360.0 * SYNODIC,
            elongation = norm360(elongation)
        )
    }

    /**
     * ساخت تقویم نجومی.
     *
     * preferOnline = true  : اول اینترنت، در صورت شکست محاسبه داخلی
     * preferOnline = false : فقط محاسبه داخلی
     */
    suspend fun build(
        nowMillis: Long,
        days: Int = 30,
        preferOnline: Boolean = true,
        forceRefresh: Boolean = false
    ): AstroCalendarData {

        val safeDays = days.coerceIn(1, 60)

        if (!preferOnline) {
            return withContext(Dispatchers.Default) {
                compute(nowMillis, safeDays, OfflineProvider, null, false, null, null)
            }
        }

        val cacheKey = cacheKeyFor(nowMillis)
        val reusable = ephemerisCache[cacheKey]
        val isFresh = reusable != null &&
            !forceRefresh &&
            nowMillis >= reusable.startMillis &&
            nowMillis + safeDays * DAY <= reusable.endMillis &&
            System.currentTimeMillis() - reusable.fetchedAt < 3 * 60 * 60 * 1000L

        val ephemeris: OnlineEphemeris?
        var failureMessage: String? = null

        if (isFresh) {
            ephemeris = reusable
        } else {
            val outcome = AstroOnlineService.fetch(nowMillis, safeDays)
            ephemeris = outcome.getOrNull()

            if (ephemeris != null) {
                ephemerisCache[cacheKey] = ephemeris

                while (ephemerisCache.size > MAX_CACHE_ENTRIES) {
                    val eldest = ephemerisCache.keys.firstOrNull() ?: break
                    ephemerisCache.remove(eldest)
                }
            } else {
                failureMessage = outcome.exceptionOrNull()?.message
            }
        }

        return withContext(Dispatchers.Default) {
            if (ephemeris != null) {
                val attempt = runCatching {
                    compute(
                        nowMillis,
                        safeDays,
                        OnlineProvider(ephemeris),
                        ephemeris,
                        true,
                        null,
                        null
                    )
                }

                attempt.getOrNull() ?: compute(
                    nowMillis,
                    safeDays,
                    OfflineProvider,
                    null,
                    false,
                    "داده آنلاین خوانده نشد. محاسبه داخلی استفاده شد.",
                    "Online data could not be parsed. Internal calculation was used."
                )
            } else {
                compute(
                    nowMillis,
                    safeDays,
                    OfflineProvider,
                    null,
                    false,
                    "اتصال به سرورهای ناسا برقرار نشد" +
                        (if (failureMessage.isNullOrBlank()) "" else " ($failureMessage)") +
                        ". محاسبه داخلی استفاده شد. اینترنت یا فیلترشکن را بررسی کنید.",
                    "Could not reach the NASA servers. Internal calculation was used."
                )
            }
        }
    }

    // ------------------------------------------------------------------
    //  یافتن لحظه دقیق رویدادها
    // ------------------------------------------------------------------

    private fun refineSignChange(
        provider: SkyProvider,
        bodyIndex: Int,
        startMillis: Long,
        endMillis: Long,
        startSign: Int
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > PRECISION) {
            val middle = low + (high - low) / 2
            val sign = signOf(provider.at(middle).longitudes[bodyIndex])
            if (sign == startSign) low = middle else high = middle
        }

        return high
    }

    private fun refinePhase(
        provider: SkyProvider,
        startMillis: Long,
        endMillis: Long,
        target: Double
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > PRECISION) {
            val middle = low + (high - low) / 2
            val snapshot = provider.at(middle)
            val elongation = norm360(snapshot.longitudes[1] - snapshot.longitudes[0])
            if (signedDiff(elongation - target) < 0.0) low = middle else high = middle
        }

        return high
    }

    private fun refineStation(
        provider: SkyProvider,
        bodyIndex: Int,
        startMillis: Long,
        endMillis: Long,
        startRetro: Boolean,
        precision: Long
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > precision) {
            val middle = low + (high - low) / 2
            val retro = provider.at(middle).retrograde[bodyIndex]
            if (retro == startRetro) low = middle else high = middle
        }

        return high
    }

    // ------------------------------------------------------------------
    //  محاسبه کامل
    // ------------------------------------------------------------------

    private fun compute(
        nowMillis: Long,
        days: Int,
        provider: SkyProvider,
        ephemeris: OnlineEphemeris?,
        isOnline: Boolean,
        warningFa: String?,
        warningEn: String?
    ): AstroCalendarData {

        val step = if (isOnline) HOUR else 6 * HOUR
        val count = (days * DAY / step).toInt()

        val times = LongArray(count + 1){ nowMillis + it * step }
        val snapshots = Array(count + 1) { provider.at(times[it]) }

        val current = snapshots[0]
        val events = ArrayList<AstroEvent>()

        var moonSignEnd: Long? = null
        var scorpioEnd: Long? = null
        var nextScorpioStart: Long? = null
        var nextScorpioEnd: Long? = null

        val currentMoonSign = signOf(current.longitudes[1])

        // --- حرکت ماه بین برج‌ها ---
        for (i in 1..count) {
            val previousSign = signOf(snapshots[i - 1].longitudes[1])
            val sign = signOf(snapshots[i].longitudes[1])
            if (previousSign == sign) continue

            val exact = refineSignChange(provider, 1, times[i - 1], times[i], previousSign)

            if (moonSignEnd == null) moonSignEnd = exact

            when {
                sign == SCORPIO -> {
                    if (nextScorpioStart == null) nextScorpioStart = exact

                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = AstroEventType.MOON_SCORPIO_START,
                            symbol = "♏",
                            titleFa = "شروع قمر در عقرب",
                            titleEn = "Moon enters Scorpio",
                            detailFa = "ماه وارد برج عقرب می‌شود. در سنت قدیم این بازه برای شروع کار تازه، عقد، سفر و خرید مهم نامناسب دانسته می‌شود.",
                            detailEn = "The Moon enters Scorpio and stays there until it changes sign."
                        )
                    )
                }

                previousSign == SCORPIO -> {
                    if (scorpioEnd == null && currentMoonSign == SCORPIO) scorpioEnd = exact
                    if (nextScorpioStart != null && nextScorpioEnd == null) nextScorpioEnd = exact

                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = AstroEventType.MOON_SCORPIO_END,
                            symbol = "♏",
                            titleFa = "پایان قمر در عقرب",
                            titleEn = "Moon leaves Scorpio",
                            detailFa = "ماه از عقرب بیرون می‌آید و وارد ${SIGN_LIST_FA[sign]} می‌شود. از این لحظه آسمان دوباره عادی است.",
                            detailEn = "The Moon leaves Scorpio and enters ${SIGN_LIST_EN[sign]}."
                        )
                    )
                }

                else -> {
                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = AstroEventType.MOON_SIGN,
                            symbol = SIGN_LIST_SYMBOL[sign],
                            titleFa = "ماه به برج ${SIGN_LIST_FA[sign]} می‌رود",
                            titleEn = "Moon in ${SIGN_LIST_EN[sign]}",
                            detailFa = "ماه حدود دو روز و نیم در هر برج می‌ماند. حالا از ${SIGN_LIST_FA[previousSign]} به ${SIGN_LIST_FA[sign]} جابه‌جا می‌شود.",
                            detailEn = "The Moon moves from ${SIGN_LIST_EN[previousSign]} into ${SIGN_LIST_EN[sign]}."
                        )
                    )
                }
            }
        }

        // --- فازهای ماه ---
        val phaseNames = mapOf(
            "New Moon" to AstroEventType.NEW_MOON,
            "First Quarter" to AstroEventType.FIRST_QUARTER,
            "Full Moon" to AstroEventType.FULL_MOON,
            "Last Quarter" to AstroEventType.LAST_QUARTER
        )

        val usnoPhases = ephemeris
            ?.phases
            ?.filter { it.millis in nowMillis..(nowMillis + days * DAY) }
            ?.mapNotNull { phase ->
                phaseNames[phase.name]?.let { type -> phase.millis to type }
            }
            ?: emptyList()

        if (usnoPhases.isNotEmpty()) {
            usnoPhases.forEach { (millis, type) ->
                events.add(buildPhaseEvent(provider, millis, type, false))
            }
        } else {
            val targets = listOf(
                0.0 to AstroEventType.NEW_MOON,
                90.0 to AstroEventType.FIRST_QUARTER,
                180.0 to AstroEventType.FULL_MOON,
                270.0 to AstroEventType.LAST_QUARTER
            )

            for ((target, type) in targets) {
                for (i in 1..count) {
                    val before = signedDiff(
                        norm360(snapshots[i - 1].longitudes[1] - snapshots[i - 1].longitudes[0]) - target
                    )
                    val after = signedDiff(
                        norm360(snapshots[i].longitudes[1] - snapshots[i].longitudes[0]) - target
                    )

                    if (before < 0.0 && after >= 0.0) {
                        val exact = refinePhase(provider, times[i - 1], times[i], target)
                        events.add(buildPhaseEvent(provider, exact, type, false))
                    }
                }
            }
        }

        // --- سیارات: ورود به برج و تغییر جهت حرکت ---
        for (body in 2..10) {
            for (i in 1..count) {
                val previousSign = signOf(snapshots[i - 1].longitudes[body])
                val sign = signOf(snapshots[i].longitudes[body])

                if (previousSign != sign) {
                    val exact = refineSignChange(provider, body, times[i - 1], times[i], previousSign)

                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = AstroEventType.PLANET_SIGN,
                            symbol = BODY_SYMBOL[body],
                            titleFa = "${BODY_FA[body]} به برج ${SIGN_LIST_FA[sign]} می‌رود",
                            titleEn = "${BODY_EN[body]} enters ${SIGN_LIST_EN[sign]}",
                            detailFa = "${BODY_FA[body]} از ${SIGN_LIST_FA[previousSign]} به ${SIGN_LIST_FA[sign]} منتقل می‌شود. این جابه‌جایی چند هفته تا چند ماه اثر دارد.",
                            detailEn = "${BODY_EN[body]} moves from ${SIGN_LIST_EN[previousSign]} into ${SIGN_LIST_EN[sign]}."
                        )
                    )
                }

                if (body == 10) continue

                val wasRetro = snapshots[i - 1].retrograde[body]
                val isRetro = snapshots[i].retrograde[body]

                if (wasRetro != isRetro) {
                    val precision = if (isOnline) PRECISION else HOUR
                    val exact = refineStation(
                        provider, body, times[i - 1], times[i], wasRetro, precision
                    )

                    val signNow = signOf(provider.at(exact).longitudes[body])

                    events.add(
                        if (isRetro) {
                            AstroEvent(
                                millis = exact,
                                type = AstroEventType.RETRO_START,
                                symbol = BODY_SYMBOL[body],
                                titleFa = "${BODY_FA[body]} رجعی می‌شود ℞",
                                titleEn = "${BODY_EN[body]} turns retrograde ℞",
                                detailFa = "از این لحظه ${BODY_FA[body]} در برج ${SIGN_LIST_FA[signNow]} از زمین به‌نظر عقب‌گرد می‌کند. دوره مرور و بازبینی، نه شروع تازه.",
                                detailEn = "${BODY_EN[body]} starts retrograde motion in ${SIGN_LIST_EN[signNow]}.",
                                isApproximate = !isOnline
                            )
                        } else {
                            AstroEvent(
                                millis = exact,
                                type = AstroEventType.RETRO_END,
                                symbol = BODY_SYMBOL[body],
                                titleFa = "${BODY_FA[body]} مستقیم می‌شود",
                                titleEn = "${BODY_EN[body]} turns direct",
                                detailFa = "${BODY_FA[body]} در برج ${SIGN_LIST_FA[signNow]} دوباره رو به جلو حرکت می‌کند. کارهای معطل‌مانده راه می‌افتند.",
                                detailEn = "${BODY_EN[body]} returns to direct motion in ${SIGN_LIST_EN[signNow]}.",
                                isApproximate = !isOnline
                            )
                        }
                    )
                }
            }
        }

        // --- وضعیت امروز ---
        val positions = (0 until BODY_COUNT).map { index ->
            makePosition(index, current.longitudes[index], current.retrograde[index])
        }

        val elongation = norm360(current.longitudes[1] - current.longitudes[0])
        val mansion = mansionIndexOf(current.longitudes[1])
        val ayanamsa = ayanamsaOf(nowMillis)
        val siderealSign = signOf(current.longitudes[1] - ayanamsa)

        val sky = SkyNow(
            nowMillis = nowMillis,
            planets = positions,
            sun = positions[0],
            moon = positions[1],
            phase = moonPhaseOf(elongation),
            mansionIndex = mansion,
            mansionNameFa = MANSION_LIST_FA[mansion],
            mansionNameEn = MANSION_LIST_EN[mansion],
            moonSignEndMillis = moonSignEnd,
            isMoonInScorpio = currentMoonSign == SCORPIO,
            scorpioEndMillis = scorpioEnd,
            nextScorpioStartMillis = nextScorpioStart,
            nextScorpioEndMillis = nextScorpioEnd,
            retrogrades = positions.filter { it.isRetrograde },
            ayanamsa = ayanamsa,
            siderealMoonSignFa = SIGN_LIST_FA[siderealSign],
            siderealMoonSignEn = SIGN_LIST_EN[siderealSign],
            siderealMoonSymbol = SIGN_LIST_SYMBOL[siderealSign]
        )

        return AstroCalendarData(
            sky = sky,
            events = events.sortedBy { it.millis },
            isOnline = isOnline,
            warningFa = warningFa,
            warningEn = warningEn
        )
    }

    private fun buildPhaseEvent(
        provider: SkyProvider,
        millis: Long,
        type: AstroEventType,
        approximate: Boolean
    ): AstroEvent {
        val titleFa = when (type) {
            AstroEventType.NEW_MOON -> "ماه نو (محاق)"
            AstroEventType.FIRST_QUARTER -> "تربیع اول (نیمه رو به رشد)"
            AstroEventType.FULL_MOON -> "ماه کامل (بدر)"
            else -> "تربیع آخر (نیمه رو به کاهش)"
        }

        val titleEn = when (type) {
            AstroEventType.NEW_MOON -> "New Moon"
            AstroEventType.FIRST_QUARTER -> "First Quarter"
            AstroEventType.FULL_MOON -> "Full Moon"
            else -> "Last Quarter"
        }

        val symbol = when (type) {
            AstroEventType.NEW_MOON -> "🌑"
            AstroEventType.FIRST_QUARTER -> "🌓"
            AstroEventType.FULL_MOON -> "🌕"
            else -> "🌗"
        }

        val simpleFa = when (type) {
            AstroEventType.NEW_MOON -> "ماه کاملاً تاریک است و ماه قمری تازه شروع می‌شود. وقت نیت کردن و شروع."
            AstroEventType.FIRST_QUARTER -> "نیمی از ماه روشن است و رو به کامل شدن می‌رود. وقت ادامه دادن کارها."
            AstroEventType.FULL_MOON -> "ماه کاملاً روشن و گرد است. اوج انرژی ماه و شلوغ‌ترین شب ماه."
            else -> "نیمی از ماه روشن است و رو به تاریکی می‌رود. وقت جمع‌کردن و رها کردن."
        }

        val moonSign = signOf(provider.at(millis).longitudes[1])

        return AstroEvent(
            millis = millis,
            type = type,
            symbol = symbol,
            titleFa = titleFa,
            titleEn = titleEn,
            detailFa = "$simpleFa ماه در برج ${SIGN_LIST_FA[moonSign]} است.",
            detailEn = "The Moon is in ${SIGN_LIST_EN[moonSign]}.",
            isApproximate = approximate
        )
    }
}

/** تبدیل تاریخ میلادی و شمسی برای صفحه تقویم */
object AstroJalali {

    fun toJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val safeMonth = gm.coerceIn(1, 12)
        val gy2 = if (safeMonth > 2) gy + 1 else gy

        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 +
            (gy2 + 399) / 400 + gd + gdm[safeMonth - 1]

        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461

        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }

        val jm: Int
        val jd: Int

        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }

        return Triple(jy, jm, jd)
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val y = jy + 1595
        var days = -355668 + 365 * y + (y / 33) * 8 + ((y % 33) + 3) / 4 + jd +
            (if (jm < 7) (jm - 1) * 31 else (jm - 7) * 30 + 186)

        var gy = 400 * (days / 146097)
        days %= 146097

        if (days > 36524) {
            days--
            gy += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days++
        }

        gy += 4 * (days / 1461)
        days %= 1461

        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }

        var gd = days + 1
        val leap = (gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0
        val months = intArrayOf(0, 31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

        var gm = 0
        while (gm < 13 && gd > months[gm]) {
            gd -= months[gm]
            gm++
        }

        return Triple(gy, gm, gd)
    }

    fun isValidJalali(jy: Int, jm: Int, jd: Int): Boolean {
        if (jy !in 1200..1500) return false
        if (jm !in 1..12) return false

        val maxDay = if (jm <= 6) 31 else 30
        if (jd !in 1..maxDay) return false

        if (jm == 12 && jd == 30) {
            val g = toGregorian(jy, jm, jd)
            return toJalali(g.first, g.second, g.third) == Triple(jy, jm, jd)
        }

        return true
    }

    val MONTHS_FA = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )
}
