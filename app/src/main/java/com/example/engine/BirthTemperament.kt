package com.example.engine

/**
 * طبع تولد بر پایه ماه تولد.
 *
 * ماه‌های سال، از ماه اول، به ترتیب تکرارشونده‌ی آب، خاک، آتش و باد
 * طبقه‌بندی می‌شوند؛ یعنی ماه‌های ۱، ۵ و ۹ آبی، ماه‌های ۲، ۶ و ۱۰ خاکی،
 * ماه‌های ۳، ۷ و ۱۱ آتشی و ماه‌های ۴، ۸ و ۱۲ بادی‌اند.
 *
 * این قاعده برای هر دو تقویم یکسان است: در تقویم شمسی فروردین آبی است و
 * در تقویم میلادی ژانویه (January) آبی است.
 */
enum class BirthElement(
    /** نام عنصر به فارسی، مثل «آب» */
    val elementFa: String,
    /** نام طبع به فارسی، مثل «آبی» */
    val temperamentFa: String,
    /** نام عنصر به انگلیسی، مثل "Water" */
    val elementEn: String,
    /** نام طبع به انگلیسی، مثل "Water" */
    val temperamentEn: String
) {
    WATER("آب", "آبی", "Water", "Water"),
    EARTH("خاک", "خاکی", "Earth", "Earth"),
    FIRE("آتش", "آتشی", "Fire", "Fire"),
    AIR("باد", "بادی", "Air", "Air")
}

object BirthTemperament {

    /**
     * طبع ماه شمسی تولد را برمی‌گرداند.
     * [month] شماره ماه از ۱ (فروردین) تا ۱۲ (اسفند) است؛
     * برای شماره بیرون از این بازه null برمی‌گردد.
     */
    fun temperamentForJalaliMonth(month: Int): BirthElement? = forMonth(month)

    /**
     * طبع ماه میلادی تولد را برمی‌گرداند.
     * [month] شماره ماه از ۱ (January) تا ۱۲ (December) است؛
     * برای شماره بیرون از این بازه null برمی‌گردد.
     */
    fun temperamentForGregorianMonth(month: Int): BirthElement? = forMonth(month)

    // چرخه‌ی چهارتایی آب، خاک، آتش، باد از ماه اول سال شروع می‌شود.
    private fun forMonth(month: Int): BirthElement? {
        if (month !in 1..12) return null
        return when ((month - 1) % 4) {
            0 -> BirthElement.WATER
            1 -> BirthElement.EARTH
            2 -> BirthElement.FIRE
            else -> BirthElement.AIR
        }
    }
}
