package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AstroCalendarData
import com.example.engine.AstroCalendarEngine
import com.example.engine.AstroEvent
import com.example.engine.AstroEventType
import com.example.engine.JalaliCalendar
import com.example.engine.TiamnesisCalendar
import com.example.model.PlanetPosition
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.ShareChip
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicBackground
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElementFire
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.CosmicViewModel
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val DAY_MS = 86_400_000L

/**
 * رنگ‌های معنایی (سعد/نحس/هشدار) در حالت روشن تیره‌تر می‌شوند
 * تا روی پس‌زمینه روشن هم خوانا بمانند.
 */
@Composable
private fun adaptiveAccent(color: Color): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    if (isDark) return color
    return when (color) {
        HighFrequencySadGreen -> Color(0xFF047857)
        LowFrequencyNahsRed -> Color(0xFFDC2626)
        NeutralMotaadelAmber -> Color(0xFFB45309)
        ElementFire -> Color(0xFFC2410C)
        else -> color
    }
}

@Composable
fun AstroCalendarScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val refreshKey by viewModel.globalRefreshTrigger.collectAsState()

    var useOnline by rememberSaveable { mutableStateOf(true) }

    // تاریخ هدف: صفر یعنی همین حالا
    var targetMillis by rememberSaveable { mutableStateOf(0L) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showScience by rememberSaveable { mutableStateOf(false) }

    var data by remember { mutableStateOf<AstroCalendarData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var lastRefreshKey by remember { mutableStateOf(refreshKey) }

    LaunchedEffect(refreshKey, useOnline, targetMillis) {
        isLoading = true
        errorText = null

        val forceRefresh = refreshKey != lastRefreshKey
        lastRefreshKey = refreshKey

        val moment = if (targetMillis == 0L) System.currentTimeMillis() else targetMillis

        val outcome = runCatching {
            AstroCalendarEngine.build(
                nowMillis = moment,
                days = 40,
                preferOnline = useOnline,
                forceRefresh = forceRefresh
            )
        }

        outcome
            .onSuccess {
                data = it
                isLoading = false
            }
            .onFailure {
                errorText = if (isFa) {
                    "محاسبه انجام نشد. دکمه بروزرسانی بالای صفحه را بزنید."
                } else {
                    "Calculation failed. Tap refresh at the top."
                }
                isLoading = false
            }
    }

    val snapshot = data

    if (isLoading || snapshot == null) {
        LoadingView(
            modifier = modifier,
            isFa = isFa,
            useOnline = useOnline,
            errorText = errorText
        )
        return
    }

    val isToday = targetMillis == 0L
    val moment = snapshot.sky.nowMillis

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackground(modifier = Modifier.matchParentSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("astro_calendar_screen"),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        // ۱) قهرمان صفحه: ماه زنده
        item {
            AnimatedEntrance {
            MoonHeroCard(
                isFa = isFa,
                illumination = snapshot.sky.phase.illuminationPercent,
                elongation = snapshot.sky.phase.elongation,
                phaseName = if (isFa) snapshot.sky.phase.nameFa else snapshot.sky.phase.nameEn,
                ageDays = snapshot.sky.phase.ageDays,
                moonSignFa = snapshot.sky.moon.zodiacSignFa,
                moonSignEn = snapshot.sky.moon.zodiacSignEn,
                moonSymbol = snapshot.sky.moon.zodiacSymbol,
                momentMillis = moment,
                isToday = isToday
            )
            }
        }

        // ۲) جمله وضعیت، به زبان آدمیزاد
        item {
            AnimatedEntrance(delayMillis = 70) {
            LiveStatusCard(
                isFa = isFa,
                data = snapshot,
                momentMillis = moment,
                isToday = isToday
            )
            }
        }

        // ۳) شمارش معکوس رویدادهای مهم
        item {
            AnimatedEntrance(delayMillis = 140) {
            CountdownStrip(
                isFa = isFa,
                data = snapshot,
                momentMillis = moment
            )
            }
        }

        // ۴) برو به تاریخ
        item {
            AnimatedEntrance(delayMillis = 210) {
            DateJumpCard(
                isFa = isFa,
                isOpen = showDatePicker,
                isToday = isToday,
                momentMillis = moment,
                onToggle = { showDatePicker = !showDatePicker },
                onPick = { millis ->
                    targetMillis = millis
                    showDatePicker = false
                },
                onReset = {
                    targetMillis = 0L
                    showDatePicker = false
                }
            )
            }
        }

        // ۵) انرژی روز (تیامنسیس)
        item {
            AnimatedEntrance(delayMillis = 280) {
                DayEnergyCard(isFa = isFa, momentMillis = moment)
            }
        }

        // ۶) هشدار آفلاین
        if (snapshot.warningFa != null) {
            item {
                WarningBanner(text = if (isFa) snapshot.warningFa else snapshot.warningEn.orEmpty())
            }
        }

        // ۷) رویدادهای پیش رو، گروه‌بندی‌شده بر اساس روز
        item {
            SectionTitle(
                text = if (isFa) "چه اتفاقی در راه است" else "What is coming",
                icon = Icons.Default.CalendarMonth
            )
        }

        val grouped = snapshot.events
            .filter { it.millis >= moment && it.millis <= moment + 30 * DAY_MS }
            .groupBy { dayKeyOf(it.millis) }
            .toList()
            .sortedBy { it.second.firstOrNull()?.millis ?: 0L }

        if (grouped.isEmpty()) {
            item {
                EmptyEventsCard(isFa = isFa)
            }
        }

        grouped.forEach { (_, dayEvents) ->
            val dayMillis = dayEvents.first().millis

            item {
                DayHeader(isFa = isFa, dayMillis = dayMillis, baseMillis = moment)
            }

            items(dayEvents.size) { index ->
                AnimatedEntrance(delayMillis = (index * 45).coerceAtMost(315)) {
                    EventCard(event = dayEvents[index], isFa = isFa)
                }
            }
        }

        // ۸) بخش فنی، جمع‌شده
        item {
            Spacer(modifier = Modifier.height(4.dp))

            ScienceToggle(
                isFa = isFa,
                isOpen = showScience,
                onToggle = { showScience = !showScience }
            )
        }

        if (showScience) {
            item {
                DataSourceCard(
                    isFa = isFa,
                    useOnline = useOnline,
                    isOnline = snapshot.isOnline,
                    onToggle = { useOnline = it }
                )
            }

            item {
                MoonDetailCard(
                    isFa = isFa,
                    moon = snapshot.sky.moon,
                    siderealSign = snapshot.sky.siderealMoonSymbol + " " +
                        (if (isFa) snapshot.sky.siderealMoonSignFa else snapshot.sky.siderealMoonSignEn),
                    mansionNumber = snapshot.sky.mansionIndex + 1,
                    mansionName = if (isFa) snapshot.sky.mansionNameFa else snapshot.sky.mansionNameEn,
                    ageDays = snapshot.sky.phase.ageDays,
                    signEndMillis = snapshot.sky.moonSignEndMillis
                )
            }

            item {
                PlanetsCard(isFa = isFa, planets = snapshot.sky.planets)
            }

            item {
                RetrogradeCard(isFa = isFa, retrogrades = snapshot.sky.retrogrades)
            }

            item {
                SourceNote(isFa = isFa, isOnline = snapshot.isOnline)
            }
            }
        }
    }
}

