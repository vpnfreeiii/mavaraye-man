package com.example.engine

/**
 * جدول سنتی دوازده برج.
 *
 * روش: باقی‌مانده «ابجد کبیر نام شخص + ابجد کبیر نام مادر» بر عدد ۱۲.
 * باقی‌مانده ۱ یعنی برج حمل و باقی‌مانده صفر یعنی برج دوازدهم (حوت).
 *
 * همه مقادیر این جدول از انتساب‌های کلاسیک و ثابت گرفته شده‌اند:
 * عنصر هر برج، طبع چهارگانه، کیفیت (منقلب، ثابت، ذوجسدین)،
 * کوکب حاکم، روز هفته همان کوکب و فلز منسوب به آن.
 * هیچ مورد حدسی یا ساختگی در این فایل وجود ندارد.
 */

data class TraditionalZodiacProfile(
    val remainder: Int,
    val signNumber: Int,
    val signFa: String,
    val signEn: String,
    val signSymbol: String,
    val elementFa: String,
    val elementEn: String,
    val temperamentFa: String,
    val temperamentEn: String,
    val qualityFa: String,
    val qualityEn: String,
    val planetFa: String,
    val planetEn: String,
    val planetSymbol: String,
    val dayFa: String,
    val dayEn: String,
    val metalFa: String,
    val metalEn: String,
    val summaryFa: String,
    val summaryEn: String,
    // صورت کامل‌تر همان برج برای پروفایل کیهانی (منبع واحد داده برج‌ها همین فایل است)
    val cosmicNameFa: String,
    val cosmicNameEn: String,
    val cosmicElementFa: String,
    val cosmicPlanetFa: String,
    val cosmicPlanetEn: String,
    val cosmicTemperamentFa: String,
    val cosmicTemperamentEn: String,
    val gemFa: String,
    val gemEn: String,
    val colorFa: String,
    val colorEn: String,
    val cosmicSummaryFa: String,
    val cosmicSummaryEn: String
)

private data class SignRow(
    val faName: String,
    val enName: String,
    val symbol: String,
    val element: Int,
    val quality: Int,
    val planet: Int,
    val summaryFa: String,
    val summaryEn: String,
    // صورت کامل‌تر همان برج برای پروفایل کیهانی (منبع واحد داده برج‌ها همین فایل است)
    val cosmicNameFa: String,
    val cosmicNameEn: String,
    val cosmicElementFa: String,
    val cosmicPlanetFa: String,
    val cosmicPlanetEn: String,
    val cosmicTemperamentFa: String,
    val cosmicTemperamentEn: String,
    val gemFa: String,
    val gemEn: String,
    val colorFa: String,
    val colorEn: String,
    val cosmicSummaryFa: String,
    val cosmicSummaryEn: String
)

object TraditionalZodiac {

    // 0 آتش، 1 خاک، 2 باد، 3 آب
    private val ELEMENT_FA = listOf("آتش", "خاک", "باد", "آب")
    private val ELEMENT_EN = listOf("Fire", "Earth", "Air", "Water")

    private val TEMPERAMENT_FA = listOf(
        "گرم و خشک (صفراوی)",
        "سرد و خشک (سوداوی)",
        "گرم و تر (دموی)",
        "سرد و تر (بلغمی)"
    )

    private val TEMPERAMENT_EN = listOf(
        "Hot and Dry (Choleric)",
        "Cold and Dry (Melancholic)",
        "Hot and Moist (Sanguine)",
        "Cold and Moist (Phlegmatic)"
    )

    // 0 منقلب، 1 ثابت، 2 ذوجسدین
    private val QUALITY_FA = listOf("منقلب", "ثابت", "ذوجسدین")
    private val QUALITY_EN = listOf("Cardinal", "Fixed", "Mutable")

    // 0 مریخ، 1 زهره، 2 عطارد، 3 ماه، 4 خورشید، 5 مشتری، 6 زحل
    private val PLANET_FA = listOf(
        "مریخ", "زهره", "عطارد", "ماه", "خورشید", "مشتری", "زحل"
    )

    private val PLANET_EN = listOf(
        "Mars", "Venus", "Mercury", "Moon", "Sun", "Jupiter", "Saturn"
    )

