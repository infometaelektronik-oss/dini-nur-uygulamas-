package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NurApplication
import com.example.data.content.JuzStartInfo
import com.example.data.local.NafileLogEntity
import com.example.data.local.RamadanJuzDayEntity
import com.example.data.preferences.AsrMethod
import com.example.data.preferences.CalculationMethod
import com.example.data.preferences.EzanSoundChoice
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserSettings
import com.example.domain.DailyPrayerTimes
import com.example.domain.HijriCalendarEngine
import com.example.domain.HijriDate
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ReligiousDay
import com.example.domain.TurkeyCities
import com.example.domain.VakitType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class NextVakitInfo(
    val vakit: VakitType,
    val targetMillis: Long,
    val remainingMillis: Long
)

data class ResolvedLocation(
    val lat: Double,
    val lon: Double,
    val cityName: String,
    val timeZoneId: String,
    val isGps: Boolean,
    val isStaleOrLowAccuracy: Boolean,
    val accuracyMeters: Float?
)

data class RamadanTodaySummary(
    val isAutoRamadan: Boolean = false,
    val hasActivePlan: Boolean = false,
    val startEpochDay: Long? = null,
    val currentDayNumber: Int = 1,
    val currentJuzNumber: Int = 1,
    val isTodayDone: Boolean = false,
    val completedCount: Int = 0,
    val isAllCompleted: Boolean = false,
    val currentJuzStart: JuzStartInfo? = null
)

data class MainUiState(
    val settings: UserSettings = UserSettings(),
    val location: ResolvedLocation = ResolvedLocation(41.0082, 28.9784, "İstanbul", "Europe/Istanbul", false, false, null),
    val todayTimes: DailyPrayerTimes? = null,
    val tomorrowTimes: DailyPrayerTimes? = null,
    val nextVakit: NextVakitInfo? = null,
    val hijriDate: HijriDate = HijriDate(1, 1, 1448),
    val nextReligiousDay: Pair<ReligiousDay, Int>? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val nafileLogsLast7Days: List<NafileLogEntity> = emptyList(),
    val ramadanToday: RamadanTodaySummary = RamadanTodaySummary(),
    val statusMessage: String? = null
)

class NurMainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NurApplication
    private val settingsRepo = app.settingsRepository
    private val dao = app.database.nurDao()
    private val locationRepo = app.locationMosqueRepository
    private val backupManager = app.backupManager
    private val scheduler = app.notificationScheduler

    val audioPlayer = app.audioPlayerManager

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _juzStarts = MutableStateFlow<List<JuzStartInfo>>(emptyList())

    private val todayEpochDay: Long
        get() = Calendar.getInstance().let { cal ->
            (cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)) / TimeUnit.DAYS.toMillis(1)
        }

    private data class CoreInputs(
        val settings: UserSettings,
        val now: Long,
        val nafileLogs: List<NafileLogEntity>,
        val ramadanDays: List<RamadanJuzDayEntity>,
        val juzStarts: List<JuzStartInfo>,
        val statusMsg: String?
    )

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepo.settingsFlow,
        _nowMillis,
        dao.observeNafileLogsSince(todayEpochDay - 6),
        dao.observeRamadanJuzDays(),
        _juzStarts
    ) { settings, now, nafileLogs, ramadanDays, juzStarts ->
        CoreInputs(settings, now, nafileLogs, ramadanDays, juzStarts, null)
    }.combine(_statusMessage) { inputs, msg ->
        val settings = inputs.settings
        val now = inputs.now
        val nafileLogs = inputs.nafileLogs
        val resolved = resolveLocation(settings, now)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(resolved.timeZoneId)).apply {
            timeInMillis = now
        }
        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

        val todayTimes = PrayerTimeCalculator.calculateForCalendar(
            cal = cal,
            lat = resolved.lat,
            lon = resolved.lon,
            timeZoneId = resolved.timeZoneId,
            cityName = resolved.cityName,
            method = settings.calculationMethod,
            asrMethod = settings.asrMethod,
            kuslukStartOffsetMin = settings.kuslukStartOffsetMin,
            kuslukEndBeforeDhuhrMin = settings.kuslukEndBeforeDhuhrMin,
            evvabinOffsetAfterMaghribMin = settings.evvabinOffsetAfterMaghribMin
        )
        val tomorrowTimes = PrayerTimeCalculator.calculateForCalendar(
            cal = tomorrowCal,
            lat = resolved.lat,
            lon = resolved.lon,
            timeZoneId = resolved.timeZoneId,
            cityName = resolved.cityName,
            method = settings.calculationMethod,
            asrMethod = settings.asrMethod,
            kuslukStartOffsetMin = settings.kuslukStartOffsetMin,
            kuslukEndBeforeDhuhrMin = settings.kuslukEndBeforeDhuhrMin,
            evvabinOffsetAfterMaghribMin = settings.evvabinOffsetAfterMaghribMin
        )

        val nextVakit = computeNextVakit(now, todayTimes, tomorrowTimes)
        val hijri = HijriCalendarEngine.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val nextRel = HijriCalendarEngine.nextReligiousDay(cal)
        val ramadanSummary = buildRamadanTodaySummary(cal, settings, inputs.ramadanDays, inputs.juzStarts)

        MainUiState(
            settings = settings,
            location = resolved,
            todayTimes = todayTimes,
            tomorrowTimes = tomorrowTimes,
            nextVakit = nextVakit,
            hijriDate = hijri,
            nextReligiousDay = nextRel,
            nowMillis = now,
            nafileLogsLast7Days = nafileLogs,
            ramadanToday = ramadanSummary,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())

    init {
        viewModelScope.launch {
            _juzStarts.value = app.quranRepository.getAllJuzStarts()
        }
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            settingsRepo.settingsFlow.collect { settings ->
                scheduler.rescheduleAll(settings)
            }
        }
    }

    private fun buildRamadanTodaySummary(
        cal: Calendar,
        settings: UserSettings,
        ramadanDays: List<RamadanJuzDayEntity>,
        juzStarts: List<JuzStartInfo>
    ): RamadanTodaySummary {
        val autoWindow = HijriCalendarEngine.currentRamadanWindow(cal)
        val manualStart = settings.ramadanJuzManualStartEpochDay
        val localTodayEpoch = HijriCalendarEngine.calendarToLocalEpochDay(cal)

        val effectiveStart = autoWindow?.startEpochDay ?: manualStart
        val hasActivePlan = effectiveStart != null
        val completedCount = ramadanDays.count { it.isDone }
        val isAllCompleted = completedCount == 30

        val currentDay = when {
            autoWindow != null -> autoWindow.dayOfRamadan
            manualStart != null -> ((localTodayEpoch - manualStart).toInt() + 1).coerceIn(1, 30)
            else -> ramadanDays.firstOrNull { !it.isDone }?.dayNumber ?: 1
        }
        val isTodayDone = ramadanDays.firstOrNull { it.dayNumber == currentDay }?.isDone ?: false
        val juzStart = juzStarts.firstOrNull { it.juzNumber == currentDay }

        return RamadanTodaySummary(
            isAutoRamadan = autoWindow != null,
            hasActivePlan = hasActivePlan,
            startEpochDay = effectiveStart,
            currentDayNumber = currentDay,
            currentJuzNumber = currentDay,
            isTodayDone = isTodayDone,
            completedCount = completedCount,
            isAllCompleted = isAllCompleted,
            currentJuzStart = juzStart
        )
    }

    private fun resolveLocation(settings: UserSettings, now: Long): ResolvedLocation {
        val fallbackCity = TurkeyCities.findById(settings.selectedCityId)
        val hasGps = settings.useGpsLocation && settings.gpsLat != null && settings.gpsLon != null
        return if (hasGps) {
            val ageMs = now - settings.gpsUpdatedAt
            val staleOrLow = ageMs > TimeUnit.HOURS.toMillis(3) ||
                (settings.gpsAccuracyMeters != null && settings.gpsAccuracyMeters > 200f)
            ResolvedLocation(
                lat = settings.gpsLat!!,
                lon = settings.gpsLon!!,
                cityName = settings.gpsCityName ?: fallbackCity.name,
                timeZoneId = TimeZone.getDefault().id,
                isGps = true,
                isStaleOrLowAccuracy = staleOrLow,
                accuracyMeters = settings.gpsAccuracyMeters
            )
        } else {
            ResolvedLocation(
                lat = fallbackCity.lat,
                lon = fallbackCity.lon,
                cityName = fallbackCity.name,
                timeZoneId = fallbackCity.timeZoneId,
                isGps = false,
                isStaleOrLowAccuracy = false,
                accuracyMeters = null
            )
        }
    }

    private fun computeNextVakit(now: Long, today: DailyPrayerTimes, tomorrow: DailyPrayerTimes): NextVakitInfo {
        for (v in VakitType.entries) {
            val t = today.get(v)
            if (t > now) {
                return NextVakitInfo(v, t, t - now)
            }
        }
        val tmrImsak = tomorrow.get(VakitType.IMSAK)
        return NextVakitInfo(VakitType.IMSAK, tmrImsak, (tmrImsak - now).coerceAtLeast(0L))
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val res = locationRepo.refreshGpsLocation()
            res.onSuccess {
                settingsRepo.setUseGps(true)
                _statusMessage.value = "Konum güncellendi."
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Konum alınamadı, şehir seçimi kullanabilirsiniz."
            }
        }
    }

    fun selectCity(cityId: Int) {
        viewModelScope.launch {
            settingsRepo.setCitySelection(cityId, useGps = false)
            val city = TurkeyCities.findById(cityId)
            _statusMessage.value = "${city.name} seçildi."
        }
    }

    fun setUseGps(useGps: Boolean) {
        viewModelScope.launch {
            settingsRepo.setUseGps(useGps)
            if (useGps) refreshLocation()
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepo.updateThemeMode(mode) }
    fun setFontScale(scale: Float) = viewModelScope.launch { settingsRepo.updateFontScale(scale) }
    fun setCalculationMethod(method: CalculationMethod) = viewModelScope.launch { settingsRepo.updateCalculationMethod(method) }
    fun setAsrMethod(method: AsrMethod) = viewModelScope.launch { settingsRepo.updateAsrMethod(method) }

    fun updateNafileOffsets(kuslukStart: Int, kuslukEnd: Int, evvabinOffset: Int) = viewModelScope.launch {
        settingsRepo.updateNafileOffsets(kuslukStart, kuslukEnd, evvabinOffset)
    }

    fun togglePrayerNotify(vakitKey: String, enabled: Boolean) = viewModelScope.launch {
        settingsRepo.togglePrayerNotification(vakitKey, enabled)
    }

    fun setPrayerLeadMinutes(min: Int) = viewModelScope.launch {
        settingsRepo.updatePrayerLeadMinutes(min)
    }

    fun setEzanSound(choice: EzanSoundChoice) = viewModelScope.launch {
        settingsRepo.updateEzanSound(choice)
        if (choice != EzanSoundChoice.SESSIZ) {
            audioPlayer.playShortChime(
                freqHz = when (choice) {
                    EzanSoundChoice.DIYANET_MAKAM -> 587.3
                    EzanSoundChoice.MEKKI -> 659.25
                    EzanSoundChoice.MEDINE -> 523.25
                    EzanSoundChoice.KISA_UYARI -> 784.0
                    EzanSoundChoice.SESSIZ -> 0.0
                },
                durationMs = 260
            )
        }
    }

    fun updateNafileNotify(
        kuslukStart: Boolean? = null,
        kuslukEnd30: Boolean? = null,
        evvabin: Boolean? = null,
        teheccud: Boolean? = null
    ) = viewModelScope.launch {
        settingsRepo.updateNafileNotifications(kuslukStart, kuslukEnd30, evvabin, teheccud)
    }

    fun updateHatimReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) = viewModelScope.launch {
        settingsRepo.updateHatimReminder(enabled, hour, minute)
    }

    fun updateRamadanJuzReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) = viewModelScope.launch {
        settingsRepo.updateRamadanJuzReminder(enabled, hour, minute)
    }

    fun updateFastingReminders(sahur: Boolean? = null, iftar: Boolean? = null, nafile: Boolean? = null) = viewModelScope.launch {
        settingsRepo.updateFastingReminders(sahur, iftar, nafile)
    }

    fun updateMorningEveningZikir(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.updateMorningEveningZikir(enabled)
    }

    fun updateReligiousDaysReminder(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.updateReligiousDaysReminder(enabled)
    }

    fun updateAutoSilent(enabled: Boolean? = null, durationMin: Int? = null, toggleVakit: Pair<String, Boolean>? = null) =
        viewModelScope.launch {
            settingsRepo.updateAutoSilent(enabled, durationMin, toggleVakit)
        }

    fun updateQiblaAudio(sound: Boolean? = null, vibration: Boolean? = null) = viewModelScope.launch {
        settingsRepo.updateQiblaAudio(sound, vibration)
    }

    fun toggleNafileLog(epochDay: Long, nafileType: String, currentlyCompleted: Boolean) = viewModelScope.launch {
        if (currentlyCompleted) {
            dao.deleteNafileLog(epochDay, nafileType)
        } else {
            dao.upsertNafileLog(NafileLogEntity(epochDay = epochDay, nafileType = nafileType, completed = true))
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.exportToUri(uri)
                .onSuccess { _statusMessage.value = it }
                .onFailure { _statusMessage.value = "Dışa aktarma hatası: ${it.message}" }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.importFromUri(uri)
                .onSuccess { _statusMessage.value = it }
                .onFailure { _statusMessage.value = "İçe aktarma hatası: ${it.message}" }
        }
    }
}
