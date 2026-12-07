package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeoCity
import com.example.data.GeoCityService
import com.example.ui.theme.CosmicGold
import com.example.viewmodel.CosmicViewModel

/**
 * نگه‌دارنده شهر محل تولد که کاربر انتخاب کرده.
 * تا وقتی برنامه باز است می‌ماند، حتی اگر کاربر به صفحه دیگری برود و برگردد.
 */
object BirthPlaceState {
    var picked by mutableStateOf<GeoCity?>(null)
}

/**
 * حافظه سریع نتیجه‌ها: هر کلمه‌ای که یک بار جستجو شده، دفعه بعد فوری نمایش داده می‌شود.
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
    val year by viewModel.birthYear.collectAsState()
    val month by viewModel.birthMonth.collectAsState()
    val day by viewModel.birthDay.collectAsState()
    val hour by viewModel.birthHour.collectAsState()
    val minute by viewModel.birthMinute.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()

    val pickedGeo = BirthPlaceState.picked

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GeoCity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // با تغییر تاریخ یا ساعت تولد، اختلاف ساعت شهر انتخابی دوباره دقیق محاسبه می‌شود
    LaunchedEffect(pickedGeo, year, month, day, hour, minute) {
        val geo = pickedGeo
        if (geo == null) {
            viewModel.clearCity()
            return@LaunchedEffect
        }
        val newCity = GeoCityService.toCityLocation(geo, year, month, day, hour, minute)
        if (newCity != selectedCity) {
            viewModel.selectCity(newCity)
        }
    }

    // جستجوی فوری: بدون هیچ مکثی. با تایپ حرف جدید، جستجوی قبلی خودکار لغو می‌شود
    LaunchedEffect(query, isFa) {
        val q = query.trim()
        if (q.length < 2) {
            results = emptyList()
            message = null
            isLoading = false
            return@LaunchedEffect
        }

        val key = (if (isFa) "fa|" else "en|") + q.lowercase()

        // اگر قبلاً جستجو شده، فوری از حافظه نمایش بده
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_city_online"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // عنوان بخش
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFa) "۳. شهر محل تولد (آنلاین)" else "3. Birth City (online)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // کادر شهر انتخاب‌شده فقط وقتی نمایش داده می‌شود که شهری انتخاب شده باشد
            if (pickedGeo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pickedGeo.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = CosmicGold,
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
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // کادر جستجوی زنده
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(if (isFa) "نام شهر (فارسی یا انگلیسی)" else "City name") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = CosmicGold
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
                    results.forEach { geo ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                                .clickable {
                                    BirthPlaceState.picked = geo
                                    query = ""
                                    results = emptyList()
                                    message = null
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column {
                                Text(
                                    text = geo.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = geo.timezoneId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