// ======================================================================
//  ۱) کارت ماه زنده
// ======================================================================

@Composable
private fun MoonHeroCard(
    isFa: Boolean,
    illumination: Int,
    elongation: Double,
    phaseName: String,
    ageDays: Double,
    moonSignFa: String,
    moonSignEn: String,
    moonSymbol: String,
    momentMillis: Long,
    isToday: Boolean
) {
    val transition = rememberInfiniteTransition(label = "moon")

    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    val glow by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val drift by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    val palette = LocalCosmicPalette.current

    val stars = remember {
        val random = Random(20261210)
        List(90) {
            Triple(
                random.nextFloat(),
                random.nextFloat(),
                0.5f + random.nextFloat() * 1.9f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    // آسمان ماه همیشه شب است؛ در حالت تیره از پالت تم رنگ می‌گیرد
                    if (palette.dark) {
                        palette.backgroundGradient + palette.nebulaColors[0]
                    } else {
                        listOf(
                            Color(0xFF05030E),
                            Color(0xFF170F38),
                            Color(0xFF2A1650),
                            Color(0xFF101E42)
                        )
                    }
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    palette.borderGradient.map { it.copy(alpha = 0.5f) }
                ),
                RoundedCornerShape(26.dp)
            )
            .testTag("moon_hero")
    ) {
        // آسمان پرستاره
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEachIndexed { index, star ->
                val phaseShift = (index % 7) / 7f
                val pulse = 0.35f + 0.65f * abs(sin((twinkle + phaseShift) * Math.PI).toFloat())

                drawCircle(
                    color = Color.White.copy(alpha = 0.10f + 0.55f * pulse),
                    radius = star.third,
                    center = Offset(star.first * size.width, star.second * size.height * 0.92f)
                )
            }

            // چند ستاره درشت‌تر با هاله
            for (i in 0 until 7) {
                val x = ((i * 137) % 100) / 100f
                val y = ((i * 61) % 100) / 100f
                drawCircle(
                    color = palette.tertiary.copy(alpha = 0.12f),
                    radius = 7f,
                    center = Offset(x * size.width, y * size.height * 0.75f)
                )
            }
        }

        // ماه
        Floaty(
            amplitude = 6f,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 46.dp)
        ) {
        Box(
            modifier = Modifier.size(186.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f * 0.74f
                val center = Offset(size.width / 2f, size.height / 2f + drift)

                // هاله نرم
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFBFD4FF).copy(alpha = 0.26f * glow * (illumination / 100f).coerceAtLeast(0.18f)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 2.25f
                    ),
                    radius = radius * 2.25f,
                    center = center
                )

                // قرص تاریک ماه (زمین‌تاب)
                drawCircle(
                    color = Color(0xFF1A1830),
                    radius = radius,
                    center = center
                )

                drawCircle(
                    color = Color(0xFF2B2A47).copy(alpha = 0.7f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.2f)
                )

                // بخش روشن ماه با برش هندسی دقیق فاز
                val litPath = buildMoonPath(center, radius, elongation)

                clipPath(litPath) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFFDF3),
                                Color(0xFFF3EEDC),
                                Color(0xFFD9D2BE)
                            ),
                            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.3f),
                            radius = radius * 1.9f
                        ),
                        radius = radius,
                        center = center
                    )

                    // دهانه‌های ماه
                    val craters = listOf(
                        Triple(-0.34f, -0.30f, 0.19f),
                        Triple(0.22f, -0.42f, 0.11f),
                        Triple(0.38f, 0.16f, 0.15f),
                        Triple(-0.14f, 0.40f, 0.13f),
                        Triple(-0.52f, 0.18f, 0.09f),
                        Triple(0.06f, 0.02f, 0.08f),
                        Triple(-0.06f, -0.58f, 0.07f),
                        Triple(0.50f, -0.12f, 0.06f)
                    )

                    craters.forEach { (dx, dy, cr) ->
                        val craterCenter = Offset(
                            center.x + dx * radius,
                            center.y + dy * radius
                        )

                        drawCircle(
                            color = Color(0xFFBDB49C).copy(alpha = 0.55f),
                            radius = radius * cr,
                            center = craterCenter
                        )

                        drawCircle(
                            color = Color(0xFFFFFBEE).copy(alpha = 0.35f),
                            radius = radius * cr * 0.78f,
                            center = Offset(
                                craterCenter.x - radius * cr * 0.18f,
                                craterCenter.y - radius * cr * 0.18f
                            )
                        )
                    }

                    // دریاهای تیره ماه
                    drawCircle(
                        color = Color(0xFFA9A08A).copy(alpha = 0.30f),
                        radius = radius * 0.30f,
                        center = Offset(center.x - radius * 0.26f, center.y - radius * 0.14f)
                    )

                    drawCircle(
                        color = Color(0xFFA9A08A).copy(alpha = 0.22f),
                        radius = radius * 0.22f,
                        center = Offset(center.x + radius * 0.30f, center.y + radius * 0.34f)
                    )
                }

                // حلقه درصد روشنایی
                val ringRadius = radius * 1.34f

                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 4f)
                )

                drawArc(
                    color = palette.primary.copy(alpha = 0.9f),
                    startAngle = -90f,
                    sweepAngle = 360f * (illumination / 100f),
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2, ringRadius * 2),
                    style = Stroke(width = 4f)
                )
            }
        }
        }

        // درصد روشنایی با شمارش نرم
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedCountText(
                value = illumination,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                format = { value ->
                    if (isFa) localNumber(value.toString(), true) + "٪"
                    else "$value%"
                }
            )
            Text(
                text = if (isFa) "روشن" else "lit",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 10.sp
            )
        }

        // نوشته‌های روی کارت
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(18.dp)
        ) {
            Text(
                text = if (isToday) {
                    if (isFa) "آسمان امشب" else "Tonight's sky"
                } else {
                    if (isFa) "آسمان این تاریخ" else "Sky on this date"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp
            )

            Text(
                text = formatDateOnly(momentMillis, isFa),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = phaseName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isFa) {
                    localNumber("${illumination}", true) + "٪ روشن  •  " +
                        localNumber(String.format(Locale.US, "%.1f", ageDays), true) +
                        " روز از ماه نو  •  " + moonSymbol + " " + moonSignFa
                } else {
                    "$illumination% lit  •  " +
                        String.format(Locale.US, "%.1f", ageDays) +
                        " days old  •  $moonSymbol $moonSignEn"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * ساخت شکل هندسی بخش روشن ماه.
 * elongation صفر یعنی ماه نو، ۱۸۰ یعنی بدر.
 */
private fun buildMoonPath(center: Offset, radius: Float, elongation: Double): Path {
    val angle = ((elongation % 360.0) + 360.0) % 360.0
    val waxing = angle <= 180.0

    // نسبت عرض بیضی پایانه: صفر یعنی نیم‌ماه کامل
    val terminator = cos(Math.toRadians(angle)).toFloat()

    val full = Path().apply {
        addOval(
            Rect(
                center.x - radius,
                center.y - radius,
                center.x + radius,
                center.y + radius
            )
        )
    }

    // نیمه روشن پایه
    val half = Path().apply {
        if (waxing) {
            addRect(
                Rect(center.x, center.y - radius, center.x + radius, center.y + radius)
            )
        } else {
            addRect(
                Rect(center.x - radius, center.y - radius, center.x, center.y + radius)
            )
        }
    }

    val baseHalf = Path().apply {
        op(full, half, PathOperation.Intersect)
    }

    val ellipse = Path().apply {
        addOval(
            Rect(
                center.x - radius * abs(terminator),
                center.y - radius,
                center.x + radius * abs(terminator),
                center.y + radius
            )
        )
    }

    // اگر روشنایی کمتر از نیم است، بیضی از نیمه کم می‌شود؛ وگرنه اضافه می‌شود
    val subtract = (waxing && angle < 90.0) || (!waxing && angle > 270.0)

    return Path().apply {
        if (subtract) {
            op(baseHalf, ellipse, PathOperation.Difference)
        } else {
            op(baseHalf, ellipse, PathOperation.Union)
        }
    }
}

// ======================================================================
//  ۲) وضعیت زنده به زبان ساده
// ======================================================================

@Composable
private fun LiveStatusCard(
    isFa: Boolean,
    data: AstroCalendarData,
    momentMillis: Long,
    isToday: Boolean
) {
    val sky = data.sky

    val headline: String
    val body: String
    val color: Color

    if (sky.isMoonInScorpio) {
        color = adaptiveAccent(LowFrequencyNahsRed)

        headline = if (isFa) "الان قمر در عقرب هستیم ♏" else "Moon is in Scorpio now ♏"

        body = if (isFa) {
            val end = sky.scorpioEndMillis
            if (end != null) {
                "تا " + formatDateTime(end, true) + " ادامه دارد، یعنی " +
                    humanGap(end - momentMillis, true) + " دیگر. " +
                    "در این بازه سنت قدیم می‌گوید کار مهم تازه شروع نکن."
            } else {
                "در سنت قدیم این بازه برای شروع کار مهم مناسب دانسته نمی‌شود."
            }
        } else {
            "Traditionally this is not a good window to start something important."
        }
    } else {
        color = adaptiveAccent(HighFrequencySadGreen)

        val nextPhase = nextEventOf(
            data,
            momentMillis,
            setOf(
                AstroEventType.NEW_MOON,
                AstroEventType.FIRST_QUARTER,
                AstroEventType.FULL_MOON,
                AstroEventType.LAST_QUARTER
            )
        )

        headline = if (isFa) {
            "آسمان در وضعیت عادی است"
        } else {
            "The sky is in a normal state"
        }

        body = if (isFa) {
            val parts = ArrayList<String>()

            parts.add("ماه الان ${sky.phase.nameFa} است و ${localNumber(sky.phase.illuminationPercent.toString(), true)} درصد آن روشن است.")

            if (nextPhase != null) {
                parts.add(
                    humanGap(nextPhase.millis - momentMillis, true) +
                        " دیگر «${nextPhase.titleFa}» داریم."
                )
            }

            val scorpio = sky.nextScorpioStartMillis
            if (scorpio != null) {
                parts.add(
                    humanGap(scorpio - momentMillis, true) + " دیگر قمر در عقرب شروع می‌شود."
                )
            }

            parts.joinToString(" ")
        } else {
            "The Moon is ${sky.phase.nameEn} and ${sky.phase.illuminationPercent}% lit."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.05f))
                )
            )
            .border(1.2.dp, color.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("live_status_card")
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (sky.isMoonInScorpio) Icons.Default.Warning else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 21.sp
            )

            if (!isToday) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isFa) {
                        "این وضعیت مربوط به تاریخ انتخابی توست، نه امروز."
                    } else {
                        "This refers to your selected date, not today."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ======================================================================
//  ۳) شمارش معکوس
// ======================================================================

@Composable
private fun CountdownStrip(
    isFa: Boolean,
    data: AstroCalendarData,
    momentMillis: Long
) {
    val palette = LocalCosmicPalette.current
    val items = ArrayList<Triple<String, String, Color>>()

    val newMoon = nextEventOf(data, momentMillis, setOf(AstroEventType.NEW_MOON))
    val fullMoon = nextEventOf(data, momentMillis, setOf(AstroEventType.FULL_MOON))
    val scorpio = data.sky.nextScorpioStartMillis
    val signChange = data.sky.moonSignEndMillis

    newMoon?.let {
        items.add(
            Triple(
                if (isFa) "☾  ماه نو" else "☾  New Moon",
                humanGap(it.millis - momentMillis, isFa),
                palette.secondary
            )
        )
    }

    fullMoon?.let {
        items.add(
            Triple(
                if (isFa) "○  ماه کامل" else "○  Full Moon",
                humanGap(it.millis - momentMillis, isFa),
                palette.primary
            )
        )
    }

    if (scorpio != null) {
        items.add(
            Triple(
                if (isFa) "♏  قمر در عقرب" else "♏  Moon in Scorpio",
                humanGap(scorpio - momentMillis, isFa),
                adaptiveAccent(LowFrequencyNahsRed)
            )
        )
    } else if (data.sky.scorpioEndMillis != null) {
        items.add(
            Triple(
                if (isFa) "♏  پایان قمر در عقرب" else "♏  Scorpio ends",
                humanGap(data.sky.scorpioEndMillis!! - momentMillis, isFa),
                adaptiveAccent(HighFrequencySadGreen)
            )
        )
    }

    if (signChange != null) {
        items.add(
            Triple(
                if (isFa) "☽  تغییر برج ماه" else "☽  Moon changes sign",
                humanGap(signChange - momentMillis, isFa),
                palette.tertiary
            )
        )
    }

    if (items.isEmpty()) return

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("countdown_strip"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (isFa) "شمارش معکوس" else "Countdown",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            items.forEachIndexed { index, item ->
                if (index > 0) Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.first,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(item.third.copy(alpha = 0.16f))
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = item.second,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = item.third,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// ======================================================================
//  ۴) برو به تاریخ
// ======================================================================

@Composable
private fun DateJumpCard(
    isFa: Boolean,
    isOpen: Boolean,
    isToday: Boolean,
    momentMillis: Long,
    onToggle: () -> Unit,
    onPick: (Long) -> Unit,
    onReset: () -> Unit
) {
    val calendar = remember(momentMillis) {
        Calendar.getInstance().apply { timeInMillis = momentMillis }
    }

    val gy = calendar.get(Calendar.YEAR)
    val gm = calendar.get(Calendar.MONTH) + 1
    val gd = calendar.get(Calendar.DAY_OF_MONTH)
    val jalali = remember(momentMillis) { JalaliCalendar.toJalali(gy, gm, gd) }

    var isJalaliMode by rememberSaveable { mutableStateOf(isFa) }
    var yearText by remember(momentMillis, isJalaliMode) {
        mutableStateOf(if (isJalaliMode) jalali.first.toString() else gy.toString())
    }
    var monthText by remember(momentMillis, isJalaliMode) {
        mutableStateOf(if (isJalaliMode) jalali.second.toString() else gm.toString())
    }
    var dayText by remember(momentMillis, isJalaliMode) {
        mutableStateOf(if (isJalaliMode) jalali.third.toString() else gd.toString())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("date_jump_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (isFa) "رفتن به یک تاریخ دلخواه" else "Jump to a date",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Icon(
                    imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (!isToday) {
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFa) {
                            "در حال دیدن: " + formatDateOnly(momentMillis, true)
                        } else {
                            "Viewing: " + formatDateOnly(momentMillis, false)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 11.sp
                    )

                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("back_to_today")
                    ) {
                        Text(
                            text = if (isFa) "برگشت به امروز" else "Back to today",
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (isOpen) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isJalaliMode = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isJalaliMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(
                            text = if (isFa) "شمسی" else "Jalali",
                            fontSize = 12.sp,
                            fontWeight = if (isJalaliMode) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = { isJalaliMode = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (!isJalaliMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(
                            text = if (isFa) "میلادی" else "Gregorian",
                            fontSize = 12.sp,
                            fontWeight = if (!isJalaliMode) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it },
                        label = { Text(if (isFa) "سال" else "Year", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.3f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = it },
                        label = { Text(if (isFa) "ماه" else "Month", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it },
                        label = { Text(if (isFa) "روز" else "Day", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = adaptiveAccent(LowFrequencyNahsRed),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                GradientButton(
                    text = if (isFa) "برو به این تاریخ" else "Go to this date",
                    icon = Icons.Default.Today,
                    onClick = {
                        val y = normalizeDigits(yearText).toIntOrNull()
                        val m = normalizeDigits(monthText).toIntOrNull()
                        val d = normalizeDigits(dayText).toIntOrNull()

                        if (y == null || m == null || d == null) {
                            errorMessage = if (isFa) "عددها را کامل وارد کن" else "Please fill all fields"
                            return@GradientButton
                        }

                        val target: Triple<Int, Int, Int>? = if (isJalaliMode) {
                            if (JalaliCalendar.isValidJalali(y, m, d)) {
                                JalaliCalendar.toGregorian(y, m, d)
                            } else {
                                null
                            }
                        } else {
                            val leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0
                            val maxDay = when (m) {
                                1, 3, 5, 7, 8, 10, 12 -> 31
                                4, 6, 9, 11 -> 30
                                2 -> if (leap) 29 else 28
                                else -> 0
                            }
                            if (y in 1900..2100 && d in 1..maxDay) {
                                Triple(y, m, d)
                            } else {
                                null
                            }
                        }

                        if (target == null) {
                            errorMessage = if (isFa) "این تاریخ معتبر نیست" else "Invalid date"
                            return@GradientButton
                        }

                        val picked = Calendar.getInstance()
                        picked.set(target.first, target.second - 1, target.third, 12, 0, 0)
                        picked.set(Calendar.MILLISECOND, 0)

                        errorMessage = null
                        onPick(picked.timeInMillis)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("go_to_date_button")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isFa) {
                        "ساعت ۱۲ ظهر همان روز حساب می‌شود. بازه مجاز شمسی ۱۲۰۰ تا ۱۵۰۰ و میلادی ۱۹۰۰ تا ۲۱۰۰ است."
                    } else {
                        "Noon of that day is used. Jalali 1200-1500, Gregorian 1900-2100."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ======================================================================
//  ۵) انرژی روز
// ======================================================================

@Composable
private fun DayEnergyCard(isFa: Boolean, momentMillis: Long) {
    val calendar = remember(momentMillis) {
        Calendar.getInstance().apply { timeInMillis = momentMillis }
    }

    val info = remember(momentMillis, isFa) {
        TiamnesisCalendar.getInfoForGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
            isFa
        )
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("day_energy_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isFa) "انرژی این روز" else "Energy of this day",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            InfoLine(
                label = if (isFa) "روز هفته" else "Weekday",
                value = info.dayOfWeekName,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "خدایان روز" else "Gods of the day",
                value = info.dailyEntity,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "ماه شمسی" else "Solar month",
                value = info.monthName,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "خدای ماه" else "God of the month",
                value = info.monthlyEntity.god + "  (" + info.monthlyEntity.planet + ")",
                color = adaptiveAccent(ElementFire)
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "انرژی ماه" else "Monthly energy",
                value = info.monthlyEntity.energy,
                color = adaptiveAccent(HighFrequencySadGreen)
            )

            Spacer(modifier = Modifier.height(12.dp))

            ShareChip(
                isFa = isFa,
                shareText = if (isFa) {
                    "انرژی این روز\n" +
                        "روز هفته: ${info.dayOfWeekName}\n" +
                        "خدایان روز: ${info.dailyEntity}\n" +
                        "ماه شمسی: ${info.monthName}\n" +
                        "خدای ماه: ${info.monthlyEntity.god} (${info.monthlyEntity.planet})\n" +
                        "انرژی ماه: ${info.monthlyEntity.energy}"
                } else {
                    "Energy of this day\n" +
                        "Weekday: ${info.dayOfWeekName}\n" +
                        "Gods of the day: ${info.dailyEntity}\n" +
                        "Solar month: ${info.monthName}\n" +
                        "God of the month: ${info.monthlyEntity.god} (${info.monthlyEntity.planet})\n" +
                        "Monthly energy: ${info.monthlyEntity.energy}"
                }
            )
        }
    }
}

// ======================================================================
//  ۶) رویدادها
// ======================================================================

@Composable
private fun DayHeader(isFa: Boolean, dayMillis: Long, baseMillis: Long) {
    val dayGap = ((startOfDay(dayMillis) - startOfDay(baseMillis)) / DAY_MS).toInt()

    val label = when {
        dayGap <= 0 -> if (isFa) "همین امروز" else "Today"
        dayGap == 1 -> if (isFa) "فردا" else "Tomorrow"
        else -> if (isFa) {
            localNumber(dayGap.toString(), true) + " روز دیگر"
        } else {
            "In $dayGap days"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp
            )
        }

        Spacer(modifier = Modifier.width(9.dp))

        Text(
            text = formatDateOnly(dayMillis, isFa),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun EventCard(event: AstroEvent, isFa: Boolean) {
    val color = when (event.type) {
        AstroEventType.MOON_SCORPIO_START -> adaptiveAccent(LowFrequencyNahsRed)
        AstroEventType.MOON_SCORPIO_END -> adaptiveAccent(HighFrequencySadGreen)
        AstroEventType.FULL_MOON -> MaterialTheme.colorScheme.primary
        AstroEventType.NEW_MOON -> MaterialTheme.colorScheme.secondary
        AstroEventType.FIRST_QUARTER,
        AstroEventType.LAST_QUARTER -> MaterialTheme.colorScheme.tertiary
        AstroEventType.RETRO_START -> adaptiveAccent(NeutralMotaadelAmber)
        AstroEventType.RETRO_END -> adaptiveAccent(HighFrequencySadGreen)
        AstroEventType.PLANET_SIGN -> adaptiveAccent(ElementFire)
        AstroEventType.MOON_SIGN -> MaterialTheme.colorScheme.primary
    }

    val isBig = event.type == AstroEventType.FULL_MOON ||
        event.type == AstroEventType.NEW_MOON ||
        event.type == AstroEventType.MOON_SCORPIO_START

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isBig) {
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.04f))
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        )
                    )
                }
            )
            .border(
                if (isBig) 1.2.dp else 1.dp,
                color.copy(alpha = if (isBig) 0.5f else 0.22f),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            GlyphBadge(
                glyph = event.symbol,
                color = color,
                size = if (isBig) 50.dp else 44.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isFa) event.titleFa else event.titleEn,
                    style = if (isBig) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.bodyMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = color
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = if (isFa) event.detailFa else event.detailEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = (if (isFa) "ساعت " else "at ") +
                        formatTimeOnly(event.millis, isFa) +
                        if (event.isApproximate) {
                            if (isFa) "  (تقریبی)" else "  (approx.)"
                        } else {
                            ""
                        },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EmptyEventsCard(isFa: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isFa) {
                "در ۳۰ روز آینده رویداد مهمی ثبت نشد."
            } else {
                "No notable events in the next 30 days."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ======================================================================
//  ۷) بخش فنی
// ======================================================================

@Composable
private fun ScienceToggle(isFa: Boolean, isOpen: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("science_toggle"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )

            Spacer(modifier = Modifier.width(9.dp))

            Text(
                text = if (isFa) "جزئیات فنی و علمی" else "Technical details",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Icon(
            imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun DataSourceCard(
    isFa: Boolean,
    useOnline: Boolean,
    isOnline: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val color = if (isOnline) adaptiveAccent(HighFrequencySadGreen) else adaptiveAccent(NeutralMotaadelAmber)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("data_source_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Default.Cloud else Icons.Default.CloudOff,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isFa) "داده آنلاین دقیق (ناسا)" else "Precise online data (NASA)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (isOnline) {
                        if (isFa) "منبع فعلی: NASA JPL Horizons + USNO" else "Current source: NASA JPL Horizons + USNO"
                    } else {
                        if (isFa) "منبع فعلی: محاسبه داخلی برنامه" else "Current source: internal calculation"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = color
                )
            }

            Switch(
                checked = useOnline,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("online_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun MoonDetailCard(
    isFa: Boolean,
    moon: PlanetPosition,
    siderealSign: String,
    mansionNumber: Int,
    mansionName: String,
    ageDays: Double,
    signEndMillis: Long?
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("moon_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isFa) "جزئیات ماه" else "Moon details",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(10.dp))

            InfoLine(
                label = if (isFa) "برج ماه (متحرک)" else "Moon sign (tropical)",
                value = "${moon.zodiacSymbol} " +
                    (if (isFa) moon.zodiacSignFa else moon.zodiacSignEn) +
                    "  " + AstroCalendarEngine.formatDegree(moon.longitude),
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "برج ماه (صورت فلکی)" else "Moon sign (sidereal)",
                value = siderealSign,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "منزل قمر" else "Lunar mansion",
                value = if (isFa) {
                    "منزل ${localNumber(mansionNumber.toString(), true)}: $mansionName"
                } else {
                    "Mansion $mansionNumber: $mansionName"
                },
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "سن ماه" else "Moon age",
                value = if (isFa) {
                    localNumber(String.format(Locale.US, "%.1f", ageDays), true) + " روز"
                } else {
                    String.format(Locale.US, "%.1f", ageDays) + " days"
                },
                color = adaptiveAccent(ElementFire)
            )

            if (signEndMillis != null) {
                Spacer(modifier = Modifier.height(6.dp))

                InfoLine(
                    label = if (isFa) "خروج از این برج" else "Leaves this sign",
                    value = formatDateTime(signEndMillis, isFa),
                    color = adaptiveAccent(HighFrequencySadGreen)
                )
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun PlanetsCard(isFa: Boolean, planets: List<PlanetPosition>) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_planets_card"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isFa) "موقعیت کواکب در این لحظه" else "Planetary positions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(10.dp))

            planets.forEach { planet ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = planet.symbol,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = if (isFa) planet.nameFa else planet.nameEn,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (planet.isRetrograde) {
                            Spacer(modifier = Modifier.width(6.dp))

                            Text(
                                text = "℞",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Text(
                        text = AstroCalendarEngine.formatDegree(planet.longitude) +
                            " " + planet.zodiacSymbol + " " +
                            (if (isFa) planet.zodiacSignFa else planet.zodiacSignEn),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun RetrogradeCard(isFa: Boolean, retrogrades: List<PlanetPosition>) {
    val color = if (retrogrades.isEmpty()) adaptiveAccent(HighFrequencySadGreen) else adaptiveAccent(NeutralMotaadelAmber)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = if (isFa) "سیارات رجعی ℞" else "Retrograde planets ℞",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (retrogrades.isEmpty()) {
                    if (isFa) "هیچ سیاره‌ای رجعی نیست." else "No planet is retrograde."
                } else {
                    retrogrades.joinToString(if (isFa) "، " else ", ") { planet ->
                        (if (isFa) planet.nameFa else planet.nameEn) + " (" + planet.zodiacSymbol + ")"
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (isFa) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "رجعی یعنی آن سیاره از روی زمین به‌نظر عقب‌گرد می‌کند. در واقع عقب نمی‌رود، فقط از دید ما این‌طور دیده می‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SourceNote(isFa: Boolean, isOnline: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp)
    ) {
        Text(
            text = if (isOnline) {
                if (isFa) {
                    "موقعیت اجرام از NASA JPL Horizons (افمریس DE441) و لحظه فازهای ماه از USNO گرفته شده است. " +
                        "برج‌ها بر مبنای منطقةالبروج متحرک و برج صورت فلکی با آیانامشای لاهیری است. " +
                        "ساعت‌ها بر اساس منطقه زمانی همین گوشی هستند."
                } else {
                    "Positions from NASA JPL Horizons (DE441) and lunar phase times from USNO. " +
                        "Times use this phone's time zone."
                }
            } else {
                if (isFa) {
                    "این نتایج با موتور داخلی برنامه محاسبه شده‌اند. برای دقت بیشتر کلید داده آنلاین را روشن کن و اینترنت را وصل نما."
                } else {
                    "Computed by the internal engine. Turn the online switch on for higher precision."
                }
            },
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WarningBanner(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(adaptiveAccent(NeutralMotaadelAmber).copy(alpha = 0.12f))
            .border(1.dp, adaptiveAccent(NeutralMotaadelAmber).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = adaptiveAccent(NeutralMotaadelAmber),
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SectionTitle(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    SectionHeader(
        title = text,
        icon = icon,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun LoadingView(
    modifier: Modifier,
    isFa: Boolean,
    useOnline: Boolean,
    errorText: String?
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CosmicBackground(modifier = Modifier.matchParentSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (errorText == null) {
                GlyphBadge(
                    glyph = "☽",
                    color = MaterialTheme.colorScheme.primary,
                    size = 64.dp
                )

                Spacer(modifier = Modifier.height(16.dp))
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (useOnline) {
                        if (isFa) "در حال گرفتن موقعیت دقیق ماه و سیارات..." else "Fetching precise data..."
                    } else {
                        if (isFa) "در حال محاسبه آسمان..." else "Calculating the sky..."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            } else {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = adaptiveAccent(LowFrequencyNahsRed),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    }
}

// ======================================================================
//  ابزارها
// ======================================================================

private fun nextEventOf(
    data: AstroCalendarData,
    fromMillis: Long,
    types: Set<AstroEventType>
): AstroEvent? {
    return data.events.firstOrNull { it.millis > fromMillis && it.type in types }
}

private fun startOfDay(millis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

private fun dayKeyOf(millis: Long): Long = startOfDay(millis)

/** فاصله زمانی به زبان آدمیزاد */
private fun humanGap(deltaMillis: Long, isFa: Boolean): String {
    val delta = abs(deltaMillis)
    val hours = (delta / 3_600_000L).toInt()
    val days = hours / 24
    val restHours = hours % 24

    if (!isFa) {
        return when {
            hours < 1 -> "in minutes"
            days == 0 -> "$hours h"
            days == 1 && restHours == 0 -> "1 day"
            days < 1 -> "$hours h"
            restHours == 0 -> "$days days"
            else -> "$days d $restHours h"
        }
    }

    return when {
        hours < 1 -> "کمتر از یک ساعت"
        days == 0 -> localNumber(hours.toString(), true) + " ساعت"
        days == 1 && restHours == 0 -> "۱ روز"
        restHours == 0 -> localNumber(days.toString(), true) + " روز"
        else -> localNumber(days.toString(), true) + " روز و " +
            localNumber(restHours.toString(), true) + " ساعت"
    }
}

private fun normalizeDigits(input: String): String {
    val builder = StringBuilder()
    for (character in input) {
        when (character) {
            in '\u06F0'..'\u06F9' -> builder.append('0' + (character - '\u06F0'))
            in '\u0660'..'\u0669' -> builder.append('0' + (character - '\u0660'))
            else -> builder.append(character)
        }
    }
    return builder.toString().trim()
}

private fun localNumber(input: String, isFa: Boolean): String {
    if (!isFa) return input

    val builder = StringBuilder()
    for (character in input) {
        if (character in '0'..'9') {
            builder.append('\u06F0' + (character - '0'))
        } else {
            builder.append(character)
        }
    }
    return builder.toString()
}

private fun twoDigits(value: Int): String {
    return String.format(Locale.US, "%02d", value)
}

private fun persianWeekday(dayOfWeek: Int): String {
    return when (dayOfWeek) {
        Calendar.SATURDAY -> "شنبه"
        Calendar.SUNDAY -> "یکشنبه"
        Calendar.MONDAY -> "دوشنبه"
        Calendar.TUESDAY -> "سه‌شنبه"
        Calendar.WEDNESDAY -> "چهارشنبه"
        Calendar.THURSDAY -> "پنجشنبه"
        else -> "جمعه"
    }
}

private fun formatDateOnly(millis: Long, isFa: Boolean): String {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis

    val gy = calendar.get(Calendar.YEAR)
    val gm = calendar.get(Calendar.MONTH) + 1
    val gd = calendar.get(Calendar.DAY_OF_MONTH)

    return if (isFa) {
        val jalali = JalaliCalendar.toJalali(gy, gm, gd)
        val monthName = JalaliCalendar.MONTHS_FA[
            (jalali.second - 1).coerceIn(0, 11)
        ]
        val weekday = persianWeekday(calendar.get(Calendar.DAY_OF_WEEK))

        localNumber(
            "$weekday ${jalali.third} $monthName ${jalali.first}",
            true
        )
    } else {
        String.format(
            Locale.US,
            "%04d/%02d/%02d",
            gy,
            gm,
            gd
        )
    }
}

private fun formatTimeOnly(millis: Long, isFa: Boolean): String {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis

    val time = twoDigits(calendar.get(Calendar.HOUR_OF_DAY)) +
        ":" +
        twoDigits(calendar.get(Calendar.MINUTE))

    return localNumber(time, isFa)
}

private fun formatDateTime(millis: Long, isFa: Boolean): String {
    return if (isFa) {
        formatDateOnly(millis, true) +
            " ساعت " +
            formatTimeOnly(millis, true)
    } else {
        formatDateOnly(millis, false) +
            " at " +
            formatTimeOnly(millis, false)
    }
}
