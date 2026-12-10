package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AstroCalendarData
import com.example.engine.AstroCalendarEngine
import com.example.engine.AstroEvent
import com.example.engine.AstroEventType
import com.example.engine.AstroJalali
import com.example.model.PlanetPosition
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.ElementFire
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber
import com.example.ui.theme.StarlightCyan
import com.example.viewmodel.CosmicViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun AstroCalendarScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val refreshKey by viewModel.globalRefreshTrigger.collectAsState()

    // کلید داده آنلاین: پیش‌فرض روشن
    var useOnline by rememberSaveable { mutableStateOf(true) }

    var data by remember { mutableStateOf<AstroCalendarData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // با هر بار زدن دکمه بروزرسانی، داده آنلاین دوباره دانلود می‌شود
    var lastRefreshKey by remember { mutableStateOf(refreshKey) }

    LaunchedEffect(refreshKey, useOnline) {
        isLoading = true
        errorText = null

        val forceRefresh = refreshKey != lastRefreshKey
        lastRefreshKey = refreshKey

        val outcome = runCatching {
            AstroCalendarEngine.build(
                nowMillis = System.currentTimeMillis(),
                days = 30,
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
                    "محاسبه تقویم نجومی انجام نشد. دکمه بروزرسانی بالای صفحه را بزنید."
                } else {
                    "Astro calendar calculation failed. Tap refresh at the top."
                }
                isLoading = false
            }
    }

    val snapshot = data

    if (isLoading || snapshot == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (errorText == null) {
                    CircularProgressIndicator(color = CosmicGold)

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (useOnline) {
                            if (isFa) {
                                "در حال دریافت داده دقیق از سرورهای ناسا..."
                            } else {
                                "Fetching precise data from NASA servers..."
                            }
                        } else {
                            if (isFa) {
                                "در حال محاسبه موقعیت کواکب و رویدادهای ۳۰ روز آینده..."
                            } else {
                                "Calculating planetary positions and events..."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                } else {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = LowFrequencyNahsRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("astro_calendar_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            HeaderCard(isFa = isFa, nowMillis = snapshot.sky.nowMillis)
        }

        item {
            DataSourceCard(
                isFa = isFa,
                useOnline = useOnline,
                isOnline = snapshot.isOnline,
                onToggle = { useOnline = it }
            )
        }

        if (snapshot.warningFa != null) {
            item {
                WarningBanner(
                    text = if (isFa) snapshot.warningFa else snapshot.warningEn.orEmpty()
                )
            }
        }

        item {
            ScorpioBanner(
                isFa = isFa,
                isActive = snapshot.sky.isMoonInScorpio,
                endMillis = snapshot.sky.scorpioEndMillis,
                nextStartMillis = snapshot.sky.nextScorpioStartMillis,
                nextEndMillis = snapshot.sky.nextScorpioEndMillis
            )
        }

        item {
            MoonCard(
                isFa = isFa,
                moon = snapshot.sky.moon,
                phaseSymbol = snapshot.sky.phase.symbol,
                phaseName = if (isFa) snapshot.sky.phase.nameFa else snapshot.sky.phase.nameEn,
                illumination = snapshot.sky.phase.illuminationPercent,
                ageDays = snapshot.sky.phase.ageDays,
                mansionNumber = snapshot.sky.mansionIndex + 1,
                mansionName = if (isFa) snapshot.sky.mansionNameFa else snapshot.sky.mansionNameEn,
                signEndMillis = snapshot.sky.moonSignEndMillis,
                siderealSign = snapshot.sky.siderealMoonSymbol + " " +
                    (if (isFa) snapshot.sky.siderealMoonSignFa else snapshot.sky.siderealMoonSignEn)
            )
        }

        item {
            PlanetsCard(isFa = isFa, planets = snapshot.sky.planets)
        }

        item {
            RetrogradeCard(isFa = isFa, retrogrades = snapshot.sky.retrogrades)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = CosmicGold,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isFa) "رویدادهای نجومی ۳۰ روز آینده" else "Astro Events, Next 30 Days",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
                )
            }
        }

        items(snapshot.events) { event ->
            EventRow(event = event, isFa = isFa)
        }

        item {
            SourceNote(isFa = isFa, isOnline = snapshot.isOnline)
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ======================================================================
//  کارت‌ها
// ======================================================================

@Composable
private fun HeaderCard(isFa: Boolean, nowMillis: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                tint = CosmicGold,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = if (isFa) "تقویم نجومی و دوره کواکب" else "Astronomical Calendar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = (if (isFa) "محاسبه‌شده برای " else "Computed for ") +
                        formatDateTime(nowMillis, isFa),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun DataSourceCard(
    isFa: Boolean,
    useOnline: Boolean,
    isOnline: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val color = if (isOnline) HighFrequencySadGreen else NeutralMotaadelAmber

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
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = CosmicGold
                )
            )
        }
    }
}

