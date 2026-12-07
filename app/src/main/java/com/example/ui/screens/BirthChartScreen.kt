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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.engine.TiamnesisCalendar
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
    return sb.toString()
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

    // حالت تقویم: شمسی یا میلادی
    var isJalaliMode by remember { mutableStateOf(isFa) }

    var yearText by remember(year) { mutableStateOf(year.toString()) }
    var monthText by remember(month) { mutableStateOf(month.toString()) }
    var dayText by remember(day) { mutableStateOf(day.toString()) }

    var jYearText by remember { mutableStateOf("") }
    var jMonthText by remember { mutableStateOf("") }
    var jDayText by remember { mutableStateOf("") }

    var hourText by remember(hour) { mutableStateOf(hour.toString()) }
    var minuteText by remember(minute) { mutableStateOf(minute.toString()) }

    var cityDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // معادل شمسی تاریخ میلادی فعلی
    val jNow = TiamnesisCalendar.gregorianToJalali(year, month, day)

    // وقتی وارد حالت شمسی می‌شویم، کادرها با تاریخ فعلی پر شوند
    LaunchedEffect(isJalaliMode) {
        if (isJalaliMode) {
            val t = TiamnesisCalendar.gregorianToJalali(year, month, day)
            jYearText = t.first.toString()
            jMonthText = t.second.toString()
            jDayText = t.third.toString()
        }
    }

    val applyJalali: (String, String, String) -> Unit = { ys, ms, ds ->
        val jy = normalizeDigits(ys).trim().toIntOrNull()
        val jm = normalizeDigits(ms).trim().toIntOrNull()
        val jd = normalizeDigits(ds).trim().toIntOrNull()
        if (jy != null && jm != null && jd != null && jy in 1200..1500 && jm in 1..12) {
            val maxDay = if (jm <= 6) 31 else 30
            if (jd in 1..maxDay) {
                val g = TiamnesisCalendar.jalaliToGregorian(jy, jm, jd)
                viewModel.updateBirthDate(g.first, g.second, g.third)
            }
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

                // Calendar type switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalendarModeChip(
                        label = if (isFa) "شمسی (جلالی)" else "Solar (Jalali)",
                        selected = isJalaliMode,
                        onClick = { isJalaliMode = true },
                        modifier = Modifier.weight(1f)
                    )
                    CalendarModeChip(
                        label = if (isFa) "میلادی" else "Gregorian",
                        selected = !isJalaliMode,
                        onClick = { isJalaliMode = false },
                        modifier = Modifier.weight(1f)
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
                            label = { Text(if (isFa) "سال شمسی" else "Jalali Year") },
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

                    Spacer(modifier = Modifier.height(6.dp))

                    val jmName = TiamnesisCalendar.JALALI_MONTH_NAMES_FA[jNow.second.coerceIn(1, 12)]
                    Text(
                        text = if (isFa)
                            "ماه: $jmName  •  معادل میلادی: $year/$month/$day"
                        else
                            "Gregorian equivalent: $year/$month/$day",
                        style = MaterialTheme.typography.bodySmall,
                        color = CosmicGold,
                        fontSize = 11.sp
                    )
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = {
                                yearText = it
                                val y = normalizeDigits(it).trim().toIntOrNull()
                                if (y != null && y in 1900..2100) viewModel.updateBirthDate(y, month, day)
                            },
                            label = { Text(if (isFa) "سال میلادی" else "Year") },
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
                                val m = normalizeDigits(it).trim().toIntOrNull()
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
                                val d = normalizeDigits(it).trim().toIntOrNull()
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

                    Spacer(modifier = Modifier.height(6.dp))

                    val jmName = TiamnesisCalendar.JALALI_MONTH_NAMES_FA[jNow.second.coerceIn(1, 12)]
                    Text(
                        text = if (isFa)
                            "معادل شمسی: ${jNow.first}/${jNow.second}/${jNow.third}  ($jmName)"
                        else
                            "Jalali equivalent: ${jNow.first}/${jNow.second}/${jNow.third}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CosmicGold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier =
