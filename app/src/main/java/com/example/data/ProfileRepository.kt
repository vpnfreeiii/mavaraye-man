package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * اطلاعات تولد یک شخص که کاربر ذخیره کرده است.
 * تاریخ همیشه به صورت میلادی نگهداری می‌شود.
 */
data class BirthProfile(
    val id: String,
    val title: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val cityName: String,
    val admin1: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val updatedAt: Long
) {
    fun toGeoCity(): GeoCity = GeoCity(
        name = cityName,
        admin1 = admin1,
        country = country,
        latitude = latitude,
        longitude = longitude,
        timezoneId = timezoneId
    )
}

/**
 * ذخیره و بازیابی پروفایل‌های تولد روی گوشی.
 * یک فایل مستقل دارد و به تاریخچه و تنظیمات دست نمی‌زند.
 */
class ProfileRepository(context: Context) {

    private val prefs = context.getSharedPreferences(
        "cosmic_birth_profiles",
        Context.MODE_PRIVATE
    )

    private companion object {
        const val KEY_PROFILES = "profiles_json"
        const val KEY_SESSION = "last_session_json"
        const val MAX_PROFILES = 50
    }

    // ---------------- پروفایل‌ها ----------------

    fun loadProfiles(): List<BirthProfile> {
        val raw = prefs.getString(KEY_PROFILES, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = ArrayList<BirthProfile>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                toProfile(obj)?.let { list.add(it) }
            }
            list.sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveProfile(profile: BirthProfile): List<BirthProfile> {
        val current = loadProfiles().toMutableList()
        current.removeAll { it.id == profile.id }
        current.add(0, profile)

        val trimmed = if (current.size > MAX_PROFILES) {
            current.sortedByDescending { it.updatedAt }.take(MAX_PROFILES)
        } else {
            current
        }

        writeProfiles(trimmed)
        return trimmed.sortedByDescending { it.updatedAt }
    }

    fun deleteProfile(id: String): List<BirthProfile> {
        val remaining = loadProfiles().filter { it.id != id }
        writeProfiles(remaining)
        if (loadSession()?.id == id) {
            saveSession(null)
        }
        return remaining
    }

    fun findByTitle(title: String): BirthProfile? {
        val key = title.trim()
        if (key.isEmpty()) return null
        return loadProfiles().firstOrNull { it.title.trim() == key }
    }

    private fun writeProfiles(list: List<BirthProfile>) {
        val array = JSONArray()
        list.forEach { array.put(toJson(it)) }
        prefs.edit().putString(KEY_PROFILES, array.toString()).apply()
    }

    // ---------------- آخرین وضعیت (حافظه خودکار) ----------------

    fun saveSession(profile: BirthProfile?) {
        val editor = prefs.edit()
        if (profile == null) {
            editor.remove(KEY_SESSION)
        } else {
            editor.putString(KEY_SESSION, toJson(profile).toString())
        }
        editor.apply()
    }

    fun loadSession(): BirthProfile? {
        val raw = prefs.getString(KEY_SESSION, null) ?: return null
        return try {
            toProfile(JSONObject(raw))
        } catch (e: Exception) {
            null
        }
    }

    // ---------------- تبدیل‌ها ----------------

    private fun toJson(profile: BirthProfile): JSONObject = JSONObject().apply {
        put("id", profile.id)
        put("title", profile.title)
        put("year", profile.year)
        put("month", profile.month)
        put("day", profile.day)
        put("hour", profile.hour)
        put("minute", profile.minute)
        put("cityName", profile.cityName)
        put("admin1", profile.admin1)
        put("country", profile.country)
        put("latitude", profile.latitude)
        put("longitude", profile.longitude)
        put("timezoneId", profile.timezoneId)
        put("updatedAt", profile.updatedAt)
    }

    private fun toProfile(obj: JSONObject): BirthProfile? {
        val timezone = obj.optString("timezoneId", "")
        if (timezone.isBlank()) return null

        return BirthProfile(
            id = obj.optString("id", System.currentTimeMillis().toString()),
            title = obj.optString("title", ""),
            year = obj.optInt("year", 2000),
            month = obj.optInt("month", 1),
            day = obj.optInt("day", 1),
            hour = obj.optInt("hour", 12),
            minute = obj.optInt("minute", 0),
            cityName = obj.optString("cityName", ""),
            admin1 = obj.optString("admin1", ""),
            country = obj.optString("country", ""),
            latitude = obj.optDouble("latitude", 0.0),
            longitude = obj.optDouble("longitude", 0.0),
            timezoneId = timezone,
            updatedAt = obj.optLong("updatedAt", 0L)
        )
    }
}
