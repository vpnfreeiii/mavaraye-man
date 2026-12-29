package com.example.engine

import com.example.model.AbjadCalculationResult
import com.example.model.AppSettings
import com.example.model.CompatibilityResult
import com.example.model.CosmicProfile
import com.example.model.LetterBreakdown
import com.example.model.NameEnergyType
import com.example.model.NameEntry
import com.example.model.PlanetaryHour
import java.util.Calendar
import java.util.Locale

object AbjadEngine {

    // NAHS (Unlucky / Low Frequency) hardcoded list
    val NAHS_NAMES = setOf(
        "علی", "محمد", "فاطمه", "زهرا", "حسن", "حسین", "رضا", "مهدی",
        "مهدیه", "عبدالله", "روحالله", "عیسی", "موسی", "ابراهیم", "سارا", "مریم", "زینب"
    )

    // SA'D (Lucky / High Frequency) hardcoded lists
    val SAD_PERSIAN_BOYS = listOf(
        "آرش", "آرمان", "آرمین", "آرین", "اردشیر", "اردلان", "ارشیا", "اشکان",
        "امید", "بابک", "بردیا", "بهداد", "بهرام", "بیژن", "پارسا", "پاشا",
        "پدرام", "پژمان", "پندار", "پوریا", "پویا", "پیام", "جاوید", "جمشید",
        "خسرو", "خشایار", "داریوش", "دانیال", "دامون", "راد", "رامبد", "رامیار",
        "رامین", "روزبه", "ساسان", "سام", "سامان", "سپهر", "سروش", "سورن",
        "سورنا", "سهراب", "سیاوش", "سینا", "شاهین", "شهاب", "فرامرز", "فرید",
        "فرخ", "فرزاد", "فرشاد", "فرشید", "فرهاد", "فیروز", "فریدون", "کارن",
        "کامران", "کامیار", "کاوه", "کسری", "کوروش", "کیارش", "کیان", "کیوان",
        "مازیار", "ماکان", "مانی", "مهراد", "مهران", "مهرداد", "مهیار", "نوید",
        "نیما", "هامون", "همایون", "هومن"
    )

    val SAD_PERSIAN_GIRLS = listOf(
        "آذر", "آرزو", "آسمان", "آفتاب", "آرام", "آوا", "آسا", "آتوسا",
        "افسانه", "الهام", "الهه", "باران", "بیتا", "بهار", "پری", "پریا",
        "پریسا", "پگاه", "پونه", "تابان", "تارا", "ترانه", "ترنم", "تنیا",
        "جانا", "جانان", "خورشید", "درسا", "رها", "روناک", "روژان", "رویا",
        "رزا", "روشن", "زیبا", "ساناز", "سپیده", "ستاره", "ستایش", "سوگند",
        "سمن", "شادی", "شکوفه", "شکیبا", "شیدا", "شیوا", "فرزانه", "گیتی",
        "گلسا", "ژاله", "کتایون", "کیمیا", "کیانا", "لیلا", "مانا", "ماندانا",
        "ماه", "مژده", "مهتاب", "مینا", "نازنین", "نگار", "نگین", "نسیم",
        "نیکا", "نیکی", "نیکو", "نیلوفر", "هانا", "هستی", "هما", "یاسمن",
        "یگانه", "یکتا"
    )

    val SAD_FOREIGN_BOYS = listOf(
        "Apollo", "Adrian", "Edward", "Adonis", "Arthur", "Aris", "Albert", "Alberto",
        "Alex", "Oliver", "Andrew", "Enzo", "Owen", "Ian", "Ethan", "Isaac",
        "Bryan", "Bradley", "Bruce", "Blake", "Pablo", "Theo", "John", "Jack",
        "Jude", "George", "Julian", "Jason", "Jacob", "James", "Charles", "Javier",
        "Dante", "Dominic", "Ryan", "Riley", "Ruben", "Romeo", "Richard", "Salvador",
        "Cyrus", "Simon", "Sam", "Fabio", "Frederick", "Felix", "Carl", "Colin",
        "Connor", "Chris", "Cole", "Kian", "Keanu", "Grant", "Gustav", "Lorenzo",
        "Luke", "Lucas", "Logan", "Louis", "Liam", "Leo", "Leonardo", "Martin",
        "Marcel", "Marco", "Miles", "Max", "Morgan", "Nicholas", "Nikolai", "Nikos",
        "Nicolas", "Nikola", "Walter", "Valentino", "Victor", "William", "Vincent",
        "Harry", "Hector", "Henry", "Hugh", "Raphael", "Alfred", "Tobias", "Tom"
    )

    val SAD_FOREIGN_GIRLS = listOf(
        "Adriana", "Adelina", "Stella", "Asha", "Alexandria", "Eleanor", "Elira", "Ellie",
        "Alice", "Elissa", "Alison", "Emma", "Amanda", "Amelia", "Amora", "Amira",
        "Emily", "Ava", "Olivia", "Isabella", "Amy", "Brooke", "Blair", "Penelope",
        "Tara", "Gemma", "Georgia", "Julia", "Gia", "Dana", "Diana", "Rose",
        "Ruby", "Juliette", "Sabrina", "Celine", "Sophie", "Sonya", "Charlotte", "Francesca",
        "Florence", "Fiona", "Catherine", "Cara", "Caroline", "Camille", "Clara", "Chloe",
        "Cora", "Gaia", "Lara", "Lakshmi", "Lana", "Laura", "Lucy", "Luna",
        "Louise", "Layla", "Lily", "Lilian", "Olga", "Margaret", "Marissa", "Maya",
        "Mona", "Monica", "May", "Mia", "Mila", "Milana", "Mina", "Mary",
        "Nika", "Nicole", "Nina", "Valeria", "Valentina", "Violet", "Vesta", "Vanessa",
        "Victoria", "Winona", "Vivien", "Helena", "Hope", "Hayley", "Zara"
    )

