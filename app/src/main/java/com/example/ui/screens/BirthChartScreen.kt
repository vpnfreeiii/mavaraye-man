package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.NatalChartEngine
import com.example.model.CityLocation
import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.viewmodel.CosmicViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BirthChartScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian

    val year by viewModel.birthYear.collectAsState()
    val month by viewModel.birthMonth.collectAsState()
    val day by viewModel.birthDay.collectAsState()
    val hour by viewModel.birthHour.collectAsState()
    val minute by viewModel.birthMinute.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val natalResult by viewModel.natalChartResult.collectAsState()

    var yearText by remember(year) { mutableStateOf(year.toString()) }
    var monthText by remember(month) { mutableStateOf(month.toString()) }
    var dayText by remember(day) { mutableStateOf(day.toString()) }
    var hourText by remember(hour) { mutableStateOf(hour.toString()) }
    var minuteText by remember(minute) { mutableStateOf(minute.toString()) }

    var cityDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isFa) "زایچه نجومی و موقعیت دقیق کواکب (Astro-Seek)" else "Natal Chart & Planetary Positions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isFa)
                        "محاسبه ریاضی طالع الصاعد (Ascendant)، برج خورشیدی، قمری و مختصات دایرةالبروج بر مبنای زمان و مختصات جغرافیایی دقیق"
                    else
                        "High-precision astronomical calculation of Ascendant, Sun, Moon, and planetary longitudes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Input 1: Date of Birth
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = CosmicGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "۱. تاریخ تولد (میلادی)" else "1. Date of Birth",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = {
                            yearText = it
                            val y = it.toIntOrNull()
                            if (y != null && y in 1900..2100) viewModel.updateBirthDate(y, month, day)
                        },
                        label = { Text(if (isFa) "سال" else "Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("input_birth_year"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = {
                            monthText = it
                            val m = it.toIntOrNull()
                            if (m != null && m in 1..12) viewModel.updateBirthDate(year, m, day)
                        },
                        label = { Text(if (isFa) "ماه" else "Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_birth_month"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = {
                            dayText = it
                            val d = it.toIntOrNull()
                            if (d != null && d in 1..31) viewModel.updateBirthDate(year, month, d)
                        },
                        label = { Text(if (isFa) "روز" else "Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_birth_day"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input 2: Time of Birth
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = CosmicPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "۲. ساعت دقیق تولد" else "2. Exact Time of Birth",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = {
                            hourText = it
                            val h = it.toIntOrNull()
                            if (h != null && h in 0..23) viewModel.updateBirthTime(h, minute)
                        },
                        label = { Text(if (isFa) "ساعت (۰ تا ۲۳)" else "Hour (0-23)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_birth_hour"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = {
                            minuteText = it
                            val m = it.toIntOrNull()
                            if (m != null && m in 0..59) viewModel.updateBirthTime(hour, m)
                        },
                        label = { Text(if (isFa) "دقیقه (۰ تا ۵۹)" else "Minute (0-59)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_birth_minute"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input 3: City of Birth
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "۳. محل تولد (شهر)" else "3. Place of Birth (City)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clickable { cityDropdownExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("city_selector_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFa) selectedCity.nameFa else selectedCity.nameEn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFa) "تغییر شهر ▼" else "Change city ▼",
                            style = MaterialTheme.typography.labelSmall,
                            color = CosmicGold
                        )
                    }

                    DropdownMenu(
                        expanded = cityDropdownExpanded,
                        onDismissRequest = { cityDropdownExpanded = false }
                    ) {
                        NatalChartEngine.PRESET_CITIES.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(if (isFa) city.nameFa else city.nameEn) },
                                onClick = {
                                    viewModel.selectCity(city)
                                    cityDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Online World City Search
        OnlineCitySearchCard(viewModel = viewModel, isFa = isFa)

        Spacer(modifier = Modifier.height(16.dp))

        // Natal Chart Results
        natalResult?.let { res ->
            NatalChartDisplay(res = res, isFa = isFa, onCopy = {
                val formatted = formatNatalExport(res, isFa)
                clipboardManager.setText(AnnotatedString(formatted))
                Toast.makeText(context, if (isFa) "زایچه نجومی کپی شد" else "Natal chart copied", Toast.LENGTH_SHORT).show()
            }, onShare = {
                val formatted = formatNatalExport(res, isFa)
                shareNatal(context, formatted, if (isFa) "زایچه نجومی" else "Natal Chart")
            })
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NatalChartDisplay(
    res: NatalChartResult,
    isFa: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_natal_chart_result"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Three Pillars: Ascendant, Sun, Moon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NatalPillarCard(
                    title = if (isFa) "طالع الصاعد (Asc)" else "Ascendant (ASC)",
                    sign = res.ascendant.zodiacSignFa,
                    degree = res.ascendant.formattedDegree,
                    symbol = res.ascendant.zodiacSymbol,
                    color = CosmicGold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                NatalPillarCard(
                    title = if (isFa) "برج خورشیدی" else "Sun Sign",
                    sign = res.sunSign.zodiacSignFa,
                    degree = res.sunSign.formattedDegree,
                    symbol = "☉ " + res.sunSign.zodiacSymbol,
                    color = ElementFire,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                NatalPillarCard(
                    title = if (isFa) "برج قمری" else "Moon Sign",
                    sign = res.moonSign.zodiacSignFa,
                    degree = res.moonSign.formattedDegree,
                    symbol = "☽ " + res.moonSign.zodiacSymbol,
                    color = ElementWater,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Visual Circular Natal Wheel Chart
            Text(
                text = if (isFa) "چارت دایره‌ای زایچه کیهانی:" else "Cosmic Natal Wheel:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .border(1.dp, CosmicGold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                NatalWheelCanvas(res = res)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Stats Row: Midheaven & Dominant Element
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isFa) "وسط‌السماء (MC):" else "Midheaven (MC):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignFa}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = CosmicPurple
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isFa) "عنصر غالب:" else "Dominant Element:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isFa) res.dominantElementFa else res.dominantElementEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = CosmicGold
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Planetary Coordinates Table List
            Text(
                text = if (isFa) "موقعیت دقیق کواکب و بیوت (Astro-Seek List):" else "Planetary Positions & Houses:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                res.planets.forEach { planet ->
                    PlanetPositionRow(planet = planet, isFa = isFa)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: Copy Text & Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_natal_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isFa) "کپی گزارش" else "Copy Report")
                }

                Button(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_natal_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicGold, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isFa) "اشتراک‌گذاری" else "Share")
                }
            }
        }
    }
}

@Composable
private fun NatalPillarCard(
    title: String,
    sign: String,
    degree: String,
    symbol: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = symbol, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = sign, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(text = degree, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PlanetPositionRow(
    planet: PlanetPosition,
    isFa: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = planet.symbol, fontSize = 16.sp, color = CosmicGold, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isFa) planet.nameFa else planet.nameEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${planet.formattedDegree} ${if (isFa) planet.zodiacSignFa else planet.zodiacSignEn}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(CosmicPurple.copy(alpha = 0.15f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isFa) "خانه ${planet.houseNumber}" else "H${planet.houseNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = CosmicPurple
                )
            }
        }
    }
}

