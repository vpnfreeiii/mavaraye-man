package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.example.engine.BirthElement
import com.example.engine.BirthTemperament
import com.example.engine.JalaliCalendar
import com.example.engine.ThreeNameAbjad
import com.example.engine.TraditionalZodiac
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicMotion
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.LetterBreakdownCard
import com.example.ui.components.pressScale
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShareChip
import com.example.ui.components.ThreeNameResultCard
import com.example.ui.components.TraditionalZodiacCard
import com.example.ui.components.ZodiacWheel
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.CosmicViewModel

@Composable
fun AbjadCalculatorScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian

    val nameInput by viewModel.calcNameInput.collectAsState()
    val motherInput by viewModel.calcMotherInput.collectAsState()

    // نام پدر در همین صفحه نگهداری می‌شود و با چرخش گوشی پاک نمی‌شود
    var fatherInput by rememberSaveable { mutableStateOf("") }

    val resetTick by viewModel.calculatorResetTick.collectAsState()
    LaunchedEffect(resetTick) {
        if (resetTick > 0) fatherInput = ""
    }

    val scrollState = rememberScrollState()

    val calculationResult = remember(
        nameInput,
        motherInput,
        fatherInput,
        settings
    ) {
        ThreeNameAbjad.calculate(
            name = nameInput,
            motherName = motherInput,
            fatherName = fatherInput,
            settings = settings
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // کارت معرفی
        AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlyphBadge(glyph = "☉", size = 52.dp)

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) {
                                "محاسبه ابجد کبیر و صغیر و طالع سنتی"
                            } else {
                                "Abjad & Traditional Zodiac Calculator"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = if (isFa) {
                                "طالع از نام شخص و نام مادر گرفته می‌شود. نام پدر فقط ابجد و سعد یا نحس خودش را نشان می‌دهد."
                            } else {
                                "The zodiac comes from the person and the mother. The father's name only shows its own Abjad and status."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedEntrance(delayMillis = 70, modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = if (isFa) "نام‌ها" else "Names",
                subtitle = if (isFa) {
                    "محاسبه بلافاصله با نوشتن انجام می‌شود"
                } else {
                    "Calculated instantly as you type"
                },
                icon = Icons.Default.Person,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ۱. نام شخص
        AnimatedEntrance(delayMillis = 120, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { viewModel.onCalcNameChanged(it) },
                label = {
                    Text(if (isFa) "نام شخص" else "Individual's Name")
                },
                placeholder = {
                    Text(
                        if (isFa) {
                            "مثال: آرش، کوروش، سارا..."
                        } else {
                            "e.g. Cyrus, Oliver, Elena..."
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (nameInput.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onCalcNameChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_calc_name"),
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ۲. نام مادر
        AnimatedEntrance(delayMillis = 180, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = motherInput,
                onValueChange = { viewModel.onCalcMotherChanged(it) },
                label = {
                    Text(
                        if (isFa) {
                            "نام مادر (لازم برای طالع)"
                        } else {
                            "Mother's Name (Needed for Zodiac)"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (isFa) {
                            "جهت استخراج برج، طبع و کوکب حاکم"
                        } else {
                            "For sign, temperament and ruling planet"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.PersonOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                },
                trailingIcon = {
                    if (motherInput.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onCalcMotherChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_calc_mother"),
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ۳. نام پدر
        AnimatedEntrance(delayMillis = 240, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = fatherInput,
                onValueChange = { fatherInput = it },
                label = {
                    Text(
                        if (isFa) {
                            "نام پدر (اختیاری، فقط محاسبه عددی)"
                        } else {
                            "Father's Name (Optional, numbers only)"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (isFa) {
                            "ابجد و سعد یا نحس بودن نام پدر"
                        } else {
                            "Father's Abjad and name status"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Face,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                },
                trailingIcon = {
                    if (fatherInput.isNotEmpty()) {
                        IconButton(onClick = { fatherInput = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_calc_father"),
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // نتایج
        AnimatedVisibility(
            visible = calculationResult != null,
            enter = fadeIn(CosmicMotion.entranceSpring) +
                expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) +
                slideInVertically(
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) { it / 10 },
            exit = fadeOut(tween(180)) + shrinkVertically(tween(220))
        ) {
            calculationResult?.let { res ->
                val zodiacBase = res.totalCombinedKabir
                val zodiac = zodiacBase?.let {
                    TraditionalZodiac.fromAbjadSum(it)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
                        LetterBreakdownCard(
                            breakdowns = res.breakdowns,
                            isPersian = isFa
                        )
                    }

                    AnimatedEntrance(delayMillis = 90, modifier = Modifier.fillMaxWidth()) {
                        ThreeNameResultCard(
                            result = res,
                            isPersian = isFa
                        )
                    }

                    ShareChip(
                        isFa = isFa,
                        shareText = buildString {
                            if (isFa) {
                                appendLine("محاسبه‌گر ابجد ماورای من")
                                appendLine("نام: ${res.inputName}")
                                res.motherName?.let { appendLine("نام مادر: $it") }
                                if (fatherInput.isNotBlank()) {
                                    appendLine("نام پدر: $fatherInput")
                                }
                                appendLine("ابجد کبیر: ${res.kabirSum}")
                                res.totalCombinedKabir?.let {
                                    appendLine("مجموع با مادر: $it")
                                }
                                zodiac?.let {
                                    appendLine("طالع: ${it.signFa} ${it.signSymbol}")
                                    appendLine("عنصر: ${it.elementFa}")
                                }
                            } else {
                                appendLine("Mavaraye Man Abjad Calculator")
                                appendLine("Name: ${res.inputName}")
                                res.motherName?.let { appendLine("Mother: $it") }
                                if (fatherInput.isNotBlank()) {
                                    appendLine("Father: $fatherInput")
                                }
                                appendLine("Abjad Kabir: ${res.kabirSum}")
                                res.totalCombinedKabir?.let {
                                    appendLine("Combined with mother: $it")
                                }
                                zodiac?.let {
                                    appendLine("Zodiac: ${it.signEn} ${it.signSymbol}")
                                    appendLine("Element: ${it.elementEn}")
                                }
                            }
                        }
                    )

                    if (zodiac != null && zodiacBase != null) {
                        var wheelRevealed by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { wheelRevealed = true }
                        val wheelProgress by animateFloatAsState(
                            targetValue = if (wheelRevealed) 1f else 0f,
                            animationSpec = CosmicMotion.entranceSpring,
                            label = "zodiacWheelReveal"
                        )
                        AnimatedEntrance(delayMillis = 180, modifier = Modifier.fillMaxWidth()) {
                          Box(
                            modifier = Modifier.graphicsLayer {
                                val p = wheelProgress.coerceIn(0f, 1.15f)
                                scaleX = 0.92f + 0.08f * p
                                scaleY = 0.92f + 0.08f * p
                                rotationZ = (1f - p) * -5f
                            }
                          ) {
                            TraditionalZodiacCard(
                                profile = zodiac,
                                personName = res.inputName,
                                motherName = res.motherName,
                                zodiacBaseSum = zodiacBase,
                                isPersian = isFa
                            )
                          }
                        }
                    }
                }
            }
        }

        // حالت خالی
        if (calculationResult == null) {
            AnimatedEntrance(delayMillis = 300, modifier = Modifier.fillMaxWidth()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Floaty(amplitude = 6f) {
                                ZodiacWheel(
                                    modifier = Modifier.size(168.dp),
                                    animateRotation = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isFa) {
                                "نام مورد نظر را وارد نمایید"
                            } else {
                                "Enter a name to begin calculation"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isFa) {
                                "محاسبه بلافاصله انجام می‌شود. برای طالع، نام مادر لازم است و نام پدر اختیاری است."
                            } else {
                                "Instant calculation. The mother's name is needed for the zodiac; the father's name is optional."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // طبع تولد بر پایه ماه تولد
        AnimatedEntrance(delayMillis = 360, modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = if (isFa) "طبع تولد" else "Birth Temperament",
                subtitle = if (isFa) {
                    "طبع از ماه تولد به دست می‌آید"
                } else {
                    "Your temperament comes from your birth month"
                },
                icon = Icons.Default.Cake,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedEntrance(delayMillis = 420, modifier = Modifier.fillMaxWidth()) {
            BirthTemperamentCard(isFa = isFa, resetTick = resetTick)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// نام ماه‌های میلادی برای انتخاب ماه تولد
private val GREGORIAN_MONTHS_FA = listOf(
    "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
    "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
)

private val GREGORIAN_MONTHS_EN = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val BirthElement.color: Color
    get() = when (this) {
        BirthElement.WATER -> ElementWater
        BirthElement.EARTH -> ElementEarth
        BirthElement.FIRE -> ElementFire
        BirthElement.AIR -> ElementAir
    }

private val BirthElement.icon: ImageVector
    get() = when (this) {
        BirthElement.WATER -> Icons.Default.WaterDrop
        BirthElement.EARTH -> Icons.Default.Terrain
        BirthElement.FIRE -> Icons.Default.LocalFireDepartment
        BirthElement.AIR -> Icons.Default.Air
    }

/**
 * کارت طبع تولد: انتخاب تقویم شمسی یا میلادی و ماه تولد،
 * و نمایش طبع (آبی، خاکی، آتشی یا بادی) با رنگ و نماد عنصرش.
 */
@Composable
private fun BirthTemperamentCard(isFa: Boolean, resetTick: Int = 0) {
    var isJalaliMode by rememberSaveable { mutableStateOf(isFa) }
    var selectedMonth by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(resetTick) {
        if (resetTick > 0) selectedMonth = null
    }

    val monthNames = if (isJalaliMode) {
        if (isFa) JalaliCalendar.MONTHS_FA else JalaliCalendar.MONTHS_EN
    } else {
        if (isFa) GREGORIAN_MONTHS_FA else GREGORIAN_MONTHS_EN
    }

    val element = selectedMonth?.let { month ->
        if (isJalaliMode) {
            BirthTemperament.temperamentForJalaliMonth(month)
        } else {
            BirthTemperament.temperamentForGregorianMonth(month)
        }
    }

    val palette = LocalCosmicPalette.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = if (isFa) {
                "ماه تولدتان را انتخاب کنید؛ طبع شما از روی همان ماه مشخص می‌شود."
            } else {
                "Pick your birth month; your temperament is determined by that month alone."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // انتخاب تقویم: شمسی یا میلادی — نشانگر لغزنده با فنر
        val indicatorFraction by animateFloatAsState(
            targetValue = if (isJalaliMode) 0f else 1f,
            animationSpec = CosmicMotion.indicatorSpring,
            label = "temperamentToggleIndicator"
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        palette.borderGradient.map { it.copy(alpha = 0.45f) }
                    ),
                    shape = CircleShape
                )
        ) {
            val pad = 4.dp
            val gap = 4.dp
            val indicatorWidth = (maxWidth - pad * 2 - gap) / 2
            Box(
                modifier = Modifier
                    .offset {
                        val travel = (indicatorWidth + gap).toPx()
                        val start = pad.toPx()
                        // Modifier.offset already mirrors x in RTL,
                        // so no manual mirroring here: fraction 0 sits
                        // under the first pill in both directions.
                        val x = start + indicatorFraction * travel
                        IntOffset(x.roundToInt(), pad.roundToPx())
                    }
                    .size(width = indicatorWidth, height = 38.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = palette.primary.copy(alpha = 0.45f),
                        spotColor = palette.primary.copy(alpha = 0.45f)
                    )
                    .clip(CircleShape)
                    .background(Brush.linearGradient(palette.actionGradient))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(palette.borderGradient),
                        shape = CircleShape
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(pad),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
            TemperamentModePill(
                label = if (isFa) "شمسی" else "Jalali",
                selected = isJalaliMode,
                onClick = {
                    if (!isJalaliMode) {
                        isJalaliMode = true
                        selectedMonth = null
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("temperament_chip_jalali")
            )
            TemperamentModePill(
                label = if (isFa) "میلادی" else "Gregorian",
                selected = !isJalaliMode,
                onClick = {
                    if (isJalaliMode) {
                        isJalaliMode = false
                        selectedMonth = null
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("temperament_chip_gregorian")
            )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // شبکه ماه‌ها؛ هر ماه با رنگ عنصر خودش
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            monthNames.chunked(3).forEachIndexed { rowIndex, rowMonths ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowMonths.forEachIndexed { columnIndex, monthName ->
                        val month = rowIndex * 3 + columnIndex + 1
                        val monthElement = (
                            if (isJalaliMode) {
                                BirthTemperament.temperamentForJalaliMonth(month)
                            } else {
                                BirthTemperament.temperamentForGregorianMonth(month)
                            }
                            ) ?: BirthElement.WATER
                        TemperamentMonthChip(
                            label = monthName,
                            elementColor = monthElement.color,
                            selected = selectedMonth == month,
                            onClick = { selectedMonth = month },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("temperament_month_$month")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // نتیجه با گذار نرم بین عنصرها
        AnimatedContent(
            targetState = element,
            transitionSpec = {
                (fadeIn(animationSpec = CosmicMotion.entranceSpring) +
                    scaleIn(
                        animationSpec = CosmicMotion.pressSpring,
                        initialScale = 0.92f
                    ))
                    .togetherWith(fadeOut(animationSpec = tween(160)))
            },
            label = "birthTemperamentResult",
            modifier = Modifier.fillMaxWidth()
        ) { currentElement ->
            if (currentElement == null) {
                Text(
                    text = if (isFa) {
                        "هنوز ماهی انتخاب نشده است"
                    } else {
                        "No month selected yet"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                )
            } else {
                val monthName = selectedMonth?.let { monthNames[it - 1] }.orEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(currentElement.color.copy(alpha = 0.10f))
                        .border(
                            width = 1.dp,
                            color = currentElement.color.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var iconPopped by remember(currentElement) { mutableStateOf(false) }
                    LaunchedEffect(currentElement) { iconPopped = true }
                    val iconScale by animateFloatAsState(
                        targetValue = if (iconPopped) 1f else 0.55f,
                        animationSpec = CosmicMotion.pressSpring,
                        label = "temperamentIconPop"
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(currentElement.color.copy(alpha = 0.16f))
                            .border(
                                width = 1.dp,
                                color = currentElement.color.copy(alpha = 0.45f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = currentElement.icon,
                            contentDescription = null,
                            tint = currentElement.color,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) {
                                "طبع ${currentElement.temperamentFa}"
                            } else {
                                "${currentElement.temperamentEn} Temperament"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = currentElement.color
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = if (isFa) {
                                "عنصر ${currentElement.elementFa} • ماه $monthName"
                            } else {
                                "${currentElement.elementEn} element • $monthName"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemperamentModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = Color.Transparent
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            Color.White
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 220),
        label = "temperamentModePillContent"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(38.dp)
            .pressScale(pressed, pressedScale = 0.94f)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
private fun TemperamentMonthChip(
    label: String,
    elementColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) {
            elementColor
        } else {
            elementColor.copy(alpha = 0.10f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "temperamentMonthChipBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            Color.White
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 220),
        label = "temperamentMonthChipContent"
    )

    val palette = LocalCosmicPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.045f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "temperamentMonthChipScale"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .pressScale(pressed, pressedScale = 0.93f)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                brush = if (selected) {
                    Brush.linearGradient(palette.borderGradient)
                } else {
                    Brush.linearGradient(
                        listOf(
                            elementColor.copy(alpha = 0.35f),
                            elementColor.copy(alpha = 0.35f)
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
