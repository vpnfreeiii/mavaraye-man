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
        private const val KEY_THEME_ID = "key_theme_id"
        private const val KEY_FONT_SIZE = "key_font_size_percent"
        private const val KEY_FONT_WEIGHT = "key_font_weight_percent"
        private const val KEY_HISTORY = "key_history_items"
        private const val KEY_LOCATION_LAT = "key_location_lat"
        private const val KEY_LOCATION_LON = "key_location_lon"
        private const val KEY_LOCATION_LABEL = "key_location_label"

        /** حداکثر تعداد رکورد تاریخچه */
        private const val MAX_HISTORY_ITEMS = 50

        /** حداکثر طول متن ذخیره‌شده هر رکورد (جلوگیری از بزرگ شدن حافظه) */
        private const val MAX_RESULT_CHARS = 700

        /** جداکننده بخش‌های شناسه: نوع :: کلید محتوا :: زمان */
        private const val ID_SEPARATOR = "::"

    }

    // ---------------- Settings ----------------

    fun loadSettings(): AppSettings {
        return AppSettings(
            isPersian = prefs.getBoolean(KEY_IS_PERSIAN, true),
            isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, true),
            countTashdidAsTwo = prefs.getBoolean(KEY_TASHDID_DOUBLE, false),
            countHamzaAsAlef = prefs.getBoolean(KEY_HAMZA_ALEF, true),
            themeId = prefs.getString(KEY_THEME_ID, "GALACTIC") ?: "GALACTIC",
            fontSizePercent = prefs.getInt(KEY_FONT_SIZE, 100),
            fontWeightPercent = prefs.getInt(KEY_FONT_WEIGHT, 50)
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_IS_PERSIAN, settings.isPersian)
            .putBoolean(KEY_IS_DARK_MODE, settings.isDarkMode)
            .putBoolean(KEY_TASHDID_DOUBLE, settings.countTashdidAsTwo)
            .putBoolean(KEY_HAMZA_ALEF, settings.countHamzaAsAlef)
            .putString(KEY_THEME_ID, settings.themeId)
            .putInt(KEY_FONT_SIZE, settings.fontSizePercent)
            .putInt(KEY_FONT_WEIGHT, settings.fontWeightPercent)
            .apply()
    }

    // ---------------- Last known location ----------------
    // GPS or manual; survives restarts and works fully offline, so
    // planetary hours keep using the last place the user actually was.

    fun saveLastLocation(latitude: Double, longitude: Double, label: String) {
        prefs.edit()
            .putString(KEY_LOCATION_LAT, latitude.toString())
            .putString(KEY_LOCATION_LON, longitude.toString())
            .putString(KEY_LOCATION_LABEL, label)
            .apply()
    }

    /** Triple(latitude, longitude, label), or null if never set. */
    fun loadLastLocation(): Triple<Double, Double, String>? {
        val lat = prefs.getString(KEY_LOCATION_LAT, null)?.toDoubleOrNull()
            ?: return null
        val lon = prefs.getString(KEY_LOCATION_LON, null)?.toDoubleOrNull()
            ?: return null
        val label = prefs.getString(KEY_LOCATION_LABEL, "") ?: ""
        return Triple(lat, lon, label)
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
     * ۲) سقف تعداد و طول متن رعایت می‌شود.
     * رکوردهای متفاوت، حتی اگر پشت سر هم ثبت شده باشند، حذف نمی‌شوند.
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

        current.add(0, safeItem)

        // ۲) سقف تعداد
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
