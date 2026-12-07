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
import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.viewmodel.CosmicViewModel
import kotlin.math.cos
import kotlin.math.sin

/** تبدیل ارقام فارسی و عربی به ارقام انگلیسی */
private fun normalizeDigits(input: String): String {
    val sb = StringBuilder()
    for (ch in input) {
        when (ch) {
            in '\u06F0'..'\u06F9' -> sb.append('0' + (ch - '\u06F0'))
            in '\u0660'..'\u0669' -> sb.append('0' + (ch - '\u0660'))
            else -> sb.append(ch)
        }
    }
    return sb.toString().trim()
}

/** تبدیل دقیق تاریخ شمسی و میلادی (مستقل از فایل‌های دیگر) */
private object JalaliConverter {

    fun toJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val safeGm = gm.coerceIn(1, 12)
        val gy2 = if (safeGm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 +
            (gy2 + 399) / 400 + gd + gdm[safeGm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return Triple(jy, jm, jd)
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val y = jy + 1595
        var days = -355668 + 365 * y + (y / 33) * 8 + ((y % 33) + 3) / 4 + jd +
            (if (jm < 7) (jm - 1) * 31 else (jm - 7) * 30 + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days--
            gy += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val leap = (gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0
        val months = intArrayOf(0, 31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 13 && gd > months[gm]) {
            gd -= months[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    fun isValidJalali(jy: Int, jm: Int, jd: Int): Boolean {
        if (jy !in 1200..1500) return false
        if (jm !in 1..12) return false
        val maxDay = if (jm <= 6) 31 else 30
        if (jd !in 1..maxDay) return false
        if (jm == 12 && jd == 30) {
            val g = toGregorian(jy, jm, jd)
            return toJalali(g.first, g.second, g.third) == Triple(jy, jm, jd)
        }
        return true
    }
}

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

    // حالت تقویم: اگر زبان فارسی باشد، پیش‌فرض شمسی است
    var isJalaliMode by remember { mutableStateOf(isFa) }

    var yearText by remember(year) { mutableStateOf(year.toString()) }
    var monthText by remember(month) { mutableStateOf(month.toString()) }
    var dayText by remember(day) { mutableStateOf(day.toString()) }

    val startJ = remember { JalaliConverter.toJalali(year, month, day) }
    var jYearText by remember { mutableStateOf(startJ.first.toString()) }
    var jMonthText by remember { mutableStateOf(startJ.second.toString()) }
    var jDayText by remember { mutableStateOf(startJ.third.toString()) }
    var dateError by remember { mutableStateOf<String?>(null) }

    var hourText by remember(hour) { mutableStateOf(hour.toString()) }
    var minuteText by remember(minute) { mutableStateOf(minute.toString()) }

    var cityDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val applyJalali: (String, String, String) -> Unit = { ys, ms, ds ->
        val jy = normalizeDigits(ys).toIntOrNull()
        val jm = normalizeDigits(ms).toIntOrNull()
        val jd = normalizeDigits(ds).toIntOrNull()
        if (jy == null || jm == null || jd == null || jy < 1200) {
            dateError = null
        } else if (JalaliConverter.isValidJalali(jy, jm, jd)) {
            val g = JalaliConverter.toGregorian(jy, jm, jd)
            viewModel.updateBirthDate(g.first, g.second, g.third)
            dateError = null
        } else {
            dateError = if (isFa) "تاریخ شمسی معتبر نیست" else "Invalid Jalali date"
        }
    }

    val applyGregorian: (String, String, String) -> Unit = { ys, ms, ds ->
        val gy = normalizeDigits(ys).toIntOrNull()
        val gm = normalizeDigits(ms).toIntOrNull()
        val gd = normalizeDigits(ds).toIntOrNull()
        if (gy == null || gm == null || gd == null || gy < 1900) {
            dateError = null
        } else if (gy in 1900..2100 && gm in 1..12 && gd in 1..31) {
            viewModel.updateBirthDate(gy, gm, gd)
            dateError = null
        } else {
            dateError = if (isFa) "تاریخ میلادی معتبر نیست" else "Invalid Gregorian date"
        }
    }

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
                    text = if (isFa) "زایچه نجومی و موقعیت دقیق کواکب" else "Natal Chart & Planetary Positions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isFa)
                        "محاسبه طالع الصاعد، برج خورشیدی، قمری و مختصات دایرةالبروج بر مبنای زمان و مکان تولد"
                    else
                        "Calculation of Ascendant, Sun, Moon and planetary longitudes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Input 1: Date of Birth (Jalali or Gregorian)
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
                        text = if (isFa) "۱. تاریخ تولد" else "1. Date of Birth",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // دکمه‌های انتخاب نوع تقویم
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalendarModeChip(
                        label = if (isFa) "شمسی" else "Jalali (Solar)",
                        selected = isJalaliMode,
                        onClick = {
                            val t = JalaliConverter.toJalali(year, month, day)
                            jYearText = t.first.toString()
                            jMonthText = t.second.toString()
                            jDayText = t.third.toString()
                            dateError = null
                            isJalaliMode = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_jalali")
                    )
                    CalendarModeChip(
                        label = if (isFa) "میلادی" else "Gregorian",
                        selected = !isJalaliMode,
                        onClick = {
                            yearText = year.toString()
                            monthText = month.toString()
                            dayText = day.toString()
                            dateError = null
                            isJalaliMode = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_gregorian")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isJalaliMode) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = jYearText,
                            onValueChange = {
                                jYearText = it
                                applyJalali(it, jMonthText, jDayText)
                            },
                            label = { Text(if (isFa) "سال" else "Year") },
                            placeholder = { Text("1374") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("input_birth_jyear"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = jMonthText,
                            onValueChange = {
                                jMonthText = it
                                applyJalali(jYearText, it, jDayText)
                            },
                            label = { Text(if (isFa) "ماه" else "Month") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_birth_jmonth"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = jDayText,
                            onValueChange = {
                                jDayText = it
                                applyJalali(jYearText, jMonthText, it)
                            },
                            label = { Text(if (isFa) "روز" else "Day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_birth_jday"),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = {
                                yearText = it
                                applyGregorian(it, monthText, dayText)
                            },
                            label = { Text(if (isFa) "سال" else "Year") },
                            placeholder = { Text("1995") },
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
                                applyGregorian(yearText, it, dayText)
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
                                applyGregorian(yearText, monthText, it)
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

                Spacer(modifier = Modifier.height(8.dp))

                // نمایش تاریخ معادل
                val jEq = JalaliConverter.toJalali(year, month, day)
                Text(
                    text = if (isJalaliMode) {
                        (if (isFa) "معادل میلادی: " else "Gregorian: ") + "$year/$month/$day"
                    } else {
                        (if (isFa) "معادل شمسی: " else "Jalali: ") + "${jEq.first}/${jEq.second}/${jEq.third}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicGold,
                    fontWeight = FontWeight.Bold
                )

                dateError?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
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
                            val h = normalizeDigits(it).toIntOrNull()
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
                            val m = normalizeDigits(it).toIntOrNull()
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
private fun CalendarModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) CosmicGold else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val fg = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                1.dp,
                if (selected) CosmicGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium
        )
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

            Text(
                text = if (isFa) "موقعیت دقیق کواکب و بیوت:" else "Planetary Positions & Houses:",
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

        drawLine(
            color = Color(0xFF10B981),
            start = Offset(center.x - outerRadius, center.y),
            end = Offset(center.x + outerRadius, center.y),
            strokeWidth = 2.5.dp.toPx()
        )

        drawLine(
            color = Color(0xFF8B5CF6),
            start = Offset(center.x, center.y - outerRadius),
            end = Offset(center.x, center.y + outerRadius),
            strokeWidth = 2.dp.toPx()
        )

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
            appendLine("✧ شناسنامه زایچه نجومی ✧")
            appendLine("تاریخ و ساعت: ${res.localDateTimeStr}")
            appendLine("محل تولد: ${res.cityName}")
            appendLine("طالع الصاعد: ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignFa}")
            appendLine("برج خورشیدی: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignFa}")
            appendLine("برج قمری: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignFa}")
            appendLine("وسط‌السماء (MC): ${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignFa}")
            appendLine("عنصر غالب: ${res.dominantElementFa}")
            appendLine("--- موقعیت کواکب ---")
            res.planets.forEach {
                appendLine("${it.symbol} ${it.nameFa}: ${it.formattedDegree} ${it.zodiacSignFa} (خانه ${it.houseNumber})")
            }
        } else {
            appendLine("✧ Natal Chart Report ✧")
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
