package com.example.engine

import com.example.model.AbjadCalculationResult
import com.example.model.AppSettings
import com.example.model.NameEnergyType

/**
 * محاسبه ابجد با سه نام: شخص، مادر، پدر.
 *
 * این فایل موتور اصلی AbjadEngine را تغییر نمی‌دهد و فقط از آن استفاده می‌کند.
 * چون در محاسبه ابجد فاصله نادیده گرفته می‌شود، جمع «مادر + پدر» دقیقاً برابر
 * جمع جداگانه آن دو نام است و نتیجه عددی کاملاً درست می‌ماند.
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
        val clean = clean(name) ?: return NameEnergyType.UNKNOWN
        val key = normalizeKey(clean)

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
     * نتیجه کامل محاسبه.
     *
     * نام شخص اجباری است.
     * نام مادر و پدر اختیاری هستند.
     * طالع از مجموع ابجد هر سه نام موجود ساخته می‌شود.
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

        val parents = listOfNotNull(mother, father)
            .joinToString(" ")

        val parentsForEngine = if (parents.isEmpty()) {
            null
        } else {
            parents
        }

        val base = AbjadEngine.calculateAbjad(
            person,
            parentsForEngine,
            settings
        )

        val motherKabir = mother?.let {
            AbjadEngine.calculateSingleNameKabir(it, settings)
        }

        val fatherKabir = father?.let {
            AbjadEngine.calculateSingleNameKabir(it, settings)
        }

        return base.copy(
            motherName = mother,
            motherKabirSum = motherKabir,
            fatherName = father,
            fatherKabirSum = fatherKabir,
            motherNameEnergy = mother?.let { statusOf(it) },
            fatherNameEnergy = father?.let { statusOf(it) }
        )
    }
}
