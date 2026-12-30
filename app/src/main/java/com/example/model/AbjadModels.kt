package com.example.model

/**
 * مدل‌های داده برنامه ماورای من.
 * اطلاعات نام‌ها فقط داخل برنامه پردازش می‌شوند.
 */

data class LetterBreakdown(
    val character: Char,
    val valueKabir: Int,
    val valueSaghir: Int,
    val isZeroSpecialLetter: Boolean = false,
    val isTashdid: Boolean = false
)

enum class NameEnergyType {
    SAD,
    NAHS,
    UNKNOWN
}

/**
 * نتیجه محاسبه ابجد.
 *
 * totalCombinedKabir = ابجد نام شخص + ابجد نام مادر
 * این عدد مبنای طالع سنتی است و نام پدر در آن وارد نمی‌شود.
 *
 * threeNameTotalKabir = ابجد شخص + مادر + پدر
 * این عدد فقط یک جمع عددی است و در طالع استفاده نمی‌شود.
 */
data class AbjadCalculationResult(
    val inputName: String,
    val kabirSum: Int,
    val saghirSum: Int,
    val breakdowns: List<LetterBreakdown>,

    val motherName: String? = null,
    val motherKabirSum: Int? = null,

    val fatherName: String? = null,
    val fatherKabirSum: Int? = null,

    val totalCombinedKabir: Int? = null,
    val threeNameTotalKabir: Int? = null,

    val cosmicProfile: CosmicProfile? = null,

    val personNameEnergy: NameEnergyType = NameEnergyType.UNKNOWN,
    val motherNameEnergy: NameEnergyType? = null,
    val fatherNameEnergy: NameEnergyType? = null
)

data class CosmicProfile(
    val zodiacNumber: Int,
    val zodiacNameFa: String,
    val zodiacNameEn: String,
    val zodiacSymbol: String,
    val elementFa: String,
    val elementEn: String,
    val rulingPlanetFa: String,
    val rulingPlanetEn: String,
    val planetSymbol: String,
    val temperamentFa: String,
    val temperamentEn: String,
    val cosmicGemFa: String,
    val cosmicGemEn: String,
    val cosmicMetalFa: String,
    val cosmicMetalEn: String,
    val cosmicColorFa: String,
    val cosmicColorEn: String,
    val planetaryDayFa: String,
    val planetaryDayEn: String,
    val esotericSummaryFa: String,
    val esotericSummaryEn: String
)

data class NameEntry(
    val name: String,
    val gender: String,
    val origin: String,
    val abjadKabir: Int
)

data class CompatibilityResult(
    val person1: String,
    val mother1: String,
    val profile1: CosmicProfile,
    val person2: String,
    val mother2: String,
    val profile2: CosmicProfile,
    val totalSum: Int,
    val harmonyScore: Int,
    val harmonyLevelFa: String,
    val harmonyLevelEn: String,
    val elementalDynamicFa: String,
    val elementalDynamicEn: String,
    val esotericAdviceFa: String,
    val esotericAdviceEn: String
)

data class PlanetaryHour(
    val index: Int,
    val isDay: Boolean,
    val hourNumber: Int,
    val planetNameFa: String,
    val planetNameEn: String,
    val planetSymbol: String,
    val startTime: String,
    val endTime: String,
    val isCurrent: Boolean,
    val cosmicEnergyFa: String,
    val cosmicEnergyEn: String,
    val energyRating: String,
    val recommendedActivitiesFa: List<String>,
    val recommendedActivitiesEn: List<String>,
    /** Exact local start/end in minutes after midnight (end may exceed 1440). */
    val startMinutes: Double = 0.0,
    val endMinutes: Double = 0.0
)

data class CalculationHistoryItem(
    val id: String = System.currentTimeMillis().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val type: String,
    val primaryTitle: String,
    val secondaryTitle: String,
    val valueLabel: String,
    val formattedResult: String
)

data class AppSettings(
    val isPersian: Boolean = true,
    val isDarkMode: Boolean = true,
    val countTashdidAsTwo: Boolean = false,
    val countHamzaAsAlef: Boolean = true,
    /** Selected visual theme id (CosmicThemeId name). */
    val themeId: String = "GALACTIC",
    /** Font size percent, 80..130. */
    val fontSizePercent: Int = 100,
    /** Font width/weight percent, 0..100 (50 = default). */
    val fontWeightPercent: Int = 50
)

// اطلاعات شهر برای محاسبه زایچه
data class CityLocation(
    val nameFa: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

data class PlanetPosition(
    val nameFa: String,
    val nameEn: String,
    val symbol: String,
    val longitude: Double,
    val zodiacSignFa: String,
    val zodiacSignEn: String,
    val zodiacSymbol: String,
    val degreeInSign: Double,
    val formattedDegree: String,
    val houseNumber: Int,
    val isRetrograde: Boolean = false
)

data class NatalChartResult(
    val localDateTimeStr: String,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val ascendant: PlanetPosition,
    val midheaven: PlanetPosition,
    val sunSign: PlanetPosition,
    val moonSign: PlanetPosition,
    val planets: List<PlanetPosition>,
    val houses: List<Double>,
    val dominantElementFa: String,
    val dominantElementEn: String
)
