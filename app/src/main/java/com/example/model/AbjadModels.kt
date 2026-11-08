package com.example.model

/**
 * Data models for the Cosmic Abjad, Esoteric Astrology, and Natal Chart Engine.
 * Strictly focused on classic esoteric sciences (علوم غریبه), astrology, and astronomy.
 * Free of any religious or Abrahamic references.
 */

data class LetterBreakdown(
    val character: Char,
    val valueKabir: Int,
    val valueSaghir: Int,
    val isZeroSpecialLetter: Boolean = false, // گ, چ, پ, ژ
    val isTashdid: Boolean = false
)

enum class NameEnergyType {
    SAD,       // سعد
    NAHS,      // نحس
    UNKNOWN    // نامشخص
}

data class AbjadCalculationResult(
    val inputName: String,
    val kabirSum: Int,
    val saghirSum: Int,
    val breakdowns: List<LetterBreakdown>,
    val motherName: String? = null,
    val motherKabirSum: Int? = null,
    val totalCombinedKabir: Int? = null,
    val cosmicProfile: CosmicProfile? = null,
    val personNameEnergy: NameEnergyType = NameEnergyType.UNKNOWN,
    val motherNameEnergy: NameEnergyType? = null
)

data class CosmicProfile(
    val zodiacNumber: Int, // 1 to 12 (0 mapped to 12 / Pisces)
    val zodiacNameFa: String,
    val zodiacNameEn: String,
    val zodiacSymbol: String,
    val elementFa: String,
    val elementEn: String,
    val rulingPlanetFa: String,
    val rulingPlanetEn: String,
    val planetSymbol: String,
    val temperamentFa: String, // طبع: گرم و خشک، سرد و خشک، etc.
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
    val gender: String, // "M" or "F"
    val origin: String, // "Persian" or "Foreign"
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
    val harmonyScore: Int, // 0 to 100
    val harmonyLevelFa: String,
    val harmonyLevelEn: String,
    val elementalDynamicFa: String,
    val elementalDynamicEn: String,
    val esotericAdviceFa: String,
    val esotericAdviceEn: String
)

data class PlanetaryHour(
    val index: Int, // 1 to 24 (12 day, 12 night)
    val isDay: Boolean,
    val hourNumber: Int, // 1 to 12
    val planetNameFa: String,
    val planetNameEn: String,
    val planetSymbol: String,
    val startTime: String,
    val endTime: String,
    val isCurrent: Boolean,
    val cosmicEnergyFa: String, // سعد اکبر, سعد اصغر, نحس اکبر, نحس اصغر, ممتزج
    val cosmicEnergyEn: String, // Great Auspicious, Lesser Auspicious, Low/Volatile, Mixed
    val energyRating: String, // "high", "medium", "low"
    val recommendedActivitiesFa: List<String>,
    val recommendedActivitiesEn: List<String>
)

data class CalculationHistoryItem(
    val id: String = System.currentTimeMillis().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "ABJAD", "COSMIC", "COMPATIBILITY", "REVERSE", "NATAL"
    val primaryTitle: String,
    val secondaryTitle: String,
    val valueLabel: String,
    val formattedResult: String
)

data class AppSettings(
    val isPersian: Boolean = true,
    val isDarkMode: Boolean = true,
    val countTashdidAsTwo: Boolean = false,
    val countHamzaAsAlef: Boolean = true
)

// --- Natal Chart / Astro-Seek Models ---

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
    val longitude: Double, // 0.0 - 360.0
    val zodiacSignFa: String,
    val zodiacSignEn: String,
    val zodiacSymbol: String,
    val degreeInSign: Double, // 0.0 - 30.0
    val formattedDegree: String, // e.g. "14° 28'"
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
