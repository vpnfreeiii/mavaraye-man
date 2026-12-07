package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppSettings
import com.example.model.CalculationHistoryItem
import org.json.JSONArray
import org.json.JSONObject

class LocalRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("cosmic_abjad_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_PERSIAN = "key_is_persian"
        private const val KEY_IS_DARK_MODE = "key_is_dark_mode"
        private const val KEY_TASHDID_DOUBLE = "key_tashdid_double"
        private const val KEY_HAMZA_ALEF = "key_hamza_alef"
        private const val KEY_HISTORY = "key_history_items"

        /** حداکثر تعداد رکورد تاریخچه */
        private const val MAX_HISTORY_ITEMS = 50

        /** حداکثر طول متن ذخیره‌شده هر رکورد (جلوگیری از بزرگ شدن حافظه) */
        private const val MAX_RESULT_CHARS = 700

        /** جداکننده بخش‌های شناسه: نوع :: کلید محتوا :: زمان */
        private const val ID_SEPARATOR = "::"

        /** پنجره زمانی ادامه ویرایش برای زایچه (میلی‌ثانیه) */
        private const val NATAL_EDIT_WINDOW_MS = 60_000L
    }

    // ---------------- Settings ----------------

    fun loadSettings(): AppSettings {
        return AppSettings(
            isPersian = prefs.getBoolean(KEY_IS_PERSIAN, true),
            isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, true),
            countTashdidAsTwo = prefs.getBoolean(KEY_TASHDID_DOUBLE, false),
            countHamzaAsAlef = prefs.getBoolean(KEY_HAMZA_ALEF, true)
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_IS_PERSIAN, settings.isPersian)
            .putBoolean(KEY_IS_DARK_MODE, settings.isDarkMode)
            .putBoolean(KEY_TASHDID_DOUBLE, settings.countTashdidAsTwo)
            .putBoolean(KEY_HAMZA_ALEF, settings.countHamzaAsAlef)
            .apply()
    }

    // ---------------- History ----------------

    fun loadHistory(): List<CalculationHistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        val list = mutableListOf<CalculationHistoryItem>()
        try {
            val jsonArray = JSONArray(raw)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    CalculationHistoryItem(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        type = obj.optString("type", "ABJAD"),
                        primaryTitle = obj.optString("primaryTitle", ""),
                        secondaryTitle = obj.optString("secondaryTitle", ""),
                        valueLabel = obj.optString("valueLabel", ""),
                        formattedResult = obj.optString("formattedResult", "")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    /**
     * ذخیره هوشمند:
     * ۱) اگر همین محاسبه قبلاً ثبت شده باشد، نسخه قدیمی حذف و نسخه تازه به بالای لیست می‌آید.
     * ۲) اگر رکورد بالای لیست نسخه ناقصِ در حال تایپِ همین رکورد باشد، جایگزین می‌شود.
     * ۳) سقف تعداد و طول متن رعایت می‌شود.
     */
    fun saveHistoryItem(item: CalculationHistoryItem) {
        val safeItem = if (item.formattedResult.length > MAX_RESULT_CHARS) {
            item.copy(formattedResult = item.formattedResult.take(MAX_RESULT_CHARS))
        } else {
            item
        }

        val current = loadHistory().toMutableList()

        val newType = typeOf(safeItem.id)
        val newKey = contentKeyOf(safeItem.id)

        // ۱) حذف رکورد دقیقاً تکراری (همان نوع و همان محتوا)
        if (newKey.isNotEmpty()) {
            current.removeAll { typeOf(it.id) == newType && contentKeyOf(it.id) == newKey }
        }

        // ۲) حذف رکورد ناقصِ در حال تایپ
        val top = current.firstOrNull()
        if (top != null && typeOf(top.id) == newType) {
            val topKey = contentKeyOf(top.id)
            val isTypingContinuation = topKey.isNotEmpty() && newKey.isNotEmpty() &&
                (newKey.startsWith(topKey) || topKey.startsWith(newKey))
            val isSameNatalSession = newType == "NATAL" &&
                (safeItem.timestamp - top.timestamp) in 0..NATAL_EDIT_WINDOW_MS
            if (isTypingContinuation || isSameNatalSession) {
                current.removeAt(0)
            }
        }

        current.add(0, safeItem)

        // ۳) سقف تعداد
        while (current.size > MAX_HISTORY_ITEMS) {
            current.removeAt(current.size - 1)
        }

        writeHistory(current)
    }

    fun deleteHistoryItem(id: String) {
        val current = loadHistory().toMutableList()
        current.removeAll { it.id == id }
        writeHistory(current)
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun typeOf(id: String): String {
        val parts = id.split(ID_SEPARATOR)
        return if (parts.size >= 3) parts[0] else ""
    }

    private fun contentKeyOf(id: String): String {
        val parts = id.split(ID_SEPARATOR)
        return if (parts.size >= 3) parts[1] else ""
    }

    private fun writeHistory(items: List<CalculationHistoryItem>) {
        val jsonArray = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("timestamp", item.timestamp)
                put("type", item.type)
                put("primaryTitle", item.primaryTitle)
                put("secondaryTitle", item.secondaryTitle)
                put("valueLabel", item.valueLabel)
                put("formattedResult", item.formattedResult)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply()
    }
}