@Composable
private fun NatalWheelCanvas(res: NatalChartResult) {
    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width / 2f - 4.dp.toPx()
        val innerRadius = outerRadius * 0.65f
        val coreRadius = outerRadius * 0.28f

        // Draw Outer Zodiac Ring
        drawCircle(
            color = Color(0xFFF5C542),
            radius = outerRadius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF8B5CF6).copy(alpha = 0.4f),
            radius = innerRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFF5C542).copy(alpha = 0.3f),
            radius = coreRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Draw 12 House Dividing Rays
        val asc = res.ascendant.longitude.toFloat()
        for (i in 0 until 12) {
            val angleDeg = (180f - (i * 30f)) * (Math.PI.toFloat() / 180f)
            val pOuter = Offset(center.x + outerRadius * cos(angleDeg), center.y - outerRadius * sin(angleDeg))
            val pInner = Offset(center.x + coreRadius * cos(angleDeg), center.y - coreRadius * sin(angleDeg))
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = pInner,
                end = pOuter,
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw Ascendant Line (Horizon: Left to Right across circle)
        val ascLeft = Offset(center.x - outerRadius, center.y)
        val ascRight = Offset(center.x + outerRadius, center.y)
        drawLine(
            color = Color(0xFF10B981),
            start = ascLeft,
            end = ascRight,
            strokeWidth = 2.5.dp.toPx()
        )

        // Draw Midheaven Line (Vertical: Top to Bottom across circle)
        val mcTop = Offset(center.x, center.y - outerRadius)
        val mcBottom = Offset(center.x, center.y + outerRadius)
        drawLine(
            color = Color(0xFF8B5CF6),
            start = mcTop,
            end = mcBottom,
            strokeWidth = 2.dp.toPx()
        )

        // Plot planets as glowing points on the chart wheel
        res.planets.forEachIndexed { idx, p ->
            val relAngle = (180f - (p.longitude.toFloat() - asc)) * (Math.PI.toFloat() / 180f)
            val dist = innerRadius + ((outerRadius - innerRadius) * ((idx % 3 + 1) / 4f))
            val pt = Offset(center.x + dist * cos(relAngle), center.y - dist * sin(relAngle))
            drawCircle(
                color = Color(0xFFF5C542),
                radius = 3.5.dp.toPx(),
                center = pt
            )
        }
    }
}

private fun formatNatalExport(res: NatalChartResult, isFa: Boolean): String {
    return buildString {
        if (isFa) {
            appendLine("✧ شناسنامه زایچه نجومی (Astro-Seek Natal Chart) ✧")
            appendLine("تاریخ و ساعت: ${res.localDateTimeStr}")
            appendLine("محل تولد: ${res.cityName}")
            appendLine("طالع الصاعد (Ascendant): ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignFa}")
            appendLine("برج خورشیدی (Sun): ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignFa}")
            appendLine("برج قمری (Moon): ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignFa}")
            appendLine("وسط‌السماء (MC): ${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignFa}")
            appendLine("عنصر غالب: ${res.dominantElementFa}")
            appendLine("--- موقعیت کواکب ---")
            res.planets.forEach {
                appendLine("${it.symbol} ${it.nameFa}: ${it.formattedDegree} ${it.zodiacSignFa} (خانه ${it.houseNumber})")
            }
        } else {
            appendLine("✧ Natal Chart Report (Astro-Seek Precision) ✧")
            appendLine("Date & Time: ${res.localDateTimeStr}")
            appendLine("Location: ${res.cityName}")
            appendLine("Ascendant (ASC): ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignEn}")
            appendLine("Sun Sign: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignEn}")
            appendLine("Moon Sign: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignEn}")
            appendLine("Midheaven (MC): ${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignEn}")
            appendLine("Dominant Element: ${res.dominantElementEn}")
            appendLine("--- Planetary Positions ---")
            res.planets.forEach {
                appendLine("${it.symbol} ${it.nameEn}: ${it.formattedDegree} ${it.zodiacSignEn} (House ${it.houseNumber})")
            }
        }
    }
}

private fun shareNatal(context: Context, text: String, subject: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}
