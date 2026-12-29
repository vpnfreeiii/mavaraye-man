package com.example.engine

/**
 * تنها مبدل تاریخ شمسی و میلادی برنامه.
 * تقویم نجومی، تقویم تیامنسیس و صفحه زایچه همگی از همین‌جا استفاده می‌کنند
 * تا تبدیل تاریخ در همه صفحه‌ها یک نتیجه بدهد.
 */
object JalaliCalendar {

    val MONTHS_FA = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val MONTHS_EN = listOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
        "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
    )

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

        // ۳۰ اسفند فقط در سال کبیسه معتبر است؛ با تبدیل رفت‌وبرگشت بررسی می‌شود
        if (jm == 12 && jd == 30) {
            val g = toGregorian(jy, jm, jd)
            return toJalali(g.first, g.second, g.third) == Triple(jy, jm, jd)
        }

        return true
    }
}
