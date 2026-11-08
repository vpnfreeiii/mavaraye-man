package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TiamnesisCalendar
import com.example.ui.theme.CosmicDarkSurfaceVariant
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.StarlightCyan

@Composable
fun TiamnesisCalendarCard(
    modifier: Modifier = Modifier,
    isPersian: Boolean = true,
    refreshKey: Long = 0L
) {
    var todayInfo by remember(isPersian) {
        mutableStateOf(TiamnesisCalendar.getTodayTiamnesis(isPersian))
    }

    var converterTab by remember { mutableStateOf(0) } // 0: Gregorian to Jalali, 1: Jalali to Gregorian

    // Gregorian to Jalali inputs
    var gYear by remember { mutableStateOf(todayInfo.gregorianYear.toString()) }
    var gMonth by remember { mutableStateOf(todayInfo.gregorianMonth.toString()) }
    var gDay by remember { mutableStateOf(todayInfo.gregorianDay.toString()) }

    // Jalali to Gregorian inputs
    var jYear by remember { mutableStateOf(todayInfo.jalaliYear.toString()) }
    var jMonth by remember { mutableStateOf(todayInfo.jalaliMonth.toString()) }
    var jDay by remember { mutableStateOf(todayInfo.jalaliDay.toString()) }

    // Synchronize inputs when isPersian or global refresh triggers
    LaunchedEffect(isPersian, refreshKey) {
        val live = TiamnesisCalendar.getTodayTiamnesis(isPersian)
        todayInfo = live
        gYear = live.gregorianYear.toString()
        gMonth = live.gregorianMonth.toString()
        gDay = live.gregorianDay.toString()
        jYear = live.jalaliYear.toString()
        jMonth = live.jalaliMonth.toString()
        jDay = live.jalaliDay.toString()
        converterTab = 0
    }

    val convertedResult = remember(converterTab, gYear, gMonth, gDay, jYear, jMonth, jDay, isPersian) {
        if (converterTab == 0) {
            val gy = gYear.toIntOrNull() ?: todayInfo.gregorianYear
            val gm = (gMonth.toIntOrNull() ?: todayInfo.gregorianMonth).coerceIn(1, 12)
            val gd = (gDay.toIntOrNull() ?: todayInfo.gregorianDay).coerceIn(1, 31)
            TiamnesisCalendar.getInfoForGregorian(gy, gm, gd, isPersian)
        } else {
            val jy = jYear.toIntOrNull() ?: todayInfo.jalaliYear
            val jm = (jMonth.toIntOrNull() ?: todayInfo.jalaliMonth).coerceIn(1, 12)
            val jd = (jDay.toIntOrNull() ?: todayInfo.jalaliDay).coerceIn(1, 31)
            TiamnesisCalendar.getInfoForJalali(jy, jm, jd, isPersian)
        }
    }

    // Determine correct label for live day
    val isTodaySunday = todayInfo.dayOfWeekName == "یکشنبه" || todayInfo.dayOfWeekName == "Sunday"
    val todayDailyLabel = if (isTodaySunday) {
        if (isPersian) "انرژی روز:" else "Energy of the Day:"
    } else {
        if (isPersian) "خدایان حاکم بر روز:" else "Ruling Gods of the Day:"
    }

    // Determine correct label for converted result day
    val isConvertedSunday = convertedResult.dayOfWeekName == "یکشنبه" || convertedResult.dayOfWeekName == "Sunday"
    val convertedDailyLabel = if (isConvertedSunday) {
        if (isPersian) "انرژی روز:" else "Energy of the Day:"
    } else {
        if (isPersian) "خدایان حاکم بر روز:" else "Ruling Gods of the Day:"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tiamnesis_calendar_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header without redundant button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CosmicGold.copy(alpha = 0.15f))
                            .border(1.dp, CosmicGold.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = CosmicGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "تقویم اساطیری تیامنسیس" else "Tiamnesis Esoteric Calendar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CosmicGold
                        )
                        Text(
                            text = if (isPersian)
                                "${todayInfo.jalaliDay} ${todayInfo.monthName} ${todayInfo.jalaliYear} جلالی"
                            else
                                "${todayInfo.jalaliDay} ${todayInfo.monthName} ${todayInfo.jalaliYear} Solar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicPurple.copy(alpha = 0.15f))
                        .border(1.dp, CosmicPurple.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = todayInfo.dayOfWeekName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CosmicPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Daily Entity Banner (Live - Adaptive)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = if (isPersian) "امروز: ${todayInfo.dayOfWeekName}" else "Today: ${todayInfo.dayOfWeekName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$todayDailyLabel ",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = todayInfo.dailyEntity,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Monthly Entity Banner (Live - Adaptive)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = if (isPersian) "ماه فعلی: ${todayInfo.monthName}" else "Current Month: ${todayInfo.monthName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isPersian)
                            "خداوند حاکم: ${todayInfo.monthlyEntity.god} | کوکب: ${todayInfo.monthlyEntity.planet}"
                        else
                            "Ruling God: ${todayInfo.monthlyEntity.god} | Planet: ${todayInfo.monthlyEntity.planet}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CosmicPurple
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isPersian)
                            "انرژی ماه: ${todayInfo.monthlyEntity.energy}"
                        else
                            "Monthly Vibration: ${todayInfo.monthlyEntity.energy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            // 3. Date Converter Tool Header (No Redundant Refresh Button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = CosmicGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "ابزار تبدیل تاریخ و طالع اساطیری" else "Esoteric Date & Alignment Converter",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = converterTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = converterTab == 0,
                    onClick = { converterTab = 0 },
                    text = {
                        Text(
                            text = if (isPersian) "میلادی ← جلالی" else "Gregorian → Solar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = converterTab == 1,
                    onClick = { converterTab = 1 },
                    text = {
                        Text(
                            text = if (isPersian) "جلالی ← میلادی" else "Solar → Gregorian",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Converter Input Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (converterTab == 0) {
                    OutlinedTextField(
                        value = gYear,
                        onValueChange = { gYear = it },
                        label = { Text(if (isPersian) "سال (میلادی)" else "Year (Gregorian)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = gMonth,
                        onValueChange = { gMonth = it },
                        label = { Text(if (isPersian) "ماه" else "Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = gDay,
                        onValueChange = { gDay = it },
                        label = { Text(if (isPersian) "روز" else "Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                } else {
                    OutlinedTextField(
                        value = jYear,
                        onValueChange = { jYear = it },
                        label = { Text(if (isPersian) "سال (جلالی)" else "Year (Solar)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = jMonth,
                        onValueChange = { jMonth = it },
                        label = { Text(if (isPersian) "ماه" else "Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = jDay,
                        onValueChange = { jDay = it },
                        label = { Text(if (isPersian) "روز" else "Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Conversion and Esoteric Result Box (Rich layout matching top card)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (converterTab == 0)
                                    if (isPersian)
                                        "${convertedResult.jalaliDay} ${convertedResult.monthName} ${convertedResult.jalaliYear} جلالی"
                                    else
                                        "${convertedResult.jalaliDay} ${convertedResult.monthName} ${convertedResult.jalaliYear} Solar"
                                else
                                    if (isPersian)
                                        "${convertedResult.gregorianYear}/${convertedResult.gregorianMonth}/${convertedResult.gregorianDay} میلادی"
                                    else
                                        "${convertedResult.gregorianYear}/${convertedResult.gregorianMonth}/${convertedResult.gregorianDay} Gregorian",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (converterTab == 0)
                                    (if (isPersian) "معادل میلادی: ${convertedResult.gregorianYear}/${convertedResult.gregorianMonth}/${convertedResult.gregorianDay}" else "Gregorian: ${convertedResult.gregorianYear}/${convertedResult.gregorianMonth}/${convertedResult.gregorianDay}")
                                else
                                    (if (isPersian) "معادل جلالی: ${convertedResult.jalaliDay} ${convertedResult.monthName} ${convertedResult.jalaliYear}" else "Solar: ${convertedResult.jalaliDay} ${convertedResult.monthName} ${convertedResult.jalaliYear}"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CosmicPurple.copy(alpha = 0.18f))
                                .border(1.dp, CosmicPurple.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = convertedResult.dayOfWeekName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CosmicPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isPersian)
                            "خداوند حاکم: ${convertedResult.monthlyEntity.god} | کوکب: ${convertedResult.monthlyEntity.planet}"
                        else
                            "Ruling God: ${convertedResult.monthlyEntity.god} | Planet: ${convertedResult.monthlyEntity.planet}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CosmicPurple
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isPersian)
                            "انرژی ماه: ${convertedResult.monthlyEntity.energy}"
                        else
                            "Monthly Vibration: ${convertedResult.monthlyEntity.energy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Correct daily entity label (Ruling Gods vs Sunday Energy)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$convertedDailyLabel ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CosmicGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = convertedResult.dailyEntity,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
