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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeoCity
import com.example.data.GeoCityService
import com.example.ui.theme.CosmicGold
import com.example.viewmodel.CosmicViewModel
import kotlinx.coroutines.launch

/**
 * کادر جستجوی آنلاین شهرهای جهان برای صفحه زایچه.
 * اگر اینترنت نباشد فقط پیام خطا نشان می‌دهد و بقیه برنامه سالم کار می‌کند.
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

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GeoCity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var pickedGeo by remember { mutableStateOf<GeoCity?>(null) }

    val scope = rememberCoroutineScope()

    // اگر تاریخ یا ساعت تولد عوض شد، اختلاف ساعت شهر انتخابی دوباره دقیق محاسبه می‌شود
    LaunchedEffect(pickedGeo, year, month, day, hour, minute) {
        val geo = pickedGeo ?: return@LaunchedEffect
        viewModel.selectCity(
            GeoCityService.toCityLocation(geo, year, month, day, hour, minute)
        )
    }

    val runSearch: () -> Unit = {
        val q = query.trim()
        if (q.length < 2) {
            message = if (isFa) "حداقل ۲ حرف وارد کنید" else "Type at least 2 characters"
        } else {
            isLoading = true
            message = null
            scope.launch {
                val res = GeoCityService.search(q, isFa)
                isLoading = false
                res.onSuccess { list ->
                    results = list
                    if (list.isEmpty()) {
                        message = if (isFa) "شهری پیدا نشد" else "No city found"
                    }
                }.onFailure {
                    results = emptyList()
                    message = if (isFa)
                        "اتصال برقرار نشد. اینترنت یا وی‌پی‌ان را بررسی کنید."
                    else
                        "Connection failed. Check your internet or VPN."
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Public,
                    contentDescription = null,
                    tint = CosmicGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFa) "جستجوی شهر در کل جهان (آنلاین)" else "Search any city worldwide (online)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isFa)
                    "نام شهر را فارسی یا انگلیسی بنویس. منطقه زمانی و ساعت تابستانی خودکار اعمال می‌شود."
                else
                    "Type the city name. Time zone and daylight saving are applied automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(if (isFa) "نام شهر" else "City name") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = runSearch,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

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
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isFa) "نتیجه‌ها (برای انتخاب لمس کن):" else "Results (tap to select):",
                    style = MaterialTheme.typography.labelSmall,
                    color = CosmicGold
                )
                Spacer(modifier = Modifier.height(4.dp))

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
                                    pickedGeo = geo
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
                                    text = "${geo.timezoneId}  •  ${
                                        String.format("%.4f", geo.latitude)
                                    } , ${String.format("%.4f", geo.longitude)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Column {
                    Text(
                        text = if (isFa) "شهر فعال محاسبه:" else "Active city:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                    Text(
                        text = if (isFa) selectedCity.nameFa else selectedCity.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = CosmicGold
                    )
                    Text(
                        text = (if (isFa) "اختلاف با گرینویچ: " else "GMT offset: ") +
                            String.format("%+.2f", selectedCity.timezoneOffsetHours),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
