package com.example.engine

import com.example.model.AbjadCalculationResult
import com.example.model.AppSettings
import com.example.model.NameEnergyType

/**
 * محاسبه ابجد نام شخص، مادر و پدر.
 *
 * قانون مهم:
 * طالع فقط از «نام شخص + نام مادر» ساخته می‌شود، چون روش سنتی همین است.
 * نام پدر فقط ابجد خودش و وضعیت سعد یا نحس خودش را نشان می‌دهد
 * و هیچ اثری روی برج، عنصر، طبع و کوکب ندارد.
 */
object ThreeNameAbjad {

    private fun clean(input: String?): String? {
        val value = input
            ?.replace('\u200c', ' ')
            ?.trim()
        return if (value.isNullOrEmpty()) null else value
    }

    private fun normalizeKey(input: String): String {
        return input
            .replace('\u200c', ' ')
            .replace("ي", "ی")
            .replace("ك", "ک")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace(" ", "")
            .trim()
            .lowercase()
    }

    private val nahsKeys: Set<String> by lazy {
        AbjadEngine.NAHS_NAMES
            .map { normalizeKey(it) }
            .toSet()
    }

    private val sadKeys: Set<String> by lazy {
        AbjadEngine.ALL_SAD_ENTRIES
            .map { normalizeKey(it.name) }
            .toSet()
    }

    /** تعیین سعد یا نحس بودن یک نام */
    fun statusOf(name: String?): NameEnergyType {
        val cleanName = clean(name) ?: return NameEnergyType.UNKNOWN
        val key = normalizeKey(cleanName)

        if (key.isEmpty()) {
            return NameEnergyType.UNKNOWN
        }

        return when {
            nahsKeys.contains(key) -> NameEnergyType.NAHS
            sadKeys.contains(key) -> NameEnergyType.SAD
            else -> NameEnergyType.UNKNOWN
        }
    }

    /**
     * نتیجه کامل.
     *
     * totalCombinedKabir = شخص + مادر  (مبنای طالع)
     * threeNameTotalKabir = شخص + مادر + پدر  (فقط عدد)
     */
    fun calculate(
        name: String,
        motherName: String?,
        fatherName: String?,
        settings: AppSettings
    ): AbjadCalculationResult? {

        val person = clean(name) ?: return null
        val mother = clean(motherName)
        val father = clean(fatherName)

        // محاسبه پایه دقیقاً به روش سنتی: فقط شخص و مادر
        val base = AbjadEngine.calculateAbjad(
            person,
            mother,
            settings
        )

        val fatherKabir = father?.let {
            AbjadEngine.calculateSingleNameKabir(it, settings)
        }

        val threeNameTotal = if (fatherKabir != null) {
            base.kabirSum + (base.motherKabirSum ?: 0) + fatherKabir
        } else {
            null
        }

        return base.copy(
            motherNameEnergy = mother?.let { statusOf(it) },
            fatherName = father,
            fatherKabirSum = fatherKabir,
            fatherNameEnergy = father?.let { statusOf(it) },
            threeNameTotalKabir = threeNameTotal
        )
    }
}
