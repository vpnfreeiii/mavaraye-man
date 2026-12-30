package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.BirthProfile
import com.example.data.GeoCity
import com.example.data.GeoCityService
import com.example.data.LocalRepository
import com.example.data.ProfileRepository
import com.example.engine.AbjadEngine
import com.example.engine.NatalChartEngine
import com.example.model.AbjadCalculationResult
import com.example.model.AppSettings
import com.example.model.CalculationHistoryItem
import com.example.model.CityLocation
import com.example.model.CompatibilityResult
import com.example.model.NameEnergyType
import com.example.model.NameEntry
import com.example.model.NatalChartResult
import com.example.model.PlanetaryHour
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppNavDestination {
    CALCULATOR,
    BIRTH_CHART,
    NAME_ENERGY_FINDER,
    COMPATIBILITY,
    PLANETARY_HOURS,
    HISTORY,
    SETTINGS
}

class CosmicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalRepository(application.applicationContext)
    private val profileRepository = ProfileRepository(application.applicationContext)

    private val _settings = MutableStateFlow(repository.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _currentNav = MutableStateFlow(AppNavDestination.CALCULATOR)
    val currentNav: StateFlow<AppNavDestination> = _currentNav.asStateFlow()

    // --- Calculator State ---
    private val _calculatorResetTick = MutableStateFlow(0)
    val calculatorResetTick: StateFlow<Int> = _calculatorResetTick.asStateFlow()

    private val _calcNameInput = MutableStateFlow("")
    val calcNameInput: StateFlow<String> = _calcNameInput.asStateFlow()

    private val _calcMotherInput = MutableStateFlow("")
    val calcMotherInput: StateFlow<String> = _calcMotherInput.asStateFlow()

    private val _calculationResult = MutableStateFlow<AbjadCalculationResult?>(null)
    val calculationResult: StateFlow<AbjadCalculationResult?> = _calculationResult.asStateFlow()

    // --- Name Energy & Reverse Finder State ---
    private val _energySearchQuery = MutableStateFlow("")
    val energySearchQuery: StateFlow<String> = _energySearchQuery.asStateFlow()

    private val _energyCheckStatus = MutableStateFlow<NameEnergyType?>(null)
    val energyCheckStatus: StateFlow<NameEnergyType?> = _energyCheckStatus.asStateFlow()

    private val _reverseTargetInput = MutableStateFlow("110")
    val reverseTargetInput: StateFlow<String> = _reverseTargetInput.asStateFlow()

    private val _reverseTolerance = MutableStateFlow(0)
    val reverseTolerance: StateFlow<Int> = _reverseTolerance.asStateFlow()

    private val _reverseMatches = MutableStateFlow<List<NameEntry>>(emptyList())
    val reverseMatches: StateFlow<List<NameEntry>> = _reverseMatches.asStateFlow()

    // --- Natal Chart State ---
    private val _birthYear = MutableStateFlow(2000)
    val birthYear: StateFlow<Int> = _birthYear.asStateFlow()

    private val _birthMonth = MutableStateFlow(6)
    val birthMonth: StateFlow<Int> = _birthMonth.asStateFlow()

    private val _birthDay = MutableStateFlow(21)
    val birthDay: StateFlow<Int> = _birthDay.asStateFlow()

    private val _birthHour = MutableStateFlow(12)
    val birthHour: StateFlow<Int> = _birthHour.asStateFlow()

    private val _birthMinute = MutableStateFlow(0)
    val birthMinute: StateFlow<Int> = _birthMinute.asStateFlow()

    /**
     * شهر انتخاب‌شده از جستجوی آنلاین.
     * هیچ شهر آفلاین یا پیش‌فرضی وجود ندارد.
     */
    private val _pickedGeo = MutableStateFlow<GeoCity?>(null)
    val pickedGeo: StateFlow<GeoCity?> = _pickedGeo.asStateFlow()

    private val _selectedCity = MutableStateFlow<CityLocation?>(null)
    val selectedCity: StateFlow<CityLocation?> = _selectedCity.asStateFlow()

    private val _natalChartResult = MutableStateFlow<NatalChartResult?>(null)
    val natalChartResult: StateFlow<NatalChartResult?> = _natalChartResult.asStateFlow()

    // --- Birth Profiles ---
    private val _profiles = MutableStateFlow<List<BirthProfile>>(emptyList())
    val profiles: StateFlow<List<BirthProfile>> = _profiles.asStateFlow()

    private val _activeProfileId = MutableStateFlow<String?>(null)
    val activeProfileId: StateFlow<String?> = _activeProfileId.asStateFlow()

    // --- Compatibility State ---
    private val _compatPerson1 = MutableStateFlow("")
    val compatPerson1: StateFlow<String> = _compatPerson1.asStateFlow()

    private val _compatMother1 = MutableStateFlow("")
    val compatMother1: StateFlow<String> = _compatMother1.asStateFlow()

    private val _compatPerson2 = MutableStateFlow("")
    val compatPerson2: StateFlow<String> = _compatPerson2.asStateFlow()

    private val _compatMother2 = MutableStateFlow("")
    val compatMother2: StateFlow<String> = _compatMother2.asStateFlow()

    private val _compatResult = MutableStateFlow<CompatibilityResult?>(null)
    val compatResult: StateFlow<CompatibilityResult?> = _compatResult.asStateFlow()

    // --- Planetary Hours State ---
    private val _planetaryHours = MutableStateFlow<List<PlanetaryHour>>(emptyList())
    val planetaryHours: StateFlow<List<PlanetaryHour>> = _planetaryHours.asStateFlow()

    // Last known GPS/manual location; must be initialized before init.
    private val _deviceLocation = MutableStateFlow<Pair<Double, Double>?>(
        repository.loadLastLocation()?.let { it.first to it.second }
    )
    val deviceLocation: StateFlow<Pair<Double, Double>?> = _deviceLocation.asStateFlow()

    private val _locationLabel = MutableStateFlow(
        repository.loadLastLocation()?.third ?: ""
    )
    val locationLabel: StateFlow<String> = _locationLabel.asStateFlow()


    // --- History State ---
    private val _historyItems = MutableStateFlow<List<CalculationHistoryItem>>(emptyList())
    val historyItems: StateFlow<List<CalculationHistoryItem>> = _historyItems.asStateFlow()

    // --- History auto-save control ---
    private val historyScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val saveJobs = HashMap<String, Job>()

    private companion object {
        /** چند میلی‌ثانیه بعد از آخرین تایپ، نتیجه در تاریخچه ثبت شود */
        const val HISTORY_SAVE_DELAY_MS = 1200L
    }

    init {
        loadHistory()
        refreshPlanetaryHours()
        performReverseSearch(110, 0)
        _profiles.value = profileRepository.loadProfiles()
        restoreLastSession()
    }

    override fun onCleared() {
        historyScope.cancel()
        super.onCleared()
    }

    fun navigateTo(destination: AppNavDestination) {
        _currentNav.value = destination
    }

    // --- History helpers ---

    private fun historyId(type: String, contentKey: String): String {
        val safeKey = contentKey
            .replace("::", "-")
            .trim()
            .lowercase()
        return "$type::$safeKey::${System.currentTimeMillis()}"
    }

    private fun cancelPendingSave(category: String) {
        saveJobs[category]?.cancel()
        saveJobs.remove(category)
    }

    private fun scheduleHistorySave(category: String, build: () -> CalculationHistoryItem?) {
        saveJobs[category]?.cancel()
        saveJobs[category] = historyScope.launch {
            delay(HISTORY_SAVE_DELAY_MS)
            val item = build() ?: return@launch
            repository.saveHistoryItem(item)
            loadHistory()
        }
    }

    // --- Settings Actions ---
    fun toggleLanguage() {
        val updated = _settings.value.copy(isPersian = !_settings.value.isPersian)
        _settings.value = updated
        repository.saveSettings(updated)
        if (_calcNameInput.value.isNotBlank()) {
            calculateAbjad()
        }
    }

    fun toggleDarkMode() {
        val updated = _settings.value.copy(isDarkMode = !_settings.value.isDarkMode)
        _settings.value = updated
        repository.saveSettings(updated)
    }

    fun setFontSizePercent(percent: Int) {
        val updated = _settings.value.copy(
            fontSizePercent = percent.coerceIn(80, 130)
        )
        _settings.value = updated
        repository.saveSettings(updated)
    }

    fun setFontWeightPercent(percent: Int) {
        val updated = _settings.value.copy(
            fontWeightPercent = percent.coerceIn(0, 100)
        )
        _settings.value = updated
        repository.saveSettings(updated)
    }

    fun setTheme(themeId: String) {
        if (_settings.value.themeId == themeId) return
        val updated = _settings.value.copy(themeId = themeId)
        _settings.value = updated
        repository.saveSettings(updated)
    }

    fun updateTashdidRule(countAsTwo: Boolean) {
        val updated = _settings.value.copy(countTashdidAsTwo = countAsTwo)
        _settings.value = updated
        repository.saveSettings(updated)
        if (_calcNameInput.value.isNotBlank()) calculateAbjad()
    }

    fun updateHamzaRule(countAsAlef: Boolean) {
        val updated = _settings.value.copy(countHamzaAsAlef = countAsAlef)
        _settings.value = updated
        repository.saveSettings(updated)
        if (_calcNameInput.value.isNotBlank()) calculateAbjad()
    }

    // --- Calculator Actions ---
    fun resetCalculator() {
        _calcNameInput.value = ""
        _calcMotherInput.value = ""
        _calculationResult.value = null
        cancelPendingSave("ABJAD")
        _calculatorResetTick.value += 1
    }

    fun onCalcNameChanged(name: String) {
        _calcNameInput.value = name
        if (name.none { it.isLetter() }) {
            _calculationResult.value = null
            cancelPendingSave("ABJAD")
        } else {
            calculateAbjad()
        }
    }

    fun onCalcMotherChanged(motherName: String) {
        _calcMotherInput.value = motherName
        if (_calcNameInput.value.isNotBlank()) {
            calculateAbjad()
        }
    }

    fun calculateAbjad() {
        val name = _calcNameInput.value.trim()
        if (name.none { it.isLetter() }) return

        val mother = _calcMotherInput.value.trim().ifBlank { null }
        val result = AbjadEngine.calculateAbjad(name, mother, _settings.value)
        _calculationResult.value = result

        scheduleHistorySave("ABJAD") { buildAbjadHistoryItem() }
    }

    private fun buildAbjadHistoryItem(): CalculationHistoryItem? {
        val result = _calculationResult.value ?: return null
        val name = result.inputName.trim()
        if (name.isBlank()) return null

        val mother = result.motherName?.trim()?.ifBlank { null }
        val isFa = _settings.value.isPersian
        val profile = result.cosmicProfile

        val title = if (mother != null) {
            if (isFa) "$name (فرزند $mother)" else "$name (child of $mother)"
        } else {
            name
        }
        val sub = if (profile != null) {
            if (isFa) "طالع: ${profile.zodiacNameFa} | عنصر: ${profile.elementFa}"
            else "Zodiac: ${profile.zodiacNameEn} | Element: ${profile.elementEn}"
        } else {
            if (isFa) "ابجد کبیر: ${result.kabirSum} | صغیر: ${result.saghirSum}"
            else "Kabir: ${result.kabirSum} | Saghir: ${result.saghirSum}"
        }

        val type = if (mother != null) "COSMIC" else "ABJAD"

        return CalculationHistoryItem(
            id = historyId(type, name + "|" + (mother ?: "")),
            type = type,
            primaryTitle = title,
            secondaryTitle = sub,
            valueLabel = "ابجد: ${result.totalCombinedKabir ?: result.kabirSum}",
            formattedResult = buildFormattedSummary(result, isFa)
        )
    }

    private fun buildFormattedSummary(res: AbjadCalculationResult, isFa: Boolean): String {
        return buildString {
            if (isFa) {
                appendLine("نام: ${res.inputName}")
                appendLine("ابجد کبیر: ${res.kabirSum} | ابجد صغیر: ${res.saghirSum}")
                if (res.motherName != null) {
                    appendLine("نام مادر: ${res.motherName}")
                    appendLine("مجموع ابجد کبیر: ${res.totalCombinedKabir}")
                    res.cosmicProfile?.let {
                        appendLine("برج فلکی: ${it.zodiacNameFa} (${it.zodiacSymbol})")
                        appendLine("عنصر: ${it.elementFa} | کوکب حاکم: ${it.rulingPlanetFa}")
                        appendLine("طبع: ${it.temperamentFa}")
                        appendLine("سنگ کیهانی: ${it.cosmicGemFa} | فلز: ${it.cosmicMetalFa}")
                    }
                }
                appendLine("وضعیت نام شخص: ${when (res.personNameEnergy) { NameEnergyType.SAD -> "سعد"; NameEnergyType.NAHS -> "نحس"; NameEnergyType.UNKNOWN -> "نامشخص" }}")
                if (res.motherNameEnergy != null) {
                    appendLine("وضعیت نام مادر: ${when (res.motherNameEnergy) { NameEnergyType.SAD -> "سعد"; NameEnergyType.NAHS -> "نحس"; NameEnergyType.UNKNOWN -> "نامشخص" }}")
                }
            } else {
                appendLine("Name: ${res.inputName}")
                appendLine("Abjad Kabir: ${res.kabirSum} | Abjad Saghir: ${res.saghirSum}")
                if (res.motherName != null) {
                    appendLine("Mother's Name: ${res.motherName}")
                    appendLine("Combined Kabir: ${res.totalCombinedKabir}")
                    res.cosmicProfile?.let {
                        appendLine("Zodiac: ${it.zodiacNameEn} (${it.zodiacSymbol})")
                        appendLine("Element: ${it.elementEn} | Ruling Planet: ${it.rulingPlanetEn}")
                        appendLine("Temperament: ${it.temperamentEn}")
                        appendLine("Cosmic Gem: ${it.cosmicGemEn} | Metal: ${it.cosmicMetalEn}")
                    }
                }
                appendLine("Person Status: ${when (res.personNameEnergy) { NameEnergyType.SAD -> "Sa'd"; NameEnergyType.NAHS -> "Nahs"; NameEnergyType.UNKNOWN -> "Undefined" }}")
                if (res.motherNameEnergy != null) {
                    appendLine("Mother Status: ${when (res.motherNameEnergy) { NameEnergyType.SAD -> "Sa'd"; NameEnergyType.NAHS -> "Nahs"; NameEnergyType.UNKNOWN -> "Undefined" }}")
                }
            }
        }
    }

    // --- Natal Chart Actions ---

    fun updateBirthDate(year: Int, month: Int, day: Int) {
        _birthYear.value = year
        _birthMonth.value = month
        _birthDay.value = day
        refreshChartFromInputs(saveToHistory = true)
    }

    fun updateBirthTime(hour: Int, minute: Int) {
        _birthHour.value = hour
        _birthMinute.value = minute
        refreshChartFromInputs(saveToHistory = true)
    }

    /** تنها راه تعیین شهر: انتخاب از نتایج جستجوی آنلاین */
    fun pickGeoCity(geo: GeoCity?) {
        _pickedGeo.value = geo
        if (geo == null) {
            cancelPendingSave("NATAL")
            _selectedCity.value = null
            _natalChartResult.value = null
            _activeProfileId.value = null
            profileRepository.saveSession(null)
            return
        }
        refreshChartFromInputs(saveToHistory = true)
    }

    /** پاک کردن شهر انتخاب‌شده و در نتیجه پاک شدن زایچه */
    fun clearCity() {
        pickGeoCity(null)
    }

    /** Reset birth chart inputs for the next person. */
    fun resetBirthChart() {
        _birthYear.value = 2000
        _birthMonth.value = 6
        _birthDay.value = 21
        _birthHour.value = 12
        _birthMinute.value = 0
        pickGeoCity(null)
    }

    private fun refreshChartFromInputs(saveToHistory: Boolean) {
        val geo = _pickedGeo.value
        if (geo == null) {
            _selectedCity.value = null
            _natalChartResult.value = null
            return
        }

        val city = GeoCityService.toCityLocation(
            geo = geo,
            year = _birthYear.value,
            month = _birthMonth.value,
            day = _birthDay.value,
            hour = _birthHour.value,
            minute = _birthMinute.value
        )
        _selectedCity.value = city
        refreshPlanetaryHours()

        _natalChartResult.value = NatalChartEngine.calculateNatalChart(
            year = _birthYear.value,
            month = _birthMonth.value,
            day = _birthDay.value,
            hour = _birthHour.value,
            minute = _birthMinute.value,
            city = city
        )

        persistSession()

        if (saveToHistory) {
            scheduleHistorySave("NATAL") { buildNatalHistoryItem() }
        }
    }

    fun calculateNatalChart(saveToHistory: Boolean = false) {
        refreshChartFromInputs(saveToHistory)
    }

    // --- Birth Profile Actions ---

    /** ذخیره اطلاعات فعلی با یک نام. اگر همان نام قبلاً بود، به‌روزرسانی می‌شود. */
    fun saveCurrentProfile(title: String): Boolean {
        val geo = _pickedGeo.value ?: return false
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return false

        val existingId = profileRepository.findByTitle(cleanTitle)?.id
        val id = existingId ?: ("p" + System.currentTimeMillis())

        val profile = buildProfile(id = id, title = cleanTitle, geo = geo)
        _profiles.value = profileRepository.saveProfile(profile)
        _activeProfileId.value = id
        profileRepository.saveSession(profile)
        return true
    }

    fun loadProfile(profile: BirthProfile) {
        _birthYear.value = profile.year
        _birthMonth.value = profile.month
        _birthDay.value = profile.day
        _birthHour.value = profile.hour
        _birthMinute.value = profile.minute
        _pickedGeo.value = profile.toGeoCity()
        _activeProfileId.value = profile.id
        refreshChartFromInputs(saveToHistory = false)
    }

    fun deleteProfile(id: String) {
        _profiles.value = profileRepository.deleteProfile(id)
        if (_activeProfileId.value == id) {
            _activeProfileId.value = null
            profileRepository.saveSession(null)
        }
    }

    private fun buildProfile(id: String, title: String, geo: GeoCity): BirthProfile =
        BirthProfile(
            id = id,
            title = title,
            year = _birthYear.value,
            month = _birthMonth.value,
            day = _birthDay.value,
            hour = _birthHour.value,
            minute = _birthMinute.value,
            cityName = geo.name,
            admin1 = geo.admin1,
            country = geo.country,
            latitude = geo.latitude,
            longitude = geo.longitude,
            timezoneId = geo.timezoneId,
            updatedAt = System.currentTimeMillis()
        )

    /** حافظه خودکار: آخرین وضعیت بدون نیاز به ذخیره دستی نگه داشته می‌شود. */
    private fun persistSession() {
        val geo = _pickedGeo.value
        if (geo == null) {
            profileRepository.saveSession(null)
            return
        }
        val title = _profiles.value.firstOrNull { it.id == _activeProfileId.value }?.title ?: ""
        profileRepository.saveSession(
            buildProfile(id = _activeProfileId.value ?: "session", title = title, geo = geo)
        )
    }

    private fun restoreLastSession() {
        val session = profileRepository.loadSession() ?: return
        _birthYear.value = session.year
        _birthMonth.value = session.month
        _birthDay.value = session.day
        _birthHour.value = session.hour
        _birthMinute.value = session.minute
        _pickedGeo.value = session.toGeoCity()
        _activeProfileId.value = _profiles.value
            .firstOrNull { it.id == session.id }?.id
        refreshChartFromInputs(saveToHistory = false)
    }

    // --- Name Energy & Reverse Finder Actions ---
    fun onEnergySearchChanged(query: String) {
        _energySearchQuery.value = query
        if (query.isNotBlank()) {
            _energyCheckStatus.value = AbjadEngine.evaluateNameStatus(query)
        } else {
            _energyCheckStatus.value = null
        }
    }

    fun onReverseTargetChanged(targetStr: String) {
        _reverseTargetInput.value = targetStr
        val num = targetStr.toIntOrNull() ?: 0
        performReverseSearch(num, _reverseTolerance.value)
    }

    fun onReverseToleranceChanged(tolerance: Int) {
        _reverseTolerance.value = tolerance
        val num = _reverseTargetInput.value.toIntOrNull() ?: 0
        performReverseSearch(num, tolerance)
    }

    private fun performReverseSearch(target: Int, tolerance: Int) {
        _reverseMatches.value = AbjadEngine.findNamesByReverseAbjad(target, tolerance)
    }

    private fun buildNatalHistoryItem(): CalculationHistoryItem? {
        val city = _selectedCity.value ?: return null
        val res = _natalChartResult.value ?: return null
        val isFa = _settings.value.isPersian

        val key = "${_birthYear.value}-${_birthMonth.value}-${_birthDay.value}-" +
            "${_birthHour.value}-${_birthMinute.value}|${city.nameEn}"

        return CalculationHistoryItem(
            id = historyId("NATAL", key),
            type = "NATAL",
            primaryTitle = if (isFa) "زایچه نجومی (${city.nameFa})" else "Natal Chart (${city.nameEn})",
            secondaryTitle = if (isFa)
                "طالع: ${res.ascendant.zodiacSignFa} • خورشید: ${res.sunSign.zodiacSignFa}"
            else
                "Asc: ${res.ascendant.zodiacSignEn} • Sun: ${res.sunSign.zodiacSignEn}",
            valueLabel = res.sunSign.zodiacSymbol,
            formattedResult = if (isFa) {
                "زایچه کیهانی (${res.localDateTimeStr})\nمحل: ${res.cityName}\nطالع الصاعد: ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignFa}\nخورشید: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignFa}\nماه: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignFa}\nوسط‌السماء (MC): ${res.midheaven.formattedDegree}\nعنصر غالب: ${res.dominantElementFa}"
            } else {
                "Natal Chart (${res.localDateTimeStr})\nLocation: ${res.cityName}\nAscendant: ${res.ascendant.formattedDegree} ${res.ascendant.zodiacSignEn}\nSun: ${res.sunSign.formattedDegree} ${res.sunSign.zodiacSignEn}\nMoon: ${res.moonSign.formattedDegree} ${res.moonSign.zodiacSignEn}\nMidheaven (MC): ${res.midheaven.formattedDegree}\nDominant Element: ${res.dominantElementEn}"
            }
        )
    }

    // --- Compatibility Actions ---
    fun resetCompatibility() {
        _compatPerson1.value = ""
        _compatMother1.value = ""
        _compatPerson2.value = ""
        _compatMother2.value = ""
        _compatResult.value = null
        cancelPendingSave("COMPATIBILITY")
    }

    fun updateCompatInputs(p1: String, m1: String, p2: String, m2: String) {
        _compatPerson1.value = p1
        _compatMother1.value = m1
        _compatPerson2.value = p2
        _compatMother2.value = m2

        if (listOf(p1, m1, p2, m2).all { value -> value.any { it.isLetter() } }) {
            val result = AbjadEngine.calculateCompatibility(p1, m1, p2, m2, _settings.value)
            _compatResult.value = result
            scheduleHistorySave("COMPATIBILITY") { buildCompatHistoryItem() }
        } else {
            _compatResult.value = null
            cancelPendingSave("COMPATIBILITY")
        }
    }

    private fun buildCompatHistoryItem(): CalculationHistoryItem? {
        val result = _compatResult.value ?: return null
        val isFa = _settings.value.isPersian

        val key = "${result.person1}|${result.mother1}|${result.person2}|${result.mother2}"

        return CalculationHistoryItem(
            id = historyId("COMPATIBILITY", key),
            type = "COMPATIBILITY",
            primaryTitle = "${result.person1} & ${result.person2}",
            secondaryTitle = if (isFa)
                "سازگاری: ${result.harmonyScore}% (${result.harmonyLevelFa})"
            else
                "Compatibility: ${result.harmonyScore}% (${result.harmonyLevelEn})",
            valueLabel = "${result.harmonyScore}%",
            formattedResult = if (isFa) {
                "سازگاری طالع ${result.person1} و ${result.person2}:\nامتیاز هماهنگی: ${result.harmonyScore}%\nسطح: ${result.harmonyLevelFa}\nپویایی عنصری: ${result.elementalDynamicFa}\nتحلیل: ${result.esotericAdviceFa}"
            } else {
                "Compatibility for ${result.person1} & ${result.person2}:\nHarmony Score: ${result.harmonyScore}%\nLevel: ${result.harmonyLevelEn}\nDynamics: ${result.elementalDynamicEn}\nInsight: ${result.esotericAdviceEn}"
            }
        )
    }

    // --- Global Refresh State ---
    private val _globalRefreshTrigger = MutableStateFlow(System.currentTimeMillis())
    val globalRefreshTrigger: StateFlow<Long> = _globalRefreshTrigger.asStateFlow()

    fun triggerGlobalRefresh() {
        _globalRefreshTrigger.value = System.currentTimeMillis()
        refreshPlanetaryHours()
    }

    // --- Planetary Hours ---
    // Device GPS location, when the user grants it. Takes priority
    // over the birth-chart city; Bandar Deylam is the fallback.
    fun setDeviceLocation(latitude: Double, longitude: Double) {
        _deviceLocation.value = latitude to longitude
        _locationLabel.value = ""
        _locationLabel.value = ""
        repository.saveLastLocation(latitude, longitude, "")
        refreshPlanetaryHours()
    }

    /** Manual location (offline): a preset city or typed coordinates. */
    fun setManualLocation(latitude: Double, longitude: Double, label: String) {
        _deviceLocation.value = latitude to longitude
        _locationLabel.value = label
        repository.saveLastLocation(latitude, longitude, label)
        refreshPlanetaryHours()
    }

    fun refreshPlanetaryHours() {
        val gps = _deviceLocation.value
        val city = _selectedCity.value
        _planetaryHours.value = when {
            gps != null -> AbjadEngine.calculatePlanetaryHours(
                Calendar.getInstance(), gps.first, gps.second,
                // A manually picked Iranian city keeps Tehran time even
                // if the device clock/timezone is somewhere else.
                timezoneOffsetHours = if (_locationLabel.value.isNotEmpty()) 3.5 else null
            )
            city != null -> AbjadEngine.calculatePlanetaryHours(
                Calendar.getInstance(), city.latitude, city.longitude
            )
            else -> AbjadEngine.calculatePlanetaryHours(Calendar.getInstance())
        }
    }

    // --- History Actions ---
    fun loadHistory() {
        _historyItems.value = repository.loadHistory()
    }

    fun deleteHistoryItem(id: String) {
        repository.deleteHistoryItem(id)
        loadHistory()
    }

    fun clearAllHistory() {
        saveJobs.values.forEach { it.cancel() }
        saveJobs.clear()
        repository.clearHistory()
        loadHistory()
    }
}
