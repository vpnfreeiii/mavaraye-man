package com.example.engine

import com.example.model.CityLocation
import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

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

    fun calculateNatalChart(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        city: CityLocation
    ): NatalChartResult {
        // 1. Convert local time to UTC decimal hours
        val decimalLocalHours = hour + (minute / 60.0)
        var utcDecimal = decimalLocalHours - city.timezoneOffsetHours

        var y = year
        var m = month
        var d = day.toDouble()

        if (utcDecimal < 0.0) {
            utcDecimal += 24.0
            d -= 1.0
        } else if (utcDecimal >= 24.0) {
            utcDecimal -= 24.0
            d += 1.0
        }

        // 2. Julian Day (JD) calculation
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + d + (utcDecimal / 24.0) + b - 1524.5

        // Julian centuries since J2000.0
        val t = (jd - 2451545.0) / 36525.0

        // 3. Obliquity of the Ecliptic (eps)
        val epsDeg = 23.4392911 - (0.0130042 * t)
        val epsRad = epsDeg * (PI / 180.0)

        // 4. Greenwich Mean Sidereal Time (GMST)
        var gmst = 280.46061837 + (360.98564736629 * (jd - 2451545.0)) + (0.000387933 * t * t)
        gmst = normalizeDegrees(gmst)

        // Local Sidereal Time (LST / RAMC)
        val lst = normalizeDegrees(gmst + city.longitude)
        val lstRad = lst * (PI / 180.0)
        val latRad = city.latitude * (PI / 180.0)

        // 5. Midheaven (MC)
        val mcDeg = normalizeDegrees(atan2(sin(lstRad), cos(lstRad) * cos(epsRad)) * (180.0 / PI))

        // 6. Ascendant (طالع الصاعد)
        // tan(Asc) = cos(LST) / (-sin(LST)*cos(eps) - tan(lat)*sin(eps))
        val ascY = cos(lstRad)
        val ascX = -sin(lstRad) * cos(epsRad) - tan(latRad) * sin(epsRad)
        val ascDeg = normalizeDegrees(atan2(ascY, ascX) * (180.0 / PI))

        // 7. Calculate Planets Longitudes (Jean Meeus / Astronomical algorithms)
        // Sun Longitude
        val sunMeanAnomaly = normalizeDegrees(357.52911 + 35999.05029 * t)
        val sunMeanLong = normalizeDegrees(280.46646 + 36000.76983 * t)
        val sunCenter = (1.914602 - 0.004817 * t) * sin(sunMeanAnomaly * PI / 180.0) +
                (0.019993 - 0.000101 * t) * sin(2.0 * sunMeanAnomaly * PI / 180.0)
        val sunTrueLong = normalizeDegrees(sunMeanLong + sunCenter)

        // Moon Longitude (Meeus truncated series)
        val moonMeanLong = normalizeDegrees(218.3165 + 481267.8813 * t)
        val moonMeanAnomaly = normalizeDegrees(134.9634 + 477198.8676 * t)
        val moonMeanElongation = normalizeDegrees(297.8502 + 445267.1115 * t)
        val moonArgLatitude = normalizeDegrees(93.2721 + 483202.0175 * t)

        val moonPerturbations = 6.289 * sin(moonMeanAnomaly * PI / 180.0) +
                1.274 * sin((2.0 * moonMeanElongation - moonMeanAnomaly) * PI / 180.0) +
                0.658 * sin(2.0 * moonMeanElongation * PI / 180.0) -
                0.186 * sin(sunMeanAnomaly * PI / 180.0)
        val moonTrueLong = normalizeDegrees(moonMeanLong + moonPerturbations)

        // Other planetary mean positions & perturbations
        val mercuryLong = normalizeDegrees(252.2509 + 149472.6746 * t + 6.3 * sin((102.937 + 149472.5 * t) * PI / 180.0))
        val venusLong = normalizeDegrees(181.9798 + 58517.8156 * t + 0.77 * sin((212.603 + 58517.8 * t) * PI / 180.0))
        val marsLong = normalizeDegrees(355.4330 + 19140.2993 * t + 10.69 * sin((336.06 + 19140.3 * t) * PI / 180.0))
        val jupiterLong = normalizeDegrees(34.3515 + 3034.9057 * t + 5.55 * sin((14.33 + 3034.9 * t) * PI / 180.0))
        val saturnLong = normalizeDegrees(50.0774 + 1222.1138 * t + 6.35 * sin((93.05 + 1222.1 * t) * PI / 180.0))
        val uranusLong = normalizeDegrees(314.0550 + 428.4669 * t)
        val neptuneLong = normalizeDegrees(304.3486 + 218.4862 * t)
        val plutoLong = normalizeDegrees(238.929 + 145.2078 * t)
        val northNodeLong = normalizeDegrees(125.0445 - 1934.1363 * t)

        // 8. Equal House Cusps starting at Ascendant
        val houses = (0 until 12).map { i -> normalizeDegrees(ascDeg + i * 30.0) }

        fun getHouse(lon: Double): Int {
            val rel = normalizeDegrees(lon - ascDeg)
            return (floor(rel / 30.0).toInt() % 12) + 1
        }

        fun makePlanet(nameFa: String, nameEn: String, sym: String, lon: Double, isRetro: Boolean = false): PlanetPosition {
            val signIndex = (floor(lon / 30.0).toInt()) % 12
            val sign = ZODIAC_SIGNS[signIndex]
            val degInSign = lon % 30.0
            val degInt = degInSign.toInt()
            val minInt = ((degInSign - degInt) * 60).toInt()
            val formatted = String.format(Locale.US, "%02d° %02d' %s", degInt, minInt, sign.third)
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
                houseNumber = getHouse(lon),
                isRetrograde = isRetro
            )
        }

        val ascendant = makePlanet("طالع الصاعد", "Ascendant", "ASC", ascDeg)
        val midheaven = makePlanet("وسط‌السماء", "Midheaven", "MC", mcDeg)
        val sun = makePlanet("خورشید", "Sun", "☉", sunTrueLong)
        val moon = makePlanet("ماه", "Moon", "☽", moonTrueLong)
        val mercury = makePlanet("عطارد", "Mercury", "☿", mercuryLong)
        val venus = makePlanet("زهره", "Venus", "♀", venusLong)
        val mars = makePlanet("مریخ", "Mars", "♂", marsLong)
        val jupiter = makePlanet("مشتری", "Jupiter", "♃", jupiterLong)
        val saturn = makePlanet("زحل", "Saturn", "♄", saturnLong)
        val uranus = makePlanet("اورانوس", "Uranus", "♅", uranusLong)
        val neptune = makePlanet("نپتون", "Neptune", "♆", neptuneLong)
        val pluto = makePlanet("پلوتو", "Pluto", "♇", plutoLong)
        val northNode = makePlanet("گره شمالی", "North Node", "☊", northNodeLong)

        val allPlanets = listOf(
            sun, moon, mercury, venus, mars, jupiter, saturn, uranus, neptune, pluto, northNode
        )

        // Count dominant element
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

        val localTimeStr = String.format(Locale.US, "%04d/%02d/%02d - %02d:%02d", year, month, day, hour, minute)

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

    private fun normalizeDegrees(deg: Double): Double {
        var result = deg % 360.0
        if (result < 0.0) result += 360.0
        return result
    }
}
