package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlinx.coroutines.delay
import androidx.core.content.ContextCompat
import com.example.engine.IranCities
import com.example.engine.SunTimes
import com.example.model.PlanetaryHour
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.ShareChip
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CosmicMotion
import com.example.ui.components.Floaty
import com.example.ui.components.GlassCard
import com.example.ui.components.GlyphBadge
import com.example.ui.components.ShimmerSweep
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LocalCosmicPalette
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber
import com.example.viewmodel.CosmicViewModel

@Composable
fun PlanetaryHoursScreen(
    viewModel: CosmicViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val isFa = settings.isPersian
    val planetaryHours by viewModel.planetaryHours.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Day Hours (روز), 1: Night Hours (شب)

    val displayedHours = remember(planetaryHours, selectedTab) {
        if (selectedTab == 0) planetaryHours.filter { it.isDay }
        else planetaryHours.filter { !it.isDay }
    }

    val currentHour = remember(planetaryHours) {
        planetaryHours.find { it.isCurrent }
    }

    val globalRefreshKey by viewModel.globalRefreshTrigger.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val deviceLocation by viewModel.deviceLocation.collectAsState()
    val locationLabel by viewModel.locationLabel.collectAsState()
    var showManualLocation by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun applyDeviceLocation() {
        fetchDeviceLocation(context) { lat, lon ->
            viewModel.setDeviceLocation(lat, lon)
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) applyDeviceLocation()
    }
    fun requestDeviceLocation() {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            applyDeviceLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Keep the current hour honest while the screen stays open.
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            viewModel.refreshPlanetaryHours()
        }
    }

    val sunToday = remember(deviceLocation, selectedCity, globalRefreshKey, planetaryHours) {
        val cal = Calendar.getInstance()
        val tz = if (locationLabel.isNotEmpty()) {
            3.5
        } else {
            cal.timeZone.getOffset(cal.timeInMillis) / 3600000.0
        }
        SunTimes.forDate(
            cal,
            deviceLocation?.first ?: selectedCity?.latitude
                ?: SunTimes.DEFAULT_LATITUDE,
            deviceLocation?.second ?: selectedCity?.longitude
                ?: SunTimes.DEFAULT_LONGITUDE,
            tz
        )
    }
    val sunCityName = when {
        deviceLocation != null && locationLabel.isNotEmpty() -> locationLabel
        deviceLocation != null -> if (isFa) "موقعیت شما" else "your location"
        isFa -> selectedCity?.nameFa ?: SunTimes.DEFAULT_CITY_FA
        else -> selectedCity?.nameEn ?: SunTimes.DEFAULT_CITY_EN
    }
    val palette = LocalCosmicPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tiamnesis Esoteric Calendar Card
        item {
            AnimatedEntrance(delayMillis = 0, modifier = Modifier.fillMaxWidth()) {
                TiamnesisCalendarCard(
                    isPersian = settings.isPersian,
                    refreshKey = globalRefreshKey
                )
            }
        }

        // Header Card (Clean with no redundant refresh button)
        item {
            AnimatedEntrance(delayMillis = 70, modifier = Modifier.fillMaxWidth()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Floaty(amplitude = 5f) {
                            GlyphBadge(glyph = "☉", size = 52.dp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFa) {
                                    "ساعات کواکب و تقویم نجومی روز"
                                } else {
                                    "Planetary Astrological Hours"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isFa) {
                                    "طلوع ${SunTimes.format(sunToday.sunriseMinutes)}" +
                                        " و غروب ${SunTimes.format(sunToday.sunsetMinutes)}" +
                                        " در $sunCityName؛ ساعات روز و شب واقعی‌اند"
                                } else {
                                    "Sunrise ${SunTimes.format(sunToday.sunriseMinutes)}" +
                                        ", sunset ${SunTimes.format(sunToday.sunsetMinutes)}" +
                                        " in $sunCityName; real day & night hours"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Compact location chips: GPS or manual.
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SmallLocationChip(
                                    text = if (deviceLocation != null &&
                                        locationLabel.isEmpty()
                                    ) {
                                        if (isFa) "GPS فعال" else "GPS on"
                                    } else {
                                        "GPS"
                                    },
                                    palette = palette,
                                    onClick = { requestDeviceLocation() }
                                )
                                SmallLocationChip(
                                    text = if (isFa) "دستی" else "Manual",
                                    palette = palette,
                                    onClick = {
                                        showManualLocation = !showManualLocation
                                    }
                                )
                            }
                            if (showManualLocation) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ManualLocationPanel(
                                    isFa = isFa,
                                    palette = palette,
                                    onPick = { lat, lon, label ->
                                        viewModel.setManualLocation(lat, lon, label)
                                        showManualLocation = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Current Active Hour Card (if found)
        currentHour?.let { active ->
            val color = when (active.energyRating) {
                "high" -> HighFrequencySadGreen
                "low" -> LowFrequencyNahsRed
                else -> NeutralMotaadelAmber
            }

            item {
                AnimatedEntrance(delayMillis = 140, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        color.copy(alpha = 0.14f),
                                        palette.primary.copy(alpha = 0.10f),
                                        palette.secondary.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(color.copy(alpha = 0.7f)) +
                                        palette.borderGradient.map {
                                            it.copy(alpha = 0.55f)
                                        }
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        Box(modifier = Modifier.matchParentSize()) {
                            ShimmerSweep(alpha = 0.09f)
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier.size(64.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PulsingRing(color = color)
                                        Floaty(amplitude = 5f) {
                                            GlyphBadge(
                                                glyph = active.planetSymbol,
                                                color = color,
                                                size = 48.dp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PulsingDot(color = color)
                                            
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isFa) {
                                                    "ساعت جاری کیهان"
                                                } else {
                                                    "Current Cosmic Hour"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isFa) {
                                                active.planetNameFa
                                            } else {
                                                active.planetNameEn
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${active.startTime} - ${active.endTime}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isFa) {
                                    "انرژی ساعت: ${active.cosmicEnergyFa}"
                                } else {
                                    "Energy: ${active.cosmicEnergyEn}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = (if (isFa) "اعمال مساعد: " else "Favored: ") +
                                    (if (isFa) {
                                        active.recommendedActivitiesFa.joinToString("، ")
                                    } else {
                                        active.recommendedActivitiesEn.joinToString(", ")
                                    }),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            CurrentHourProgress(
                                hour = active,
                                color = color,
                                isFa = isFa,
                                timezoneOffsetHours = if (
                                    locationLabel.isNotEmpty()
                                ) {
                                    3.5
                                } else {
                                    null
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ShareChip(
                                isFa = isFa,
                                shareText = if (isFa) {
                                    "ساعت کواکب اکنون: ${active.planetNameFa} ${active.planetSymbol}\n" +
                                        "از ${active.startTime} تا ${active.endTime}\n" +
                                        active.cosmicEnergyFa
                                } else {
                                    "Current planetary hour: ${active.planetNameEn} ${active.planetSymbol}\n" +
                                        "From ${active.startTime} to ${active.endTime}\n" +
                                        active.cosmicEnergyEn
                                }
                            )
                        }
                    }
                }
            }
        }

        // Tab Row: Day (ساعات روز) / Night (ساعات شب)
        item {
            AnimatedEntrance(delayMillis = 200, modifier = Modifier.fillMaxWidth()) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                    contentColor = palette.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(
                                tabPositions[selectedTab]
                            ),
                            height = 3.dp,
                            color = palette.primary
                        )
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                palette.borderGradient.map { it.copy(alpha = 0.45f) }
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Brightness5,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFa) "ساعات روز (۱۲ ساعت)" else "Day Hours (12)",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.NightsStay,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFa) "ساعات شب (۱۲ ساعت)" else "Night Hours (12)",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    )
                }
            }
        }

        // Timetable List
        itemsIndexed(displayedHours) { index, hour ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(
                        fadeInSpec = CosmicMotion.entranceSpring,
                        placementSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        fadeOutSpec = tween(160)
                    )
            ) {
                PlanetaryHourRow(hour = hour, isFa = isFa)
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PlanetaryHourRow(
    hour: PlanetaryHour,
    isFa: Boolean
) {
    val energyColor = when (hour.energyRating) {
        "high" -> HighFrequencySadGreen
        "low" -> LowFrequencyNahsRed
        else -> NeutralMotaadelAmber
    }

    val palette = LocalCosmicPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hour.isCurrent) {
                    Modifier.border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(palette.borderGradient),
                        shape = RoundedCornerShape(24.dp)
                    )
                } else {
                    Modifier
                }
            ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Planet Symbol Badge
            GlyphBadge(
                glyph = hour.planetSymbol,
                color = energyColor,
                size = 46.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Main Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (isFa) "ساعت ${hour.hourNumber}: " else "Hour ${hour.hourNumber}: "}${if (isFa) hour.planetNameFa else hour.planetNameEn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${hour.startTime} - ${hour.endTime}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hour.isCurrent) {
                            PulsingDot(color = energyColor, size = 7.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(energyColor)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isFa) hour.cosmicEnergyFa else hour.cosmicEnergyEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                    if (hour.isCurrent) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(palette.actionGradient))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isFa) "هم‌اکنون" else "CURRENT",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = (if (isFa) "مناسب برای: " else "Ideal for: ") +
                        (if (isFa) {
                            hour.recommendedActivitiesFa.joinToString("، ")
                        } else {
                            hour.recommendedActivitiesEn.joinToString(", ")
                        }),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

/** Expanding, fading ring behind the current planet glyph. */
@Composable
private fun PulsingRing(color: Color) {
    val transition = rememberInfiniteTransition(label = "pulsingRing")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsingRingProgress"
    )
    Box(
        modifier = Modifier
            .size(52.dp)
            .graphicsLayer {
                val scale = 1f + progress * 0.38f
                scaleX = scale
                scaleY = scale
                alpha = (1f - progress) * 0.55f
            }
            .border(width = 2.dp, color = color, shape = CircleShape)
    )
}

/** Soft breathing live dot for the current hour. */
@Composable
private fun PulsingDot(color: Color, size: androidx.compose.ui.unit.Dp = 8.dp) {
    val transition = rememberInfiniteTransition(label = "pulsingDot")
    val pulse by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsingDotScale"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
                alpha = 0.65f + (pulse - 0.75f) * 0.7f
            }
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Live countdown to the end of the current planetary hour, ticking
 * every second. Uses the exact start/end minutes from the engine, so
 * it follows the selected location (GPS or manual city) precisely.
 * A manually picked Iranian city counts down on Tehran time.
 */
@Composable
private fun CurrentHourProgress(
    hour: PlanetaryHour,
    color: Color,
    isFa: Boolean,
    timezoneOffsetHours: Double? = null
) {
    val palette = LocalCosmicPalette.current
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(hour.startMinutes, hour.endMinutes) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val offsetHours = timezoneOffsetHours
        ?: (java.util.TimeZone.getDefault()
            .getOffset(nowMillis) / 3600000.0)
    // Minutes after local midnight at the selected location.
    val utcMinutes = (nowMillis / 60000.0) % 1440.0
    var nowMinutes = utcMinutes + offsetHours * 60.0
    nowMinutes = ((nowMinutes % 1440.0) + 1440.0) % 1440.0
    // Night hours can end after midnight (endMinutes > 1440).
    if (nowMinutes < hour.startMinutes - 720.0) nowMinutes += 1440.0

    val totalSeconds = ((hour.endMinutes - hour.startMinutes) * 60.0)
        .coerceAtLeast(1.0)
    val remainingSeconds = ((hour.endMinutes - nowMinutes) * 60.0)
        .coerceIn(0.0, totalSeconds)
    val progress = (1.0 - remainingSeconds / totalSeconds)
        .toFloat().coerceIn(0f, 1f)

    val rem = remainingSeconds.toInt()
    val countdown = String.format(
        java.util.Locale.US, "%02d:%02d:%02d",
        rem / 3600, (rem % 3600) / 60, rem % 60
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(palette.outlineVariant.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(color, palette.primary, palette.secondary)
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = countdown,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.primary
            )
            Text(
                text = if (isFa) "تا پایان ساعت" else "left",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp
            )
        }
    }
}