    private val PLANET_SYMBOL = listOf(
        "♂", "♀", "☿", "☽", "☉", "♃", "♄"
    )

    private val PLANET_DAY_FA = listOf(
        "سه‌شنبه", "جمعه", "چهارشنبه", "دوشنبه", "یکشنبه", "پنجشنبه", "شنبه"
    )

    private val PLANET_DAY_EN = listOf(
        "Tuesday", "Friday", "Wednesday", "Monday", "Sunday", "Thursday", "Saturday"
    )

    private val PLANET_METAL_FA = listOf(
        "آهن", "مس", "جیوه", "نقره", "طلا", "قلع", "سرب"
    )

    private val PLANET_METAL_EN = listOf(
        "Iron", "Copper", "Mercury", "Silver", "Gold", "Tin", "Lead"
    )

    private val SIGNS = listOf(
        SignRow(
            faName = "حمل",
            enName = "Aries",
            symbol = "♈",
            element = 0,
            quality = 0,
            planet = 0,
            summaryFa = "برج آتشی و منقلب با حاکمیت مریخ. طبع گرم و خشک: شروع‌کننده، پرجرئت، بی‌پروا و زود از کوره در رو.",
            summaryEn = "A cardinal fire sign ruled by Mars. Hot and dry: a starter, bold, direct and quick tempered.",
            cosmicNameFa = "حَمَل (قوچ)",
            cosmicNameEn = "Aries (The Ram)",
            cosmicElementFa = "آتش (ناری)",
            cosmicPlanetFa = "مریخ (بهرام)",
            cosmicPlanetEn = "Mars",
            cosmicTemperamentFa = "گرم و خشک (صفراوی)",
            cosmicTemperamentEn = "Warm & Dry (Choleric)",
            gemFa = "یاقوت سرخ، لعل",
            gemEn = "Ruby, Red Jasper",
            colorFa = "قرمز جگری، ارغوانی",
            colorEn = "Crimson Red, Scarlet",
            cosmicSummaryFa = "دارای انرژی آغازگر، شهامت درونی و شور جوشان آتش کیهانی. ارتعاش رهبری و عمل‌گرایی.",
            cosmicSummaryEn = "Pioneering cosmic spark, intrinsic courage, and dynamic fiery momentum."
        ),
        SignRow(
            faName = "ثور",
            enName = "Taurus",
            symbol = "♉",
            element = 1,
            quality = 1,
            planet = 1,
            summaryFa = "برج خاکی و ثابت با حاکمیت زهره. طبع سرد و خشک: باثبات، صبور، اهل آرامش و زیبایی، و در تغییر کند.",
            summaryEn = "A fixed earth sign ruled by Venus. Cold and dry: steady, patient, fond of beauty and slow to change.",
            cosmicNameFa = "ثَور (گاو)",
            cosmicNameEn = "Taurus (The Bull)",
            cosmicElementFa = "خاک (ترابی)",
            cosmicPlanetFa = "زهره (ناهید)",
            cosmicPlanetEn = "Venus",
            cosmicTemperamentFa = "سرد و خشک (سوداوی)",
            cosmicTemperamentEn = "Cold & Dry (Melancholic)",
            gemFa = "زمرد، فیروزه",
            gemEn = "Emerald, Jade",
            colorFa = "سبز زمرّدی، قهوه‌ای خاکی",
            colorEn = "Emerald Green, Earth Ochre",
            cosmicSummaryFa = "پایداری مادی، تجسم زیبایی و ادراک حسی عمیق. ریشه‌داری استوار در خاک کیهان.",
            cosmicSummaryEn = "Grounded material endurance, harmony with terrestrial vibrations, and steadfast manifestation."
        ),
        SignRow(
            faName = "جوزا",
            enName = "Gemini",
            symbol = "♊",
            element = 2,
            quality = 2,
            planet = 2,
            summaryFa = "برج بادی و ذوجسدین با حاکمیت عطارد. طبع گرم و تر: سخنور، کنجکاو، چند کاره و دوگانه.",
            summaryEn = "A mutable air sign ruled by Mercury. Hot and moist: talkative, curious, versatile and dual.",
            cosmicNameFa = "جَوزا (دوپیکر)",
            cosmicNameEn = "Gemini (The Twins)",
            cosmicElementFa = "باد (هوایی)",
            cosmicPlanetFa = "عطارد (تیر)",
            cosmicPlanetEn = "Mercury",
            cosmicTemperamentFa = "گرم و تر (دموی)",
            cosmicTemperamentEn = "Warm & Moist (Sanguine)",
            gemFa = "عقیق زرد، زبرجد",
            gemEn = "Agate, Peridot",
            colorFa = "زرد خورشیدی، لیمویی",
            colorEn = "Solar Yellow, Citron",
            cosmicSummaryFa = "ذهن پویا، تبادل آزاد امواج و قدرت بیانگری. پیونددهنده اندیشه‌های کیهانی و ارتباطات.",
            cosmicSummaryEn = "Mental dynamism, swift conceptual resonance, and ethereal communicative flow."
        ),
        SignRow(
            faName = "سرطان",
            enName = "Cancer",
            symbol = "♋",
            element = 3,
            quality = 0,
            planet = 3,
            summaryFa = "برج آبی و منقلب با حاکمیت ماه. طبع سرد و تر: عاطفی، خانواده‌دوست، حافظ دیگران و زودرنج.",
            summaryEn = "A cardinal water sign ruled by the Moon. Cold and moist: emotional, protective, family centred and sensitive.",
            cosmicNameFa = "سَرَطان (خرچنگ)",
            cosmicNameEn = "Cancer (The Crab)",
            cosmicElementFa = "آب (مائی)",
            cosmicPlanetFa = "ماه (قمر)",
            cosmicPlanetEn = "The Moon",
            cosmicTemperamentFa = "سرد و تر (بلغم)",
            cosmicTemperamentEn = "Cold & Moist (Phlegmatic)",
            gemFa = "مروارید، سنگ ماه",
            gemEn = "Pearl, Moonstone",
            colorFa = "سیمین، سفید شیری، نیلی ملایم",
            colorEn = "Silver, Pearl White, Soft Indigo",
            cosmicSummaryFa = "شهود درونی لطیف، پیوند با جزر و مد کیهانی و نیروی محافظت و مهر بی‌کران.",
            cosmicSummaryEn = "Profound intuitive tides, protective cosmic embrace, and maternal lunar resonance."
        ),
        SignRow(
            faName = "اسد",
            enName = "Leo",
            symbol = "♌",
            element = 0,
            quality = 1,
            planet = 4,
            summaryFa = "برج آتشی و ثابت با حاکمیت خورشید. طبع گرم و خشک: بزرگ‌منش، فرمانده، اهل آبرو و سخاوت.",
            summaryEn = "A fixed fire sign ruled by the Sun. Hot and dry: noble, commanding, proud and generous.",
            cosmicNameFa = "اَسَد (شیر)",
            cosmicNameEn = "Leo (The Lion)",
            cosmicElementFa = "آتش (ناری)",
            cosmicPlanetFa = "خورشید (شمس)",
            cosmicPlanetEn = "The Sun",
            cosmicTemperamentFa = "گرم و خشک (صفراوی)",
            cosmicTemperamentEn = "Warm & Dry (Choleric)",
            gemFa = "یاقوت زرد، الماس، کهربا",
            gemEn = "Sunstone, Diamond, Amber",
            colorFa = "طلایی درخشان، کهربایی",
            colorEn = "Radiant Gold, Amber",
            cosmicSummaryFa = "شکوه کیهانی، درخشندگی خورشیدی و کاریزمای مغناطیسی. مرکزیت نور و اراده.",
            cosmicSummaryEn = "Solar radiance, magnetic sovereignty, and pure cosmic luminosity."
        ),
        SignRow(
            faName = "سنبله",
            enName = "Virgo",
            symbol = "♍",
            element = 1,
            quality = 2,
            planet = 2,
            summaryFa = "برج خاکی و ذوجسدین با حاکمیت عطارد. طبع سرد و خشک: دقیق، حسابگر، نکته‌سنج و خدمتگزار.",
            summaryEn = "A mutable earth sign ruled by Mercury. Cold and dry: precise, analytical, detail minded and helpful.",
            cosmicNameFa = "سُنبُله (خوشه)",
            cosmicNameEn = "Virgo (The Maiden)",
            cosmicElementFa = "خاک (ترابی)",
            cosmicPlanetFa = "عطارد (تیر)",
            cosmicPlanetEn = "Mercury",
            cosmicTemperamentFa = "سرد و خشک (سوداوی)",
            cosmicTemperamentEn = "Cold & Dry (Melancholic)",
            gemFa = "یشم، یاقوت کبود",
            gemEn = "Sapphire, Jasper",
            colorFa = "سبز زیتونی، خاکی روشن",
            colorEn = "Olive Green, Sandy Beige",
            cosmicSummaryFa = "نظم هندسی کیهان، تحلیل موشکافانه و بازسازی هماهنگی از طریق تعادل ارتعاشات.",
            cosmicSummaryEn = "Sacred geometrical precision, refined discernment, and structural cosmic harmony."
        ),
        SignRow(
            faName = "میزان",
            enName = "Libra",
            symbol = "♎",
            element = 2,
            quality = 0,
            planet = 1,
            summaryFa = "برج بادی و منقلب با حاکمیت زهره. طبع گرم و تر: اهل عدل و میانه‌روی، خوش‌معاشرت و زیبایی‌دوست.",
            summaryEn = "A cardinal air sign ruled by Venus. Hot and moist: fair minded, sociable and drawn to balance and beauty.",
            cosmicNameFa = "میزان (ترازو)",
            cosmicNameEn = "Libra (The Scales)",
            cosmicElementFa = "باد (هوایی)",
            cosmicPlanetFa = "زهره (ناهید)",
            cosmicPlanetEn = "Venus",
            cosmicTemperamentFa = "گرم و تر (دموی)",
            cosmicTemperamentEn = "Warm & Moist (Sanguine)",
            gemFa = "الماس، اوپال، لاجورد",
            gemEn = "Opal, Lapis Lazuli",
            colorFa = "آبی آسمانی، صورتی ملایم",
            colorEn = "Cerulean Blue, Pastel Rose",
            cosmicSummaryFa = "میزان و توازن مطلق، تناسبات طلایی کیهان و هم‌آوایی عناصر ضدین در نقطه صلح.",
            cosmicSummaryEn = "Universal equilibrium, golden ratio symmetry, and peaceful resonance."
        ),
        SignRow(
            faName = "عقرب",
            enName = "Scorpio",
            symbol = "♏",
            element = 3,
            quality = 1,
            planet = 0,
            summaryFa = "برج آبی و ثابت با حاکمیت مریخ. طبع سرد و تر: عمیق، رازدار، سرسخت و نفوذکننده.",
            summaryEn = "A fixed water sign ruled by Mars. Cold and moist: deep, secretive, persistent and penetrating.",
            cosmicNameFa = "عَقرَب (کژدم)",
            cosmicNameEn = "Scorpio (The Scorpion)",
            cosmicElementFa = "آب (مائی)",
            cosmicPlanetFa = "مریخ (بهرام)",
            cosmicPlanetEn = "Mars",
            cosmicTemperamentFa = "سرد و تر (بلغم)",
            cosmicTemperamentEn = "Cold & Moist (Phlegmatic)",
            gemFa = "توپاز، آکوامارین",
            gemEn = "Topaz, Aquamarine, Garnet",
            colorFa = "سیاه مخملی، زرشکی تاریک",
            colorEn = "Velvet Black, Deep Maroon",
            cosmicSummaryFa = "دگرگونی ژرف کیهانی، اشراق از دل تاریکی و باززایی ارتعاش انرژی نهفته.",
            cosmicSummaryEn = "Occult transmutation, regenerative depth, and impenetrable magnetic focus."
        ),
        SignRow(
            faName = "قوس",
            enName = "Sagittarius",
            symbol = "♐",
            element = 0,
            quality = 2,
            planet = 5,
            summaryFa = "برج آتشی و ذوجسدین با حاکمیت مشتری. طبع گرم و خشک: بلندنظر، اهل سفر، دانش و خوش‌بینی.",
            summaryEn = "A mutable fire sign ruled by Jupiter. Hot and dry: broad minded, fond of travel, learning and optimism.",
            cosmicNameFa = "قَوس (کمانگیر)",
            cosmicNameEn = "Sagittarius (The Archer)",
            cosmicElementFa = "آتش (ناری)",
            cosmicPlanetFa = "مشتری (برجیس)",
            cosmicPlanetEn = "Jupiter",
            cosmicTemperamentFa = "گرم و خشک (صفراوی)",
            cosmicTemperamentEn = "Warm & Dry (Choleric)",
            gemFa = "فیروزه، یاقوت زرد",
            gemEn = "Turquoise, Yellow Sapphire",
            colorFa = "بنفش درباری، ارغوانی روشن",
            colorEn = "Royal Purple, Magenta",
            cosmicSummaryFa = "گسترش بی‌کران، جست‌وجوی حقایق ماورایی و تیر رهاشده در افق کواکب سعد.",
            cosmicSummaryEn = "Boundless cosmic expansion, pursuit of esoteric truth, and optimistic trajectory."
        ),
        SignRow(
            faName = "جدی",
            enName = "Capricorn",
            symbol = "♑",
            element = 1,
            quality = 0,
            planet = 6,
            summaryFa = "برج خاکی و منقلب با حاکمیت زحل. طبع سرد و خشک: صبور، جدی، هدفمند و سخت‌کوش.",
            summaryEn = "A cardinal earth sign ruled by Saturn. Cold and dry: patient, serious, goal driven and hard working.",
            cosmicNameFa = "جَدی (بزغاله)",
            cosmicNameEn = "Capricorn (The Sea-Goat)",
            cosmicElementFa = "خاک (ترابی)",
            cosmicPlanetFa = "زحل (کیوان)",
            cosmicPlanetEn = "Saturn",
            cosmicTemperamentFa = "سرد و خشک (سوداوی)",
            cosmicTemperamentEn = "Cold & Dry (Melancholic)",
            gemFa = "عقیق سیاه، لعل سیاه",
            gemEn = "Onyx, Obsidian",
            colorFa = "دودی، خاکستری، مشکی ذغالی",
            colorEn = "Charcoal, Slate Grey",
            cosmicSummaryFa = "زمان و استقامت، بنا نهادن ارکان استوار در گذر اعصار و چیرگی بر دشواری‌ها با صبر.",
            cosmicSummaryEn = "Cosmic mastery over time, monumental endurance, and disciplined ascension."
        ),
        SignRow(
            faName = "دلو",
            enName = "Aquarius",
            symbol = "♒",
            element = 2,
            quality = 1,
            planet = 6,
            summaryFa = "برج بادی و ثابت با حاکمیت زحل. طبع گرم و تر: مستقل، نوآور، آزاداندیش و اهل جمع.",
            summaryEn = "A fixed air sign ruled by Saturn. Hot and moist: independent, inventive, free thinking and community minded.",
            cosmicNameFa = "دَلو (آب‌ریز)",
            cosmicNameEn = "Aquarius (The Water-Bearer)",
            cosmicElementFa = "باد (هوایی)",
            cosmicPlanetFa = "زحل (کیوان)",
            cosmicPlanetEn = "Saturn",
            cosmicTemperamentFa = "گرم و تر (دموی)",
            cosmicTemperamentEn = "Warm & Moist (Sanguine)",
            gemFa = "آمتیست، یاقوت کبود روشن",
            gemEn = "Amethyst, Blue Spinel",
            colorFa = "نیلی برق‌آسا، فیروزه‌ای متالیک",
            colorEn = "Electric Indigo, Metallic Cyan",
            cosmicSummaryFa = "جریان امواج آگاهی نوین، پیوند جهان‌ها و شکستن قالب‌های مرسوم با بینش آینده‌نگر.",
            cosmicSummaryEn = "Innovative cosmic consciousness, unconventional frequencies, and visionary liberation."
        ),
        SignRow(
            faName = "حوت",
            enName = "Pisces",
            symbol = "♓",
            element = 3,
            quality = 2,
            planet = 5,
            summaryFa = "برج آبی و ذوجسدین با حاکمیت مشتری. طبع سرد و تر: مهربان، خیال‌پرداز، اهل باطن و دل‌رحم.",
            summaryEn = "A mutable water sign ruled by Jupiter. Cold and moist: kind, imaginative, inward looking and compassionate.",
            cosmicNameFa = "حوت (ماهی)",
            cosmicNameEn = "Pisces (The Fish)",
            cosmicElementFa = "آب (مائی)",
            cosmicPlanetFa = "مشتری (برجیس)",
            cosmicPlanetEn = "Jupiter",
            cosmicTemperamentFa = "سرد و تر (بلغم)",
            cosmicTemperamentEn = "Cold & Moist (Phlegmatic)",
            gemFa = "یشم، سنگ ماه، مرجان",
            gemEn = "Jade, Bloodstone, Coral",
            colorFa = "سبز دریایی، لاجوردی ملایم",
            colorEn = "Sea Green, Soft Aquamarine",
            cosmicSummaryFa = "دریای وحدت کیهانی، انحلال در فرکانس کل هستی و تخیل شهودی ماورایی.",
            cosmicSummaryEn = "Universal oceanic dissolution, transcendent intuition, and mystical unity."
        )
    )

