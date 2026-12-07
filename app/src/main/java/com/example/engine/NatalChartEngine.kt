package com.example.engine

import com.example.model.CityLocation
import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * موتور محاسبه زایچه نجومی.
 * موقعیت سیارات بر پایه المان‌های مداری رسمی JPL و سری استاندارد ماه محاسبه می‌شود.
 * خانه‌ها به روش پلاسیدوس (Placidus) محاسبه می‌شوند؛
 * در عرض‌های قطبی (بالای ۶۶ درجه) خودکار به روش خانه مساوی برمی‌گردد.
 */
object NatalChartEngine {

    val PRESET_CITIES = listOf(
        CityLocation("تهران (ایران)", "Tehran (Iran)", 35.6892, 51.3890, 3.5),
        CityLocation("اصفهان (ایران)", "Isfahan (Iran)", 32.6546, 51.6680, 3.5),
        CityLocation("شیراز (ایران)", "Shiraz (Iran)", 29.5926, 52.5836, 3.5),
        CityLocation("تبریز (ایران)", "Tabriz (Iran)", 38.0800, 46.2919, 3.5),
        CityLocation("مشهد (ایران)", "Mashhad (Iran)", 36.2605, 59.6168, 3.5),
        CityLocation("اهواز (ایران)", "Ahvaz (Iran)", 31.3183, 48.6706, 3.5),
        CityLocation("رشت (ایران)", "Rasht (Iran)", 37.2808, 49.5832, 3.5),
        CityLocation("یزد (ایران)", "Yazd (Iran)", 31.8974, 54.3569, 3.5),
        CityLocation("کرمان (ایران)", "Kerman (Iran)", 30.2839, 57.0834, 3.5),
        CityLocation("کرمانشاه (ایران)", "Kermanshah (Iran)", 34.3142, 47.0650, 3.5),
        CityLocation("دبی (امارات)", "Dubai (UAE)", 25.2048, 55.2708, 4.0),
        CityLocation("استانبول (ترکیه)", "Istanbul (Turkey)", 41.0082, 28.9784, 3.0),
        CityLocation("لندن (انگلستان)", "London (UK)", 51.5074, -0.1278, 0.0),
        CityLocation("پاریس (فرانسه)", "Paris (France)", 48.8566, 2.3522, 1.0),
        CityLocation("نیویورک (آمریکا)", "New York (USA)", 40.7128, -74.0060, -5.0),
        CityLocation("لس آنجلس (آمریکا)", "Los Angeles (USA)", 34.0522, -118.2437, -8.0),
        CityLocation("تورنتو (کانادا)", "Toronto (Canada)", 43.6532, -79.3832, -5.0),
        CityLocation("سیدنی (استرالیا)", "Sydney (Australia)", -33.8688, 151.2093, 10.0),
        CityLocation("توکیو (ژاپن)", "Tokyo (Japan)", 35.6762, 139.6503, 9.0)
    )

    private val ZODIAC_SIGNS = listOf(
        Triple("حمل", "Aries", "♈"),
        Triple("ثور", "Taurus", "♉"),
        Triple("جوزا", "Gemini", "♊"),
        Triple("سرطان", "Cancer", "♋"),
        Triple("اسد", "Leo", "♌"),
        Triple("سنبله", "Virgo", "♍"),
        Triple("میزان", "Libra", "♎"),
        Triple("عقرب", "Scorpio", "♏"),
        Triple("قوس", "Sagittarius", "♐"),
        Triple("جدی", "Capricorn", "♑"),
        Triple("دلو", "Aquarius", "♒"),
        Triple("حوت", "Pisces", "♓")
    )

    private const val DEG = PI / 180.0

    /** بالاتر از این عرض جغرافیایی، پلاسیدوس جواب ریاضی ندارد */
    private const val PLACIDUS_MAX_LATITUDE = 66.0

    // ---------------------------------------------------------------
    //  محاسبه اصلی
    // ---------------------------------------------------------------