/** Tiny glass pill for location actions; readable in every theme. */
@Composable
private fun SmallLocationChip(
    text: String,
    palette: com.example.ui.theme.CosmicPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.primary.copy(alpha = 0.16f))
            .border(
                width = 1.dp,
                color = palette.primary.copy(alpha = 0.55f),
                shape = CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.LocationOn,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Offline manual location, styled like the birth-chart city picker:
 * a rounded search field and neat glass rows. Province first, then
 * its cities; direct search jumps straight to a city. Works with no
 * internet at all; the choice is saved as the last known location.
 */
@Composable
private fun ManualLocationPanel(
    isFa: Boolean,
    palette: com.example.ui.theme.CosmicPalette,
    onPick: (Double, Double, String) -> Unit
) {
    var latText by remember { mutableStateOf("") }
    var lonText by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var selectedProvince by remember { mutableStateOf<String?>(null) }
    val searching = query.trim().isNotEmpty()
    val filteredCities = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            IranCities.ALL.filter { city ->
                city.nameFa.contains(q) ||
                    city.nameEn.contains(q, ignoreCase = true)
            }.take(20)
        }
    }

    Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = {
                Text(
                    if (isFa) {
                        "نام شهر (فارسی یا انگلیسی)"
                    } else {
                        "City name"
                    }
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { query = "" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(264.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when {
                searching -> {
                    if (filteredCities.isEmpty()) {
                        Text(
                            text = if (isFa) {
                                "شهری پیدا نشد"
                            } else {
                                "No city found"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    filteredCities.forEachIndexed { index, city ->
                        LocationRow(
                            title = if (isFa) city.nameFa else city.nameEn,
                            subtitle = city.provinceFa,
                            palette = palette,
                            delayMillis = (index * 40).coerceAtMost(320),
                            onClick = {
                                onPick(
                                    city.latitude,
                                    city.longitude,
                                    if (isFa) city.nameFa else city.nameEn
                                )
                            }
                        )
                    }
                }
                selectedProvince == null -> {
                    IranCities.PROVINCES.forEachIndexed { index, province ->
                        LocationRow(
                            title = province,
                            subtitle = if (isFa) {
                                "${IranCities.citiesOf(province).size} شهر"
                            } else {
                                "${IranCities.citiesOf(province).size} cities"
                            },
                            palette = palette,
                            delayMillis = (index * 30).coerceAtMost(300),
                            onClick = { selectedProvince = province }
                        )
                    }
                }
                else -> {
                    LocationRow(
                        title = if (isFa) "بازگشت به استان‌ها" else "Back to provinces",
                        subtitle = selectedProvince ?: "",
                        palette = palette,
                        delayMillis = 0,
                        onClick = { selectedProvince = null }
                    )
                    IranCities.citiesOf(selectedProvince ?: "")
                        .forEachIndexed { index, city ->
                            LocationRow(
                                title = if (isFa) city.nameFa else city.nameEn,
                                subtitle = city.provinceFa,
                                palette = palette,
                                delayMillis = (index * 40).coerceAtMost(320),
                                onClick = {
                                    onPick(
                                        city.latitude,
                                        city.longitude,
                                        if (isFa) city.nameFa else city.nameEn
                                    )
                                }
                            )
                        }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = latText,
                onValueChange = { latText = it },
                label = {
                    Text(if (isFa) "عرض جغرافیایی" else "Latitude")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = lonText,
                onValueChange = { lonText = it },
                label = {
                    Text(if (isFa) "طول جغرافیایی" else "Longitude")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            SmallLocationChip(
                text = if (isFa) "ثبت" else "Set",
                palette = palette,
                onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lon = lonText.toDoubleOrNull()
                    if (lat != null && lon != null &&
                        lat in -90.0..90.0 && lon in -180.0..180.0
                    ) {
                        onPick(lat, lon, if (isFa) "موقعیت دستی" else "Manual")
                    }
                }
            )
        }
    }
}

/** One compact glass row, like the birth-chart city results. */
@Composable
private fun LocationRow(
    title: String,
    subtitle: String,
    palette: com.example.ui.theme.CosmicPalette,
    delayMillis: Int,
    onClick: () -> Unit
) {
    AnimatedEntrance(
        delayMillis = delayMillis,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.16f))
                        .border(
                            1.dp,
                            palette.primary.copy(alpha = 0.45f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * One-shot device location from GPS/network providers (no Play
 * Services dependency). Uses a fresh fix when available, otherwise
 * the last known location. Calls back on the main thread.
 */
@SuppressLint("MissingPermission")
private fun fetchDeviceLocation(
    context: Context,
    onLocation: (Double, Double) -> Unit
) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE)
        as? LocationManager ?: return
    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER
    ).filter { provider ->
        try {
            manager.isProviderEnabled(provider)
        } catch (e: Exception) {
            false
        }
    }
    if (providers.isEmpty()) return

    // Last known first, so the UI updates instantly.
    var delivered = false
    for (provider in providers) {
        try {
            val last = manager.getLastKnownLocation(provider)
            if (last != null) {
                onLocation(last.latitude, last.longitude)
                delivered = true
                break
            }
        } catch (e: Exception) {
            // Provider unavailable; try the next one.
        }
    }

    // Then a fresh fix in the background when the platform supports it.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        try {
            manager.getCurrentLocation(
                providers.first(),
                null,
                context.mainExecutor
            ) { location ->
                if (location != null) {
                    onLocation(location.latitude, location.longitude)
                }
            }
        } catch (e: Exception) {
            if (!delivered) {
                // Nothing to deliver; the fallback city stays in use.
            }
        }
    }
}
