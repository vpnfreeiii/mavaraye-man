package com.example.engine

import java.util.Calendar

data class EsotericMonth(
    val id: Int,
    val name: String,
    val god: String,
    val planet: String,
    val energy: String
)

data class EsotericDay(
    val id: Int,
    val name: String,
    val gods: String,
    val description: String? = null
)

data class MonthlyTiamnesisEntity(
    val god: String,
    val planet: String,
    val energy: String
)

data class TiamnesisResult(
    val jalaliYear: Int,
    val jalaliMonth: Int,
    val jalaliDay: Int,
    val monthName: String,
    val dayOfWeekName: String,
    val monthlyEntity: MonthlyTiamnesisEntity,
    val dailyEntity: String,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int
)

object TiamnesisCalendar {

    val MONTHLY_ENTITIES = mapOf(
        1 to MonthlyTiamnesisEntity("Mithra", "Mars", "نیرو، اتحاد، پیروزی"),
        2 to MonthlyTiamnesisEntity("Lakshmi", "Venus", "عشق، خانواده، بالانس"),
        3 to MonthlyTiamnesisEntity("Omnisaya", "Mercury", "خلق، ارتباطی، تفریح"),
        4 to MonthlyTiamnesisEntity("Morpheus", "Neptune", "رویا، الهام، لذت"),
        5 to MonthlyTiamnesisEntity("Mammon", "Earth", "پول، دارایی، اعتبار"),
        6 to MonthlyTiamnesisEntity("Bune", "Ceres", "روتین، برکت، رفاه"),
        7 to MonthlyTiamnesisEntity("Lilith", "Moon", "شهرت، جذابیت، کالبد"),
        8 to MonthlyTiamnesisEntity("Quetzalcoatl", "Pluto", "محافظت، دفاع، حمله"),
        9 to MonthlyTiamnesisEntity("Gaia", "Vesta", "هدایت، آسایش، سلامت"),
        10 to MonthlyTiamnesisEntity("Bael", "Saturn", "تصاحب، ساخت، امنیت"),
        11 to MonthlyTiamnesisEntity("Thoth", "Uranus", "دانش، حکمت، کشف"),
        12 to MonthlyTiamnesisEntity("Odin", "Jupiter", "ادراک، تسخیر، سلطه")
    )

    val MONTHLY_ENTITIES_EN = mapOf(
        1 to MonthlyTiamnesisEntity("Mithra", "Mars", "Force, Unity, Victory"),
        2 to MonthlyTiamnesisEntity("Lakshmi", "Venus", "Love, Family, Balance"),
        3 to MonthlyTiamnesisEntity("Omnisaya", "Mercury", "Creation, Communication, Joy"),
        4 to MonthlyTiamnesisEntity("Morpheus", "Neptune", "Dream, Inspiration, Pleasure"),
        5 to MonthlyTiamnesisEntity("Mammon", "Earth", "Wealth, Property, Credit"),
        6 to MonthlyTiamnesisEntity("Bune", "Ceres", "Routine, Abundance, Prosperity"),
        7 to MonthlyTiamnesisEntity("Lilith", "Moon", "Fame, Magnetism, Physical Vessel"),
        8 to MonthlyTiamnesisEntity("Quetzalcoatl", "Pluto", "Protection, Defense, Assault"),
        9 to MonthlyTiamnesisEntity("Gaia", "Vesta", "Guidance, Comfort, Health"),
        10 to MonthlyTiamnesisEntity("Bael", "Saturn", "Acquisition, Construction, Security"),
        11 to MonthlyTiamnesisEntity("Thoth", "Uranus", "Knowledge, Wisdom, Discovery"),
        12 to MonthlyTiamnesisEntity("Odin", "Jupiter", "Perception, Conquest, Dominion")
    )

    // نام ماه‌ها از مبدل واحد JalaliCalendar می‌آید (خانه صفر برای شماره ماه ۱ تا ۱۲)
    val JALALI_MONTH_NAMES_FA = listOf("") + JalaliCalendar.MONTHS_FA
    val JALALI_MONTH_NAMES_EN = listOf("") + JalaliCalendar.MONTHS_EN

    val DAILY_ENTITIES_FA = mapOf(
        Calendar.SATURDAY to Pair("شنبه", "Bael x Quetzalcoatl"),
        Calendar.SUNDAY to Pair("یکشنبه", "روز تمام خدایان، روز انجام ریچوالها و تقدیمات، روز تیامنسیس"),
        Calendar.MONDAY to Pair("دوشنبه", "Lilith x Morpheus"),
        Calendar.TUESDAY to Pair("سه‌شنبه", "Mithra x Omnisaya"),
        Calendar.WEDNESDAY to Pair("چهارشنبه", "Mammon x Bune"),
        Calendar.THURSDAY to Pair("پنج‌شنبه", "Odin x Thoth"),
        Calendar.FRIDAY to Pair("جمعه", "Lakshmi x Gaia")
    )

