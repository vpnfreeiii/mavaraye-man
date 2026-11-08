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
    }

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

    fun saveHistoryItem(item: CalculationHistoryItem) {
        val current = loadHistory().toMutableList()
        current.add(0, item) // Add newest at front
        // Limit history to 100 items
        if (current.size > 100) {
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
