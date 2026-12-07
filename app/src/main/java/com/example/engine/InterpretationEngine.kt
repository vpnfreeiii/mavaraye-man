package com.example.engine

import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import kotlin.math.abs

enum class PlanetKey {
    SUN, MOON, MERCURY, VENUS, MARS, JUPITER, SATURN,
    URANUS, NEPTUNE, PLUTO, NODE, OTHER
}

enum class DignityStatus(val faName: String, val enName: String) {
    DOMICILE("بیت (خانه خودش)", "Domicile"),
    EXALTATION("شرف", "Exaltation"),
    DETRIMENT("وبال", "Detriment"),
    FALL("هبوط", "Fall"),
    NEUTRAL("حالت عادی", "Neutral")
}

enum class AspectType(
    val angle: Double,
    val maxOrb: Double,
    val glyph: String,
    val faName: String,
    val enName: String,
    val faNature: String,
    val enNature: String
) {
    CONJUNCTION(
        0.0, 8.0, "☌", "مقارنه", "Conjunction",
        "دو انرژی روی هم افتاده‌اند و مثل یک نیروی واحد عمل می‌کنند.",
        "Two energies merge into a single force."
    ),
    SEXTILE(
        60.0, 6.0, "⚹", "تسدیس", "Sextile",
        "یک فرصت است؛ کار می‌کند، اما تا خودت فعالش نکنی خاموش می‌ماند.",
        "An opportunity you have to activate yourself."
    ),
    SQUARE(
        90.0, 7.0, "□", "تربیع", "Square",
        "یک کشمکش درونی است؛ فشار می‌آورد ولی در درازمدت تو را می‌سازد.",
        "Inner tension that pushes you to grow."
    ),
    TRINE(
        120.0, 8.0, "△", "تثلیث", "Trine",
        "یک استعداد روان و بی‌زحمت که همیشه در دسترس توست.",
        "An easy, natural talent."
    ),
    OPPOSITION(
        180.0, 8.0, "☍", "مقابله", "Opposition",
        "دو نیاز روبه‌روی هم؛ کار تو پیدا کردن تعادل میان آن دو است.",
        "Two opposing needs looking for balance."
    )
}

data class PlanetAspectInfo(
    val other: PlanetPosition,
    val type: AspectType,
    val orb: Double
)

data class PlanetReport(
    val title: String,
    val subtitle: String,
    val coreText: String,
    val dignityLabel: String,
    val dignityText: String,
    val signText: String,
    val houseText: String,
    val retroText: String?,
    val aspectLines: List<String>,
    val plainText: String
)

private data class PlanetLore(
    val coreFa: String,
    val verbFa: String,
    val strengthFa: String,
    val riskFa: String,
    val retroFa: String?,
    val keywordEn: String
)

private data class SignLore(
    val styleFa: String,
    val giftFa: String,
    val shadowFa: String,
    val keywordEn: String
)

private data class HouseLore(
    val titleFa: String,
    val areaFa: String,
    val adviceFa: String,
    val keywordEn: String
)

private data class Dignities(
    val domicile: Set<Int>,
    val exaltation: Set<Int>,
    val detriment: Set<Int>,
    val fall: Set<Int>
)

/**
 * موتور تفسیر متنی زایچه.
 * متن‌ها از ترکیب «نقش سیاره + سبک برج + حوزه خانه» ساخته می‌شوند.
 */
object InterpretationEngine {

    private val PLANETS: Map<PlanetKey, PlanetLore> = mapOf(
        PlanetKey.SUN to PlanetLore(
            coreFa = "هویت، اراده و جانِ وجود",
            verbFa = "خودت را نشان می‌دهی و تصمیم می‌گیری",
            strengthFa = "اعتماد به نفس و توان رهبری",
            riskFa = "خودمحوری و نیاز زیاد به دیده شدن",
            retroFa = null,
            keywordEn = "identity and will"
        ),
        PlanetKey.MOON to PlanetLore(
            coreFa = "احساس، حافظه و نیاز درونی",
            verbFa = "احساس می‌کنی و آرام می‌گیری",
            strengthFa = "حس ششم قوی و مهربانی",
            riskFa = "نوسان خلق و دلخوری زودگذر",
            retroFa = null,
            keywordEn = "emotions and needs"
        ),
        PlanetKey.MERCURY to PlanetLore(
            coreFa = "ذهن، زبان و یادگیری",
            verbFa = "فکر می‌کنی و حرف می‌زنی",
            strengthFa = "هوش و قدرت تحلیل",
            riskFa = "پرحرفی، شک و پراکندگی ذهن",
            retroFa = "عطارد رجعی یعنی ذهن تو بیشتر به درون می‌چرخد. دیرتر ولی عمیق‌تر نتیجه می‌گیری و بهتر است حرف‌های مهم را اول بنویسی، بعد بگویی.",
            keywordEn = "mind and speech"
        ),
        PlanetKey.VENUS to PlanetLore(
            coreFa = "عشق، زیبایی و ارزش‌ها",
            verbFa = "دوست می‌داری و جذب می‌کنی",
            strengthFa = "جذابیت و ذوق هنری",
            riskFa = "راحت‌طلبی و وابستگی به تأیید دیگران",
            retroFa = "زهره رجعی یعنی در عشق و خرج کردن محتاط‌تری و گاهی ارزش خودت را دیر باور می‌کنی. روابط قدیمی زیاد به زندگی‌ات برمی‌گردند.",
            keywordEn = "love and values"
        ),
        PlanetKey.MARS to PlanetLore(
            coreFa = "نیرو، خشم و جرئت",
            verbFa = "می‌جنگی و دست به کار می‌شوی",
            strengthFa = "شجاعت و انرژی عمل",
            riskFa = "عجله، تندخویی و درگیری",
            retroFa = "مریخ رجعی یعنی خشم و انرژی‌ات را بیشتر فرو می‌خوری تا بیرون بریزی. اگر راه سالمی برای تخلیه انرژی نداشته باشی، به شکل بی‌حوصلگی درمی‌آید.",
            keywordEn = "drive and action"
        ),
        PlanetKey.JUPITER to PlanetLore(
            coreFa = "رشد، گشایش و معنا",
            verbFa = "گسترش می‌دهی و امید می‌سازی",
            strengthFa = "سخاوت و بخت بلند",
            riskFa = "زیاده‌روی و وعده بیش از توان",
            retroFa = "مشتری رجعی یعنی شانس و گشایش بیشتر از درون و باورهای خودت می‌آید تا از بیرون. رشد تو آرام ولی ریشه‌دار است.",
            keywordEn = "growth and luck"
        ),
        PlanetKey.SATURN to PlanetLore(
            coreFa = "نظم، مسئولیت و محدودیت",
            verbFa = "صبر می‌کنی و می‌سازی",
            strengthFa = "پشتکار و واقع‌بینی",
            riskFa = "ترس، سخت‌گیری و احساس کمبود",
            retroFa = "زحل رجعی یعنی سخت‌گیرترین قاضی زندگی‌ات خودت هستی. درس‌های مسئولیت را دیرتر اما ماندگارتر یاد می‌گیری.",
            keywordEn = "discipline and limits"
        ),
        PlanetKey.URANUS to PlanetLore(
            coreFa = "تغییر ناگهانی و آزادی",
            verbFa = "می‌شکنی و از نو می‌سازی",
            strengthFa = "نبوغ و استقلال",
            riskFa = "بی‌قراری و تصمیم‌های ناگهانی",
            retroFa = "اورانوس رجعی یعنی شورش و میل به تغییر بیشتر درونی است تا بیرونی؛ قبل از اینکه دنیا بفهمد، خودت عوض شده‌ای.",
            keywordEn = "change and freedom"
        ),
        PlanetKey.NEPTUNE to PlanetLore(
            coreFa = "رؤیا، معنویت و تخیل",
            verbFa = "خیال می‌بافی و دل می‌بندی",
            strengthFa = "الهام، هنر و دلسوزی",
            riskFa = "توهم، فریب خوردن و فرار از واقعیت",
            retroFa = "نپتون رجعی یعنی پرده خیال نازک‌تر است و راحت‌تر حقیقت پشت ظاهرها را می‌بینی، به شرط آنکه به خودت دروغ نگویی.",
            keywordEn = "dreams and spirit"
        ),
        PlanetKey.PLUTO to PlanetLore(
            coreFa = "قدرت، بحران و دگرگونی",
            verbFa = "ریشه‌ها را زیر و رو می‌کنی",
            strengthFa = "اراده عمیق و توان بازسازی",
            riskFa = "وسواس کنترل و کینه",
            retroFa = "پلوتون رجعی یعنی دگرگونی‌های بزرگ بیشتر در باطن تو رخ می‌دهند و کمتر کسی از این زیر و رو شدن خبردار می‌شود.",
            keywordEn = "power and transformation"
        ),
        PlanetKey.NODE to PlanetLore(
            coreFa = "مسیر رشد و جهت آینده",
            verbFa = "به سمت ناشناخته قدم برمی‌داری",
            strengthFa = "کشف راه تازه زندگی",
            riskFa = "ماندن در عادت‌های قدیمی و امن",
            retroFa = null,
            keywordEn = "growth direction"
        ),
        PlanetKey.OTHER to PlanetLore(
            coreFa = "یک نقطه مهم در زایچه",
            verbFa = "به این بخش از زندگی توجه می‌کنی",
            strengthFa = "تمرکز روی یک موضوع خاص",
            riskFa = "بی‌توجهی به این حوزه",
            retroFa = null,
            keywordEn = "sensitive point"
        )
    )

    private val SIGNS: List<SignLore> = listOf(
        SignLore("با سرعت، شجاعت و بدون معطلی", "شروع‌کننده بودن", "عجله و خام‌کاری", "Aries"),
        SignLore("آرام، پیوسته و با پشتکار", "ثبات و خوش‌سلیقگی", "لجبازی و مقاومت در برابر تغییر", "Taurus"),
        SignLore("با کنجکاوی، گفت‌وگو و تنوع", "یادگیری سریع", "پراکندگی و سطحی شدن", "Gemini"),
        SignLore("از راه دل، خاطره و خانواده", "مهر و محافظت از دیگران", "گارد گرفتن و ماندن در گذشته", "Cancer"),
        SignLore("با نمایش، گرما و افتخار", "سخاوت و اعتماد به نفس", "غرور و نیاز به تحسین", "Leo"),
        SignLore("دقیق، منظم و نقاد", "ریزبینی و خدمت صادقانه", "ایرادگیری و نگرانی بی‌مورد", "Virgo"),
        SignLore("با توازن، ادب و مشورت", "دیپلماسی و زیبایی‌شناسی", "دودلی و ترس از رنجاندن", "Libra"),
        SignLore("عمیق، پنهان و بی‌تعارف", "نفوذ و توان کشف راز", "حسادت و کینه", "Scorpio"),
        SignLore("با امید، سفر و فلسفه", "بزرگ‌بینی و صداقت", "بی‌پروایی و قول دادن زیاد", "Sagittarius"),
        SignLore("جدی، حسابگر و هدفمند", "انضباط و جاه‌طلبی سالم", "خشکی و غرق شدن در کار", "Capricorn"),
        SignLore("متفاوت، گروهی و آزاد", "نوآوری و نگاه انسانی", "سرد شدن و گریز از تعهد", "Aquarius"),
        SignLore("شهودی، نرم و رؤیایی", "همدلی و استعداد هنری", "بی‌مرزی و فرار از مسئولیت", "Pisces")
    )

