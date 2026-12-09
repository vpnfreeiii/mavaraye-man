package com.example.engine

import com.example.model.CityLocation
import com.example.model.PlanetPosition
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * موتور تقویم نجومی.
 *
 * این فایل موتور زایچه را تغییر نمی‌دهد و فقط از آن استفاده می‌کند.
 * طول دایرةالبروجی اجرام به محل ناظر بستگی ندارد، بنابراین محاسبه در
 * چارچوب مرجع جهانی (UTC) انجام می‌شود و نیازی به انتخاب شهر نیست.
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
    val retrogrades: List<PlanetPosition>
)

data class AstroCalendarData(
    val sky: SkyNow,
    val events: List<AstroEvent>
)

object AstroCalendarEngine {

    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L
    private const val SYNODIC_MONTH = 29.530588853

    /** گام نمونه‌برداری: هر ۶ ساعت */
    private const val STEP_MS = 6 * HOUR_MS

    /** دقت نهایی رویدادها: یک دقیقه */
    private const val PRECISION_MS = 60_000L

    private const val SCORPIO_INDEX = 7

    private val REFERENCE_FRAME = CityLocation(
        nameFa = "چارچوب مرجع جهانی",
        nameEn = "UTC Reference Frame",
        latitude = 0.0,
        longitude = 0.0,
        timezoneOffsetHours = 0.0
    )

    val SIGNS_FA = listOf(
        "حمل", "ثور", "جوزا", "سرطان", "اسد", "سنبله",
        "میزان", "عقرب", "قوس", "جدی", "دلو", "حوت"
    )

    val SIGNS_EN = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
        "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )

    val SIGN_SYMBOLS = listOf(
        "♈", "♉", "♊", "♋", "♌", "♍",
        "♎", "♏", "♐", "♑", "♒", "♓"
    )

    /** ۲۸ منزل قمر */
    val MANSIONS_FA = listOf(
        "الشرطان", "البطین", "الثریا", "الدبران",
        "الهقعة", "الهنعة", "الذراع", "النثرة",
        "الطرف", "الجبهة", "الزبرة", "الصرفة",
        "العواء", "السماک", "الغفر", "الزبانا",
        "الإکلیل", "القلب", "الشولة", "النعائم",
        "البلدة", "سعد الذابح", "سعد بلع", "سعد السعود",
        "سعد الأخبیة", "الفرغ المقدم", "الفرغ المؤخر", "بطن الحوت"
    )

    val MANSIONS_EN = listOf(
        "Al-Sharatan", "Al-Butayn", "Al-Thurayya", "Al-Dabaran",
        "Al-Haqah", "Al-Hanah", "Al-Dhira", "Al-Nathrah",
        "Al-Tarf", "Al-Jabhah", "Al-Zubrah", "Al-Sarfah",
        "Al-Awwa", "Al-Simak", "Al-Ghafr", "Al-Zubana",
        "Al-Iklil", "Al-Qalb", "Al-Shaulah", "Al-Naaim",
        "Al-Baldah", "Sad al-Dhabih", "Sad Bula", "Sad al-Suud",
        "Sad al-Akhbiyah", "Al-Fargh al-Muqaddam", "Al-Fargh al-Muakhkhar", "Batn al-Hut"
    )

    // ------------------------------------------------------------
    //  ابزارهای پایه
    // ------------------------------------------------------------

    private fun norm360(value: Double): Double {
        var result = value % 360.0
        if (result < 0.0) result += 360.0
        return result
    }

    private fun signedDiff(value: Double): Double {
        return norm360(value + 180.0) - 180.0
    }

    fun signIndexOf(longitude: Double): Int {
        return (floor(norm360(longitude) / 30.0).toInt()).coerceIn(0, 11)
    }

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

    /** موقعیت اجرام در یک لحظه مشخص */
    fun planetsAt(millis: Long): List<PlanetPosition> {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = millis

        return NatalChartEngine.calculateNatalChart(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            minute = calendar.get(Calendar.MINUTE),
            city = REFERENCE_FRAME
        ).planets
    }

