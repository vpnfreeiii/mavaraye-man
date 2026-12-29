package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BirthProfile
import com.example.engine.InterpretationEngine
import com.example.engine.JalaliCalendar
import com.example.engine.TraditionalZodiac
import com.example.model.NatalChartResult
import com.example.model.PlanetPosition
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicBackground
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.pressScale
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ZodiacWheel
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.CosmicViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

// --- نسبت‌های چرخ: هم در رسم و هم در تشخیص لمس استفاده می‌شوند ---
private const val OUTER_RADIUS_FACTOR = 0.47f
private const val ZODIAC_INNER_FACTOR = 0.79f
private const val PLANET_RADIUS_FACTOR = 0.665f
private const val PLANET_INNER_FACTOR = 0.565f
private const val ASPECT_RADIUS_FACTOR = 0.475f

// --- رنگ عناصر چهارگانه برای حلقه برج‌ها ---
private val WheelFire = Color(0xFFF97316)
private val WheelEarth = Color(0xFF65A30D)
private val WheelAir = Color(0xFF0284C7)
private val WheelWater = Color(0xFF6366F1)

private val ZODIAC_GLYPHS = TraditionalZodiac.SIGN_SYMBOLS

private fun elementColor(signIndex: Int): Color = when (signIndex % 4) {
    0 -> WheelFire
    1 -> WheelEarth
    2 -> WheelAir
    else -> WheelWater
}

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