    // Pre-indexed database of all Sa'd names with their precalculated Abjad values
    val ALL_SAD_ENTRIES: List<NameEntry> by lazy {
        val list = mutableListOf<NameEntry>()
        val defaultSettings = AppSettings()
        for (name in SAD_PERSIAN_BOYS) {
            list.add(NameEntry(name, "M", "Persian", calculateSingleNameKabir(name, defaultSettings)))
        }
        for (name in SAD_PERSIAN_GIRLS) {
            list.add(NameEntry(name, "F", "Persian", calculateSingleNameKabir(name, defaultSettings)))
        }
        for (name in SAD_FOREIGN_BOYS) {
            list.add(NameEntry(name, "M", "Foreign", calculateSingleNameKabir(name, defaultSettings)))
        }
        for (name in SAD_FOREIGN_GIRLS) {
            list.add(NameEntry(name, "F", "Foreign", calculateSingleNameKabir(name, defaultSettings)))
        }
        list
    }

    /**
     * Strict Abjad value mappings.
     * Persian letters گ, چ, پ, ژ MUST strictly be calculated as ZERO (0).
     */
    fun getLetterValues(
        ch: Char,
        settings: AppSettings
    ): Pair<Int, Int> { // (Kabir, Saghir)
        return when (ch) {
            // STRICT ZERO VALUES for گ, چ, پ, ژ
            'گ', 'چ', 'پ', 'ژ', 'g', 'G', 'p', 'P' -> Pair(0, 0)

            // Alef & Hamza
            'ا', 'آ' -> Pair(1, 1)
            'أ', 'إ', 'ء' -> {
                if (settings.countHamzaAsAlef) Pair(1, 1) else Pair(0, 0)
            }
            'ؤ' -> {
                // Treated as Vav (6) or Alef (1) depending on Hamza setting
                if (settings.countHamzaAsAlef) Pair(6, 6) else Pair(6, 6)
            }
            'ئ' -> {
                // Treated as Ye (10)
                Pair(10, 1)
            }

            // Standard Abjad letters
            'ب' -> Pair(2, 2)
            'ج' -> Pair(3, 3)
            'د' -> Pair(4, 4)
            'ه', 'ة' -> Pair(5, 5)
            'و' -> Pair(6, 6)
            'ز' -> Pair(7, 7)
            'ح' -> Pair(8, 8)
            'ط' -> Pair(9, 9)
            'ی', 'ى' -> Pair(10, 1) // 10 % 9 = 1
            'ک', 'ك' -> Pair(20, 2) // 20 % 9 = 2
            'ل' -> Pair(30, 3) // 30 % 9 = 3
            'م' -> Pair(40, 4) // 40 % 9 = 4
            'ن' -> Pair(50, 5) // 50 % 9 = 5
            'س' -> Pair(60, 6) // 60 % 9 = 6
            'ع' -> Pair(70, 7) // 70 % 9 = 7
            'ف' -> Pair(80, 8) // 80 % 9 = 8
            'ص' -> Pair(90, 9) // 90 % 9 = 9
            'ق' -> Pair(100, 1) // 100 % 9 = 1
            'ر' -> Pair(200, 2) // 200 % 9 = 2
            'ش' -> Pair(300, 3) // 300 % 9 = 3
            'ت' -> Pair(400, 4) // 400 % 9 = 4
            'ث' -> Pair(500, 5) // 500 % 9 = 5
            'خ' -> Pair(600, 6) // 600 % 9 = 6
            'ذ' -> Pair(700, 7) // 700 % 9 = 7
            'ض' -> Pair(800, 8) // 800 % 9 = 8
            'ظ' -> Pair(900, 9) // 900 % 9 = 9
            'غ' -> Pair(1000, 1) // 1000 % 9 = 1

            // English letter transliterations to classical esoteric values
            'a', 'A' -> Pair(1, 1)
            'b', 'B' -> Pair(2, 2)
            'c', 'C' -> Pair(3, 3)
            'd', 'D' -> Pair(4, 4)
            'e', 'E' -> Pair(5, 5)
            'f', 'F' -> Pair(80, 8)
            // 'g', 'G' is already 0 above!
            'h', 'H' -> Pair(8, 8)
            'i', 'I', 'j', 'J' -> Pair(10, 1)
            'k', 'K' -> Pair(20, 2)
            'l', 'L' -> Pair(30, 3)
            'm', 'M' -> Pair(40, 4)
            'n', 'N' -> Pair(50, 5)
            'o', 'O' -> Pair(70, 7)
            // 'p', 'P' is already 0 above!
            'q', 'Q' -> Pair(100, 1)
            'r', 'R' -> Pair(200, 2)
            's', 'S' -> Pair(60, 6)
            't', 'T' -> Pair(400, 4)
            'u', 'U', 'v', 'V', 'w', 'W' -> Pair(6, 6)
            'x', 'X' -> Pair(60, 6)
            'y', 'Y' -> Pair(10, 1)
            'z', 'Z' -> Pair(7, 7)

            else -> Pair(0, 0)
        }
    }

    fun isSpecialZeroLetter(ch: Char): Boolean {
        return ch in listOf('گ', 'چ', 'پ', 'ژ', 'g', 'G', 'p', 'P')
    }

    fun calculateSingleNameKabir(text: String, settings: AppSettings): Int {
        var sum = 0
        val chars = text.toCharArray()
        for (i in chars.indices) {
            val c = chars[i]
            if (c == 'ّ') { // Tashdid character
                if (settings.countTashdidAsTwo && i > 0) {
                    val prevValues = getLetterValues(chars[i - 1], settings)
                    sum += prevValues.first
                }
                continue
            }
            if (c.isWhitespace() || !isCalculable(c)) continue
            val values = getLetterValues(c, settings)
            sum += values.first
        }
        return sum
    }

    private fun isCalculable(c: Char): Boolean {
        return c.isLetter() || c in listOf('ء', 'آ', 'أ', 'إ', 'ؤ', 'ئ')
    }

