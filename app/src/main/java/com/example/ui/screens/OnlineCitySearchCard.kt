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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeoCity
import com.example.data.GeoCityService
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.CosmicViewModel

/**
 * حافظه سریع نتیجه‌ها: هر کلمه‌ای که یک بار جستجو شده،
 * دفعه بعد فوری نمایش داده می‌شود.
 */
private object CitySearchCache {
    private val map = HashMap<String, List<GeoCity>>()

    fun get(key: String): List<GeoCity>? = map[key]

    fun put(key: String, value: List<GeoCity>) {
        if (map.size > 300) map.clear()
        map[key] = value
    }
}

/**
 * بخش «۳. شهر محل تولد (آنلاین)»
 * تنها منبع شهر در کل برنامه. هیچ شهر آفلاین یا پیش‌فرضی وجود ندارد.
 */
@Composable
fun OnlineCitySearchCard(
    viewModel: CosmicViewModel,
    isFa: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current
    val pickedGeo by viewModel.pickedGeo.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GeoCity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // جستجوی فوری: بدون مکث. با تایپ حرف جدید، جستجوی قبلی خودکار لغو می‌شود
    LaunchedEffect(query, isFa) {
        val q = query.trim()
        if (q.length < 2) {
            results = emptyList()
            message = null
            isLoading = false
            return@LaunchedEffect
        }

        val key = (if (isFa) "fa|" else "en|") + q.lowercase()

        val cached = CitySearchCache.get(key)
        if (cached != null) {
            results = cached
            isLoading = false
            message = if (cached.isEmpty()) {
                if (isFa) "شهری پیدا نشد" else "No city found"
            } else null
            return@LaunchedEffect
        }

        isLoading = true
        message = null
        val res = GeoCityService.search(q, isFa)
        isLoading = false
        res.onSuccess { list ->
            CitySearchCache.put(key, list)
            results = list
            message = if (list.isEmpty()) {
                if (isFa) "شهری پیدا نشد" else "No city found"
            } else null
        }.onFailure {
            results = emptyList()
            message = if (isFa)
                "اتصال برقرار نشد. اینترنت یا وی‌پی‌ان را بررسی کنید."
            else
                "Connection failed. Check your internet or VPN."
        }
    }

    AnimatedEntrance(modifier = modifier) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_city_online"),
            contentPadding = PaddingValues(14.dp)
        ) {
            SectionHeader(
                title = if (isFa) "۳. شهر محل تولد (آنلاین)" else "3. Birth City (online)",
                subtitle = if (isFa) {
                    "شهر را جستجو کنید تا مختصات و ساعت رسمی آن گرفته شود"
                } else {
                    "Search a city to load its coordinates and time zone"
                },
                icon = Icons.Default.LocationOn
            )

            Spacer(modifier = Modifier.height(10.dp))

            // شهر انتخاب‌شده
            pickedGeo?.let { geo ->
                AnimatedEntrance {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    palette.primary.copy(alpha = 0.20f),
                                    palette.secondary.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                palette.borderGradient.map { it.copy(alpha = 0.55f) }
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = geo.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        selectedCity?.let { city ->
                            Text(
                                text = "GMT " + String.format("%+.1f", city.timezoneOffsetHours),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearCity() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(if (isFa) "نام شهر (فارسی یا انگلیسی)" else "City name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.primary
                        )
                        query.isNotEmpty() -> IconButton(onClick = { query = "" }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_city_search")
            )

            message?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp
                )
            }

            if (results.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    results.forEachIndexed { index, geo ->
                        AnimatedEntrance(
                            delayMillis = (index * 40).coerceAtMost(320),
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    viewModel.pickGeoCity(geo)
                                    query = ""
                                    results = emptyList()
                                    message = null
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(palette.primary)
                                    )
                                    Spacer(modifier = Modifier.size(7.dp))
                                    Text(
                                        text = geo.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = geo.timezoneId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.tertiary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