@Composable
private fun WarningBanner(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NeutralMotaadelAmber.copy(alpha = 0.12f))
            .border(1.dp, NeutralMotaadelAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = NeutralMotaadelAmber,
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
private fun ScorpioBanner(
    isFa: Boolean,
    isActive: Boolean,
    endMillis: Long?,
    nextStartMillis: Long?,
    nextEndMillis: Long?
) {
    val color = if (isActive) LowFrequencyNahsRed else HighFrequencySadGreen

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.5.dp, color, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("scorpio_banner")
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isActive) Icons.Default.Warning else Icons.Default.Info,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isActive) {
                        if (isFa) "هم‌اکنون قمر در عقرب است ♏" else "Moon is in Scorpio now ♏"
                    } else {
                        if (isFa) "قمر در عقرب نیستیم" else "Moon is not in Scorpio"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val body = if (isActive) {
                if (endMillis != null) {
                    if (isFa) "پایان این دوره: ${formatDateTime(endMillis, true)}"
                    else "Ends at ${formatDateTime(endMillis, false)}"
                } else {
                    if (isFa) "زمان پایان در بازه محاسبه یافت نشد." else "End time not found in range."
                }
            } else {
                if (nextStartMillis != null) {
                    val start = formatDateTime(nextStartMillis, isFa)
                    val end = nextEndMillis?.let { formatDateTime(it, isFa) }

                    if (isFa) {
                        if (end != null) "دوره بعدی: از $start تا $end"
                        else "دوره بعدی از $start آغاز می‌شود."
                    } else {
                        if (end != null) "Next period: $start to $end"
                        else "Next period starts at $start"
                    }
                } else {
                    if (isFa) "در ۳۰ روز آینده دوره‌ای یافت نشد." else "No period found in the next 30 days."
                }
            }

            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MoonCard(
    isFa: Boolean,
    moon: PlanetPosition,
    phaseSymbol: String,
    phaseName: String,
    illumination: Int,
    ageDays: Double,
    mansionNumber: Int,
    mansionName: String,
    signEndMillis: Long?,
    siderealSign: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("moon_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(StarlightCyan.copy(alpha = 0.14f))
                        .border(1.dp, StarlightCyan.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = phaseSymbol, fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = phaseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StarlightCyan
                    )

                    Text(
                        text = if (isFa) {
                            "روشنایی ${localNumber(illumination.toString(), true)} درصد"
                        } else {
                            "Illumination $illumination percent"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            InfoLine(
                label = if (isFa) "برج ماه (متحرک)" else "Moon sign (tropical)",
                value = "${moon.zodiacSymbol} " +
                    (if (isFa) moon.zodiacSignFa else moon.zodiacSignEn) +
                    "  " + AstroCalendarEngine.formatDegree(moon.longitude),
                color = CosmicPurple
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "برج ماه (صورت فلکی)" else "Moon sign (sidereal)",
                value = siderealSign,
                color = StarlightCyan
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "منزل قمر" else "Lunar mansion",
                value = if (isFa) {
                    "منزل ${localNumber(mansionNumber.toString(), true)}: $mansionName"
                } else {
                    "Mansion $mansionNumber: $mansionName"
                },
                color = CosmicGold
            )

            Spacer(modifier = Modifier.height(6.dp))

            InfoLine(
                label = if (isFa) "سن ماه" else "Moon age",
                value = if (isFa) {
                    localNumber(String.format(Locale.US, "%.1f", ageDays), true) + " روز"
                } else {
                    String.format(Locale.US, "%.1f", ageDays) + " days"
                },
                color = ElementFire
            )

            if (signEndMillis != null) {
                Spacer(modifier = Modifier.height(6.dp))

                InfoLine(
                    label = if (isFa) "خروج از این برج" else "Leaves this sign",
                    value = formatDateTime(signEndMillis, isFa),
                    color = HighFrequencySadGreen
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

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun PlanetsCard(isFa: Boolean, planets: List<PlanetPosition>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_planets_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isFa) "موقعیت امروز کواکب" else "Planetary Positions Today",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CosmicGold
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
                            color = CosmicGold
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
                                color = CosmicPurple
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
    val color = if (retrogrades.isEmpty()) HighFrequencySadGreen else NeutralMotaadelAmber

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isFa) "سیارات رجعی امروز ℞" else "Retrograde Planets Today ℞",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (retrogrades.isEmpty()) {
                    if (isFa) "امروز هیچ سیاره‌ای رجعی نیست." else "No planet is retrograde today."
                } else {
                    retrogrades.joinToString(if (isFa) "، " else ", ") { planet ->
                        (if (isFa) planet.nameFa else planet.nameEn) + " (" + planet.zodiacSymbol + ")"
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EventRow(event: AstroEvent, isFa: Boolean) {
    val color = when (event.type) {
        AstroEventType.MOON_SCORPIO_START -> LowFrequencyNahsRed
        AstroEventType.MOON_SCORPIO_END -> HighFrequencySadGreen
        AstroEventType.FULL_MOON -> CosmicGold
        AstroEventType.NEW_MOON -> CosmicPurple
        AstroEventType.FIRST_QUARTER,
        AstroEventType.LAST_QUARTER -> StarlightCyan
        AstroEventType.RETRO_START -> NeutralMotaadelAmber
        AstroEventType.RETRO_END -> HighFrequencySadGreen
        AstroEventType.PLANET_SIGN -> ElementFire
        AstroEventType.MOON_SIGN -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f))
                    .border(1.dp, color.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = event.symbol, fontSize = 19.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isFa) event.titleFa else event.titleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )

                Text(
                    text = if (isFa) event.detailFa else event.detailEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = formatDateTime(event.millis, isFa) +
                        if (event.isApproximate) {
                            if (isFa) "  (تقریبی)" else "  (approx.)"
                        } else {
                            ""
                        },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CosmicGold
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
                        "برج‌ها بر مبنای منطقةالبروج متحرک (Tropical) و برج صورت فلکی با آیانامشای لاهیری است. " +
                        "منازل قمر از ابتدای برج حمل تقسیم شده‌اند. ساعت‌ها بر اساس منطقه زمانی همین گوشی هستند."
                } else {
                    "Positions from NASA JPL Horizons (DE441) and lunar phase times from USNO. " +
                        "Signs use the tropical zodiac; the sidereal sign uses the Lahiri ayanamsa. " +
                        "Mansions are divided from 0 Aries. Times use this phone's time zone."
                }
            } else {
                if (isFa) {
                    "این نتایج با موتور داخلی برنامه محاسبه شده‌اند. برای دقت بیشتر، کلید «داده آنلاین دقیق» را روشن کنید و اینترنت را وصل نمایید. " +
                        "برج‌ها بر مبنای منطقةالبروج متحرک و ساعت‌ها بر اساس منطقه زمانی همین گوشی هستند."
                } else {
                    "Computed by the internal engine. For higher precision turn on the online switch and connect to the internet. " +
                        "Signs use the tropical zodiac and times use this phone's time zone."
                }
            },
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ======================================================================
//  ابزار تاریخ و ارقام
// ======================================================================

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

private fun formatDateTime(millis: Long, isFa: Boolean): String {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis

    val gy = calendar.get(Calendar.YEAR)
    val gm = calendar.get(Calendar.MONTH) + 1
    val gd = calendar.get(Calendar.DAY_OF_MONTH)
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)

    val time = twoDigits(hour) + ":" + twoDigits(minute)

    return if (isFa) {
        val jalali = AstroJalali.toJalali(gy, gm, gd)
        val monthName = AstroJalali.MONTHS_FA[(jalali.second - 1).coerceIn(0, 11)]
        val weekday = persianWeekday(calendar.get(Calendar.DAY_OF_WEEK))

        localNumber("$weekday ${jalali.third} $monthName ${jalali.first} ساعت $time", true)
    } else {
        "$gy/${twoDigits(gm)}/${twoDigits(gd)} at $time"
    }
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