    private val HOUSES: List<HouseLore> = listOf(
        HouseLore("خانه خود و بدن", "ظاهر، شخصیت و اولین برخورد با دنیا", "اینجا باید خودت باشی، نه نسخه‌ای که دیگران می‌پسندند.", "self"),
        HouseLore("خانه مال و ارزش", "پول، دارایی و عزت نفس", "درآمد تو وقتی بالا می‌رود که ارزش کارت را خودت باور کنی.", "money"),
        HouseLore("خانه ذهن و خویشان", "یادگیری، نوشتن، سفر کوتاه و خواهر و برادر", "نوشتن و یاد گرفتن، بهترین راه آرام شدن ذهن توست.", "mind"),
        HouseLore("خانه ریشه و خانواده", "خانه، ملک، پدر و مادر و امنیت درونی", "تا با گذشته خانوادگی‌ات صلح نکنی، آرامش کامل نمی‌آید.", "home"),
        HouseLore("خانه عشق و آفرینش", "عشق، فرزند، هنر و لذت", "چیزی بساز که فقط مال خودت باشد؛ همین تو را زنده نگه می‌دارد.", "creativity"),
        HouseLore("خانه کار روزمره و سلامت", "شغل روزانه، نظم زندگی و بدن", "عادت‌های کوچک روزانه، سرنوشت تو را می‌سازند.", "work and health"),
        HouseLore("خانه شراکت", "ازدواج، شریک کاری و قراردادها", "در رابطه دنبال کسی باش که تو را کامل‌تر کند، نه کسی که جای تو تصمیم بگیرد.", "partnership"),
        HouseLore("خانه تحول و اسرار", "مال مشترک، ارث، راز و تغییرات عمیق", "از دست دادن‌های این حوزه معمولاً شروع یک تولد تازه است.", "transformation"),
        HouseLore("خانه سفر و باور", "تحصیلات عالی، سفر دور، دین و فلسفه", "هر بار از مرز عادت‌هایت بیرون بروی، یک پله بزرگ می‌شوی.", "beliefs"),
        HouseLore("خانه شغل و جایگاه", "حرفه، شهرت و رابطه با صاحبان قدرت", "اسم و اعتبار تو با ثبات ساخته می‌شود، نه با عجله.", "career"),
        HouseLore("خانه دوستان و آرزو", "جمع‌ها، حامیان و آرزوهای بلند", "آدم‌هایی که دورت هستند، سقف آرزوهایت را تعیین می‌کنند.", "friends"),
        HouseLore("خانه خلوت و ناخودآگاه", "تنهایی، معنویت، خواب و دشمن پنهان", "خلوت برای تو ضعف نیست؛ باتری شارژ شدن توست.", "inner world")
    )

    private val DIGNITY_TABLE: Map<PlanetKey, Dignities> = mapOf(
        PlanetKey.SUN to Dignities(setOf(4), setOf(0), setOf(10), setOf(6)),
        PlanetKey.MOON to Dignities(setOf(3), setOf(1), setOf(9), setOf(7)),
        PlanetKey.MERCURY to Dignities(setOf(2, 5), setOf(5), setOf(8, 11), setOf(11)),
        PlanetKey.VENUS to Dignities(setOf(1, 6), setOf(11), setOf(0, 7), setOf(5)),
        PlanetKey.MARS to Dignities(setOf(0, 7), setOf(9), setOf(1, 6), setOf(3)),
        PlanetKey.JUPITER to Dignities(setOf(8, 11), setOf(3), setOf(2, 5), setOf(9)),
        PlanetKey.SATURN to Dignities(setOf(9, 10), setOf(6), setOf(3, 4), setOf(0)),
        PlanetKey.URANUS to Dignities(setOf(10), emptySet(), setOf(4), emptySet()),
        PlanetKey.NEPTUNE to Dignities(setOf(11), emptySet(), setOf(5), emptySet()),
        PlanetKey.PLUTO to Dignities(setOf(7), emptySet(), setOf(1), emptySet())
    )

    fun signIndex(longitude: Double): Int {
        var value = longitude % 360.0
        if (value < 0.0) value += 360.0
        return (value / 30.0).toInt().coerceIn(0, 11)
    }

    private fun keyOf(planet: PlanetPosition): PlanetKey {
        val symbol = planet.symbol
        val name = planet.nameEn.lowercase()
        return when {
            symbol.contains("☉") || name.contains("sun") -> PlanetKey.SUN
            symbol.contains("☽") || symbol.contains("☾") || name.contains("moon") -> PlanetKey.MOON
            symbol.contains("☿") || name.contains("mercury") -> PlanetKey.MERCURY
            symbol.contains("♀") || name.contains("venus") -> PlanetKey.VENUS
            symbol.contains("♂") || name.contains("mars") -> PlanetKey.MARS
            symbol.contains("♃") || name.contains("jupiter") -> PlanetKey.JUPITER
            symbol.contains("♄") || name.contains("saturn") -> PlanetKey.SATURN
            symbol.contains("♅") || symbol.contains("⛢") || name.contains("uranus") -> PlanetKey.URANUS
            symbol.contains("♆") || name.contains("neptune") -> PlanetKey.NEPTUNE
            symbol.contains("♇") || name.contains("pluto") -> PlanetKey.PLUTO
            symbol.contains("☊") || name.contains("node") -> PlanetKey.NODE
            else -> PlanetKey.OTHER
        }
    }

    private fun dignityOf(key: PlanetKey, signIndex: Int): DignityStatus {
        val table = DIGNITY_TABLE[key] ?: return DignityStatus.NEUTRAL
        return when {
            table.domicile.contains(signIndex) -> DignityStatus.DOMICILE
            table.exaltation.contains(signIndex) -> DignityStatus.EXALTATION
            table.detriment.contains(signIndex) -> DignityStatus.DETRIMENT
            table.fall.contains(signIndex) -> DignityStatus.FALL
            else -> DignityStatus.NEUTRAL
        }
    }

    private fun dignityText(status: DignityStatus, planetName: String, signName: String, isFa: Boolean): String {
        if (!isFa) {
            return when (status) {
                DignityStatus.DOMICILE -> "$planetName is in its own sign: very strong."
                DignityStatus.EXALTATION -> "$planetName is exalted here: noble and effective."
                DignityStatus.DETRIMENT -> "$planetName is in detriment: it works with effort."
                DignityStatus.FALL -> "$planetName is in fall: needs conscious work."
                DignityStatus.NEUTRAL -> "$planetName works normally in $signName."
            }
        }
        return when (status) {
            DignityStatus.DOMICILE ->
                "$planetName در خانه خودش است. این یعنی این نیرو در تو کامل و بدون مانع کار می‌کند و یکی از نقاط قوت اصلی زایچه توست."
            DignityStatus.EXALTATION ->
                "$planetName در برج شرف خود است. این نیرو در تو شریف و بلند عمل می‌کند و معمولاً باعث آبرو و موفقیت در این حوزه می‌شود."
            DignityStatus.DETRIMENT ->
                "$planetName در وبال است. این یعنی این نیرو در تو هست ولی راحت بیرون نمی‌آید و باید با تمرین و آگاهی مدیریتش کنی."
            DignityStatus.FALL ->
                "$planetName در هبوط است. این بخش از وجودت زود زخمی می‌شود و بزرگ‌ترین رشد زندگی تو دقیقاً از همین‌جا شروع می‌شود."
            DignityStatus.NEUTRAL ->
                "$planetName در برج $signName حالت عادی دارد؛ نه خیلی قوی، نه ضعیف، و بیشتر به انتخاب‌های خودت بستگی دارد."
        }
    }

    private fun aspectsOf(planets: List<PlanetPosition>, index: Int): List<PlanetAspectInfo> {
        val result = mutableListOf<PlanetAspectInfo>()
        val base = planets.getOrNull(index) ?: return result

        planets.forEachIndexed { otherIndex, other ->
            if (otherIndex == index) return@forEachIndexed

            var distance = abs(base.longitude - other.longitude) % 360.0
            if (distance > 180.0) distance = 360.0 - distance

            val matched = AspectType.entries
                .map { type -> type to abs(distance - type.angle) }
                .filter { pair -> pair.second <= pair.first.maxOrb }
                .minByOrNull { pair -> pair.second }

            if (matched != null) {
                result.add(PlanetAspectInfo(other, matched.first, matched.second))
            }
        }

        return result.sortedBy { it.orb }
    }

    private fun orbStrength(orb: Double, isFa: Boolean): String = when {
        orb < 2.0 -> if (isFa) "بسیار قوی" else "very strong"
        orb < 4.0 -> if (isFa) "قوی" else "strong"
        orb < 6.0 -> if (isFa) "متوسط" else "moderate"
        else -> if (isFa) "ملایم" else "mild"
    }

