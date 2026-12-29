package com.example.engine

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Sunrise / sunset by the NOAA solar calculation (the same math behind
 * the NOAA sunrise/sunset calculator). Accurate to about a minute for
 * ordinary latitudes, which is plenty for planetary hours.
 *
 * Times are minutes after local midnight for the given calendar date.
 */
object SunTimes {

    data class SunDay(
        val sunriseMinutes: Double,
        val sunsetMinutes: Double
    ) {
        val dayLengthMinutes: Double get() = sunsetMinutes - sunriseMinutes
    }

    /** Bandar Deylam, Bushehr — the app's home default. */
    const val DEFAULT_LATITUDE = 30.05
    const val DEFAULT_LONGITUDE = 50.27
    const val DEFAULT_CITY_FA = "بندر دیلم"
    const val DEFAULT_CITY_EN = "Bandar Deylam"

    fun forDate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timezoneOffsetHours: Double
    ): SunDay {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Julian day at noon UTC of the date.
        val julianDay = julianDay(year, month, day) + 0.5
        val julianCentury = (julianDay - 2451545.0) / 36525.0

        // Geometric mean longitude of the sun (degrees).
        var geomMeanLong = 280.46646 + julianCentury *
            (36000.76983 + julianCentury * 0.0003032)
        geomMeanLong %= 360.0
        if (geomMeanLong < 0) geomMeanLong += 360.0

        // Geometric mean anomaly of the sun (degrees).
        val geomMeanAnom = 357.52911 + julianCentury *
            (35999.05029 - 0.0001537 * julianCentury)

        // Eccentricity of Earth's orbit.
        val eccent = 0.016708634 - julianCentury *
            (0.000042037 + 0.0000001267 * julianCentury)

        // Sun equation of center (degrees).
        val anomRad = Math.toRadians(geomMeanAnom)
        val sunEqCtr = sin(anomRad) * (1.914602 - julianCentury *
            (0.004817 + 0.000014 * julianCentury)) +
            sin(2 * anomRad) * (0.019993 - 0.000101 * julianCentury) +
            sin(3 * anomRad) * 0.000289

        // Sun true longitude, then apparent longitude (degrees).
        val sunTrueLong = geomMeanLong + sunEqCtr
        val omega = 125.04 - 1934.136 * julianCentury
        val sunApparentLong = sunTrueLong - 0.00569 -
            0.00478 * sin(Math.toRadians(omega))

        // Mean obliquity of the ecliptic (degrees) and its correction.
        val meanObliq = 23.0 + (26.0 + (21.448 - julianCentury *
            (46.815 + julianCentury * (0.00059 - julianCentury * 0.001813))) / 60.0) / 60.0
        val obliqCorr = meanObliq + 0.00256 * cos(Math.toRadians(omega))

        // Solar declination (degrees).
        val declination = Math.toDegrees(
            kotlin.math.asin(
                sin(Math.toRadians(obliqCorr)) *
                    sin(Math.toRadians(sunApparentLong))
            )
        )

        // Equation of time (minutes).
        val varY = tan(Math.toRadians(obliqCorr / 2)).let { it * it }
        val longRad = Math.toRadians(geomMeanLong)
        val eqTime = 4.0 * Math.toDegrees(
            varY * sin(2 * longRad) -
                2.0 * eccent * sin(anomRad) +
                4.0 * eccent * varY * sin(anomRad) * cos(2 * longRad) -
                0.5 * varY * varY * sin(4 * longRad) -
                1.25 * eccent * eccent * sin(2 * anomRad)
        )

        // Sunrise hour angle (degrees). 90.833° includes refraction and
        // the sun's apparent radius, the standard sunrise definition.
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(declination)
        val cosHourAngle = (cos(Math.toRadians(90.833)) /
            (cos(latRad) * cos(declRad))) - tan(latRad) * tan(declRad)
        // Polar day/night: clamp so the app still shows something sane.
        val hourAngle = Math.toDegrees(acos(cosHourAngle.coerceIn(-1.0, 1.0)))

        // Solar noon in minutes after local midnight.
        val solarNoon = 720.0 - 4.0 * longitude - eqTime +
            timezoneOffsetHours * 60.0

        return SunDay(
            sunriseMinutes = solarNoon - hourAngle * 4.0,
            sunsetMinutes = solarNoon + hourAngle * 4.0
        )
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return (365.25 * (y + 4716)).toInt() +
            (30.6001 * (m + 1)).toInt() + day + b - 1524.5
    }

    /** Minutes after midnight -> "HH:MM". */
    fun format(minutes: Double): String {
        val total = ((minutes % 1440.0) + 1440.0) % 1440.0
        val h = (total / 60).toInt()
        val m = (total % 60).toInt()
        return String.format(java.util.Locale.US, "%02d:%02d", h, m)
    }

    @Suppress("unused")
    private val pi = PI
}