    private fun elongationOf(snapshot: List<PlanetPosition>): Double {
        return norm360(snapshot[1].longitude - snapshot[0].longitude)
    }

    fun moonPhaseOf(elongation: Double): MoonPhaseInfo {
        val index = (floor(norm360(elongation + 22.5) / 45.0).toInt()) % 8

        val namesFa = listOf(
            "محاق و ماه نو",
            "هلال فزاینده",
            "تربیع اول",
            "احدب فزاینده",
            "بدر کامل",
            "احدب کاهنده",
            "تربیع آخر",
            "هلال کاهنده"
        )

        val namesEn = listOf(
            "New Moon",
            "Waxing Crescent",
            "First Quarter",
            "Waxing Gibbous",
            "Full Moon",
            "Waning Gibbous",
            "Last Quarter",
            "Waning Crescent"
        )

        val symbols = listOf("🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘")

        val illumination = ((1.0 - cos(Math.toRadians(elongation))) / 2.0 * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val age = norm360(elongation) / 360.0 * SYNODIC_MONTH

        return MoonPhaseInfo(
            nameFa = namesFa[index],
            nameEn = namesEn[index],
            symbol = symbols[index],
            illuminationPercent = illumination,
            ageDays = age,
            elongation = norm360(elongation)
        )
    }

    // ------------------------------------------------------------
    //  یافتن لحظه دقیق رویداد
    // ------------------------------------------------------------

    /** لحظه دقیق تغییر برج یک جرم بین دو زمان */
    private fun refineSignChange(
        bodyIndex: Int,
        startMillis: Long,
        endMillis: Long,
        startSign: Int
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > PRECISION_MS) {
            val middle = low + (high - low) / 2
            val sign = signIndexOf(planetsAt(middle)[bodyIndex].longitude)
            if (sign == startSign) low = middle else high = middle
        }

        return high
    }

    /** لحظه دقیق رسیدن زاویه ماه و خورشید به مقدار هدف */
    private fun refinePhase(
        startMillis: Long,
        endMillis: Long,
        target: Double
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > PRECISION_MS) {
            val middle = low + (high - low) / 2
            val value = signedDiff(elongationOf(planetsAt(middle)) - target)
            if (value < 0.0) low = middle else high = middle
        }