    fun buildPlanetReport(res: NatalChartResult, index: Int, isFa: Boolean): PlanetReport {
        val planet = res.planets[index]
        val key = keyOf(planet)
        val lore = PLANETS[key] ?: PLANETS.getValue(PlanetKey.OTHER)
        val si = signIndex(planet.longitude)
        val sign = SIGNS[si]
        val houseIndex = (planet.houseNumber - 1).coerceIn(0, 11)
        val house = HOUSES[houseIndex]
        val dignity = dignityOf(key, si)

        val planetName = if (isFa) planet.nameFa else planet.nameEn
        val signName = if (isFa) planet.zodiacSignFa else planet.zodiacSignEn

        val title = if (isFa) {
            "$planetName در برج $signName"
        } else {
            "$planetName in $signName"
        }

        val subtitle = if (isFa) {
            "${planet.formattedDegree} • خانه ${planet.houseNumber} • ${house.titleFa}"
        } else {
            "${planet.formattedDegree} • House ${planet.houseNumber}"
        }

        val coreText = if (isFa) {
            "$planetName در زایچه نماد ${lore.coreFa} است."
        } else {
            "$planetName stands for ${lore.keywordEn}."
        }

        val signText = if (isFa) {
            "در برج $signName، ${lore.verbFa} ${sign.styleFa}.\n" +
                "نقطه قوت: ${lore.strengthFa} همراه با ${sign.giftFa}.\n" +
                "هشدار: وقتی فشار زیاد شود، ${sign.shadowFa} و ${lore.riskFa} خودش را نشان می‌دهد."
        } else {
            "In $signName your ${lore.keywordEn} works in a ${sign.keywordEn} style. " +
                "Strength: ${sign.keywordEn} focus. Watch out for the shadow side of this sign."
        }

        val houseText = if (isFa) {
            "خانه ${planet.houseNumber}، ${house.titleFa} است: ${house.areaFa}.\n" +
                "حضور $planetName در این خانه یعنی بخش مهمی از انرژی ${lore.coreFa} تو صرف همین حوزه می‌شود.\n" +
                "پیشنهاد: ${house.adviceFa}"
        } else {
            "House ${planet.houseNumber} rules ${house.keywordEn}. " +
                "A big part of your ${lore.keywordEn} is spent in this area of life."
        }

        val retroText = if (planet.isRetrograde) {
            if (isFa) {
                lore.retroFa ?: "این سیاره رجعی است؛ یعنی انرژی‌اش بیشتر به درون تو برمی‌گردد تا به بیرون."
            } else {
                "$planetName is retrograde: its energy turns inward."
            }
        } else {
            null
        }

        val aspects = aspectsOf(res.planets, index)
        val aspectLines = aspects.map { info ->
            val otherName = if (isFa) info.other.nameFa else info.other.nameEn
            if (isFa) {
                "${planet.symbol} ${info.type.glyph} ${info.other.symbol}  " +
                    "${info.type.faName} با $otherName (${orbStrength(info.orb, true)}، خطا ${String.format("%.1f", info.orb)}°)\n" +
                    info.type.faNature
            } else {
                "${planet.symbol} ${info.type.glyph} ${info.other.symbol}  " +
                    "${info.type.enName} with $otherName (${orbStrength(info.orb, false)}, orb ${String.format("%.1f", info.orb)}°)\n" +
                    info.type.enNature
            }
        }

        val dignityLabel = if (isFa) dignity.faName else dignity.enName
        val dignityBody = dignityText(dignity, planetName, signName, isFa)

        val plain = buildString {
            appendLine(title)
            appendLine(subtitle)
            appendLine()
            appendLine(coreText)
            appendLine()
            appendLine(signText)
            appendLine()
            appendLine(houseText)
            appendLine()
            appendLine((if (isFa) "وضعیت: " else "Dignity: ") + dignityLabel)
            appendLine(dignityBody)
            if (retroText != null) {
                appendLine()
                appendLine((if (isFa) "رجعی: " else "Retrograde: ") + retroText)
            }
            if (aspectLines.isNotEmpty()) {
                appendLine()
                appendLine(if (isFa) "--- نظرات این سیاره ---" else "--- Aspects ---")
                aspectLines.forEach {
                    appendLine(it)
                    appendLine()
                }
            }
        }

        return PlanetReport(
            title = title,
            subtitle = subtitle,
            coreText = coreText,
            dignityLabel = dignityLabel,
            dignityText = dignityBody,
            signText = signText,
            houseText = houseText,
            retroText = retroText,
            aspectLines = aspectLines,
            plainText = plain
        )
    }
}