    fun calculateNatalChart(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        city: CityLocation
    ): NatalChartResult {

        // ۱) زمان جهانی و روز ژولیَن
        val jdUT = julianDay0h(year, month, day) +
            (hour + minute / 60.0 - city.timezoneOffsetHours) / 24.0

        // ۲) زمان دینامیکی (TT) برای موقعیت اجرام
        val jdTT = jdUT + deltaTSeconds(year, month) / 86400.0
        val t = (jdTT - 2451545.0) / 36525.0

        // ۳) نوتیشن و میل دایرةالبروج
        val dPsi = nutationInLongitude(t)
        val dEps = nutationInObliquity(t)
        val eps = meanObliquity(t) + dEps
        val epsRad = eps * DEG

        // ۴) زمان نجومی ظاهری محلی (RAMC)
        val tu = (jdUT - 2451545.0) / 36525.0
        var gmst = 280.46061837 + 360.98564736629 * (jdUT - 2451545.0) +
            0.000387933 * tu * tu - (tu * tu * tu) / 38710000.0
        gmst = normalizeDegrees(gmst)
        val gast = gmst + dPsi * cos(epsRad)
        val lst = normalizeDegrees(gast + city.longitude)
        val lstRad = lst * DEG
        val latRad = city.latitude * DEG

        // ۵) وسط‌السماء (MC)
        val mcDeg = normalizeDegrees(atan2(sin(lstRad), cos(lstRad) * cos(epsRad)) / DEG)

        // ۶) طالع الصاعد (Ascendant)
        val ascY = cos(lstRad)
        val ascX = -(sin(lstRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        var ascDeg = normalizeDegrees(atan2(ascY, ascX) / DEG)
        // طالع همیشه باید در نیم‌دایره شرقی نسبت به وسط‌السماء باشد
        if (normalizeDegrees(ascDeg - mcDeg) > 180.0) {
            ascDeg = normalizeDegrees(ascDeg + 180.0)
        }

        // ۷) سرخانه‌ها: پلاسیدوس، و در عرض‌های قطبی خانه مساوی
        val cusps = placidusCusps(lst, city.latitude, eps, ascDeg, mcDeg)
            ?: DoubleArray(12) { i -> normalizeDegrees(ascDeg + i * 30.0) }
        val houses = cusps.toList()

        // ۸) طول دایرةالبروجی اجرام، در لحظه تولد و یک روز بعد (برای تشخیص رجعت)
        val now = positionsAt(jdTT)
        val next = positionsAt(jdTT + 1.0)

        fun houseOf(lon: Double): Int {
            for (i in 0 until 12) {
                val start = cusps[i]
                val end = cusps[(i + 1) % 12]
                val span = normalizeDegrees(end - start)
                val rel = normalizeDegrees(lon - start)
                if (rel < span) return i + 1
            }
            return 1
        }

        fun isRetro(index: Int): Boolean {
            var diff = next[index] - now[index]
            while (diff > 180.0) diff -= 360.0
            while (diff < -180.0) diff += 360.0
            return diff < 0.0
        }

        fun makePoint(
            nameFa: String,
            nameEn: String,
            sym: String,
            lon: Double,
            retro: Boolean = false
        ): PlanetPosition {
            val signIndex = (floor(lon / 30.0).toInt()) % 12
            val sign = ZODIAC_SIGNS[signIndex]
            val degInSign = lon % 30.0
            val degInt = degInSign.toInt()
            val minInt = ((degInSign - degInt) * 60.0).toInt()
            val retroMark = if (retro) " ℞" else ""
            val formatted = String.format(
                Locale.US, "%02d° %02d' %s%s", degInt, minInt, sign.third, retroMark
            )
            return PlanetPosition(
                nameFa = nameFa,
                nameEn = nameEn,
                symbol = sym,
                longitude = lon,
                zodiacSignFa = sign.first,
                zodiacSignEn = sign.second,
                zodiacSymbol = sign.third,
                degreeInSign = degInSign,
                formattedDegree = formatted,
                houseNumber = houseOf(lon),
                isRetrograde = retro
            )
        }

        val ascendant = makePoint("طالع الصاعد", "Ascendant", "ASC", ascDeg)
        val midheaven = makePoint("وسط‌السماء", "Midheaven", "MC", mcDeg)

        val sun = makePoint("خورشید", "Sun", "☉", now[0])
        val moon = makePoint("ماه", "Moon", "☽", now[1])
        val mercury = makePoint("عطارد", "Mercury", "☿", now[2], isRetro(2))
        val venus = makePoint("زهره", "Venus", "♀", now[3], isRetro(3))
        val mars = makePoint("مریخ", "Mars", "♂", now[4], isRetro(4))
        val jupiter = makePoint("مشتری", "Jupiter", "♃", now[5], isRetro(5))
        val saturn = makePoint("زحل", "Saturn", "♄", now[6], isRetro(6))
        val uranus = makePoint("اورانوس", "Uranus", "♅", now[7], isRetro(7))
        val neptune = makePoint("نپتون", "Neptune", "♆", now[8], isRetro(8))
        val pluto = makePoint("پلوتو", "Pluto", "♇", now[9], isRetro(9))
        val northNode = makePoint("رأس (گره شمالی)", "North Node", "☊", now[10], true)

        val allPlanets = listOf(
            sun, moon, mercury, venus, mars, jupiter,
            saturn, uranus, neptune, pluto, northNode
        )

        // عنصر غالب
        var fire = 0
        var earth = 0
        var air = 0
        var water = 0
        allPlanets.forEach { p ->
            val signIdx = (floor(p.longitude / 30.0).toInt()) % 12
            when (signIdx) {
                0, 4, 8 -> fire++
                1, 5, 9 -> earth++
                2, 6, 10 -> air++
                3, 7, 11 -> water++
            }
        }
        val maxElement = maxOf(fire, earth, air, water)
        val dominantElementFa = when (maxElement) {
            fire -> "آتش ($fire سیاره)"
            earth -> "خاک ($earth سیاره)"
            air -> "باد ($air سیاره)"
            else -> "آب ($water سیاره)"
        }
        val dominantElementEn = when (maxElement) {
            fire -> "Fire ($fire planets)"
            earth -> "Earth ($earth planets)"
            air -> "Air ($air planets)"
            else -> "Water ($water planets)"
        }

        val localTimeStr = String.format(
            Locale.US, "%04d/%02d/%02d - %02d:%02d", year, month, day, hour, minute
        )

        return NatalChartResult(
            localDateTimeStr = localTimeStr,
            cityName = city.nameFa,
            latitude = city.latitude,
            longitude = city.longitude,
            ascendant = ascendant,
            midheaven = midheaven,
            sunSign = sun,
            moonSign = moon,
            planets = allPlanets,
            houses = houses,
            dominantElementFa = dominantElementFa,
            dominantElementEn = dominantElementEn
        )
    }

    // ---------------------------------------------------------------
    //  خانه‌های پلاسیدوس
    // ---------------------------------------------------------------

    /**
     * سرخانه‌های ۱ تا ۱۲ به روش پلاسیدوس.
     * اگر شهر در عرض قطبی باشد، null برمی‌گرداند تا خانه مساوی استفاده شود.
     */
    private fun placidusCusps(
        ramc: Double,
        latitude: Double,
        eps: Double,
        asc: Double,
        mc: Double
    ): DoubleArray? {
        if (abs(latitude) >= PLACIDUS_MAX_LATITUDE) return null

        val h11 = placidusCusp(ramc, latitude, eps, 1.0 / 3.0, aboveHorizon = true) ?: return null
        val h12 = placidusCusp(ramc, latitude, eps, 2.0 / 3.0, aboveHorizon = true) ?: return null
        val h2 = placidusCusp(ramc, latitude, eps, 2.0 / 3.0, aboveHorizon = false) ?: return null
        val h3 = placidusCusp(ramc, latitude, eps, 1.0 / 3.0, aboveHorizon = false) ?: return null

        val cusps = DoubleArray(12)
        cusps[0] = asc
        cusps[1] = h2
        cusps[2] = h3
        cusps[3] = normalizeDegrees(mc + 180.0)
        cusps[4] = normalizeDegrees(h11 + 180.0)
        cusps[5] = normalizeDegrees(h12 + 180.0)
        cusps[6] = normalizeDegrees(asc + 180.0)
        cusps[7] = normalizeDegrees(h2 + 180.0)
        cusps[8] = normalizeDegrees(h3 + 180.0)
        cusps[9] = mc
        cusps[10] = h11
        cusps[11] = h12
        return cusps
    }

    /**
     * یک سرخانه پلاسیدوس با روش تکرار.
     * بالای افق (خانه ۱۱ و ۱۲): بخشی از قوس روز.
     * زیر افق (خانه ۲ و ۳): بخشی از قوس شب.
     */
    private fun placidusCusp(
        ramc: Double,
        latitude: Double,
        eps: Double,
        fraction: Double,
        aboveHorizon: Boolean
    ): Double? {
        val tanLat = tan(latitude * DEG)
        val tanEps = tan(eps * DEG)
        val cosEps = cos(eps * DEG)

        var ra = if (aboveHorizon) ramc + fraction * 90.0 else ramc + 180.0 - fraction * 90.0

        for (i in 0 until 60) {
            val decl = atan(tanEps * sin(ra * DEG))
            val x = -tanLat * tan(decl)
            if (x < -1.0 || x > 1.0) return null
            val dayArc = acos(x) / DEG
            val newRa = if (aboveHorizon) {
                ramc + fraction * dayArc
            } else {
                ramc + 180.0 - fraction * (180.0 - dayArc)
            }
            val diff = abs(newRa - ra)
            ra = newRa
            if (diff < 1e-9) break
        }

        return normalizeDegrees(atan2(sin(ra * DEG), cos(ra * DEG) * cosEps) / DEG)
    }

    // ---------------------------------------------------------------
    //  موقعیت اجرام
    //  خروجی: 0=خورشید 1=ماه 2=عطارد 3=زهره 4=مریخ 5=مشتری
    //          6=زحل 7=اورانوس 8=نپتون 9=پلوتو 10=رأس
    // ---------------------------------------------------------------

    private fun positionsAt(jdTT: Double): DoubleArray {
        val t = (jdTT - 2451545.0) / 36525.0
        val dPsi = nutationInLongitude(t)
        // تقدیم اعتدالین از مبدأ J2000 تا تاریخ تولد
        val precession = 1.3969712 * t + 0.00030864 * t * t

        val out = DoubleArray(11)

        // زمین (مرکز ثقل زمین و ماه)
        val earth = heliocentric(2, t)

        // خورشید: برداری خلاف جهت زمین
        out[0] = normalizeDegrees(
            atan2(-earth[1], -earth[0]) / DEG + precession + dPsi - 0.00569
        )

        // ماه (سری استاندارد، مبنای اعتدال تاریخ)
        out[1] = normalizeDegrees(moonLongitude(t) + dPsi)

        // سیارات: عطارد، زهره، مریخ، مشتری، زحل، اورانوس، نپتون، پلوتو
        val order = intArrayOf(0, 1, 3, 4, 5, 6, 7, 8)
        for (k in order.indices) {
            val idx = order[k]
            var p = heliocentric(idx, t)
            var dx = p[0] - earth[0]
            var dy = p[1] - earth[1]
            val dz = p[2] - earth[2]
            val dist = sqrt(dx * dx + dy * dy + dz * dz)
            // اصلاح زمان سیر نور
            val tau = dist / 173.1446327
            p = heliocentric(idx, t - tau / 36525.0)
            dx = p[0] - earth[0]
            dy = p[1] - earth[1]
            out[2 + k] = normalizeDegrees(atan2(dy, dx) / DEG + precession + dPsi)
        }

        // رأس (گره شمالی ماه، متوسط)
        out[10] = normalizeDegrees(
            125.0445479 - 1934.1362891 * t + 0.0020754 * t * t + (t * t * t) / 467441.0
        )

        return out
    }

    /**
     * المان‌های مداری سیارات بر مبنای جدول رسمی JPL (معتبر برای ۱۸۰۰ تا ۲۰۵۰ میلادی).
     * هر ردیف: a, e, I, L, طول حضیض, طول عقده + نرخ تغییر هر کدام در هر قرن.
     */
    private val PLANET_ELEMENTS = arrayOf(
        // Mercury
        doubleArrayOf(
            0.38709927, 0.20563593, 7.00497902, 252.25032350, 77.45779628, 48.33076593,
            0.00000037, 0.00001906, -0.00594749, 149472.67411175, 0.16047689, -0.12534081
        ),
        // Venus
        doubleArrayOf(
            0.72333566, 0.00677672, 3.39467605, 181.97909950, 131.60246718, 76.67984255,
            0.00000390, -0.00004107, -0.00078890, 58517.81538729, 0.00268329, -0.27769418
        ),
        // Earth-Moon barycenter
        doubleArrayOf(
            1.00000261, 0.01671123, -0.00001531, 100.46457166, 102.93768193, 0.0,
            0.00000562, -0.00004392, -0.01294668, 35999.37244981, 0.32327364, 0.0
        ),
        // Mars
        doubleArrayOf(
            1.52371034, 0.09339410, 1.84969142, -4.55343205, -23.94362959, 49.55953891,
            0.00001847, 0.00007882, -0.00813131, 19140.30268499, 0.44441088, -0.29257343
        ),
        // Jupiter
        doubleArrayOf(
            5.20288700, 0.04838624, 1.30439695, 34.39644051, 14.72847983, 100.47390909,
            -0.00011607, -0.00013253, -0.00183714, 3034.74612775, 0.21252668, 0.20469106
        ),
        // Saturn
        doubleArrayOf(
            9.53667594, 0.05386179, 2.48599187, 49.95424423, 92.59887831, 113.66242448,
            -0.00125060, -0.00050991, 0.00193609, 1222.49362201, -0.41897216, -0.28867794
        ),
        // Uranus
        doubleArrayOf(
            19.18916464, 0.04725744, 0.77263783, 313.23810451, 170.95427630, 74.01692503,
            -0.00196176, -0.00004397, -0.00242939, 428.48202785, 0.40805281, 0.04240589
        ),
        // Neptune
        doubleArrayOf(
            30.06992276, 0.00859048, 1.77004347, -55.12002969, 44.96476227, 131.78422574,
            0.00026291, 0.00005105, 0.00035372, 218.45945325, -0.32241464, -0.00508664
        ),
        // Pluto
        doubleArrayOf(
            39.48211675, 0.24882730, 17.14001206, 238.92903833, 224.06891629, 110.30393684,
            -0.00031596, 0.00005170, 0.00004818, 145.20780515, -0.04062942, -0.01183482
        )
    )

    /** مختصات خورشیدمرکزی سیاره در صفحه دایرةالبروج J2000 (واحد نجومی) */
    private fun heliocentric(planetIndex: Int, t: Double): DoubleArray {
        val p = PLANET_ELEMENTS[planetIndex]

        val a = p[0] + p[6] * t
        val e = p[1] + p[7] * t
        val inc = (p[2] + p[8] * t) * DEG
        val meanLong = p[3] + p[9] * t
        val periLong = p[4] + p[10] * t
        val nodeLong = p[5] + p[11] * t

        val argPeri = (periLong - nodeLong) * DEG
        val nodeRad = nodeLong * DEG

        var m = (meanLong - periLong) % 360.0
        if (m > 180.0) m -= 360.0
        if (m < -180.0) m += 360.0
        val mRad = m * DEG

        // حل معادله کپلر به روش نیوتن
        var ecc = mRad + e * sin(mRad)
        for (i in 0 until 10) {
            val delta = (ecc - e * sin(ecc) - mRad) / (1.0 - e * cos(ecc))
            ecc -= delta
            if (delta < 1e-12 && delta > -1e-12) break
        }

        val xv = a * (cos(ecc) - e)
        val yv = a * sqrt(1.0 - e * e) * sin(ecc)

        val cw = cos(argPeri)
        val sw = sin(argPeri)
        val cn = cos(nodeRad)
        val sn = sin(nodeRad)
        val ci = cos(inc)
        val si = sin(inc)

        val x = xv * (cw * cn - sw * sn * ci) - yv * (sw * cn + cw * sn * ci)
        val y = xv * (cw * sn + sw * cn * ci) + yv * (cw * cn * ci - sw * sn)
        val z = xv * (sw * si) + yv * (cw * si)

        return doubleArrayOf(x, y, z)
    }

    // ---------------------------------------------------------------
    //  ماه: سری استاندارد ELP (۶۰ جمله اصلی طول دایرةالبروجی)
    // ---------------------------------------------------------------

    private val MOON_TERMS = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027),
        intArrayOf(2, 0, 0, 0, 658314), intArrayOf(0, 0, 2, 0, 213618),
        intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066),
        intArrayOf(2, 0, 1, 0, 53322), intArrayOf(2, -1, 0, 0, 45758),
        intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327),
        intArrayOf(0, 0, 1, 2, -12528), intArrayOf(0, 0, 1, -2, 10980),
        intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888),
        intArrayOf(2, 1, 0, 0, -6766), intArrayOf(1, 0, -1, 0, -5163),
        intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861),
        intArrayOf(2, 0, -3, 0, 3665), intArrayOf(0, 1, -2, 0, -2689),
        intArrayOf(2, 0, -1, 2, -2602), intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348), intArrayOf(2, -2, 0, 0, 2236),
        intArrayOf(0, 1, 2, 0, -2120), intArrayOf(0, 2, 0, 0, -2069),
        intArrayOf(2, -2, -1, 0, 2048), intArrayOf(2, 0, 1, -2, -1773),
        intArrayOf(2, 0, 0, 2, -1595), intArrayOf(4, -1, -1, 0, 1215),
        intArrayOf(0, 0, 2, 2, -1110), intArrayOf(3, 0, -1, 0, -892),
        intArrayOf(2, 1, 1, 0, -810), intArrayOf(4, -1, -2, 0, 759),
        intArrayOf(0, 2, -1, 0, -713), intArrayOf(2, 2, -1, 0, -700),
        intArrayOf(2, 1, -2, 0, 691), intArrayOf(2, -1, 0, -2, 596),
        intArrayOf(4, 0, 1, 0, 549), intArrayOf(0, 0, 4, 0, 537),
        intArrayOf(4, -1, 0, 0, 520), intArrayOf(1, 0, -2, 0, -487),
        intArrayOf(2, 1, 0, -2, -399), intArrayOf(0, 0, 2, -2, -381),
        intArrayOf(1, 1, 1, 0, 351), intArrayOf(3, 0, -2, 0, -340),
        intArrayOf(4, 0, -3, 0, 330), intArrayOf(2, -1, 2, 0, 327),
        intArrayOf(0, 2, 1, 0, -323), intArrayOf(1, 1, -1, 0, 299),
        intArrayOf(2, 0, 3, 0, 294)
    )

    /** طول دایرةالبروجی هندسی ماه بر مبنای اعتدال تاریخ (درجه) */
    private fun moonLongitude(t: Double): Double {
        val lp = 218.3164477 + 481267.88123421 * t - 0.0015786 * t * t +
            (t * t * t) / 538841.0 - (t * t * t * t) / 65194000.0
        val d = 297.8501921 + 445267.1114034 * t - 0.0018819 * t * t +
            (t * t * t) / 545868.0 - (t * t * t * t) / 113065000.0
        val m = 357.5291092 + 35999.0502909 * t - 0.0001536 * t * t +
            (t * t * t) / 24490000.0
        val mp = 134.9633964 + 477198.8675055 * t + 0.0087414 * t * t +
            (t * t * t) / 69699.0 - (t * t * t * t) / 14712000.0
        val f = 93.2720950 + 483202.0175233 * t - 0.0036539 * t * t -
            (t * t * t) / 3526000.0 + (t * t * t * t) / 863310000.0

        val a1 = 119.75 + 131.849 * t
        val a2 = 53.09 + 479264.290 * t
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t

        var sum = 0.0
        for (term in MOON_TERMS) {
            val arg = (term[0] * d + term[1] * m + term[2] * mp + term[3] * f) * DEG
            var coeff = term[4].toDouble()
            when (term[1]) {
                1, -1 -> coeff *= e
                2, -2 -> coeff *= e * e
            }
            sum += coeff * sin(arg)
        }

        // جملات افزوده
        sum += 3958.0 * sin(a1 * DEG)
        sum += 1962.0 * sin((lp - f) * DEG)
        sum += 318.0 * sin(a2 * DEG)

        return normalizeDegrees(lp + sum / 1000000.0)
    }

    // ---------------------------------------------------------------
    //  توابع کمکی نجومی
    // ---------------------------------------------------------------

    /** روز ژولیَن در ساعت صفر زمان جهانی */
    private fun julianDay0h(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** میل متوسط دایرةالبروج (درجه) */
    private fun meanObliquity(t: Double): Double {
        return 23.439291111 - 0.0130041667 * t - 1.6389e-7 * t * t + 5.0361e-7 * t * t * t
    }

    /** نوتیشن در طول (درجه) */
    private fun nutationInLongitude(t: Double): Double {
        val omega = (125.04452 - 1934.136261 * t) * DEG
        val ls = (280.4665 + 36000.7698 * t) * DEG
        val lm = (218.3165 + 481267.8813 * t) * DEG
        val arcsec = -17.20 * sin(omega) - 1.32 * sin(2.0 * ls) -
            0.23 * sin(2.0 * lm) + 0.21 * sin(2.0 * omega)
        return arcsec / 3600.0
    }

    /** نوتیشن در میل (درجه) */
    private fun nutationInObliquity(t: Double): Double {
        val omega = (125.04452 - 1934.136261 * t) * DEG
        val ls = (280.4665 + 36000.7698 * t) * DEG
        val lm = (218.3165 + 481267.8813 * t) * DEG
        val arcsec = 9.20 * cos(omega) + 0.57 * cos(2.0 * ls) +
            0.10 * cos(2.0 * lm) - 0.09 * cos(2.0 * omega)
        return arcsec / 3600.0
    }

    /** اختلاف زمان دینامیکی و زمان جهانی (ثانیه) */
    private fun deltaTSeconds(year: Int, month: Int): Double {
        val y = year + (month - 0.5) / 12.0
        return when {
            y < 1900 -> {
                val u = (y - 1820) / 100.0
                -20.0 + 32.0 * u * u
            }
            y < 1920 -> {
                val u = y - 1900
                -2.79 + 1.494119 * u - 0.0598939 * u * u +
                    0.0061966 * u * u * u - 0.000197 * u * u * u * u
            }
            y < 1941 -> {
                val u = y - 1920
                21.20 + 0.84493 * u - 0.076100 * u * u + 0.0020936 * u * u * u
            }
            y < 1961 -> {
                val u = y - 1950
                29.07 + 0.407 * u - (u * u) / 233.0 + (u * u * u) / 2547.0
            }
            y < 1986 -> {
                val u = y - 1975
                45.45 + 1.067 * u - (u * u) / 260.0 - (u * u * u) / 718.0
            }
            y < 2005 -> {
                val u = y - 2000
                63.86 + 0.3345 * u - 0.060374 * u * u + 0.0017275 * u * u * u +
                    0.000651814 * u * u * u * u + 0.00002373599 * u * u * u * u * u
            }
            y < 2050 -> {
                val u = y - 2000
                62.92 + 0.32217 * u + 0.005589 * u * u
            }
            else -> {
                val u = (y - 1820) / 100.0
                -20.0 + 32.0 * u * u - 0.5628 * (2150.0 - y)
            }
        }
    }

    private fun normalizeDegrees(deg: Double): Double {
        var result = deg % 360.0
        if (result < 0.0) result += 360.0
        return result
    }
}