        return high
    }

    /** لحظه دقیق تغییر جهت حرکت یک سیاره */
    private fun refineStation(
        bodyIndex: Int,
        startMillis: Long,
        endMillis: Long,
        startRetro: Boolean
    ): Long {
        var low = startMillis
        var high = endMillis

        while (high - low > HOUR_MS) {
            val middle = low + (high - low) / 2
            val retro = planetsAt(middle)[bodyIndex].isRetrograde
            if (retro == startRetro) low = middle else high = middle
        }

        return high
    }

    // ------------------------------------------------------------
    //  محاسبه اصلی
    // ------------------------------------------------------------

    /**
     * ساخت کامل تقویم نجومی.
     * این محاسبه سنگین است و باید در نخ پس‌زمینه اجرا شود.
     */
    fun build(nowMillis: Long, days: Int = 30): AstroCalendarData {
        val safeDays = days.coerceIn(1, 60)
        val sampleCount = (safeDays * DAY_MS / STEP_MS).toInt()

        val times = ArrayList<Long>(sampleCount + 1)
        val snapshots = ArrayList<List<PlanetPosition>>(sampleCount + 1)

        for (i in 0..sampleCount) {
            val time = nowMillis + i * STEP_MS
            times.add(time)
            snapshots.add(planetsAt(time))
        }

        val current = snapshots.first()
        val events = ArrayList<AstroEvent>()

        // --- ورود ماه به برج جدید و دوره قمر در عقرب ---
        var moonSignEnd: Long? = null
        var scorpioEnd: Long? = null
        var nextScorpioStart: Long? = null
        var nextScorpioEnd: Long? = null

        val currentMoonSign = signIndexOf(current[1].longitude)

        for (i in 1..sampleCount) {
            val previousSign = signIndexOf(snapshots[i - 1][1].longitude)
            val sign = signIndexOf(snapshots[i][1].longitude)
            if (previousSign == sign) continue

            val exact = refineSignChange(1, times[i - 1], times[i], previousSign)

            if (moonSignEnd == null) {
                moonSignEnd = exact
            }

            if (sign == SCORPIO_INDEX) {
                if (nextScorpioStart == null && previousSign != SCORPIO_INDEX) {
                    nextScorpioStart = exact
                }

                events.add(
                    AstroEvent(
                        millis = exact,
                        type = AstroEventType.MOON_SCORPIO_START,
                        symbol = "♏",
                        titleFa = "شروع قمر در عقرب",
                        titleEn = "Moon enters Scorpio",
                        detailFa = "ماه وارد برج عقرب می‌شود و تا خروج از آن، زمان نامناسب شمرده می‌شود.",
                        detailEn = "The Moon enters Scorpio and stays there until it changes sign."
                    )
                )
            } else if (previousSign == SCORPIO_INDEX) {
                if (scorpioEnd == null && currentMoonSign == SCORPIO_INDEX) {
                    scorpioEnd = exact
                }

                if (nextScorpioStart != null && nextScorpioEnd == null) {
                    nextScorpioEnd = exact
                }

                events.add(
                    AstroEvent(
                        millis = exact,
                        type = AstroEventType.MOON_SCORPIO_END,
                        symbol = "♏",
                        titleFa = "پایان قمر در عقرب",
                        titleEn = "Moon leaves Scorpio",
                        detailFa = "ماه از برج عقرب خارج و وارد برج ${SIGNS_FA[sign]} می‌شود.",
                        detailEn = "The Moon leaves Scorpio and enters ${SIGNS_EN[sign]}."
                    )
                )
            } else {
                events.add(
                    AstroEvent(
                        millis = exact,
                        type = AstroEventType.MOON_SIGN,
                        symbol = SIGN_SYMBOLS[sign],
                        titleFa = "ماه در برج ${SIGNS_FA[sign]}",
                        titleEn = "Moon in ${SIGNS_EN[sign]}",
                        detailFa = "ماه از برج ${SIGNS_FA[previousSign]} خارج و وارد ${SIGNS_FA[sign]} می‌شود.",
                        detailEn = "The Moon moves from ${SIGNS_EN[previousSign]} into ${SIGNS_EN[sign]}."
                    )
                )
            }
        }

        // --- فازهای ماه ---
        val phaseTargets = listOf(
            0.0 to AstroEventType.NEW_MOON,
            90.0 to AstroEventType.FIRST_QUARTER,
            180.0 to AstroEventType.FULL_MOON,
            270.0 to AstroEventType.LAST_QUARTER
        )

        for ((target, type) in phaseTargets) {
            for (i in 1..sampleCount) {
                val before = signedDiff(elongationOf(snapshots[i - 1]) - target)
                val after = signedDiff(elongationOf(snapshots[i]) - target)

                if (before < 0.0 && after >= 0.0) {
                    val exact = refinePhase(times[i - 1], times[i], target)

                    val titleFa = when (type) {
                        AstroEventType.NEW_MOON -> "ماه نو (محاق)"
                        AstroEventType.FIRST_QUARTER -> "تربیع اول"
                        AstroEventType.FULL_MOON -> "بدر کامل"
                        else -> "تربیع آخر"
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

                    val moonSign = signIndexOf(planetsAt(exact)[1].longitude)

                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = type,
                            symbol = symbol,
                            titleFa = titleFa,
                            titleEn = titleEn,
                            detailFa = "فاصله زاویه‌ای ماه و خورشید به ${target.toInt()} درجه می‌رسد. ماه در برج ${SIGNS_FA[moonSign]} است.",
                            detailEn = "Sun and Moon reach ${target.toInt()} degrees apart. The Moon is in ${SIGNS_EN[moonSign]}."
                        )
                    )
                }
            }
        }

        // --- ورود سیارات به برج جدید و تغییر جهت حرکت ---
        for (bodyIndex in 2 until current.size) {
            for (i in 1..sampleCount) {
                val previous = snapshots[i - 1][bodyIndex]
                val now = snapshots[i][bodyIndex]

                val previousSign = signIndexOf(previous.longitude)
                val sign = signIndexOf(now.longitude)

                if (previousSign != sign) {
                    val exact = refineSignChange(
                        bodyIndex,
                        times[i - 1],
                        times[i],
                        previousSign
                    )

                    events.add(
                        AstroEvent(
                            millis = exact,
                            type = AstroEventType.PLANET_SIGN,
                            symbol = now.symbol,
                            titleFa = "${now.nameFa} وارد برج ${SIGNS_FA[sign]} می‌شود",
                            titleEn = "${now.nameEn} enters ${SIGNS_EN[sign]}",
                            detailFa = "${now.nameFa} از برج ${SIGNS_FA[previousSign]} به ${SIGNS_FA[sign]} منتقل می‌شود.",
                            detailEn = "${now.nameEn} moves from ${SIGNS_EN[previousSign]} into ${SIGNS_EN[sign]}."
                        )
                    )
                }

                if (previous.isRetrograde != now.isRetrograde) {
                    val exact = refineStation(
                        bodyIndex,
                        times[i - 1],
                        times[i],
                        previous.isRetrograde
                    )

                    if (now.isRetrograde) {
                        events.add(
                            AstroEvent(
                                millis = exact,
                                type = AstroEventType.RETRO_START,
                                symbol = now.symbol,
                                titleFa = "${now.nameFa} رجعی می‌شود ℞",
                                titleEn = "${now.nameEn} turns retrograde ℞",
                                detailFa = "${now.nameFa} در برج ${SIGNS_FA[sign]} حرکت ظاهری خود را معکوس می‌کند.",
                                detailEn = "${now.nameEn} starts retrograde motion in ${SIGNS_EN[sign]}.",
                                isApproximate = true
                            )
                        )
                    } else {
                        events.add(
                            AstroEvent(
                                millis = exact,
                                type = AstroEventType.RETRO_END,
                                symbol = now.symbol,
                                titleFa = "${now.nameFa} مستقیم می‌شود",
                                titleEn = "${now.nameEn} turns direct",
                                detailFa = "${now.nameFa} در برج ${SIGNS_FA[sign]} به حرکت مستقیم بازمی‌گردد.",
                                detailEn = "${now.nameEn} returns to direct motion in ${SIGNS_EN[sign]}.",
                                isApproximate = true
                            )
                        )
                    }
                }
            }
        }

        val elongationNow = elongationOf(current)
        val moonLongitude = current[1].longitude
        val mansion = mansionIndexOf(moonLongitude)

        val sky = SkyNow(
            nowMillis = nowMillis,
            planets = current,
            sun = current[0],
            moon = current[1],
            phase = moonPhaseOf(elongationNow),
            mansionIndex = mansion,
            mansionNameFa = MANSIONS_FA[mansion],
            mansionNameEn = MANSIONS_EN[mansion],
            moonSignEndMillis = moonSignEnd,
            isMoonInScorpio = currentMoonSign == SCORPIO_INDEX,
            scorpioEndMillis = scorpioEnd,
            nextScorpioStartMillis = nextScorpioStart,
            nextScorpioEndMillis = nextScorpioEnd,
            retrogrades = current.filter { it.isRetrograde }
        )

        return AstroCalendarData(
            sky = sky,
            events = events.sortedBy { it.millis }
        )
    }
}

/** تبدیل تاریخ میلادی به شمسی برای نمایش رویدادها */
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

    val MONTHS_FA = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )
}