    val DAILY_ENTITIES_EN = mapOf(
        Calendar.SATURDAY to Pair("Saturday", "Bael x Quetzalcoatl"),
        Calendar.SUNDAY to Pair("Sunday", "Day of All Gods, Rituals & Offerings, Day of Tiamnesis"),
        Calendar.MONDAY to Pair("Monday", "Lilith x Morpheus"),
        Calendar.TUESDAY to Pair("Tuesday", "Mithra x Omnisaya"),
        Calendar.WEDNESDAY to Pair("Wednesday", "Mammon x Bune"),
        Calendar.THURSDAY to Pair("Thursday", "Odin x Thoth"),
        Calendar.FRIDAY to Pair("Friday", "Lakshmi x Gaia")
    )

    fun getTodayTiamnesis(isPersian: Boolean = true): TiamnesisResult {
        val cal = Calendar.getInstance()
        return getInfoForGregorian(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            isPersian
        )
    }

    fun getInfoForGregorian(gy: Int, gm: Int, gd: Int, isPersian: Boolean = true): TiamnesisResult {
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val cal = Calendar.getInstance().apply {
            set(gy, gm - 1, gd)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val monthEntity = if (isPersian) {
            MONTHLY_ENTITIES[jm] ?: MonthlyTiamnesisEntity("Mithra", "Mars", "نیرو، اتحاد، پیروزی")
        } else {
            MONTHLY_ENTITIES_EN[jm] ?: MonthlyTiamnesisEntity("Mithra", "Mars", "Force, Unity, Victory")
        }
        val dailyPair = if (isPersian) {
            DAILY_ENTITIES_FA[dayOfWeek] ?: Pair("یکشنبه", "روز تمام خدایان، روز انجام ریچوالها و تقدیمات، روز تیامنسیس")
        } else {
            DAILY_ENTITIES_EN[dayOfWeek] ?: Pair("Sunday", "Day of All Gods, Rituals & Offerings, Day of Tiamnesis")
        }

        val monthName = if (isPersian) JALALI_MONTH_NAMES_FA[jm] else JALALI_MONTH_NAMES_EN[jm]

        return TiamnesisResult(
            jalaliYear = jy,
            jalaliMonth = jm,
            jalaliDay = jd,
            monthName = monthName,
            dayOfWeekName = dailyPair.first,
            monthlyEntity = monthEntity,
            dailyEntity = dailyPair.second,
            gregorianYear = gy,
            gregorianMonth = gm,
            gregorianDay = gd
        )
    }

    fun getInfoForJalali(jy: Int, jm: Int, jd: Int, isPersian: Boolean = true): TiamnesisResult {
        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
        return getInfoForGregorian(gy, gm, gd, isPersian)
    }

    fun getMonth(jalaliMonth: Int, isPersian: Boolean = true): EsotericMonth {
        val clampedMonth = jalaliMonth.coerceIn(1, 12)
        val mName = if (isPersian) JALALI_MONTH_NAMES_FA[clampedMonth] else JALALI_MONTH_NAMES_EN[clampedMonth]
        val entity = if (isPersian) {
            MONTHLY_ENTITIES[clampedMonth] ?: MonthlyTiamnesisEntity("Mithra", "Mars", "نیرو، اتحاد، پیروزی")
        } else {
            MONTHLY_ENTITIES_EN[clampedMonth] ?: MonthlyTiamnesisEntity("Mithra", "Mars", "Force, Unity, Victory")
        }
        return EsotericMonth(
            id = clampedMonth,
            name = mName,
            god = entity.god,
            planet = entity.planet,
            energy = entity.energy
        )
    }

    fun getDay(calendarDayOfWeek: Int, isPersian: Boolean = true): EsotericDay {
        val pair = if (isPersian) {
            DAILY_ENTITIES_FA[calendarDayOfWeek] ?: Pair("یکشنبه", "روز تمام خدایان، روز انجام ریچوالها و تقدیمات، روز تیامنسیس")
        } else {
            DAILY_ENTITIES_EN[calendarDayOfWeek] ?: Pair("Sunday", "Day of All Gods, Rituals & Offerings, Day of Tiamnesis")
        }
        val isSunday = calendarDayOfWeek == Calendar.SUNDAY
        val gods = if (isSunday) {
            if (isPersian) "تیامنسیس" else "Tiamnesis"
        } else {
            pair.second
        }
        val description = if (isSunday) {
            if (isPersian) "روز تمام خدایان، روز انجام ریچوالها و تقدیمات، روز تیامنسیس" else "Day of All Gods, Rituals & Offerings, Day of Tiamnesis"
        } else {
            null
        }
        return EsotericDay(
            id = calendarDayOfWeek,
            name = pair.first,
            gods = gods,
            description = description
        )
    }

    /** تبدیل میلادی به شمسی با مبدل واحد برنامه */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> =
        JalaliCalendar.toJalali(gy, gm, gd)

    /** تبدیل شمسی به میلادی با مبدل واحد برنامه */
    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> =
        JalaliCalendar.toGregorian(jy, jm, jd)
}