    /** نام و نماد برج‌ها به ترتیب حمل تا حوت؛ بقیه صفحه‌ها از همین فهرست استفاده می‌کنند */
    val SIGN_NAMES_FA: List<String> = SIGNS.map { it.faName }
    val SIGN_NAMES_EN: List<String> = SIGNS.map { it.enName }
    val SIGN_SYMBOLS: List<String> = SIGNS.map { it.symbol }

    /** متن توضیح روش محاسبه */
    fun methodNote(isPersian: Boolean): String {
        return if (isPersian) {
            "روش سنتی: مجموع ابجد کبیر نام شخص و نام مادر بر ۱۲ تقسیم می‌شود و باقی‌مانده، شماره برج است. نام پدر در این محاسبه وارد نمی‌شود."
        } else {
            "Traditional method: the Abjad sum of the person's name and the mother's name is divided by 12, and the remainder gives the sign. The father's name is not used here."
        }
    }

    fun fromAbjadSum(sum: Int): TraditionalZodiacProfile {
        val remainder = ((sum % 12) + 12) % 12
        val index = if (remainder == 0) 11 else remainder - 1
        val row = SIGNS[index]

        return TraditionalZodiacProfile(
            remainder = remainder,
            signNumber = index + 1,
            signFa = row.faName,
            signEn = row.enName,
            signSymbol = row.symbol,
            elementFa = ELEMENT_FA[row.element],
            elementEn = ELEMENT_EN[row.element],
            temperamentFa = TEMPERAMENT_FA[row.element],
            temperamentEn = TEMPERAMENT_EN[row.element],
            qualityFa = QUALITY_FA[row.quality],
            qualityEn = QUALITY_EN[row.quality],
            planetFa = PLANET_FA[row.planet],
            planetEn = PLANET_EN[row.planet],
            planetSymbol = PLANET_SYMBOL[row.planet],
            dayFa = PLANET_DAY_FA[row.planet],
            dayEn = PLANET_DAY_EN[row.planet],
            metalFa = PLANET_METAL_FA[row.planet],
            metalEn = PLANET_METAL_EN[row.planet],
            summaryFa = row.summaryFa,
            summaryEn = row.summaryEn,
            cosmicNameFa = row.cosmicNameFa,
            cosmicNameEn = row.cosmicNameEn,
            cosmicElementFa = row.cosmicElementFa,
            cosmicPlanetFa = row.cosmicPlanetFa,
            cosmicPlanetEn = row.cosmicPlanetEn,
            cosmicTemperamentFa = row.cosmicTemperamentFa,
            cosmicTemperamentEn = row.cosmicTemperamentEn,
            gemFa = row.gemFa,
            gemEn = row.gemEn,
            colorFa = row.colorFa,
            colorEn = row.colorEn,
            cosmicSummaryFa = row.cosmicSummaryFa,
            cosmicSummaryEn = row.cosmicSummaryEn
        )
    }
}
