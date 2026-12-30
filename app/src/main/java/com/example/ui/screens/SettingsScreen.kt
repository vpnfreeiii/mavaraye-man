package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.ChannelLogo
import com.example.ui.components.CosmicMotion
import com.example.ui.components.pressScale
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CosmicThemeId
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.cosmicPalette
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.CosmicViewModel

@Composable
fun SettingsScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val scrollState = rememberScrollState()

    BackHandler {
        viewModel.navigateTo(AppNavDestination.CALCULATOR)
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackground(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AppNavDestination.CALCULATOR) },
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            SectionHeader(
                title = if (isFa) "تنظیمات و قواعد محاسباتی" else "Settings & Esoteric Rules",
                subtitle = if (isFa) "زبان، ظاهر و قواعد علوم غریبه" else "Language, look and esoteric rules",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            ChannelLogo(size = 46.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance & Language Section
        SettingsSectionTitle(
            title = if (isFa) "زبان و ظاهر نرم‌افزار" else "Language & Interface",
            icon = Icons.Default.BrightnessMedium
        )

        AnimatedEntrance(delayMillis = 40) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                // Persian / English Switch
                SettingsToggleRow(
                    title = if (isFa) "زبان فارسی (RTL)" else "Persian Language (RTL)",
                    subtitle = if (isFa) "فعال‌سازی زبان فارسی و چیدمان راست به چپ" else "Enable Persian & Right-to-Left Layout",
                    checked = settings.isPersian,
                    onCheckedChange = { viewModel.toggleLanguage() },
                    testTag = "switch_language"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Dark / Light Theme
                SettingsToggleRow(
                    title = if (isFa) "حالت شب کیهانی (Dark Mode)" else "Cosmic Dark Mode",
                    subtitle = if (isFa) "پوسته تیره با تم زرین و ستاره‌ای" else "Deep cosmic palette with starlight accents",
                    checked = settings.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    testTag = "switch_dark_mode"
                )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Theme picker
        SettingsSectionTitle(
            title = if (isFa) "تم برنامه" else "App Theme",
            icon = Icons.Default.Palette
        )

        AnimatedEntrance(delayMillis = 120) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = if (isFa)
                        "یک تم انتخاب کنید؛ رنگ کل برنامه با یک حرکت نرم عوض می‌شود."
                    else
                        "Pick a theme; the whole app recolors with a soft motion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                ThemePickerGrid(
                    selectedThemeId = settings.themeId,
                    isDarkMode = settings.isDarkMode,
                    isFa = isFa,
                    onSelect = { viewModel.setTheme(it.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Font size & width
        SettingsSectionTitle(
            title = if (isFa) "فونت برنامه" else "App Font",
            icon = Icons.Default.BrightnessMedium
        )

        AnimatedEntrance(delayMillis = 160) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = if (isFa) {
                        "فونت برنامه ماورای من"
                    } else {
                        "Mavaraye Man app font"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isFa) "اندازه فونت" else "Font size",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sizeOptions = if (isFa) {
                        listOf(85 to "ریز", 100 to "متوسط", 115 to "درشت", 130 to "خیلی بزرگ")
                    } else {
                        listOf(85 to "Small", 100 to "Medium", 115 to "Large", 130 to "Extra large")
                    }
                    sizeOptions.forEach { (percent, label) ->
                        FontOptionChip(
                            label = label,
                            selected = settings.fontSizePercent == percent,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.setFontSizePercent(percent) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isFa) "پهنای فونت" else "Font width",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 30, 50, 80, 100).forEach { percent ->
                        FontOptionChip(
                            label = if (isFa) "$percent٪" else "$percent%",
                            selected = settings.fontWeightPercent == percent,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.setFontWeightPercent(percent) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Esoteric Calculation Rules
        SettingsSectionTitle(
            title = if (isFa) "قواعد محاسبه ابجد (علوم غریبه)" else "Esoteric Abjad Calculation Rules",
            icon = Icons.Default.Rule
        )

        AnimatedEntrance(delayMillis = 200) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                // Tashdid rule
                SettingsToggleRow(
                    title = if (isFa) "محاسبه تشدید به عنوان دو حرف" else "Count Tashdid as Two Letters",
                    subtitle = if (isFa)
                        "در صورت فعال بودن، حرف مشدد دو بار با ارزش کامل جمع زده می‌شود"
                    else
                        "When active, duplicated consonants with Tashdid count twice in sum",
                    checked = settings.countTashdidAsTwo,
                    onCheckedChange = { viewModel.updateTashdidRule(it) },
                    testTag = "switch_tashdid"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Hamza rule
                SettingsToggleRow(
                    title = if (isFa) "محاسبه همزه معادل الف (ارزش ۱)" else "Count Hamza as Alef (Value 1)",
                    subtitle = if (isFa)
                        "همزه روی پایه یا مستقل، با ارزش عددی ۱ (الف) احتساب می‌گردد"
                    else
                        "Hamza evaluated with numerical value 1 (Alef resonance)",
                    checked = settings.countHamzaAsAlef,
                    onCheckedChange = { viewModel.updateHamzaRule(it) },
                    testTag = "switch_hamza"
                )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Classical Esoteric Reference Box
        SettingsSectionTitle(
            title = if (isFa) "اصول بنیادین پیاده‌سازی شده" else "Implemented Esoteric Principles",
            icon = Icons.Default.Info
        )

        AnimatedEntrance(delayMillis = 280) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Column {
                RuleItem(
                    number = "۱",
                    title = if (isFa) "حروف چهارگانه فاقد ابجد (گ، چ، پ، ژ)" else "Zero Value Letters (G, Ch, P, Zh)",
                    description = if (isFa)
                        "این حروف در الفبای کهن ابجد وجود نداشته و ارزش آن‌ها در کلیه محاسبات دقیقاً صفر (۰) لحاظ گردیده است."
                    else
                        "Persian letters G, Ch, P, Zh are strictly calculated with numerical value zero (0)."
                )
                Spacer(modifier = Modifier.height(10.dp))
                RuleItem(
                    number = "۲",
                    title = if (isFa) "استخراج طالع از مجموع نام و مادر" else "Zodiac Derivation (Sum % 12)",
                    description = if (isFa)
                        "طالع فلکی از باقی‌مانده تقسیم مجموع ابجد شخص و مادر بر ۱۲ به دست می‌آید (باقی‌مانده صفر معادل برج حوت)."
                    else
                        "Zodiac calculated by (Sum % 12), with remainder 0 corresponding to Pisces (12)."
                )
                Spacer(modifier = Modifier.height(10.dp))
                RuleItem(
                    number = "۳",
                    title = if (isFa) "ساعات کواکب با نظم کلدانی" else "Planetary Hours (Chaldean Order)",
                    description = if (isFa)
                        "تقسیم ساعات روز و شب به ۱۲ وقت نجومی بر اساس ترتیب فلکی سیارات: زحل، مشتری، مریخ، خورشید، زهره، عطارد، ماه."
                    else
                        "Day & night partitioned into 12 celestial hours following the ancient Chaldean sequence."
                )
            }
        }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Channel seal footer
        AnimatedEntrance(delayMillis = 340) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ChannelLogo(size = 58.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isFa) "ماورای من" else "Mavaraye Man",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = LocalCosmicPalette.current.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String, icon: ImageVector) {
    SectionHeader(
        title = title,
        icon = icon,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        val switchScale by animateFloatAsState(
            targetValue = if (checked) 1.07f else 1f,
            animationSpec = CosmicMotion.pressSpring,
            label = "switchScale"
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = switchScale
                    scaleY = switchScale
                }
                .testTag(testTag)
        )
    }
}

@Composable
private fun RuleItem(number: String, title: String, description: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        GlyphBadge(
            glyph = number,
            color = MaterialTheme.colorScheme.primary,
            size = 34.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

/**
 * انتخاب‌گر تم: شبکه دو ستونه از پیش‌نمایش زنده هر تم.
 * هر پیش‌نمایش با پالت خودش (در حالت روشن/تیره فعلی) کشیده می‌شود.
 */
@Composable
private fun FontOptionChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = com.example.ui.theme.LocalCosmicPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    palette.primary.copy(alpha = 0.22f)
                } else {
                    palette.surface.copy(alpha = 0.45f)
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) {
                    palette.primary.copy(alpha = 0.8f)
                } else {
                    palette.outline.copy(alpha = 0.35f)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemePickerGrid(
    selectedThemeId: String,
    isDarkMode: Boolean,
    isFa: Boolean,
    onSelect: (CosmicThemeId) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CosmicThemeId.entries.chunked(2).forEach { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowThemes.forEach { themeId ->
                    ThemePreviewCard(
                        themeId = themeId,
                        selected = selectedThemeId == themeId.name,
                        isDarkMode = isDarkMode,
                        isFa = isFa,
                        onClick = { onSelect(themeId) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowThemes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    themeId: CosmicThemeId,
    selected: Boolean,
    isDarkMode: Boolean,
    isFa: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(themeId, isDarkMode) { cosmicPalette(themeId, isDarkMode) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.025f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "themeSelectedScale"
    )
    val shape = RoundedCornerShape(18.dp)
    val ringBrush = if (selected) {
        Brush.linearGradient(
            listOf(Color(0xFFF5C542), palette.primary, palette.secondary)
        )
    } else {
        Brush.linearGradient(palette.borderGradient.map { it.copy(alpha = 0.35f) })
    }

    Box(
        modifier = modifier
            .pressScale(pressed)
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .clip(shape)
            .background(Brush.verticalGradient(palette.backgroundGradient))
            .border(if (selected) 2.dp else 1.dp, ringBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(10.dp)
    ) {
        Column {
            // Mini mock of the app in this theme
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface.copy(alpha = if (palette.dark) 0.72f else 0.85f))
                    .border(
                        1.dp,
                        palette.outlineVariant.copy(alpha = 0.8f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(palette.onBackground.copy(alpha = 0.28f))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf(palette.primary, palette.secondary, palette.tertiary)
                                .forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(dot)
                                            .border(
                                                1.dp,
                                                palette.onBackground.copy(alpha = 0.25f),
                                                CircleShape
                                            )
                                    )
                                }
                        }
                    }
                    if (themeId == CosmicThemeId.TIAM_SEAL) {
                        Spacer(modifier = Modifier.width(6.dp))
                        ChannelLogo(size = 32.dp, glow = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isFa) themeId.nameFa else themeId.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.onBackground,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (isFa) themeId.nameEn else themeId.nameFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceVariant,
                        fontSize = 9.sp
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(palette.actionGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