/** بررسی معتبر بودن تاریخ میلادی، با در نظر گرفتن سال کبیسه */
private fun isValidGregorianDate(year: Int, month: Int, day: Int): Boolean {
    if (year !in 1900..2100 || month !in 1..12) return false
    val leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
    val maxDay = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        else -> if (leap) 29 else 28
    }
    return day in 1..maxDay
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
    val natalResult by viewModel.natalChartResult.collectAsState()
    val pickedGeo by viewModel.pickedGeo.collectAsState()
    val profiles by viewModel.profiles.collectAsState()
    val activeProfileId by viewModel.activeProfileId.collectAsState()

    val hasBirthPlace = pickedGeo != null

    var isJalaliMode by remember { mutableStateOf(isFa) }

    var yearText by remember(year) { mutableStateOf(year.toString()) }
    var monthText by remember(month) { mutableStateOf(month.toString()) }
    var dayText by remember(day) { mutableStateOf(day.toString()) }

    val jNow = remember(year, month, day) { JalaliCalendar.toJalali(year, month, day) }
    var jYearText by remember(jNow) { mutableStateOf(jNow.first.toString()) }
    var jMonthText by remember(jNow) { mutableStateOf(jNow.second.toString()) }
    var jDayText by remember(jNow) { mutableStateOf(jNow.third.toString()) }
    var dateError by remember { mutableStateOf<String?>(null) }

    var hourText by remember(hour) { mutableStateOf(hour.toString()) }
    var minuteText by remember(minute) { mutableStateOf(minute.toString()) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val applyJalali: (String, String, String) -> Unit = { ys, ms, ds ->
        val jy = normalizeDigits(ys).toIntOrNull()
        val jm = normalizeDigits(ms).toIntOrNull()
        val jd = normalizeDigits(ds).toIntOrNull()
        if (jy == null || jm == null || jd == null || jy < 1200) {
            dateError = null
        } else if (JalaliCalendar.isValidJalali(jy, jm, jd)) {
            val g = JalaliCalendar.toGregorian(jy, jm, jd)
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
        } else if (isValidGregorianDate(gy, gm, gd)) {
            viewModel.updateBirthDate(gy, gm, gd)
            dateError = null
        } else {
            dateError = if (isFa) "تاریخ میلادی معتبر نیست" else "Invalid Gregorian date"
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackground(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        AnimatedEntrance {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionHeader(
                        title = if (isFa) "زایچه نجومی و موقعیت دقیق کواکب" else "Natal Chart & Planetary Positions",
                        subtitle = if (isFa)
                            "محاسبه طالع الصاعد، برج خورشیدی، قمری و مختصات دایرةالبروج بر مبنای زمان و مکان تولد"
                        else
                            "Calculation of Ascendant, Sun, Moon and planetary longitudes",
                        icon = Icons.Default.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Floaty(amplitude = 5f) {
                        GlyphBadge(
                            glyph = "☽",
                            color = LocalCosmicPalette.current.primary,
                            size = 52.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    val palette = LocalCosmicPalette.current
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.primary.copy(alpha = 0.16f))
                            .border(
                                1.dp,
                                palette.primary.copy(alpha = 0.55f),
                                CircleShape
                            )
                            .clickable {
                                viewModel.resetBirthChart()
                                yearText = "2000"
                                monthText = "6"
                                dayText = "21"
                                val t = JalaliCalendar.toJalali(2000, 6, 21)
                                jYearText = t.first.toString()
                                jMonthText = t.second.toString()
                                jDayText = t.third.toString()
                                hourText = "12"
                                minuteText = "0"
                                dateError = null
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isFa) "ریست" else "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedEntrance(delayMillis = 70) {
        ProfilesCard(
            profiles = profiles,
            activeProfileId = activeProfileId,
            canSave = hasBirthPlace,
            isFa = isFa,
            onLoad = { profile ->
                dateError = null
                viewModel.loadProfile(profile)
            },
            onSave = { title ->
                val ok = viewModel.saveCurrentProfile(title)
                Toast.makeText(
                    context,
                    if (ok) {
                        if (isFa) "پروفایل «$title» ذخیره شد" else "Profile \"$title\" saved"
                    } else {
                        if (isFa) "اول شهر محل تولد را انتخاب کنید" else "Select the birth city first"
                    },
                    Toast.LENGTH_SHORT
                ).show()
                ok
            },
            onDelete = { profile ->
                viewModel.deleteProfile(profile.id)
                Toast.makeText(
                    context,
                    if (isFa) "پروفایل «${profile.title}» حذف شد" else "Profile \"${profile.title}\" deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedEntrance(delayMillis = 140) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "۱. تاریخ تولد" else "1. Date of Birth",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalendarModeChip(
                        label = if (isFa) "شمسی" else "Jalali (Solar)",
                        selected = isJalaliMode,
                        onClick = {
                            val t = JalaliCalendar.toJalali(year, month, day)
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
                            shape = RoundedCornerShape(16.dp)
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
                            shape = RoundedCornerShape(16.dp)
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
                            shape = RoundedCornerShape(16.dp)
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
                            shape = RoundedCornerShape(16.dp)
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
                            shape = RoundedCornerShape(16.dp)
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
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isJalaliMode) {
                        (if (isFa) "معادل میلادی: " else "Gregorian: ") + "$year/$month/$day"
                    } else {
                        (if (isFa) "معادل شمسی: " else "Jalali: ") + "${jNow.first}/${jNow.second}/${jNow.third}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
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
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedEntrance(delayMillis = 210) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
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
                        shape = RoundedCornerShape(16.dp)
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
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OnlineCitySearchCard(viewModel = viewModel, isFa = isFa)

        Spacer(modifier = Modifier.height(16.dp))

        if (hasBirthPlace) {
            natalResult?.let { res ->
                AnimatedEntrance(delayMillis = 60) {
                NatalChartDisplay(
                    res = res,
                    isFa = isFa,
                    onCopy = {
                        val formatted = formatNatalExport(res, isFa)
                        clipboardManager.setText(AnnotatedString(formatted))
                        Toast.makeText(
                            context,
                            if (isFa) "زایچه نجومی کپی شد" else "Natal chart copied",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onShare = {
                        val formatted = formatNatalExport(res, isFa)
                        shareNatal(
                            context,
                            formatted,
                            if (isFa) "زایچه نجومی" else "Natal Chart"
                        )
                    }
                )
                }
            }
        } else {
            ChooseCityHint(isFa = isFa)
        }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ======================================================================
// پروفایل‌های ذخیره‌شده
// ======================================================================

@Composable
private fun ProfilesCard(
    profiles: List<BirthProfile>,
    activeProfileId: String?,
    canSave: Boolean,
    isFa: Boolean,
    onLoad: (BirthProfile) -> Unit,
    onSave: (String) -> Boolean,
    onDelete: (BirthProfile) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var nameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<BirthProfile?>(null) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_profiles"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFa) "پروفایل افراد" else "Saved Profiles",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = {
                        nameText = profiles
                            .firstOrNull { it.id == activeProfileId }
                            ?.title
                            .orEmpty()
                        showSaveDialog = true
                    },
                    enabled = canSave,
                    modifier = Modifier.testTag("button_save_profile")
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFa) "ذخیره فعلی" else "Save current",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (profiles.isEmpty()) {
                Text(
                    text = if (isFa) {
                        "هنوز پروفایلی ذخیره نشده. بعد از وارد کردن تاریخ، ساعت و شهر، دکمه «ذخیره فعلی» را بزنید."
                    } else {
                        "No profiles yet. Enter date, time and city, then tap \"Save current\"."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profiles.forEach { profile ->
                        ProfileChip(
                            profile = profile,
                            isActive = profile.id == activeProfileId,
                            isFa = isFa,
                            onClick = { onLoad(profile) },
                            onDeleteClick = { deleteTarget = profile }
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(
                    text = if (isFa) "ذخیره پروفایل" else "Save Profile",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isFa) {
                            "یک نام انتخاب کنید؛ مثلاً خودم، همسر یا مشتری. اگر این نام قبلاً وجود داشته باشد، اطلاعاتش به‌روزرسانی می‌شود."
                        } else {
                            "Choose a name such as Me, Spouse or Client. An existing profile with the same name will be updated."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = nameText,
                        onValueChange = {
                            if (it.length <= 30) nameText = it
                        },
                        label = {
                            Text(if (isFa) "نام پروفایل" else "Profile name")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_profile_name")
                    )
                }
            },
            confirmButton = {
                GradientButton(
                    text = if (isFa) "ذخیره" else "Save",
                    onClick = {
                        if (onSave(nameText)) {
                            showSaveDialog = false
                        }
                    },
                    enabled = nameText.isNotBlank()
                )
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(if (isFa) "انصراف" else "Cancel")
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = {
                Text(
                    text = if (isFa) "حذف پروفایل" else "Delete Profile",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isFa) {
                        "پروفایل «${target.title}» حذف شود؟"
                    } else {
                        "Delete profile \"${target.title}\"?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(if (isFa) "حذف" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(if (isFa) "انصراف" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileChip(
    profile: BirthProfile,
    isActive: Boolean,
    isFa: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    val backgroundColor = if (isActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    val dateLabel = if (isFa) {
        val jalali = JalaliCalendar.toJalali(
            profile.year,
            profile.month,
            profile.day
        )
        "${jalali.first}/${jalali.second}/${jalali.third}"
    } else {
        "${profile.year}/${profile.month}/${profile.day}"
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(
                start = 12.dp,
                end = 2.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = profile.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = "$dateLabel • ${profile.cityName}",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ======================================================================
// اجزای عمومی صفحه
// ======================================================================

@Composable
private fun ChooseCityHint(isFa: Boolean) {
    val palette = LocalCosmicPalette.current
    AnimatedEntrance(delayMillis = 60) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.primary.copy(alpha = 0.10f))
            .border(
                1.dp,
                Brush.linearGradient(palette.borderGradient.map { it.copy(alpha = 0.55f) }),
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 22.dp)
            .testTag("hint_choose_city"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Floaty(amplitude = 5f) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isFa) {
                    "برای دیدن زایچه، اول شهر محل تولد را جستجو و انتخاب کنید"
                } else {
                    "Search and select the birth city to see the chart"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = palette.primary,
                textAlign = TextAlign.Center
            )
        }
    }
    }
}

@Composable
private fun CalendarModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val backgroundBrush = if (selected) {
        Brush.horizontalGradient(palette.actionGradient)
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
        )
    }

    val foregroundColor = if (selected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .pressScale(pressed)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundBrush)
            .border(
                width = 1.dp,
                brush = if (selected) {
                    Brush.linearGradient(palette.borderGradient)
                } else {
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = foregroundColor,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// ======================================================================
// نتیجه زایچه و انتخاب سیاره
// ======================================================================

@Composable
private fun NatalChartDisplay(
    res: NatalChartResult,
    isFa: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val palette = LocalCosmicPalette.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val aspects = remember(res) {
        computeAspects(res.planets.take(10))
    }

    var selectedPlanetIndex by remember(res) {
        mutableStateOf<Int?>(null)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_natal_chart_result"),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // چرخ برج‌ها با طالع صاعد مشخص‌شده
            AnimatedEntrance {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Floaty(amplitude = 5f) {
                        ZodiacWheel(
                            modifier = Modifier.size(124.dp),
                            selectedIndex = (
                                ((res.ascendant.longitude % 360.0) + 360.0) % 360.0 / 30.0
                                ).toInt().coerceIn(0, 11)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) "زایچه نجومی" else "Natal Chart",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = (if (isFa) "طالع صاعد: " else "Ascendant: ") +
                                res.ascendant.formattedDegree + " " +
                                (if (isFa) res.ascendant.zodiacSignFa else res.ascendant.zodiacSignEn) +
                                " " + res.ascendant.zodiacSymbol,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = res.cityName + " • " + res.localDateTimeStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedEntrance(
                    delayMillis = 80,
                    modifier = Modifier.weight(1f)
                ) {
                NatalPillarCard(
                    title = if (isFa) {
                        "طالع الصاعد (Asc)"
                    } else {
                        "Ascendant (ASC)"
                    },
                    sign = if (isFa) {
                        res.ascendant.zodiacSignFa
                    } else {
                        res.ascendant.zodiacSignEn
                    },
                    degree = res.ascendant.formattedDegree,
                    symbol = res.ascendant.zodiacSymbol,
                    color = palette.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                }

                Spacer(modifier = Modifier.width(6.dp))

                AnimatedEntrance(
                    delayMillis = 160,
                    modifier = Modifier.weight(1f)
                ) {
                NatalPillarCard(
                    title = if (isFa) "برج خورشیدی" else "Sun Sign",
                    sign = if (isFa) {
                        res.sunSign.zodiacSignFa
                    } else {
                        res.sunSign.zodiacSignEn
                    },
                    degree = res.sunSign.formattedDegree,
                    symbol = "☉ ${res.sunSign.zodiacSymbol}",
                    color = ElementFire,
                    modifier = Modifier.fillMaxWidth()
                )
                }

                Spacer(modifier = Modifier.width(6.dp))

                AnimatedEntrance(
                    delayMillis = 240,
                    modifier = Modifier.weight(1f)
                ) {
                NatalPillarCard(
                    title = if (isFa) "برج قمری" else "Moon Sign",
                    sign = if (isFa) {
                        res.moonSign.zodiacSignFa
                    } else {
                        res.moonSign.zodiacSignEn
                    },
                    degree = res.moonSign.formattedDegree,
                    symbol = "☽ ${res.moonSign.zodiacSymbol}",
                    color = ElementWater,
                    modifier = Modifier.fillMaxWidth()
                )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isFa) {
                    "چارت دایره‌ای زایچه کیهانی"
                } else {
                    "Cosmic Natal Wheel"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = palette.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isFa) {
                        "برای دیدن تفسیر، روی نماد سیاره یا ردیف آن بزنید."
                    } else {
                        "Tap a planet symbol or its row to read the interpretation."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                NatalWheelCanvas(
                    res = res,
                    aspects = aspects,
                    onSurface = onSurface,
                    gold = palette.primary,
                    purple = palette.secondary,
                    onPlanetClick = { index ->
                        if (index in res.planets.indices) {
                            selectedPlanetIndex = index
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isFa) {
                            "وسط‌السماء (MC)"
                        } else {
                            "Midheaven (MC)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${res.midheaven.formattedDegree} ${
                            if (isFa) {
                                res.midheaven.zodiacSignFa
                            } else {
                                res.midheaven.zodiacSignEn
                            }
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isFa) "عنصر غالب" else "Dominant Element",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isFa) {
                            res.dominantElementFa
                        } else {
                            res.dominantElementEn
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            Text(
                text = if (isFa) {
                    "موقعیت دقیق کواکب و بیوت"
                } else {
                    "Planetary Positions & Houses"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                res.planets.forEachIndexed { index, planet ->
                    PlanetPositionRow(
                        planet = planet,
                        isFa = isFa,
                        onClick = {
                            selectedPlanetIndex = index
                        }
                    )
                }
            }

            if (aspects.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                Text(
                    text = if (isFa) {
                        "اتصالات و نظرات (آسپکت‌ها)"
                    } else {
                        "Aspects"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                aspects
                    .sortedBy { it.orb }
                    .chunked(2)
                    .forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { aspect ->
                                AspectChip(
                                    left = res.planets[aspect.i].symbol,
                                    right = res.planets[aspect.j].symbol,
                                    aspect = aspect,
                                    isFa = isFa,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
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
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isFa) "کپی گزارش" else "Copy Report")
                }

                GradientButton(
                    text = if (isFa) "اشتراک‌گذاری" else "Share",
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_natal_button"),
                    icon = Icons.Default.Share
                )
            }
        }
    }

    selectedPlanetIndex?.let { index ->
        if (index in res.planets.indices) {
            PlanetInterpretationDialog(
                res = res,
                planetIndex = index,
                isFa = isFa,
                onDismiss = {
                    selectedPlanetIndex = null
                },
                onCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(
                        context,
                        if (isFa) {
                            "تفسیر سیاره کپی شد"
                        } else {
                            "Planet interpretation copied"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

@Composable
private fun PlanetInterpretationDialog(
    res: NatalChartResult,
    planetIndex: Int,
    isFa: Boolean,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit
) {
    val planet = res.planets[planetIndex]
    val report = remember(res, planetIndex, isFa) {
        InterpretationEngine.buildPlanetReport(
            res = res,
            index = planetIndex,
            isFa = isFa
        )
    }

    val dignityColor = when (report.dignityLabel) {
        "بیت (خانه خودش)",
        "شرف",
        "Domicile",
        "Exaltation" -> Color(0xFF059669)

        "وبال",
        "هبوط",
        "Detriment",
        "Fall" -> Color(0xFFDC2626)

        else -> MaterialTheme.colorScheme.primary
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = planet.symbol,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = report.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                InterpretationSection(
                    title = if (isFa) "معنی این سیاره" else "Planet Meaning",
                    body = report.coreText,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                InterpretationSection(
                    title = if (isFa) "سیاره در برج" else "Planet in Sign",
                    body = report.signText,
                    color = elementColor(
                        InterpretationEngine.signIndex(planet.longitude)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                InterpretationSection(
                    title = if (isFa) {
                        "سیاره در خانه ${planet.houseNumber}"
                    } else {
                        "Planet in House ${planet.houseNumber}"
                    },
                    body = report.houseText,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                InterpretationSection(
                    title = if (isFa) {
                        "قوت و ضعف: ${report.dignityLabel}"
                    } else {
                        "Dignity: ${report.dignityLabel}"
                    },
                    body = report.dignityText,
                    color = dignityColor
                )

                report.retroText?.let { retroText ->
                    Spacer(modifier = Modifier.height(10.dp))

                    InterpretationSection(
                        title = if (isFa) {
                            "حرکت رجعی ℞"
                        } else {
                            "Retrograde Motion ℞"
                        },
                        body = retroText,
                        color = Color(0xFF7C3AED)
                    )
                }

                if (report.aspectLines.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isFa) {
                            "نظرات و اتصالات این سیاره"
                        } else {
                            "Planet Aspects"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    report.aspectLines.forEach { line ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant
                                        .copy(alpha = 0.45f)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            GradientButton(
                text = if (isFa) "کپی تفسیر" else "Copy",
                onClick = {
                    onCopy(report.plainText)
                },
                icon = Icons.Default.ContentCopy
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isFa) "بستن" else "Close")
            }
        }
    )
}

@Composable
private fun InterpretationSection(
    title: String,
    body: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.08f))
            .border(
                1.dp,
                color.copy(alpha = 0.3f),
                RoundedCornerShape(16.dp)
            )
            .padding(11.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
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
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.12f))
            .border(
                1.dp,
                color.copy(alpha = 0.4f),
                RoundedCornerShape(16.dp)
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = color,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = symbol,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = sign,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = degree,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlanetPositionRow(
    planet: PlanetPosition,
    isFa: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("planet_row_${planet.nameEn.lowercase()}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = planet.symbol,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = if (isFa) planet.nameFa else planet.nameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (isFa) {
                        "برای تفسیر لمس کنید"
                    } else {
                        "Tap for interpretation"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${planet.formattedDegree} ${
                    if (isFa) {
                        planet.zodiacSignFa
                    } else {
                        planet.zodiacSignEn
                    }
                }",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (planet.isRetrograde) {
                    Text(
                        text = "℞",
                        color = Color(0xFF7C3AED),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isFa) {
                            "خانه ${planet.houseNumber}"
                        } else {
                            "H${planet.houseNumber}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(modifier = Modifier.width(5.dp))

                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// ======================================================================
// آسپکت‌ها
// ======================================================================

private enum class AspectKind(
    val angle: Double,
    val orb: Double,
    val glyph: String,
    val faName: String,
    val enName: String
) {
    CONJUNCTION(
        0.0,
        8.0,
        "☌",
        "مقارنه",
        "Conjunction"
    ),
    SEXTILE(
        60.0,
        6.0,
        "⚹",
        "تسدیس",
        "Sextile"
    ),
    SQUARE(
        90.0,
        7.0,
        "□",
        "تربیع",
        "Square"
    ),
    TRINE(
        120.0,
        8.0,
        "△",
        "تثلیث",
        "Trine"
    ),
    OPPOSITION(
        180.0,
        8.0,
        "☍",
        "مقابله",
        "Opposition"
    )
}

private data class ChartAspect(
    val i: Int,
    val j: Int,
    val kind: AspectKind,
    val orb: Double
)

private fun aspectColor(kind: AspectKind): Color = when (kind) {
    AspectKind.OPPOSITION,
    AspectKind.SQUARE -> Color(0xFFDC2626)

    AspectKind.TRINE -> Color(0xFF2563EB)
    AspectKind.SEXTILE -> Color(0xFF059669)
    AspectKind.CONJUNCTION -> Color(0xFF7C3AED)
}

private fun computeAspects(
    planets: List<PlanetPosition>
): List<ChartAspect> {
    val result = mutableListOf<ChartAspect>()

    for (i in planets.indices) {
        for (j in i + 1 until planets.size) {
            var distance = abs(
                planets[i].longitude - planets[j].longitude
            ) % 360.0

            if (distance > 180.0) {
                distance = 360.0 - distance
            }

            val matched = AspectKind.entries
                .map { kind ->
                    kind to abs(distance - kind.angle)
                }
                .filter { pair ->
                    pair.second <= pair.first.orb
                }
                .minByOrNull { pair ->
                    pair.second
                }

            if (matched != null) {
                result.add(
                    ChartAspect(
                        i = i,
                        j = j,
                        kind = matched.first,
                        orb = matched.second
                    )
                )
            }
        }
    }

    return result
}

@Composable
private fun AspectChip(
    left: String,
    right: String,
    aspect: ChartAspect,
    isFa: Boolean,
    modifier: Modifier = Modifier
) {
    val color = aspectColor(aspect.kind)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(
                1.dp,
                color.copy(alpha = 0.45f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$left ${aspect.kind.glyph} $right",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = (
                    if (isFa) {
                        aspect.kind.faName
                    } else {
                        aspect.kind.enName
                    }
                ) + "  " + String.format("%.1f°", aspect.orb),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ======================================================================
// محاسبات و رسم چرخ
// ======================================================================

private fun normalizeAngle(value: Double): Double {
    var result = value % 360.0
    if (result < 0.0) {
        result += 360.0
    }
    return result
}

private fun spreadPlanetLongitudes(
    planets: List<PlanetPosition>,
    minimumGap: Double = 7.5
): List<Double> {
    if (planets.size <= 1) {
        return planets.map { it.longitude }
    }

    val sortedIndices = planets.indices.sortedBy {
        normalizeAngle(planets[it].longitude)
    }

    var largestGap = -1.0
    var startPosition = 0

    for (position in sortedIndices.indices) {
        val current = normalizeAngle(
            planets[sortedIndices[position]].longitude
        )
        val nextPosition = (position + 1) % sortedIndices.size
        val next = normalizeAngle(
            planets[sortedIndices[nextPosition]].longitude
        ) + if (nextPosition == 0) 360.0 else 0.0

        val gap = next - current

        if (gap > largestGap) {
            largestGap = gap
            startPosition = nextPosition
        }
    }

    val ordered = List(sortedIndices.size) { offset ->
        sortedIndices[
            (startPosition + offset) % sortedIndices.size
        ]
    }

    val unwrapped = DoubleArray(ordered.size)

    for (i in ordered.indices) {
        var value = normalizeAngle(planets[ordered[i]].longitude)

        if (i > 0) {
            while (value < unwrapped[i - 1]) {
                value += 360.0
            }
        }

        unwrapped[i] = value
    }

    val displayed = unwrapped.copyOf()

    repeat(5) {
        for (i in 1 until displayed.size) {
            val gap = displayed[i] - displayed[i - 1]

            if (gap < minimumGap) {
                val shift = (minimumGap - gap) / 2.0
                displayed[i - 1] -= shift
                displayed[i] += shift
            }
        }

        for (i in displayed.size - 2 downTo 0) {
            val gap = displayed[i + 1] - displayed[i]

            if (gap < minimumGap) {
                val shift = (minimumGap - gap) / 2.0
                displayed[i] -= shift
                displayed[i + 1] += shift
            }
        }
    }

    val output = MutableList(planets.size) { 0.0 }

    ordered.forEachIndexed { position, originalIndex ->
        output[originalIndex] = normalizeAngle(displayed[position])
    }

    return output
}

private fun polarPoint(
    center: Offset,
    radius: Float,
    longitude: Double,
    ascendantLongitude: Double
): Offset {
    val angle = Math.toRadians(
        180.0 - normalizeAngle(
            longitude - ascendantLongitude
        )
    )

    return Offset(
        x = center.x + radius * cos(angle).toFloat(),
        y = center.y - radius * sin(angle).toFloat()
    )
}

private fun DrawScope.drawCenteredText(
    text: String,
    point: Offset,
    color: Color,
    textSize: Float,
    bold: Boolean = false
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        this.textSize = textSize
        this.textAlign = Paint.Align.CENTER
        this.typeface = if (bold) {
            Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        } else {
            Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
    }

    val baseline = point.y -
        (paint.ascent() + paint.descent()) / 2f

    drawContext.canvas.nativeCanvas.drawText(
        text,
        point.x,
        baseline,
        paint
    )
}

@Composable
private fun NatalWheelCanvas(
    res: NatalChartResult,
    aspects: List<ChartAspect>,
    onSurface: Color,
    gold: Color,
    purple: Color,
    onPlanetClick: (Int) -> Unit
) {
    val displayedLongitudes = remember(res) {
        spreadPlanetLongitudes(res.planets)
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(res, displayedLongitudes) {
                detectTapGestures { tap ->
                    if (res.planets.isEmpty()) {
                        return@detectTapGestures
                    }

                    val diameter = min(
                        size.width,
                        size.height
                    ).toFloat()

                    val center = Offset(
                        size.width / 2f,
                        size.height / 2f
                    )

                    val outerRadius =
                        diameter * OUTER_RADIUS_FACTOR

                    val planetRadius =
                        outerRadius * PLANET_RADIUS_FACTOR

                    val ascendantLongitude =
                        res.ascendant.longitude

                    var nearestIndex = -1
                    var nearestDistance = Float.MAX_VALUE

                    displayedLongitudes.forEachIndexed {
                            index,
                            longitude ->

                        val point = polarPoint(
                            center = center,
                            radius = planetRadius,
                            longitude = longitude,
                            ascendantLongitude = ascendantLongitude
                        )

                        val distance = hypot(
                            tap.x - point.x,
                            tap.y - point.y
                        )

                        if (distance < nearestDistance) {
                            nearestDistance = distance
                            nearestIndex = index
                        }
                    }

                    val allowedDistance =
                        (diameter * 0.075f).coerceAtLeast(28f)

                    if (
                        nearestIndex >= 0 &&
                        nearestDistance <= allowedDistance
                    ) {
                        onPlanetClick(nearestIndex)
                    }
                }
            }
            .padding(4.dp)
    ) {
        val diameter = min(size.width, size.height)
        val center = Offset(
            size.width / 2f,
            size.height / 2f
        )

        val outerRadius =
            diameter * OUTER_RADIUS_FACTOR

        val zodiacInnerRadius =
            outerRadius * ZODIAC_INNER_FACTOR

        val planetRadius =
            outerRadius * PLANET_RADIUS_FACTOR

        val planetInnerRadius =
            outerRadius * PLANET_INNER_FACTOR

        val aspectRadius =
            outerRadius * ASPECT_RADIUS_FACTOR

        val zodiacBandWidth =
            outerRadius - zodiacInnerRadius

        val zodiacBandMiddle =
            zodiacInnerRadius + zodiacBandWidth / 2f

        val ascendantLongitude =
            res.ascendant.longitude

        val arcTopLeft = Offset(
            center.x - zodiacBandMiddle,
            center.y - zodiacBandMiddle
        )

        val arcSize = Size(
            zodiacBandMiddle * 2f,
            zodiacBandMiddle * 2f
        )

        drawCircle(
            color = onSurface.copy(alpha = 0.035f),
            radius = outerRadius,
            center = center
        )

        for (signIndex in 0 until 12) {
            val startLongitude = signIndex * 30.0
            val startAngle = normalizeAngle(
                startLongitude -
                    ascendantLongitude +
                    180.0
            ).toFloat()

            drawArc(
                color = elementColor(signIndex)
                    .copy(alpha = 0.22f),
                startAngle = startAngle,
                sweepAngle = 30f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = zodiacBandWidth)
            )
        }

        drawCircle(
            color = onSurface.copy(alpha = 0.72f),
            radius = outerRadius,
            center = center,
            style = Stroke(width = 1.4.dp.toPx())
        )

        drawCircle(
            color = onSurface.copy(alpha = 0.55f),
            radius = zodiacInnerRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        drawCircle(
            color = onSurface.copy(alpha = 0.22f),
            radius = planetInnerRadius,
            center = center,
            style = Stroke(width = 0.8.dp.toPx())
        )

        drawCircle(
            color = onSurface.copy(alpha = 0.18f),
            radius = aspectRadius,
            center = center,
            style = Stroke(width = 0.7.dp.toPx())
        )

        for (degree in 0 until 360 step 5) {
            val tickLength = when {
                degree % 30 == 0 ->
                    zodiacBandWidth * 0.32f

                degree % 10 == 0 ->
                    zodiacBandWidth * 0.22f

                else ->
                    zodiacBandWidth * 0.13f
            }

            val outerPoint = polarPoint(
                center,
                outerRadius,
                degree.toDouble(),
                ascendantLongitude
            )

            val innerPoint = polarPoint(
                center,
                outerRadius - tickLength,
                degree.toDouble(),
                ascendantLongitude
            )

            drawLine(
                color = onSurface.copy(
                    alpha = if (degree % 30 == 0) {
                        0.75f
                    } else {
                        0.38f
                    }
                ),
                start = outerPoint,
                end = innerPoint,
                strokeWidth = if (degree % 30 == 0) {
                    1.2.dp.toPx()
                } else {
                    0.65.dp.toPx()
                }
            )
        }

        for (signIndex in 0 until 12) {
            val boundaryLongitude =
                signIndex * 30.0

            val boundaryOuter = polarPoint(
                center,
                outerRadius,
                boundaryLongitude,
                ascendantLongitude
            )

            val boundaryInner = polarPoint(
                center,
                zodiacInnerRadius,
                boundaryLongitude,
                ascendantLongitude
            )

            drawLine(
                color = onSurface.copy(alpha = 0.62f),
                start = boundaryInner,
                end = boundaryOuter,
                strokeWidth = 1.dp.toPx()
            )

            val glyphPoint = polarPoint(
                center,
                zodiacBandMiddle,
                boundaryLongitude + 15.0,
                ascendantLongitude
            )

            drawCenteredText(
                text = ZODIAC_GLYPHS[signIndex],
                point = glyphPoint,
                color = elementColor(signIndex),
                textSize = diameter * 0.05f,
                bold = true
            )
        }

        val aspectPlanets = res.planets.take(10)

        aspects.forEach { aspect ->
            if (
                aspect.i < aspectPlanets.size &&
                aspect.j < aspectPlanets.size
            ) {
                val first = polarPoint(
                    center,
                    aspectRadius,
                    aspectPlanets[aspect.i].longitude,
                    ascendantLongitude
                )

                val second = polarPoint(
                    center,
                    aspectRadius,
                    aspectPlanets[aspect.j].longitude,
                    ascendantLongitude
                )

                drawLine(
                    color = aspectColor(aspect.kind)
                        .copy(alpha = 0.72f),
                    start = first,
                    end = second,
                    strokeWidth = when (aspect.kind) {
                        AspectKind.OPPOSITION,
                        AspectKind.SQUARE ->
                            1.15.dp.toPx()

                        else ->
                            0.9.dp.toPx()
                    }
                )
            }
        }

        if (res.houses.isNotEmpty()) {
            res.houses.forEachIndexed {
                    index,
                    cuspLongitude ->

                val end = polarPoint(
                    center,
                    zodiacInnerRadius,
                    cuspLongitude,
                    ascendantLongitude
                )

                val isAscAxis =
                    index == 0 || index == 6

                val isMcAxis =
                    index == 3 || index == 9

                val lineColor = when {
                    isAscAxis -> gold
                    isMcAxis -> purple
                    else -> onSurface.copy(alpha = 0.38f)
                }

                drawLine(
                    color = lineColor,
                    start = center,
                    end = end,
                    strokeWidth = when {
                        isAscAxis -> 2.1.dp.toPx()
                        isMcAxis -> 1.8.dp.toPx()
                        else -> 0.75.dp.toPx()
                    }
                )

                val nextCusp = res.houses[
                    (index + 1) % res.houses.size
                ]

                val houseSpan = normalizeAngle(
                    nextCusp - cuspLongitude
                )

                val middleLongitude = normalizeAngle(
                    cuspLongitude + houseSpan / 2.0
                )

                val numberPoint = polarPoint(
                    center,
                    aspectRadius * 0.86f,
                    middleLongitude,
                    ascendantLongitude
                )

                drawCenteredText(
                    text = (index + 1).toString(),
                    point = numberPoint,
                    color = onSurface.copy(alpha = 0.75f),
                    textSize = diameter * 0.027f,
                    bold = true
                )
            }
        }

        val acPoint = polarPoint(
            center,
            outerRadius * 0.91f,
            res.ascendant.longitude,
            ascendantLongitude
        )

        drawCenteredText(
            text = "AC",
            point = acPoint,
            color = gold,
            textSize = diameter * 0.03f,
            bold = true
        )

        val mcPoint = polarPoint(
            center,
            outerRadius * 0.91f,
            res.midheaven.longitude,
            ascendantLongitude
        )

        drawCenteredText(
            text = "MC",
            point = mcPoint,
            color = purple,
            textSize = diameter * 0.03f,
            bold = true
        )

        res.planets.forEachIndexed { index, planet ->
            val trueOuterPoint = polarPoint(
                center,
                zodiacInnerRadius - 1.5.dp.toPx(),
                planet.longitude,
                ascendantLongitude
            )

            val trueInnerPoint = polarPoint(
                center,
                planetInnerRadius,
                planet.longitude,
                ascendantLongitude
            )

            val displayedPoint = polarPoint(
                center,
                planetRadius,
                displayedLongitudes[index],
                ascendantLongitude
            )

            drawLine(
                color = gold.copy(alpha = 0.82f),
                start = trueOuterPoint,
                end = trueInnerPoint,
                strokeWidth = 0.85.dp.toPx()
            )

            drawLine(
                color = onSurface.copy(alpha = 0.42f),
                start = trueInnerPoint,
                end = displayedPoint,
                strokeWidth = 0.65.dp.toPx()
            )

            drawCircle(
                color = gold.copy(alpha = 0.16f),
                radius = diameter * 0.034f,
                center = displayedPoint
            )

            drawCircle(
                color = gold,
                radius = 1.8.dp.toPx(),
                center = trueOuterPoint
            )

            val planetSymbol = planet.symbol +
                if (planet.isRetrograde) "℞" else ""

            drawCenteredText(
                text = planetSymbol,
                point = Offset(
                    displayedPoint.x,
                    displayedPoint.y -
                        diameter * 0.012f
                ),
                color = onSurface,
                textSize = diameter * 0.044f,
                bold = true
            )

            drawCenteredText(
                text = "${planet.degreeInSign.toInt()}°",
                point = Offset(
                    displayedPoint.x,
                    displayedPoint.y +
                        diameter * 0.031f
                ),
                color = gold,
                textSize = diameter * 0.022f,
                bold = true
            )
        }

        drawCircle(
            color = onSurface.copy(alpha = 0.1f),
            radius = 2.dp.toPx(),
            center = center
        )
    }
}

// ======================================================================
// خروجی متنی و اشتراک‌گذاری
// ======================================================================

private fun formatNatalExport(
    res: NatalChartResult,
    isFa: Boolean
): String {
    val aspects = computeAspects(
        res.planets.take(10)
    )

    return buildString {
        if (isFa) {
            appendLine("✧ ماورای من | شناسنامه زایچه نجومی ✧")
            appendLine(
                "تاریخ و ساعت: ${res.localDateTimeStr}"
            )
            appendLine("محل تولد: ${res.cityName}")
            appendLine(
                "طالع الصاعد: ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignFa}"
            )
            appendLine(
                "برج خورشیدی: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignFa}"
            )
            appendLine(
                "برج قمری: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignFa}"
            )
            appendLine(
                "وسط‌السماء (MC): ${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignFa}"
            )
            appendLine(
                "عنصر غالب: ${res.dominantElementFa}"
            )
            appendLine("--- موقعیت کواکب ---")

            res.planets.forEach { planet ->
                val retro = if (planet.isRetrograde) {
                    " رجعی ℞"
                } else {
                    ""
                }

                appendLine(
                    "${planet.symbol} ${planet.nameFa}: " +
                        "${planet.formattedDegree} " +
                        "${planet.zodiacSignFa} " +
                        "(خانه ${planet.houseNumber})$retro"
                )
            }

            if (aspects.isNotEmpty()) {
                appendLine("--- اتصالات و نظرات ---")

                aspects
                    .sortedBy { it.orb }
                    .forEach { aspect ->
                        val first =
                            res.planets[aspect.i]

                        val second =
                            res.planets[aspect.j]

                        appendLine(
                            "${first.symbol} " +
                                "${aspect.kind.glyph} " +
                                "${second.symbol}: " +
                                "${aspect.kind.faName}، " +
                                "خطا ${
                                    String.format(
                                        "%.1f",
                                        aspect.orb
                                    )
                                }°"
                        )
                    }
            }
        } else {
            appendLine("✧ Mavaraye Man | Natal Chart Report ✧")
            appendLine(
                "Date & Time: ${res.localDateTimeStr}"
            )
            appendLine("Location: ${res.cityName}")
            appendLine(
                "Ascendant: ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignEn}"
            )
            appendLine(
                "Sun Sign: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignEn}"
            )
            appendLine(
                "Moon Sign: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignEn}"
            )
            appendLine(
                "Midheaven: ${res.midheaven.formattedDegree} ${res.midheaven.zodiacSignEn}"
            )
            appendLine(
                "Dominant Element: ${res.dominantElementEn}"
            )
            appendLine("--- Planetary Positions ---")

            res.planets.forEach { planet ->
                val retro = if (planet.isRetrograde) {
                    " Retrograde ℞"
                } else {
                    ""
                }

                appendLine(
                    "${planet.symbol} ${planet.nameEn}: " +
                        "${planet.formattedDegree} " +
                        "${planet.zodiacSignEn} " +
                        "(House ${planet.houseNumber})$retro"
                )
            }

            if (aspects.isNotEmpty()) {
                appendLine("--- Aspects ---")

                aspects
                    .sortedBy { it.orb }
                    .forEach { aspect ->
                        val first =
                            res.planets[aspect.i]

                        val second =
                            res.planets[aspect.j]

                        appendLine(
                            "${first.symbol} " +
                                "${aspect.kind.glyph} " +
                                "${second.symbol}: " +
                                "${aspect.kind.enName}, " +
                                "orb ${
                                    String.format(
                                        "%.1f",
                                        aspect.orb
                                    )
                                }°"
                        )
                    }
            }
        }
    }
}

private fun shareNatal(
    context: Context,
    text: String,
    subject: String
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }

    context.startActivity(
        Intent.createChooser(intent, subject)
    )
}