    /**
     * Calculates full breakdown and sums for a name.
     */
    fun calculateAbjad(
        name: String,
        motherName: String? = null,
        settings: AppSettings = AppSettings()
    ): AbjadCalculationResult {
        val breakdowns = mutableListOf<LetterBreakdown>()
        var kabirSum = 0
        var saghirSum = 0

        val cleanName = name.trim()
        val chars = cleanName.toCharArray()

        for (i in chars.indices) {
            val c = chars[i]
            if (c == 'ّ') { // Tashdid mark
                if (settings.countTashdidAsTwo && i > 0) {
                    val prevChar = chars[i - 1]
                    val prevVal = getLetterValues(prevChar, settings)
                    kabirSum += prevVal.first
                    saghirSum += prevVal.second
                    breakdowns.add(
                        LetterBreakdown(
                            character = prevChar,
                            valueKabir = prevVal.first,
                            valueSaghir = prevVal.second,
                            isZeroSpecialLetter = isSpecialZeroLetter(prevChar),
                            isTashdid = true
                        )
                    )
                }
                continue
            }

            if (!isCalculable(c)) continue

            val values = getLetterValues(c, settings)
            kabirSum += values.first
            saghirSum += values.second

            breakdowns.add(
                LetterBreakdown(
                    character = c,
                    valueKabir = values.first,
                    valueSaghir = values.second,
                    isZeroSpecialLetter = isSpecialZeroLetter(c),
                    isTashdid = false
                )
            )
        }

        var motherKabir: Int? = null
        var totalCombinedKabir: Int? = null
        var profile: CosmicProfile? = null

        val cleanMother = motherName?.trim()
        if (!cleanMother.isNullOrEmpty() && breakdowns.isNotEmpty() &&
            cleanMother.any { isCalculable(it) }
        ) {
            motherKabir = calculateSingleNameKabir(cleanMother, settings)
            val combined = kabirSum + motherKabir
            totalCombinedKabir = combined
            profile = computeCosmicProfile(combined)
        }

        val personStatus = evaluateNameStatus(cleanName)
        val motherStatus = if (!cleanMother.isNullOrEmpty()) evaluateNameStatus(cleanMother) else null

        return AbjadCalculationResult(
            inputName = cleanName,
            kabirSum = kabirSum,
            saghirSum = saghirSum,
            breakdowns = breakdowns,
            motherName = cleanMother,
            motherKabirSum = motherKabir,
            totalCombinedKabir = totalCombinedKabir,
            cosmicProfile = profile,
            personNameEnergy = personStatus,
            motherNameEnergy = motherStatus
        )
    }

    val TRANSLITERATION_MAP = mapOf(
        // NAHS names transliterated
        "reza" to "رضا", "riza" to "رضا", "ali" to "علی", "aly" to "علی",
        "hasan" to "حسن", "hassan" to "حسن", "hossein" to "حسین", "hosein" to "حسین", "hussain" to "حسین",
        "mohammad" to "محمد", "mohamad" to "محمد", "muhammad" to "محمد", "fatemeh" to "فاطمه", "fatima" to "فاطمه",
        "zahra" to "زهرا", "zehra" to "زهرا", "mehdi" to "مهدی", "mahdi" to "مهدی", "mehdiyeh" to "مهدیه", "mahdiyeh" to "مهدیه",
        "abdollah" to "عبدالله", "abdullah" to "عبدالله", "rouhollah" to "روح‌الله", "ruhollah" to "روح‌الله",
        "eisa" to "عیسی", "isa" to "عیسی", "mousa" to "موسی", "musa" to "موسی",
        "ebrahim" to "ابراهیم", "ibrahim" to "ابراهیم", "sara" to "سارا", "sarah" to "سارا",
        "maryam" to "مریم", "mariam" to "مریم", "zeinab" to "زینب", "zaynab" to "زینب",

        // Common Persian Sa'd names transliterated
        "arshiya" to "عرشیا", "arshia" to "عرشیا", "arash" to "آرش", "arman" to "آرمان",
        "armin" to "آرمین", "arin" to "آرین", "aryan" to "آرین", "artin" to "آرتین",
        "ariya" to "آریا", "arya" to "آریا", "kian" to "کیان", "kourosh" to "کوروش", "cyrus" to "کوروش",
        "daryoush" to "داریوش", "darius" to "داریوش", "atena" to "آتنا", "anita" to "آنیتا",
        "diana" to "دیانا", "rozhin" to "روژین", "setareh" to "ستاره", "sogand" to "سوگند",
        "asal" to "عسل", "negin" to "نگین", "yasaman" to "یاسمن", "yalda" to "یلدا", "shayan" to "شایان",
        "parham" to "پرهام", "parsa" to "پارسا", "bardia" to "بردیا", "soroosh" to "سروش", "soroush" to "سروش",
        "farbod" to "فربد", "farzad" to "فرزاد", "farhad" to "فرهاد", "kaveh" to "کاوه", "mani" to "مانی",
        "maziar" to "مازیار", "mehrdad" to "مهرداد", "navid" to "نوید", "nima" to "نیما", "hoomam" to "هومان",
        "hooman" to "هومن", "homan" to "هومن", "lakshmi" to "لاکشمی", "mithra" to "میترا"
    )

    /**
     * Independently evaluates whether a name is Sa'd, Nahs, or Unknown/Undefined
     * strictly based on the hardcoded lists, supporting Persian, Finglish, and English inputs.
     */
    fun evaluateNameStatus(name: String): NameEnergyType {
        val lower = name.trim().lowercase()
        if (lower.isBlank()) return NameEnergyType.UNKNOWN

        val mappedPersian = TRANSLITERATION_MAP[lower]

        val targetNames = mutableListOf(lower, normalizePersianString(name))
        if (mappedPersian != null) {
            targetNames.add(normalizePersianString(mappedPersian))
        }

        // Check NAHS
        for (target in targetNames) {
            for (nahs in NAHS_NAMES) {
                if (normalizePersianString(nahs) == target || nahs.lowercase() == target) {
                    return NameEnergyType.NAHS
                }
            }
        }

        // Check SA'D
        fun findInList(list: List<String>): Boolean {
            return list.any { item ->
                val normItem = normalizePersianString(item)
                val itemLower = item.lowercase()
                targetNames.any { it == normItem || it == itemLower }
            }
        }

        if (findInList(SAD_PERSIAN_BOYS) || findInList(SAD_PERSIAN_GIRLS) ||
            findInList(SAD_FOREIGN_BOYS) || findInList(SAD_FOREIGN_GIRLS)) {
            return NameEnergyType.SAD
        }

        return NameEnergyType.UNKNOWN
    }

    private fun normalizePersianString(s: String): String {
        return s.trim()
            .replace("ي", "ی")
            .replace("ك", "ک")
            .replace("ۀ", "ه")
            .replace("ة", "ه")
            .replace(" ", "")
            .replace("\u200C", "") // Half space
    }

    /**
     * Calculates Zodiac, Element, Ruling Planet, and Temperament based on:
     * Zodiac = (Sum % 12).
     * 1=Aries (حمل), 2=Taurus (ثور)... 0=Pisces (حوت).
     */
    fun computeCosmicProfile(sum: Int): CosmicProfile {
        val rem = sum % 12
        val zodiacNumber = if (rem == 0) 12 else rem

        return when (zodiacNumber) {
            1 -> CosmicProfile(
                zodiacNumber = 1,
                zodiacNameFa = "حَمَل (قوچ)",
                zodiacNameEn = "Aries (The Ram)",
                zodiacSymbol = "♈",
                elementFa = "آتش (ناری)",
                elementEn = "Fire",
                rulingPlanetFa = "مریخ (بهرام)",
                rulingPlanetEn = "Mars",
                planetSymbol = "♂",
                temperamentFa = "گرم و خشک (صفراوی)",
                temperamentEn = "Warm & Dry (Choleric)",
                cosmicGemFa = "یاقوت سرخ، لعل",
                cosmicGemEn = "Ruby, Red Jasper",
                cosmicMetalFa = "آهن",
                cosmicMetalEn = "Iron",
                cosmicColorFa = "قرمز جگری، ارغوانی",
                cosmicColorEn = "Crimson Red, Scarlet",
                planetaryDayFa = "سه‌شنبه",
                planetaryDayEn = "Tuesday",
                esotericSummaryFa = "دارای انرژی آغازگر، شهامت درونی و شور جوشان آتش کیهانی. ارتعاش رهبری و عمل‌گرایی.",
                esotericSummaryEn = "Pioneering cosmic spark, intrinsic courage, and dynamic fiery momentum."
            )
            2 -> CosmicProfile(
                zodiacNumber = 2,
                zodiacNameFa = "ثَور (گاو)",
                zodiacNameEn = "Taurus (The Bull)",
                zodiacSymbol = "♉",
                elementFa = "خاک (ترابی)",
                elementEn = "Earth",
                rulingPlanetFa = "زهره (ناهید)",
                rulingPlanetEn = "Venus",
                planetSymbol = "♀",
                temperamentFa = "سرد و خشک (سوداوی)",
                temperamentEn = "Cold & Dry (Melancholic)",
                cosmicGemFa = "زمرد، فیروزه",
                cosmicGemEn = "Emerald, Jade",
                cosmicMetalFa = "مس",
                cosmicMetalEn = "Copper",
                cosmicColorFa = "سبز زمرّدی، قهوه‌ای خاکی",
                cosmicColorEn = "Emerald Green, Earth Ochre",
                planetaryDayFa = "جمعه",
                planetaryDayEn = "Friday",
                esotericSummaryFa = "پایداری مادی، تجسم زیبایی و ادراک حسی عمیق. ریشه‌داری استوار در خاک کیهان.",
                esotericSummaryEn = "Grounded material endurance, harmony with terrestrial vibrations, and steadfast manifestation."
            )
            3 -> CosmicProfile(
                zodiacNumber = 3,
                zodiacNameFa = "جَوزا (دوپیکر)",
                zodiacNameEn = "Gemini (The Twins)",
                zodiacSymbol = "♊",
                elementFa = "باد (هوایی)",
                elementEn = "Air",
                rulingPlanetFa = "عطارد (تیر)",
                rulingPlanetEn = "Mercury",
                planetSymbol = "☿",
                temperamentFa = "گرم و تر (دموی)",
                temperamentEn = "Warm & Moist (Sanguine)",
                cosmicGemFa = "عقیق زرد، زبرجد",
                cosmicGemEn = "Agate, Peridot",
                cosmicMetalFa = "جیوه",
                cosmicMetalEn = "Quicksilver / Mercury",
                cosmicColorFa = "زرد خورشیدی، لیمویی",
                cosmicColorEn = "Solar Yellow, Citron",
                planetaryDayFa = "چهارشنبه",
                planetaryDayEn = "Wednesday",
                esotericSummaryFa = "ذهن پویا، تبادل آزاد امواج و قدرت بیانگری. پیونددهنده اندیشه‌های کیهانی و ارتباطات.",
                esotericSummaryEn = "Mental dynamism, swift conceptual resonance, and ethereal communicative flow."
            )
            4 -> CosmicProfile(
                zodiacNumber = 4,
                zodiacNameFa = "سَرَطان (خرچنگ)",
                zodiacNameEn = "Cancer (The Crab)",
                zodiacSymbol = "♋",
                elementFa = "آب (مائی)",
                elementEn = "Water",
                rulingPlanetFa = "ماه (قمر)",
                rulingPlanetEn = "The Moon",
                planetSymbol = "☽",
                temperamentFa = "سرد و تر (بلغم)",
                temperamentEn = "Cold & Moist (Phlegmatic)",
                cosmicGemFa = "مروارید، سنگ ماه",
                cosmicGemEn = "Pearl, Moonstone",
                cosmicMetalFa = "نقره",
                cosmicMetalEn = "Silver",
                cosmicColorFa = "سیمین، سفید شیری، نیلی ملایم",
                cosmicColorEn = "Silver, Pearl White, Soft Indigo",
                planetaryDayFa = "دوشنبه",
                planetaryDayEn = "Monday",
                esotericSummaryFa = "شهود درونی لطیف، پیوند با جزر و مد کیهانی و نیروی محافظت و مهر بی‌کران.",
                esotericSummaryEn = "Profound intuitive tides, protective cosmic embrace, and maternal lunar resonance."
            )
            5 -> CosmicProfile(
                zodiacNumber = 5,
                zodiacNameFa = "اَسَد (شیر)",
                zodiacNameEn = "Leo (The Lion)",
                zodiacSymbol = "♌",
                elementFa = "آتش (ناری)",
                elementEn = "Fire",
                rulingPlanetFa = "خورشید (شمس)",
                rulingPlanetEn = "The Sun",
                planetSymbol = "☉",
                temperamentFa = "گرم و خشک (صفراوی)",
                temperamentEn = "Warm & Dry (Choleric)",
                cosmicGemFa = "یاقوت زرد، الماس، کهربا",
                cosmicGemEn = "Sunstone, Diamond, Amber",
                cosmicMetalFa = "طلا",
                cosmicMetalEn = "Gold",
                cosmicColorFa = "طلایی درخشان، کهربایی",
                cosmicColorEn = "Radiant Gold, Amber",
                planetaryDayFa = "یکشنبه",
                planetaryDayEn = "Sunday",
                esotericSummaryFa = "شکوه کیهانی، درخشندگی خورشیدی و کاریزمای مغناطیسی. مرکزیت نور و اراده.",
                esotericSummaryEn = "Solar radiance, magnetic sovereignty, and pure cosmic luminosity."
            )
            6 -> CosmicProfile(
                zodiacNumber = 6,
                zodiacNameFa = "سُنبُله (خوشه)",
                zodiacNameEn = "Virgo (The Maiden)",
                zodiacSymbol = "♍",
                elementFa = "خاک (ترابی)",
                elementEn = "Earth",
                rulingPlanetFa = "عطارد (تیر)",
                rulingPlanetEn = "Mercury",
                planetSymbol = "☿",
                temperamentFa = "سرد و خشک (سوداوی)",
                temperamentEn = "Cold & Dry (Melancholic)",
                cosmicGemFa = "یشم، یاقوت کبود",
                cosmicGemEn = "Sapphire, Jasper",
                cosmicMetalFa = "پلاتین، برنز",
                cosmicMetalEn = "Bronze, Platinum",
                cosmicColorFa = "سبز زیتونی، خاکی روشن",
                cosmicColorEn = "Olive Green, Sandy Beige",
                planetaryDayFa = "چهارشنبه",
                planetaryDayEn = "Wednesday",
                esotericSummaryFa = "نظم هندسی کیهان، تحلیل موشکافانه و بازسازی هماهنگی از طریق تعادل ارتعاشات.",
                esotericSummaryEn = "Sacred geometrical precision, refined discernment, and structural cosmic harmony."
            )
            7 -> CosmicProfile(
                zodiacNumber = 7,
                zodiacNameFa = "میزان (ترازو)",
                zodiacNameEn = "Libra (The Scales)",
                zodiacSymbol = "♎",
                elementFa = "باد (هوایی)",
                elementEn = "Air",
                rulingPlanetFa = "زهره (ناهید)",
                rulingPlanetEn = "Venus",
                planetSymbol = "♀",
                temperamentFa = "گرم و تر (دموی)",
                temperamentEn = "Warm & Moist (Sanguine)",
                cosmicGemFa = "الماس، اوپال، لاجورد",
                cosmicGemEn = "Opal, Lapis Lazuli",
                cosmicMetalFa = "مس",
                cosmicMetalEn = "Copper",
                cosmicColorFa = "آبی آسمانی، صورتی ملایم",
                cosmicColorEn = "Cerulean Blue, Pastel Rose",
                planetaryDayFa = "جمعه",
                planetaryDayEn = "Friday",
                esotericSummaryFa = "میزان و توازن مطلق، تناسبات طلایی کیهان و هم‌آوایی عناصر ضدین در نقطه صلح.",
                esotericSummaryEn = "Universal equilibrium, golden ratio symmetry, and peaceful resonance."
            )
            8 -> CosmicProfile(
                zodiacNumber = 8,
                zodiacNameFa = "عَقرَب (کژدم)",
                zodiacNameEn = "Scorpio (The Scorpion)",
                zodiacSymbol = "♏",
                elementFa = "آب (مائی)",
                elementEn = "Water",
                rulingPlanetFa = "مریخ (بهرام)",
                rulingPlanetEn = "Mars",
                planetSymbol = "♂",
                temperamentFa = "سرد و تر (بلغم)",
                temperamentEn = "Cold & Moist (Phlegmatic)",
                cosmicGemFa = "توپاز، آکوامارین",
                cosmicGemEn = "Topaz, Aquamarine, Garnet",
                cosmicMetalFa = "فولاد، آهن سیاه",
                cosmicMetalEn = "Steel, Magnetite",
                cosmicColorFa = "سیاه مخملی، زرشکی تاریک",
                cosmicColorEn = "Velvet Black, Deep Maroon",
                planetaryDayFa = "سه‌شنبه",
                planetaryDayEn = "Tuesday",
                esotericSummaryFa = "دگرگونی ژرف کیهانی، اشراق از دل تاریکی و باززایی ارتعاش انرژی نهفته.",
                esotericSummaryEn = "Occult transmutation, regenerative depth, and impenetrable magnetic focus."
            )
            9 -> CosmicProfile(
                zodiacNumber = 9,
                zodiacNameFa = "قَوس (کمانگیر)",
                zodiacNameEn = "Sagittarius (The Archer)",
                zodiacSymbol = "♐",
                elementFa = "آتش (ناری)",
                elementEn = "Fire",
                rulingPlanetFa = "مشتری (برجیس)",
                rulingPlanetEn = "Jupiter",
                planetSymbol = "♃",
                temperamentFa = "گرم و خشک (صفراوی)",
                temperamentEn = "Warm & Dry (Choleric)",
                cosmicGemFa = "فیروزه، یاقوت زرد",
                cosmicGemEn = "Turquoise, Yellow Sapphire",
                cosmicMetalFa = "قلع",
                cosmicMetalEn = "Tin",
                cosmicColorFa = "بنفش درباری، ارغوانی روشن",
                cosmicColorEn = "Royal Purple, Magenta",
                planetaryDayFa = "پنج‌شنبه",
                planetaryDayEn = "Thursday",
                esotericSummaryFa = "گسترش بی‌کران، جست‌وجوی حقایق ماورایی و تیر رهاشده در افق کواکب سعد.",
                esotericSummaryEn = "Boundless cosmic expansion, pursuit of esoteric truth, and optimistic trajectory."
            )
            10 -> CosmicProfile(
                zodiacNumber = 10,
                zodiacNameFa = "جَدی (بزغاله)",
                zodiacNameEn = "Capricorn (The Sea-Goat)",
                zodiacSymbol = "♑",
                elementFa = "خاک (ترابی)",
                elementEn = "Earth",
                rulingPlanetFa = "زحل (کیوان)",
                rulingPlanetEn = "Saturn",
                planetSymbol = "♄",
                temperamentFa = "سرد و خشک (سوداوی)",
                temperamentEn = "Cold & Dry (Melancholic)",
                cosmicGemFa = "عقیق سیاه، لعل سیاه",
                cosmicGemEn = "Onyx, Obsidian",
                cosmicMetalFa = "سرب",
                cosmicMetalEn = "Lead",
                cosmicColorFa = "دودی، خاکستری، مشکی ذغالی",
                cosmicColorEn = "Charcoal, Slate Grey",
                planetaryDayFa = "شنبه",
                planetaryDayEn = "Saturday",
                esotericSummaryFa = "زمان و استقامت، بنا نهادن ارکان استوار در گذر اعصار و چیرگی بر دشواری‌ها با صبر.",
                esotericSummaryEn = "Cosmic mastery over time, monumental endurance, and disciplined ascension."
            )
            11 -> CosmicProfile(
                zodiacNumber = 11,
                zodiacNameFa = "دَلو (آب‌ریز)",
                zodiacNameEn = "Aquarius (The Water-Bearer)",
                zodiacSymbol = "♒",
                elementFa = "باد (هوایی)",
                elementEn = "Air",
                rulingPlanetFa = "زحل (کیوان)",
                rulingPlanetEn = "Saturn",
                planetSymbol = "♄",
                temperamentFa = "گرم و تر (دموی)",
                temperamentEn = "Warm & Moist (Sanguine)",
                cosmicGemFa = "آمتیست، یاقوت کبود روشن",
                cosmicGemEn = "Amethyst, Blue Spinel",
                cosmicMetalFa = "اورانیوم، پلاتین",
                cosmicMetalEn = "Platinum, Electrum",
                cosmicColorFa = "نیلی برق‌آسا، فیروزه‌ای متالیک",
                cosmicColorEn = "Electric Indigo, Metallic Cyan",
                planetaryDayFa = "شنبه",
                planetaryDayEn = "Saturday",
                esotericSummaryFa = "جریان امواج آگاهی نوین، پیوند جهان‌ها و شکستن قالب‌های مرسوم با بینش آینده‌نگر.",
                esotericSummaryEn = "Innovative cosmic consciousness, unconventional frequencies, and visionary liberation."
            )
            else -> CosmicProfile( // 12 or 0
                zodiacNumber = 12,
                zodiacNameFa = "حوت (ماهی)",
                zodiacNameEn = "Pisces (The Fish)",
                zodiacSymbol = "♓",
                elementFa = "آب (مائی)",
                elementEn = "Water",
                rulingPlanetFa = "مشتری (برجیس)",
                rulingPlanetEn = "Jupiter",
                planetSymbol = "♃",
                temperamentFa = "سرد و تر (بلغم)",
                temperamentEn = "Cold & Moist (Phlegmatic)",
                cosmicGemFa = "یشم، سنگ ماه، مرجان",
                cosmicGemEn = "Jade, Bloodstone, Coral",
                cosmicMetalFa = "قلع، نقره سفید",
                cosmicMetalEn = "Tin, White Silver",
                cosmicColorFa = "سبز دریایی، لاجوردی ملایم",
                cosmicColorEn = "Sea Green, Soft Aquamarine",
                planetaryDayFa = "پنج‌شنبه",
                planetaryDayEn = "Thursday",
                esotericSummaryFa = "دریای وحدت کیهانی، انحلال در فرکانس کل هستی و تخیل شهودی ماورایی.",
                esotericSummaryEn = "Universal oceanic dissolution, transcendent intuition, and mystical unity."
            )
        }
    }

