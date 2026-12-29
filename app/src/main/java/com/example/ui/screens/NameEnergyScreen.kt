package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import com.example.engine.AbjadEngine
import com.example.model.NameEnergyType
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicMotion
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.pressScale
import com.example.ui.components.staggerOffset
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.CosmicViewModel

@Composable
fun NameEnergyScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian

    var selectedTab by remember { mutableStateOf(0) } // 0: Energy Checker & Library, 1: Reverse Abjad Finder

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
            NameEnergyTabBar(
                selectedTab = selectedTab,
                isFa = isFa,
                onSelect = { selectedTab = it }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                (fadeIn(animationSpec = CosmicMotion.screenSpring) +
                    slideInHorizontally(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { it / 10 })
                    .togetherWith(
                        fadeOut(animationSpec = tween(160)) +
                            slideOutHorizontally(animationSpec = tween(180)) { -it / 10 }
                    )
            },
            label = "nameEnergyTabTransition",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            if (tab == 0) {
                EnergyCheckerAndLibraryTab(viewModel = viewModel, isFa = isFa)
            } else {
                ReverseAbjadFinderTab(viewModel = viewModel, isFa = isFa)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnergyCheckerAndLibraryTab(
    viewModel: CosmicViewModel,
    isFa: Boolean
) {
    val query by viewModel.energySearchQuery.collectAsState()
    val energyStatus by viewModel.energyCheckStatus.collectAsState()

    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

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

    val palette = LocalCosmicPalette.current
    var searchFocused by remember { mutableStateOf(false) }
    val searchGlow by animateDpAsState(
        targetValue = if (searchFocused) 12.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "energySearchGlow"
    )
    val searchIconTint by animateColorAsState(
        targetValue = if (searchFocused) {
            palette.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "energySearchIconTint"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Check Box
        AnimatedEntrance(delayMillis = 60, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onEnergySearchChanged(it) },
                label = { Text(if (isFa) "بررسی وضعیت نام (سعد یا نحس)" else "Check Name Status (Sa'd or Nahs)") },
                placeholder = { Text(if (isFa) "نام را وارد کنید..." else "Enter a name...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = searchIconTint
                    )
                },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = searchGlow,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = palette.primary.copy(alpha = 0.55f),
                        spotColor = palette.primary.copy(alpha = 0.55f)
                    )
                    .onFocusChanged { searchFocused = it.isFocused }
                    .testTag("input_energy_search"),
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Real-time Clean Energy Status Badge
        energyStatus?.let { status ->
            AnimatedContent(
                targetState = status,
                transitionSpec = {
                    (fadeIn(animationSpec = CosmicMotion.entranceSpring) +
                        scaleIn(
                            animationSpec = CosmicMotion.pressSpring,
                            initialScale = 0.92f
                        )).togetherWith(fadeOut(animationSpec = tween(140)))
                },
                label = "energyStatusBadge",
                modifier = Modifier.fillMaxWidth()
            ) { currentStatus ->
            val statusText = when (currentStatus) {
                NameEnergyType.SAD -> if (isFa) "وضعیت نام شخص: سعد" else "Person Name Status: Sa'd"
                NameEnergyType.NAHS -> if (isFa) "وضعیت نام شخص: نحس" else "Person Name Status: Nahs"
                NameEnergyType.UNKNOWN -> if (isFa) "وضعیت نام شخص: نامشخص" else "Person Name Status: Undefined"
            }
            val color = when (currentStatus) {
                NameEnergyType.SAD -> HighFrequencySadGreen
                NameEnergyType.NAHS -> LowFrequencyNahsRed
                NameEnergyType.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val statusIcon = when (currentStatus) {
                NameEnergyType.SAD -> Icons.Default.CheckCircle
                NameEnergyType.NAHS -> Icons.Default.Cancel
                NameEnergyType.UNKNOWN -> Icons.Default.HelpOutline
            }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(color.copy(alpha = 0.12f))
                        .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("badge_energy_status"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Filter Chips for Browsing Lists
        AnimatedEntrance(delayMillis = 120, modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = if (isFa) "پایگاه نام‌های کهن و کیهانی" else "Cosmic Name Library",
                icon = Icons.Default.FilterList,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val chipColors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "ALL"),
                selected = selectedCategoryFilter == "ALL",
                onClick = { selectedCategoryFilter = "ALL" },
                label = { Text(if (isFa) "همه" else "All", fontSize = 11.sp) },
                colors = chipColors
            )
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "PERSIAN_BOYS"),
                selected = selectedCategoryFilter == "PERSIAN_BOYS",
                onClick = { selectedCategoryFilter = "PERSIAN_BOYS" },
                label = { Text(if (isFa) "پسرانه پارسی (${AbjadEngine.SAD_PERSIAN_BOYS.size})" else "Persian Boys", fontSize = 11.sp) },
                colors = chipColors
            )
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "PERSIAN_GIRLS"),
                selected = selectedCategoryFilter == "PERSIAN_GIRLS",
                onClick = { selectedCategoryFilter = "PERSIAN_GIRLS" },
                label = { Text(if (isFa) "دخترانه پارسی (${AbjadEngine.SAD_PERSIAN_GIRLS.size})" else "Persian Girls", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "FOREIGN_BOYS"),
                selected = selectedCategoryFilter == "FOREIGN_BOYS",
                onClick = { selectedCategoryFilter = "FOREIGN_BOYS" },
                label = { Text(if (isFa) "جهانی پسرانه" else "Foreign Boys", fontSize = 11.sp) },
                colors = chipColors
            )
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "FOREIGN_GIRLS"),
                selected = selectedCategoryFilter == "FOREIGN_GIRLS",
                onClick = { selectedCategoryFilter = "FOREIGN_GIRLS" },
                label = { Text(if (isFa) "جهانی دخترانه" else "Foreign Girls", fontSize = 11.sp) },
                colors = chipColors
            )
            FilterChip(
                modifier = Modifier.chipPop(selectedCategoryFilter == "NAHS_LIST"),
                selected = selectedCategoryFilter == "NAHS_LIST",
                onClick = { selectedCategoryFilter = "NAHS_LIST" },
                label = { Text(if (isFa) "فهرست نحس (${AbjadEngine.NAHS_NAMES.size})" else "Nahs List", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = LowFrequencyNahsRed.copy(alpha = 0.18f),
                    selectedLabelColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filtered List Display
        val filteredList = remember(selectedCategoryFilter, query) {
            val baseList: List<Pair<String, String>> = when (selectedCategoryFilter) {
                "PERSIAN_BOYS" -> AbjadEngine.SAD_PERSIAN_BOYS.map { it to "سعد (پسرانه)" }
                "PERSIAN_GIRLS" -> AbjadEngine.SAD_PERSIAN_GIRLS.map { it to "سعد (دخترانه)" }
                "FOREIGN_BOYS" -> AbjadEngine.SAD_FOREIGN_BOYS.map { it to "سعد (جهانی)" }
                "FOREIGN_GIRLS" -> AbjadEngine.SAD_FOREIGN_GIRLS.map { it to "سعد (جهانی)" }
                "NAHS_LIST" -> AbjadEngine.NAHS_NAMES.map { it to "نحس / فرکانس پایین" }
                else -> {
                    val all = mutableListOf<Pair<String, String>>()
                    AbjadEngine.SAD_PERSIAN_BOYS.forEach { all.add(it to "سعد (پسرانه)") }
                    AbjadEngine.SAD_PERSIAN_GIRLS.forEach { all.add(it to "سعد (دخترانه)") }
                    AbjadEngine.NAHS_NAMES.forEach { all.add(it to "نحس / فرکانس پایین") }
                    all
                }
            }

            if (query.isBlank()) baseList
            else baseList.filter { it.first.contains(query, ignoreCase = true) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(filteredList) { index, item ->
                var rowVisible by remember(item.first, selectedCategoryFilter) {
                    mutableStateOf(false)
                }
                LaunchedEffect(item.first, selectedCategoryFilter) {
                    delay((index.coerceAtMost(9) * 45).toLong())
                    rowVisible = true
                }
                val isNahs = item.second.contains("نحس")
                val accentColor = if (isNahs) {
                    LowFrequencyNahsRed
                } else {
                    HighFrequencySadGreen
                }

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggerOffset(rowVisible, index)
                        .animateItem(
                            fadeInSpec = CosmicMotion.entranceSpring,
                            placementSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            fadeOutSpec = tween(160)
                        ),
                    onClick = {
                        viewModel.onCalcNameChanged(item.first)
                        viewModel.navigateTo(AppNavDestination.CALCULATOR)
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            GlyphBadge(
                                glyph = item.first.take(1),
                                color = accentColor,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = item.first,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(accentColor)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = item.second,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isFa) "محاسبه طالع" else "Analyze",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReverseAbjadFinderTab(
    viewModel: CosmicViewModel,
    isFa: Boolean
) {
    val targetStr by viewModel.reverseTargetInput.collectAsState()
    val tolerance by viewModel.reverseTolerance.collectAsState()
    val matches by viewModel.reverseMatches.collectAsState()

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

    val palette = LocalCosmicPalette.current
    var targetFocused by remember { mutableStateOf(false) }
    val targetGlow by animateDpAsState(
        targetValue = if (targetFocused) 12.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "reverseTargetGlow"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedEntrance(delayMillis = 60, modifier = Modifier.fillMaxWidth()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlyphBadge(glyph = "☽", size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) {
                                "استخراج نام‌های سعد بر اساس عدد ابجد (ابجد معکوس)"
                            } else {
                                "Reverse Abjad Name Resonance"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isFa) {
                                "عدد ابجد مورد نظر خود را وارد کنید تا نام‌های متناظر و هم‌ارتعاش با آن از فهرست نام‌های سعد پیشنهاد گردد."
                            } else {
                                "Enter your desired numerical Abjad value to extract matching high-frequency Sa'd names."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { viewModel.onReverseTargetChanged(it) },
                        label = { Text(if (isFa) "عدد ابجد هدف" else "Target Number") },
                        placeholder = { Text("مثال: 110, 313, 66") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .shadow(
                                elevation = targetGlow,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = palette.primary.copy(alpha = 0.55f),
                                spotColor = palette.primary.copy(alpha = 0.55f)
                            )
                            .onFocusChanged { targetFocused = it.isFocused }
                            .testTag("input_reverse_target"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tolerance Slider (0 to 10)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFa) "دامنه انحراف (تلورانس): ±$tolerance" else "Tolerance Window: ±$tolerance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedContent(
                        targetState = tolerance,
                        transitionSpec = {
                            (fadeIn(animationSpec = CosmicMotion.entranceSpring) +
                                scaleIn(
                                    animationSpec = CosmicMotion.pressSpring,
                                    initialScale = 0.8f
                                )).togetherWith(fadeOut(animationSpec = tween(120)))
                        },
                        label = "toleranceBadge"
                    ) { currentTolerance ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (currentTolerance == 0) (if (isFa) "انطباق دقیق" else "Exact Match") else "+/- $currentTolerance",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    }
                }

                Slider(
                    value = tolerance.toFloat(),
                    onValueChange = { viewModel.onReverseToleranceChanged(it.toInt()) },
                    valueRange = 0f..15f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.secondary,
                        inactiveTrackColor = palette.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Match count header
        AnimatedEntrance(delayMillis = 130, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = if (isFa) {
                        "نام‌های دارای رزونانس (${matches.size} نام)"
                    } else {
                        "Resonant Names (${matches.size})"
                    },
                    icon = Icons.Default.AutoAwesome
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(HighFrequencySadGreen)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isFa) "دسته‌بندی سعد" else "Sa'd Matrix",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (matches.isEmpty()) {
            AnimatedEntrance(delayMillis = 180, modifier = Modifier.fillMaxWidth()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Floaty(amplitude = 6f) {
                            GlyphBadge(glyph = "☽", size = 52.dp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isFa) {
                                "نامی با این ارزش عددی دقیق در پایگاه سعد یافت نشد. می‌توانید تلورانس را افزایش دهید."
                            } else {
                                "No exact Sa'd names found for this value. Try increasing the tolerance window."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(matches) { index, entry ->
                    var rowVisible by remember(entry.name, entry.abjadKabir) {
                        mutableStateOf(false)
                    }
                    LaunchedEffect(entry.name, entry.abjadKabir) {
                        delay((index.coerceAtMost(9) * 45).toLong())
                        rowVisible = true
                    }
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggerOffset(rowVisible, index)
                            .animateItem(
                                fadeInSpec = CosmicMotion.entranceSpring,
                                placementSpec = spring(
                                    dampingRatio = 0.82f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                fadeOutSpec = tween(160)
                            ),
                        onClick = {
                            viewModel.onCalcNameChanged(entry.name)
                            viewModel.navigateTo(AppNavDestination.CALCULATOR)
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                GlyphBadge(
                                    glyph = entry.name.take(1),
                                    color = HighFrequencySadGreen,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${if (entry.origin == "Persian") (if (isFa) "پارسی کهن" else "Persian") else (if (isFa) "جهانی" else "Global")} • ${if (entry.gender == "M") (if (isFa) "پسرانه" else "Male") else (if (isFa) "دخترانه" else "Female")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.linearGradient(
                                            palette.borderGradient.map {
                                                it.copy(alpha = 0.65f)
                                            }
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                AnimatedCountText(
                                    value = entry.abjadKabir,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    format = { counted ->
                                        if (isFa) "ابجد: $counted" else "Abjad: $counted"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Selected filter chip gently springs up; unselected settles back. */
@Composable
private fun Modifier.chipPop(selected: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "filterChipPop"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Segmented tab bar: a gradient pill indicator springs between the
 * two tabs (RTL-aware), labels crossfade, press gives a soft squash.
 */
@Composable
private fun NameEnergyTabBar(
    selectedTab: Int,
    isFa: Boolean,
    onSelect: (Int) -> Unit
) {
    val palette = LocalCosmicPalette.current
    val indicatorFraction by animateFloatAsState(
        targetValue = selectedTab.toFloat(),
        animationSpec = CosmicMotion.indicatorSpring,
        label = "nameEnergyTabIndicator"
    )
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    palette.borderGradient.map { it.copy(alpha = 0.45f) }
                ),
                shape = RoundedCornerShape(16.dp)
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
                    val x = if (isRtl) {
                        constraints.maxWidth - start -
                            indicatorWidth.toPx() - indicatorFraction * travel
                    } else {
                        start + indicatorFraction * travel
                    }
                    IntOffset(x.roundToInt(), pad.roundToPx())
                }
                .size(width = indicatorWidth, height = 44.dp)
                .shadow(
                    elevation = 7.dp,
                    shape = RoundedCornerShape(13.dp),
                    ambientColor = palette.primary.copy(alpha = 0.45f),
                    spotColor = palette.primary.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(palette.actionGradient))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(palette.borderGradient),
                    shape = RoundedCornerShape(13.dp)
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            NameEnergyTabPill(
                icon = Icons.Default.AutoAwesome,
                label = if (isFa) "سنجش انرژی و پایگاه اسامی" else "Name Energy & Library",
                selected = selectedTab == 0,
                onClick = { onSelect(0) },
                modifier = Modifier.weight(1f)
            )
            NameEnergyTabPill(
                icon = Icons.Default.Search,
                label = if (isFa) "ابجد معکوس (نام‌یاب)" else "Reverse Abjad Finder",
                selected = selectedTab == 1,
                onClick = { onSelect(1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NameEnergyTabPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            Color.White
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "nameEnergyTabContent"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(44.dp)
            .pressScale(pressed, pressedScale = 0.95f)
            .clip(RoundedCornerShape(13.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
