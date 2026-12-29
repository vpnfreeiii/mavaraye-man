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

    /** تعیین سعد یا نحس بودن یک نام؛ همان روش مشترک AbjadEngine برای شخص، مادر و پدر */
    fun statusOf(name: String?): NameEnergyType {
        val cleanName = clean(name) ?: return NameEnergyType.UNKNOWN
        return AbjadEngine.evaluateNameStatus(cleanName)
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
