package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AbjadEngine
import com.example.model.NameEnergyType
import com.example.model.NameEntry
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber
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
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .fillMaxWidth()
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (isFa) "سنجش انرژی و پایگاه اسامی" else "Name Energy & Library",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = if (isFa) "ابجد معکوس (نام‌یاب)" else "Reverse Abjad Finder",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            EnergyCheckerAndLibraryTab(viewModel = viewModel, isFa = isFa)
        } else {
            ReverseAbjadFinderTab(viewModel = viewModel, isFa = isFa)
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

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Check Box
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onEnergySearchChanged(it) },
            label = { Text(if (isFa) "بررسی وضعیت نام (سعد یا نحس)" else "Check Name Status (Sa'd or Nahs)") },
            placeholder = { Text(if (isFa) "نام را وارد کنید..." else "Enter a name...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = CosmicGold)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_energy_search"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Real-time Clean Energy Status Badge
        energyStatus?.let { status ->
            val statusText = when (status) {
                NameEnergyType.SAD -> if (isFa) "وضعیت نام شخص: سعد" else "Person Name Status: Sa'd"
                NameEnergyType.NAHS -> if (isFa) "وضعیت نام شخص: نحس" else "Person Name Status: Nahs"
                NameEnergyType.UNKNOWN -> if (isFa) "وضعیت نام شخص: نامشخص" else "Person Name Status: Undefined"
            }
            val color = when (status) {
                NameEnergyType.SAD -> HighFrequencySadGreen
                NameEnergyType.NAHS -> LowFrequencyNahsRed
                NameEnergyType.UNKNOWN -> Color.Gray
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f))
                    .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("badge_energy_status"),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Filter Chips for Browsing Lists
        Text(
            text = if (isFa) "پایگاه نام‌های کهن و کیهانی:" else "Cosmic Name Library:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategoryFilter == "ALL",
                onClick = { selectedCategoryFilter = "ALL" },
                label = { Text(if (isFa) "همه" else "All", fontSize = 11.sp) }
            )
            FilterChip(
                selected = selectedCategoryFilter == "PERSIAN_BOYS",
                onClick = { selectedCategoryFilter = "PERSIAN_BOYS" },
                label = { Text(if (isFa) "پسرانه پارسی (${AbjadEngine.SAD_PERSIAN_BOYS.size})" else "Persian Boys", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CosmicGold.copy(alpha = 0.2f))
            )
            FilterChip(
                selected = selectedCategoryFilter == "PERSIAN_GIRLS",
                onClick = { selectedCategoryFilter = "PERSIAN_GIRLS" },
                label = { Text(if (isFa) "دخترانه پارسی (${AbjadEngine.SAD_PERSIAN_GIRLS.size})" else "Persian Girls", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CosmicPurple.copy(alpha = 0.2f))
            )
            FilterChip(
                selected = selectedCategoryFilter == "FOREIGN_BOYS",
                onClick = { selectedCategoryFilter = "FOREIGN_BOYS" },
                label = { Text(if (isFa) "جهانی پسرانه" else "Foreign Boys", fontSize = 11.sp) }
            )
            FilterChip(
                selected = selectedCategoryFilter == "FOREIGN_GIRLS",
                onClick = { selectedCategoryFilter = "FOREIGN_GIRLS" },
                label = { Text(if (isFa) "جهانی دخترانه" else "Foreign Girls", fontSize = 11.sp) }
            )
            FilterChip(
                selected = selectedCategoryFilter == "NAHS_LIST",
                onClick = { selectedCategoryFilter = "NAHS_LIST" },
                label = { Text(if (isFa) "فهرست نحس (${AbjadEngine.NAHS_NAMES.size})" else "Nahs List", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = LowFrequencyNahsRed.copy(alpha = 0.2f))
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filteredList) { item ->
                val isNahs = item.second.contains("نحس")
                val itemBg = if (isNahs) LowFrequencyNahsRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                val itemBorder = if (isNahs) LowFrequencyNahsRed.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(itemBg)
                        .border(1.dp, itemBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            viewModel.onCalcNameChanged(item.first)
                            viewModel.navigateTo(AppNavDestination.CALCULATOR)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isNahs) LowFrequencyNahsRed else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isNahs) LowFrequencyNahsRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = if (isFa) "محاسبه طالع ←" else "Analyze →",
                        style = MaterialTheme.typography.labelSmall,
                        color = CosmicGold,
                        fontWeight = FontWeight.Bold
                    )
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

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isFa) "استخراج نام‌های سعد بر اساس عدد ابجد (ابجد معکوس)" else "Reverse Abjad Name Resonance",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isFa)
                        "عدد ابجد مورد نظر خود را وارد کنید تا نام‌های متناظر و هم‌ارتعاش با آن از فهرست نام‌های سعد پیشنهاد گردد."
                    else
                        "Enter your desired numerical Abjad value to extract matching high-frequency Sa'd names.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_reverse_target"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                    Text(
                        text = if (tolerance == 0) (if (isFa) "انطباق دقیق" else "Exact Match") else "+/- $tolerance",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CosmicGold
                    )
                }

                Slider(
                    value = tolerance.toFloat(),
                    onValueChange = { viewModel.onReverseToleranceChanged(it.toInt()) },
                    valueRange = 0f..15f,
                    steps = 14,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Match count header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isFa) "نام‌های دارای رزونانس (${matches.size} نام)" else "Resonant Names (${matches.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isFa) "دسته‌بندی سعد" else "Sa'd Matrix",
                style = MaterialTheme.typography.labelSmall,
                color = HighFrequencySadGreen,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (matches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFa)
                        "نامی با این ارزش عددی دقیق در پایگاه سعد یافت نشد. می‌توانید تلورانس را افزایش دهید."
                    else
                        "No exact Sa'd names found for this value. Try increasing the tolerance window.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matches) { entry ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.onCalcNameChanged(entry.name)
                                viewModel.navigateTo(AppNavDestination.CALCULATOR)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CosmicGold.copy(alpha = 0.15f))
                                    .border(1.dp, CosmicGold.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isFa) "ابجد: ${entry.abjadKabir}" else "Abjad: ${entry.abjadKabir}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CosmicGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