    /**
     * Reverse Abjad search:
     * Finds names from the Sa'd database matching an exact (or close) numerical Abjad value.
     */
    fun findNamesByReverseAbjad(targetValue: Int, tolerance: Int = 0): List<NameEntry> {
        val matches = ALL_SAD_ENTRIES.filter {
            Math.abs(it.abjadKabir - targetValue) <= tolerance
        }.sortedBy { Math.abs(it.abjadKabir - targetValue) }

        return matches
    }

    /**
     * Relationship Compatibility calculation based on esoteric rules:
     * Evaluates total numerical resonance, element harmony (Fire, Earth, Air, Water),
     * and astrological synergy between two individuals.
     */
    fun calculateCompatibility(
        name1: String,
        mother1: String,
        name2: String,
        mother2: String,
        settings: AppSettings = AppSettings()
    ): CompatibilityResult {
        val kabir1 = calculateSingleNameKabir(name1, settings)
        val motherKabir1 = calculateSingleNameKabir(mother1, settings)
        val sum1 = kabir1 + motherKabir1
        val profile1 = computeCosmicProfile(sum1)

        val kabir2 = calculateSingleNameKabir(name2, settings)
        val motherKabir2 = calculateSingleNameKabir(mother2, settings)
        val sum2 = kabir2 + motherKabir2
        val profile2 = computeCosmicProfile(sum2)

        val combinedTotal = sum1 + sum2

        // Element compatibility matrix
        val e1 = profile1.elementEn
        val e2 = profile2.elementEn

        var baseScore = 75
        var dynamicFa = ""
        var dynamicEn = ""

        if (e1 == e2) {
            baseScore = 92
            dynamicFa = "هم‌عنصر (رزونانس کامل در طبع ${profile1.elementFa})"
            dynamicEn = "Same Element (Harmonic resonance in $e1)"
        } else if ((e1 == "Fire" && e2 == "Air") || (e1 == "Air" && e2 == "Fire")) {
            baseScore = 95
            dynamicFa = "آتش و باد: هم‌افزا و بارور (باد شعله را برمی‌افروزد)"
            dynamicEn = "Fire & Air: Mutually invigorating (Air breathes life into Fire)"
        } else if ((e1 == "Earth" && e2 == "Water") || (e1 == "Water" && e2 == "Earth")) {
            baseScore = 94
            dynamicFa = "خاک و آب: حاصلخیز و پایدارکننده (آب خاک را زنده می‌دارد)"
            dynamicEn = "Earth & Water: Nurturing and stable (Water nourishes the Earth)"
        } else if ((e1 == "Fire" && e2 == "Water") || (e1 == "Water" && e2 == "Fire")) {
            baseScore = 58
            dynamicFa = "آتش و آب: تقابل دو قطب متباین (نیازمند میانجی و درک متقابل)"
            dynamicEn = "Fire & Water: Polar opposites (Demands patience and balance)"
        } else if ((e1 == "Air" && e2 == "Earth") || (e1 == "Earth" && e2 == "Air")) {
            baseScore = 65
            dynamicFa = "باد و خاک: سیال در برابر ثابت (نیازمند انطباق ریتم‌های درونی)"
            dynamicEn = "Air & Earth: Fluid vs. Fixed (Requires complementary pacing)"
        } else if ((e1 == "Fire" && e2 == "Earth") || (e1 == "Earth" && e2 == "Fire")) {
            baseScore = 72
            dynamicFa = "آتش و خاک: شور و حرکت در کنار ثبات و ماندگاری (نیازمند تعادل میان شتاب و صبر)"
            dynamicEn = "Fire & Earth: Drive beside stability (Needs balance between momentum and patience)"
        } else if ((e1 == "Air" && e2 == "Water") || (e1 == "Water" && e2 == "Air")) {
            baseScore = 70
            dynamicFa = "باد و آب: اندیشه و جریان در کنار احساس و عمق (نیازمند گفت‌وگوی روشن و همدلی)"
            dynamicEn = "Air & Water: Thought and flow beside feeling and depth (Needs clear dialogue and empathy)"
        }

        // Esoteric remainder modulation (combinedTotal % 5 in classical compatibility)
        val modRemainder = combinedTotal % 5
        val bonus = when (modRemainder) {
            1 -> 4 // برکت و همراهی
            2 -> -3 // نوسان
            3 -> 5 // هماهنگی ذهنی
            4 -> 2 // صلح و آرامش
            else -> 0
        }

        val finalScore = (baseScore + bonus).coerceIn(40, 99)

        val levelFa = when {
            finalScore >= 90 -> "هماهنگی کیهانی متعالی (سعد اکبر)"
            finalScore >= 75 -> "پیوند فرخنده و همگون (سعد)"
            finalScore >= 60 -> "سازگاری مشروط و نیازمند سازش (ممتزج)"
            else -> "دچار اصطکاک ارتعاشی (نیازمند تلطیف انرژی)"
        }

        val levelEn = when {
            finalScore >= 90 -> "Transcendent Cosmic Harmony"
            finalScore >= 75 -> "Auspicious Resonance"
            finalScore >= 60 -> "Moderate Compatibility"
            else -> "Frictional Vibrational Alignment"
        }

        val adviceFa = when {
            finalScore >= 85 -> "جریان انرژی میان این دو طالع روان، گرم و سازنده است. نقاط مشترک عنصری موجب رشد متقابل و جذب فرکانس‌های سعادت‌بخش می‌شود."
            finalScore >= 65 -> "بین این دو طالع مکمل‌گرایی خوبی وجود دارد؛ تفاوت‌های طبع می‌تواند با گفتگو و احترام به ریتم شخصیتی یکدیگر به نقاط قوت تبدیل گردد."
            else -> "طبع عناصر این دو طالع ذاتاً در کشمکش است. توصیه بر استفاده از نگین‌های تعدیل‌کننده طبع (مانند عقیق یا فیروزه) و شکیبایی در تصمیم‌گیری‌های شتابزده است."
        }

        val adviceEn = when {
            finalScore >= 85 -> "The energy flow between these astrological matrixes is smooth and fertile. Elemental harmony enhances mutual growth and cosmic prosperity."
            finalScore >= 65 -> "A workable complementary pairing where differences can be bridged through patience and conscious calibration of habits."
            else -> "The elemental forces are in direct contrast. Grounding stones and mindful restraint are advised to moderate sudden friction."
        }

        return CompatibilityResult(
            person1 = name1,
            mother1 = mother1,
            profile1 = profile1,
            person2 = name2,
            mother2 = mother2,
            profile2 = profile2,
            totalSum = combinedTotal,
            harmonyScore = finalScore,
            harmonyLevelFa = levelFa,
            harmonyLevelEn = levelEn,
            elementalDynamicFa = dynamicFa,
            elementalDynamicEn = dynamicEn,
            esotericAdviceFa = adviceFa,
            esotericAdviceEn = adviceEn
        )
    }

