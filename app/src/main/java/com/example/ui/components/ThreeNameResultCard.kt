package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TraditionalZodiac
import com.example.model.AbjadCalculationResult
import com.example.model.NameEnergyType
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.HighFrequencySadGreen
import com.example.ui.theme.LowFrequencyNahsRed
import com.example.ui.theme.NeutralMotaadelAmber

/**
 * کارت اعداد: ابجد نام شخص، مادر و پدر.
 * نام پدر فقط در بخش اعداد و سعد و نحس دیده می‌شود.
 */
@Composable
fun ThreeNameResultCard(
    result: AbjadCalculationResult,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("three_name_result_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = if (isPersian) {
                    "تفکیک ابجد نام‌ها"
                } else {
                    "Abjad of Each Name"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CosmicGold
            )

            Spacer(modifier = Modifier.height(10.dp))

            NameValueRow(
                label = if (isPersian) "نام شخص" else "Person",
                name = result.inputName,
                value = result.kabirSum,
                status = result.personNameEnergy,
                color = CosmicGold,
                isPersian = isPersian
            )

            if (result.motherName != null && result.motherKabirSum != null) {
                Spacer(modifier = Modifier.height(8.dp))

                NameValueRow(
                    label = if (isPersian) "نام مادر" else "Mother",
                    name = result.motherName,
                    value = result.motherKabirSum,
                    status = result.motherNameEnergy,
                    color = CosmicPurple,
                    isPersian = isPersian
                )
            }

            if (result.fatherName != null && result.fatherKabirSum != null) {
                Spacer(modifier = Modifier.height(8.dp))

                NameValueRow(
                    label = if (isPersian) "نام پدر" else "Father",
                    name = result.fatherName,
                    value = result.fatherKabirSum,
                    status = result.fatherNameEnergy,
                    color = HighFrequencySadGreen,
                    isPersian = isPersian
                )
            }

            if (result.totalCombinedKabir != null) {
                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                SumBox(
                    title = if (isPersian) {
                        "مجموع نام شخص و مادر (مبنای طالع)"
                    } else {
                        "Person + Mother (Zodiac Base)"
                    },
                    value = result.totalCombinedKabir,
                    formula = "${result.kabirSum} + ${result.motherKabirSum ?: 0} = ${result.totalCombinedKabir}",
                    note = null,
                    color = CosmicGold
                )

                if (result.threeNameTotalKabir != null && result.fatherKabirSum != null) {
                    Spacer(modifier = Modifier.height(10.dp))

                    SumBox(
                        title = if (isPersian) {
                            "مجموع هر سه نام"
                        } else {
                            "Total of All Three Names"
                        },
                        value = result.threeNameTotalKabir,
                        formula = "${result.kabirSum} + ${result.motherKabirSum ?: 0} + ${result.fatherKabirSum} = ${result.threeNameTotalKabir}",
                        note = if (isPersian) {
                            "این عدد فقط جمع ابجد است و در تعیین طالع استفاده نمی‌شود."
                        } else {
                            "This number is only an Abjad sum and is not used for the zodiac."
                        },
                        color = CosmicPurple
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPersian) {
                        "برای استخراج طالع، نام مادر را وارد کنید. روش سنتی فقط نام شخص و نام مادر را می‌پذیرد."
                    } else {
                        "Enter the mother's name to get the zodiac. The traditional method uses only the person and the mother."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val text = buildThreeNameReport(result, isPersian)
                        clipboardManager.setText(AnnotatedString(text))
                        Toast.makeText(
                            context,
                            if (isPersian) "گزارش کپی شد" else "Report copied",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_three_name_button")
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "کپی" else "Copy")
                }

                Button(
                    onClick = {
                        shareThreeName(
                            context = context,
                            text = buildThreeNameReport(result, isPersian),
                            subject = if (isPersian) {
                                "گزارش ابجد"
                            } else {
                                "Abjad Report"
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_three_name_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicGold,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "اشتراک" else "Share")
                }
            }
        }
    }
}

@Composable
private fun SumBox(
    title: String,
    value: Int,
    formula: String,
    note: String?,
    color: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.1f))
            .border(
                1.dp,
                color.copy(alpha = 0.4f),
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formula,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (note != null) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NameValueRow(
    label: String,
    name: String,
    value: Int,
    status: NameEnergyType?,
    color: Color,
    isPersian: Boolean
) {
    val statusColor = when (status) {
        NameEnergyType.SAD -> HighFrequencySadGreen
        NameEnergyType.NAHS -> LowFrequencyNahsRed
        else -> NeutralMotaadelAmber
    }

    val statusText = when (status) {
        NameEnergyType.SAD -> if (isPersian) "سعد" else "Sa'd"
        NameEnergyType.NAHS -> if (isPersian) "نحس" else "Nahs"
        else -> if (isPersian) "نامشخص" else "Neutral"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(
                1.dp,
                color.copy(alpha = 0.3f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = color
            )

            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(statusColor.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

private fun statusLabel(
    status: NameEnergyType?,
    isPersian: Boolean
): String {
    return when (status) {
        NameEnergyType.SAD -> if (isPersian) "سعد" else "Sa'd"
        NameEnergyType.NAHS -> if (isPersian) "نحس" else "Nahs"
        else -> if (isPersian) "نامشخص" else "Neutral"
    }
}

fun buildThreeNameReport(
    result: AbjadCalculationResult,
    isPersian: Boolean
): String {
    val zodiac = result.totalCombinedKabir?.let {
        TraditionalZodiac.fromAbjadSum(it)
    }

    return buildString {
        if (isPersian) {
            appendLine("✧ گزارش ابجد و طالع سنتی ✧")
            appendLine(
                "نام شخص: ${result.inputName} | ابجد کبیر: ${result.kabirSum} | ابجد صغیر: ${result.saghirSum} | ${
                    statusLabel(result.personNameEnergy, true)
                }"
            )

            if (result.motherName != null) {
                appendLine(
                    "نام مادر: ${result.motherName} | ابجد کبیر: ${result.motherKabirSum} | ${
                        statusLabel(result.motherNameEnergy, true)
                    }"
                )
            }

            if (result.fatherName != null) {
                appendLine(
                    "نام پدر: ${result.fatherName} | ابجد کبیر: ${result.fatherKabirSum} | ${
                        statusLabel(result.fatherNameEnergy, true)
                    }"
                )
            }

            if (result.totalCombinedKabir != null) {
                appendLine("مجموع شخص و مادر (مبنای طالع): ${result.totalCombinedKabir}")
            }

            if (result.threeNameTotalKabir != null) {
                appendLine("مجموع هر سه نام: ${result.threeNameTotalKabir}")
            }

            if (zodiac != null) {
                appendLine("--- طالع سنتی ---")
                appendLine("برج: ${zodiac.signFa} ${zodiac.signSymbol} (شماره ${zodiac.signNumber})")
                appendLine("عنصر: ${zodiac.elementFa} | کیفیت: ${zodiac.qualityFa}")
                appendLine("طبع: ${zodiac.temperamentFa}")
                appendLine("کوکب حاکم: ${zodiac.planetFa} ${zodiac.planetSymbol}")
                appendLine("روز قوت: ${zodiac.dayFa} | فلز: ${zodiac.metalFa}")
                appendLine(zodiac.summaryFa)
                appendLine(TraditionalZodiac.methodNote(true))
            }
        } else {
            appendLine("✧ Abjad & Traditional Zodiac Report ✧")
            appendLine(
                "Person: ${result.inputName} | Kabir: ${result.kabirSum} | Saghir: ${result.saghirSum} | ${
                    statusLabel(result.personNameEnergy, false)
                }"
            )

            if (result.motherName != null) {
                appendLine(
                    "Mother: ${result.motherName} | Kabir: ${result.motherKabirSum} | ${
                        statusLabel(result.motherNameEnergy, false)
                    }"
                )
            }

            if (result.fatherName != null) {
                appendLine(
                    "Father: ${result.fatherName} | Kabir: ${result.fatherKabirSum} | ${
                        statusLabel(result.fatherNameEnergy, false)
                    }"
                )
            }

            if (result.totalCombinedKabir != null) {
                appendLine("Person + Mother (zodiac base): ${result.totalCombinedKabir}")
            }

            if (result.threeNameTotalKabir != null) {
                appendLine("Total of all three names: ${result.threeNameTotalKabir}")
            }

            if (zodiac != null) {
                appendLine("--- Traditional Zodiac ---")
                appendLine("Sign: ${zodiac.signEn} ${zodiac.signSymbol} (No. ${zodiac.signNumber})")
                appendLine("Element: ${zodiac.elementEn} | Quality: ${zodiac.qualityEn}")
                appendLine("Temperament: ${zodiac.temperamentEn}")
                appendLine("Ruling Planet: ${zodiac.planetEn} ${zodiac.planetSymbol}")
                appendLine("Power Day: ${zodiac.dayEn} | Metal: ${zodiac.metalEn}")
                appendLine(zodiac.summaryEn)
                appendLine(TraditionalZodiac.methodNote(false))
            }
        }
    }
}

private fun shareThreeName(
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