    /**
     * Daily Planetary Hours (ساعات کواکب):
     * Computes the 24 astronomical hours of the current day (12 diurnal, 12 nocturnal)
     * following the classical Chaldean planetary sequence.
     */
    fun calculatePlanetaryHours(calendar: Calendar = Calendar.getInstance()): List<PlanetaryHour> {
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // 1=Sunday, 2=Monday, ..., 7=Saturday

        // Day ruler in esoteric astrology:
        // Sunday (1) -> Sun
        // Monday (2) -> Moon
        // Tuesday (3) -> Mars
        // Wednesday (4) -> Mercury
        // Thursday (5) -> Jupiter
        // Friday (6) -> Venus
        // Saturday (7) -> Saturn
        val dayRulerIndex = when (dayOfWeek) {
            Calendar.SUNDAY -> 3 // Sun
            Calendar.MONDAY -> 6 // Moon
            Calendar.TUESDAY -> 2 // Mars
            Calendar.WEDNESDAY -> 5 // Mercury
            Calendar.THURSDAY -> 1 // Jupiter
            Calendar.FRIDAY -> 4 // Venus
            Calendar.SATURDAY -> 0 // Saturn
            else -> 3
        }

        // Chaldean order: Saturn(0), Jupiter(1), Mars(2), Sun(3), Venus(4), Mercury(5), Moon(6)
        val chaldeanPlanets = listOf(
            PlanetaryInfo("زحل (کیوان)", "Saturn", "♄", "نحس اکبر (صبر و ثبات)", "Great Inauspicious / Heavy Endurance", "low",
                listOf("مراقبه ژرف", "مطالعه کهن", "انضباط شخصی", "امور خاک و املاک"),
                listOf("Deep Meditation", "Esoteric Study", "Rigid Discipline", "Land & Mineral Work")),
            PlanetaryInfo("مشتری (برجیس)", "Jupiter", "♃", "سعد اکبر (خجستگی و وفور)", "Great Auspicious / Expansion", "high",
                listOf("شروع پروژه‌های مهم", "عقد قراردادها", "دیدار با بزرگان", "طلب فراوانی"),
                listOf("Starting Ventures", "Important Agreements", "Seeking Abundance", "Higher Knowledge")),
            PlanetaryInfo("مریخ (بهرام)", "Mars", "♂", "نحس اصغر (برندگی و جسارت)", "Lesser Inauspicious / Fiery Volatility", "low",
                listOf("ورزش سنگین", "دفاع و شجاعت", "قطع روابط منفی", "تمرین اراده"),
                listOf("Intense Exercise", "Asserting Boundaries", "Severing Toxicity", "Willpower Training")),
            PlanetaryInfo("خورشید (شمس)", "Sun", "☉", "سعد (شکوه و حیات)", "Auspicious / Vitality & Honor", "high",
                listOf("دیدار با مدیران", "درخواست اعتبار", "پروژه‌های خلاق", "جذب کاریزما"),
                listOf("Leadership Meetings", "Creative Works", "Gaining Recognition", "Charisma Focus")),
            PlanetaryInfo("زهره (ناهید)", "Venus", "♀", "سعد اصغر (لطافت و هنر)", "Lesser Auspicious / Harmony & Art", "high",
                listOf("روابط عاشقانه", "خلق آثار هنری", "آراستگی و زیبایی", "صلح و آشتی"),
                listOf("Romantic Bonds", "Artistic Creation", "Grooming & Elegance", "Reconciliation")),
            PlanetaryInfo("عطارد (تیر)", "Mercury", "☿", "ممتزج (اندیشه و بیان)", "Mixed / Intellect & Commerce", "medium",
                listOf("محاسبات مالی", "نگارش و پژوهش", "امور اداری", "خرید و فروش"),
                listOf("Calculations", "Writing & Research", "Communication", "Commerce & Trades")),
            PlanetaryInfo("ماه (قمر)", "Moon", "☽", "سعد اصغر (شهود و سفر)", "Lesser Auspicious / Intuition & Tide", "medium",
                listOf("سفرهای کوتاه", "پیام‌های شهودی", "ملاقات با دوستان", "تغییر و تجدید قوا"),
                listOf("Short Journeys", "Intuitive Insights", "Gatherings", "Rest & Renewal"))
        )

        val currentHourOfDay = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val currentTotalMinutes = currentHourOfDay * 60 + currentMinute

        // Diurnal 12 hours: 06:00 to 18:00 (each hour = 60 mins normalized)
        // Nocturnal 12 hours: 18:00 to 06:00
        val sunriseMinutes = 6 * 60
        val sunsetMinutes = 18 * 60

        val list = mutableListOf<PlanetaryHour>()

        // 12 Day Hours
        for (h in 0 until 12) {
            val planetIdx = (dayRulerIndex + h) % 7
            val p = chaldeanPlanets[planetIdx]
            val startMin = sunriseMinutes + h * 60
            val endMin = startMin + 60
            val isCurrent = currentTotalMinutes in startMin until endMin

            list.add(
                PlanetaryHour(
                    index = h + 1,
                    isDay = true,
                    hourNumber = h + 1,
                    planetNameFa = p.nameFa,
                    planetNameEn = p.nameEn,
                    planetSymbol = p.symbol,
                    startTime = formatTime(startMin),
                    endTime = formatTime(endMin),
                    isCurrent = isCurrent,
                    cosmicEnergyFa = p.energyFa,
                    cosmicEnergyEn = p.energyEn,
                    energyRating = p.rating,
                    recommendedActivitiesFa = p.activitiesFa,
                    recommendedActivitiesEn = p.activitiesEn
                )
            )
        }

        // 12 Night Hours (Starts from sunset: index continues)
        for (h in 0 until 12) {
            val planetIdx = (dayRulerIndex + 12 + h) % 7
            val p = chaldeanPlanets[planetIdx]
            val startMin = (sunsetMinutes + h * 60) % (24 * 60)
            val endMin = (startMin + 60) % (24 * 60)
            val isCurrent = if (startMin > endMin) {
                currentTotalMinutes >= startMin || currentTotalMinutes < endMin
            } else {
                currentTotalMinutes in startMin until endMin
            }

            list.add(
                PlanetaryHour(
                    index = 13 + h,
                    isDay = false,
                    hourNumber = h + 1,
                    planetNameFa = p.nameFa,
                    planetNameEn = p.nameEn,
                    planetSymbol = p.symbol,
                    startTime = formatTime(startMin),
                    endTime = formatTime(endMin),
                    isCurrent = isCurrent,
                    cosmicEnergyFa = p.energyFa,
                    cosmicEnergyEn = p.energyEn,
                    energyRating = p.rating,
                    recommendedActivitiesFa = p.activitiesFa,
                    recommendedActivitiesEn = p.activitiesEn
                )
            )
        }

        return list
    }

    private fun formatTime(totalMinutes: Int): String {
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private data class PlanetaryInfo(
        val nameFa: String,
        val nameEn: String,
        val symbol: String,
        val energyFa: String,
        val energyEn: String,
        val rating: String,
        val activitiesFa: List<String>,
        val activitiesEn: List<String>
    )
}
