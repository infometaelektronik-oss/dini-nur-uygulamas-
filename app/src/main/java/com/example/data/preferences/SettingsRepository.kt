package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nur_settings")

enum class ThemeMode(val labelTr: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu")
}

enum class CalculationMethod(val labelTr: String, val fajrAngle: Double, val ishaAngle: Double) {
    DIYANET("Diyanet İşleri Başkanlığı", 18.0, 17.0),
    MWL("Dünya İslam Birliği (MWL)", 18.0, 17.0),
    UMM_AL_QURA("Ümmü'l-Kura (Mekke)", 18.5, 17.0)
}

enum class AsrMethod(val labelTr: String, val shadowFactor: Int) {
    HANAFI("Hanefi", 2),
    SHAFII("Şafii / Standart", 1)
}

enum class EzanSoundChoice(val labelTr: String) {
    DIYANET_MAKAM("Klasik Ezan Sesi"),
    MEKKI("Mekke Makamı"),
    MEDINE("Medine Makamı"),
    KISA_UYARI("Kısa Manevi Uyarı"),
    SESSIZ("Yalnızca Bildirim (Sessiz)")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSizeScale: Float = 1.0f,
    val useGpsLocation: Boolean = true,
    val selectedCityId: Int = 34, // İstanbul default
    val gpsLat: Double? = null,
    val gpsLon: Double? = null,
    val gpsCityName: String? = null,
    val gpsAccuracyMeters: Float? = null,
    val gpsUpdatedAt: Long = 0L,
    val calculationMethod: CalculationMethod = CalculationMethod.DIYANET,
    val asrMethod: AsrMethod = AsrMethod.HANAFI,
    val kuslukStartOffsetMin: Int = 45,
    val kuslukEndBeforeDhuhrMin: Int = 45,
    val evvabinOffsetAfterMaghribMin: Int = 15,
    val enabledPrayerNotifications: Set<String> = setOf("IMSAK", "GUNES", "OGLE", "IKINDI", "AKSAM", "YATSI"),
    val prayerLeadMinutes: Int = 0,
    val ezanSoundChoice: EzanSoundChoice = EzanSoundChoice.DIYANET_MAKAM,
    val nafileNotifyKuslukStart: Boolean = false,
    val nafileNotifyKuslukEnd30: Boolean = false,
    val nafileNotifyEvvabin: Boolean = false,
    val nafileNotifyTeheccud: Boolean = false,
    val hatimReminderEnabled: Boolean = false,
    val hatimReminderHour: Int = 20,
    val hatimReminderMinute: Int = 0,
    val sahurReminderEnabled: Boolean = false,
    val iftarReminderEnabled: Boolean = false,
    val nafileFastingReminderEnabled: Boolean = false,
    val morningEveningZikirEnabled: Boolean = false,
    val religiousDaysReminderEnabled: Boolean = true,
    val autoSilentEnabled: Boolean = false,
    val autoSilentDurationMin: Int = 20,
    val autoSilentVakits: Set<String> = setOf("OGLE", "IKINDI", "AKSAM", "YATSI"),
    val qiblaSoundEnabled: Boolean = true,
    val qiblaVibrationEnabled: Boolean = true,
    val zikirVibrationEnabled: Boolean = true,
    val zikirPresetIndex: Int = 0,
    val zikirCurrentCount: Int = 0,
    val zikirTargetCount: Int = 33,
    val zikirTotalCount: Long = 0L,
    val lastReadSurahId: Int = 1,
    val lastReadAyahNumber: Int = 1,
    val lastAudioSurahId: Int = 1,
    val lastAudioAyahNumber: Int = 1,
    val ramadanKazaDebtCount: Int = 0,
    val quranShowArabic: Boolean = true,
    val quranShowReading: Boolean = true,
    val quranShowMeal: Boolean = true,
    val ramadanJuzManualStartEpochDay: Long? = null,
    val ramadanJuzReminderEnabled: Boolean = false,
    val ramadanJuzReminderHour: Int = 21,
    val ramadanJuzReminderMinute: Int = 0,
    val ramadanJuzCompletedHatimPlanId: Long? = null
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CITY_ID = intPreferencesKey("selected_city_id")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LON = doublePreferencesKey("gps_lon")
        val GPS_CITY = stringPreferencesKey("gps_city")
        val GPS_ACC = floatPreferencesKey("gps_acc")
        val GPS_TIME = longPreferencesKey("gps_time")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val KUSLUK_START = intPreferencesKey("kusluk_start")
        val KUSLUK_END = intPreferencesKey("kusluk_end")
        val EVVABIN_OFFSET = intPreferencesKey("evvabin_offset")
        val PRAYER_NOTIFY_SET = stringSetPreferencesKey("prayer_notify_set")
        val PRAYER_LEAD_MIN = intPreferencesKey("prayer_lead_min")
        val EZAN_SOUND = stringPreferencesKey("ezan_sound")
        val NAF_KUSLUK_START = booleanPreferencesKey("naf_kusluk_start")
        val NAF_KUSLUK_END = booleanPreferencesKey("naf_kusluk_end")
        val NAF_EVVABIN = booleanPreferencesKey("naf_evvabin")
        val NAF_TEHECCUD = booleanPreferencesKey("naf_teheccud")
        val HATIM_REMINDER = booleanPreferencesKey("hatim_reminder")
        val HATIM_HOUR = intPreferencesKey("hatim_hour")
        val HATIM_MIN = intPreferencesKey("hatim_min")
        val SAHUR_REMINDER = booleanPreferencesKey("sahur_reminder")
        val IFTAR_REMINDER = booleanPreferencesKey("iftar_reminder")
        val NAF_FASTING_REMINDER = booleanPreferencesKey("naf_fasting_reminder")
        val MORNING_EVENING_ZIKIR = booleanPreferencesKey("morning_evening_zikir")
        val RELIGIOUS_DAYS_REMINDER = booleanPreferencesKey("religious_days_reminder")
        val AUTO_SILENT_ENABLED = booleanPreferencesKey("auto_silent_enabled")
        val AUTO_SILENT_DURATION = intPreferencesKey("auto_silent_duration")
        val AUTO_SILENT_VAKITS = stringSetPreferencesKey("auto_silent_vakits")
        val QIBLA_SOUND = booleanPreferencesKey("qibla_sound")
        val QIBLA_VIBRATION = booleanPreferencesKey("qibla_vibration")
        val ZIKIR_VIBRATION = booleanPreferencesKey("zikir_vibration")
        val ZIKIR_PRESET = intPreferencesKey("zikir_preset")
        val ZIKIR_COUNT = intPreferencesKey("zikir_count")
        val ZIKIR_TARGET = intPreferencesKey("zikir_target")
        val ZIKIR_TOTAL = longPreferencesKey("zikir_total")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_AUDIO_SURAH = intPreferencesKey("last_audio_surah")
        val LAST_AUDIO_AYAH = intPreferencesKey("last_audio_ayah")
        val RAMADAN_KAZA_DEBT = intPreferencesKey("ramadan_kaza_debt")
        val QURAN_SHOW_ARABIC = booleanPreferencesKey("quran_show_arabic")
        val QURAN_SHOW_READING = booleanPreferencesKey("quran_show_reading")
        val QURAN_SHOW_MEAL = booleanPreferencesKey("quran_show_meal")
        val RAMADAN_JUZ_MANUAL_START = longPreferencesKey("ramadan_juz_manual_start")
        val RAMADAN_JUZ_REMINDER = booleanPreferencesKey("ramadan_juz_reminder")
        val RAMADAN_JUZ_HOUR = intPreferencesKey("ramadan_juz_hour")
        val RAMADAN_JUZ_MIN = intPreferencesKey("ramadan_juz_min")
        val RAMADAN_JUZ_HATIM_ID = longPreferencesKey("ramadan_juz_hatim_id")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            fontSizeScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            useGpsLocation = prefs[Keys.USE_GPS] ?: true,
            selectedCityId = prefs[Keys.CITY_ID] ?: 34,
            gpsLat = prefs[Keys.GPS_LAT],
            gpsLon = prefs[Keys.GPS_LON],
            gpsCityName = prefs[Keys.GPS_CITY],
            gpsAccuracyMeters = prefs[Keys.GPS_ACC],
            gpsUpdatedAt = prefs[Keys.GPS_TIME] ?: 0L,
            calculationMethod = prefs[Keys.CALC_METHOD]?.let { runCatching { CalculationMethod.valueOf(it) }.getOrNull() } ?: CalculationMethod.DIYANET,
            asrMethod = prefs[Keys.ASR_METHOD]?.let { runCatching { AsrMethod.valueOf(it) }.getOrNull() } ?: AsrMethod.HANAFI,
            kuslukStartOffsetMin = prefs[Keys.KUSLUK_START] ?: 45,
            kuslukEndBeforeDhuhrMin = prefs[Keys.KUSLUK_END] ?: 45,
            evvabinOffsetAfterMaghribMin = prefs[Keys.EVVABIN_OFFSET] ?: 15,
            enabledPrayerNotifications = prefs[Keys.PRAYER_NOTIFY_SET] ?: setOf("IMSAK", "GUNES", "OGLE", "IKINDI", "AKSAM", "YATSI"),
            prayerLeadMinutes = prefs[Keys.PRAYER_LEAD_MIN] ?: 0,
            ezanSoundChoice = prefs[Keys.EZAN_SOUND]?.let { runCatching { EzanSoundChoice.valueOf(it) }.getOrNull() } ?: EzanSoundChoice.DIYANET_MAKAM,
            nafileNotifyKuslukStart = prefs[Keys.NAF_KUSLUK_START] ?: false,
            nafileNotifyKuslukEnd30 = prefs[Keys.NAF_KUSLUK_END] ?: false,
            nafileNotifyEvvabin = prefs[Keys.NAF_EVVABIN] ?: false,
            nafileNotifyTeheccud = prefs[Keys.NAF_TEHECCUD] ?: false,
            hatimReminderEnabled = prefs[Keys.HATIM_REMINDER] ?: false,
            hatimReminderHour = prefs[Keys.HATIM_HOUR] ?: 20,
            hatimReminderMinute = prefs[Keys.HATIM_MIN] ?: 0,
            sahurReminderEnabled = prefs[Keys.SAHUR_REMINDER] ?: false,
            iftarReminderEnabled = prefs[Keys.IFTAR_REMINDER] ?: false,
            nafileFastingReminderEnabled = prefs[Keys.NAF_FASTING_REMINDER] ?: false,
            morningEveningZikirEnabled = prefs[Keys.MORNING_EVENING_ZIKIR] ?: false,
            religiousDaysReminderEnabled = prefs[Keys.RELIGIOUS_DAYS_REMINDER] ?: true,
            autoSilentEnabled = prefs[Keys.AUTO_SILENT_ENABLED] ?: false,
            autoSilentDurationMin = prefs[Keys.AUTO_SILENT_DURATION] ?: 20,
            autoSilentVakits = prefs[Keys.AUTO_SILENT_VAKITS] ?: setOf("OGLE", "IKINDI", "AKSAM", "YATSI"),
            qiblaSoundEnabled = prefs[Keys.QIBLA_SOUND] ?: true,
            qiblaVibrationEnabled = prefs[Keys.QIBLA_VIBRATION] ?: true,
            zikirVibrationEnabled = prefs[Keys.ZIKIR_VIBRATION] ?: true,
            zikirPresetIndex = prefs[Keys.ZIKIR_PRESET] ?: 0,
            zikirCurrentCount = prefs[Keys.ZIKIR_COUNT] ?: 0,
            zikirTargetCount = prefs[Keys.ZIKIR_TARGET] ?: 33,
            zikirTotalCount = prefs[Keys.ZIKIR_TOTAL] ?: 0L,
            lastReadSurahId = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyahNumber = prefs[Keys.LAST_READ_AYAH] ?: 1,
            lastAudioSurahId = prefs[Keys.LAST_AUDIO_SURAH] ?: 1,
            lastAudioAyahNumber = prefs[Keys.LAST_AUDIO_AYAH] ?: 1,
            ramadanKazaDebtCount = prefs[Keys.RAMADAN_KAZA_DEBT] ?: 0,
            quranShowArabic = prefs[Keys.QURAN_SHOW_ARABIC] ?: true,
            quranShowReading = prefs[Keys.QURAN_SHOW_READING] ?: true,
            quranShowMeal = prefs[Keys.QURAN_SHOW_MEAL] ?: true,
            ramadanJuzManualStartEpochDay = prefs[Keys.RAMADAN_JUZ_MANUAL_START],
            ramadanJuzReminderEnabled = prefs[Keys.RAMADAN_JUZ_REMINDER] ?: false,
            ramadanJuzReminderHour = prefs[Keys.RAMADAN_JUZ_HOUR] ?: 21,
            ramadanJuzReminderMinute = prefs[Keys.RAMADAN_JUZ_MIN] ?: 0,
            ramadanJuzCompletedHatimPlanId = prefs[Keys.RAMADAN_JUZ_HATIM_ID]
        )
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.6f) }
    }

    suspend fun setCitySelection(cityId: Int, useGps: Boolean = false) {
        context.dataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_GPS] = useGps
        }
    }

    suspend fun setUseGps(useGps: Boolean) {
        context.dataStore.edit { it[Keys.USE_GPS] = useGps }
    }

    suspend fun updateGpsLocation(lat: Double, lon: Double, cityName: String?, accuracy: Float?) {
        context.dataStore.edit {
            it[Keys.GPS_LAT] = lat
            it[Keys.GPS_LON] = lon
            if (cityName != null) it[Keys.GPS_CITY] = cityName
            if (accuracy != null) it[Keys.GPS_ACC] = accuracy
            it[Keys.GPS_TIME] = System.currentTimeMillis()
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun updateAsrMethod(method: AsrMethod) {
        context.dataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun updateNafileOffsets(kuslukStart: Int, kuslukEnd: Int, evvabinOffset: Int) {
        context.dataStore.edit {
            it[Keys.KUSLUK_START] = kuslukStart.coerceIn(15, 90)
            it[Keys.KUSLUK_END] = kuslukEnd.coerceIn(15, 90)
            it[Keys.EVVABIN_OFFSET] = evvabinOffset.coerceIn(5, 45)
        }
    }

    suspend fun togglePrayerNotification(vakitKey: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PRAYER_NOTIFY_SET]?.toMutableSet()
                ?: mutableSetOf("IMSAK", "GUNES", "OGLE", "IKINDI", "AKSAM", "YATSI")
            if (enabled) current.add(vakitKey) else current.remove(vakitKey)
            prefs[Keys.PRAYER_NOTIFY_SET] = current
        }
    }

    suspend fun updatePrayerLeadMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRAYER_LEAD_MIN] = minutes.coerceIn(0, 60) }
    }

    suspend fun updateEzanSound(choice: EzanSoundChoice) {
        context.dataStore.edit { it[Keys.EZAN_SOUND] = choice.name }
    }

    suspend fun updateNafileNotifications(
        kuslukStart: Boolean? = null,
        kuslukEnd30: Boolean? = null,
        evvabin: Boolean? = null,
        teheccud: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            kuslukStart?.let { prefs[Keys.NAF_KUSLUK_START] = it }
            kuslukEnd30?.let { prefs[Keys.NAF_KUSLUK_END] = it }
            evvabin?.let { prefs[Keys.NAF_EVVABIN] = it }
            teheccud?.let { prefs[Keys.NAF_TEHECCUD] = it }
        }
    }

    suspend fun updateHatimReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HATIM_REMINDER] = enabled
            hour?.let { prefs[Keys.HATIM_HOUR] = it }
            minute?.let { prefs[Keys.HATIM_MIN] = it }
        }
    }

    suspend fun updateFastingReminders(
        sahur: Boolean? = null,
        iftar: Boolean? = null,
        nafileFasting: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            sahur?.let { prefs[Keys.SAHUR_REMINDER] = it }
            iftar?.let { prefs[Keys.IFTAR_REMINDER] = it }
            nafileFasting?.let { prefs[Keys.NAF_FASTING_REMINDER] = it }
        }
    }

    suspend fun updateMorningEveningZikir(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MORNING_EVENING_ZIKIR] = enabled }
    }

    suspend fun updateReligiousDaysReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RELIGIOUS_DAYS_REMINDER] = enabled }
    }

    suspend fun updateAutoSilent(
        enabled: Boolean? = null,
        durationMin: Int? = null,
        toggleVakit: Pair<String, Boolean>? = null
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.AUTO_SILENT_ENABLED] = it }
            durationMin?.let { prefs[Keys.AUTO_SILENT_DURATION] = it.coerceIn(5, 60) }
            toggleVakit?.let { (key, on) ->
                val current = prefs[Keys.AUTO_SILENT_VAKITS]?.toMutableSet()
                    ?: mutableSetOf("OGLE", "IKINDI", "AKSAM", "YATSI")
                if (on) current.add(key) else current.remove(key)
                prefs[Keys.AUTO_SILENT_VAKITS] = current
            }
        }
    }

    suspend fun updateQiblaAudio(soundEnabled: Boolean? = null, vibrationEnabled: Boolean? = null) {
        context.dataStore.edit { prefs ->
            soundEnabled?.let { prefs[Keys.QIBLA_SOUND] = it }
            vibrationEnabled?.let { prefs[Keys.QIBLA_VIBRATION] = it }
        }
    }

    suspend fun updateZikirState(
        vibration: Boolean? = null,
        presetIndex: Int? = null,
        currentCount: Int? = null,
        targetCount: Int? = null,
        totalCount: Long? = null
    ) {
        context.dataStore.edit { prefs ->
            vibration?.let { prefs[Keys.ZIKIR_VIBRATION] = it }
            presetIndex?.let { prefs[Keys.ZIKIR_PRESET] = it }
            currentCount?.let { prefs[Keys.ZIKIR_COUNT] = it }
            targetCount?.let { prefs[Keys.ZIKIR_TARGET] = it }
            totalCount?.let { prefs[Keys.ZIKIR_TOTAL] = it }
        }
    }

    suspend fun updateLastRead(surahId: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahId
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun updateLastAudio(surahId: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_AUDIO_SURAH] = surahId
            it[Keys.LAST_AUDIO_AYAH] = ayahNumber
        }
    }

    suspend fun updateRamadanKazaDebt(count: Int) {
        context.dataStore.edit { it[Keys.RAMADAN_KAZA_DEBT] = count.coerceAtLeast(0) }
    }

    suspend fun updateQuranDisplayOptions(
        showArabic: Boolean? = null,
        showReading: Boolean? = null,
        showMeal: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            showArabic?.let { prefs[Keys.QURAN_SHOW_ARABIC] = it }
            showReading?.let { prefs[Keys.QURAN_SHOW_READING] = it }
            showMeal?.let { prefs[Keys.QURAN_SHOW_MEAL] = it }
        }
    }

    suspend fun updateRamadanJuzManualStart(epochDay: Long?) {
        context.dataStore.edit { prefs ->
            if (epochDay == null) prefs.remove(Keys.RAMADAN_JUZ_MANUAL_START)
            else prefs[Keys.RAMADAN_JUZ_MANUAL_START] = epochDay
        }
    }

    suspend fun updateRamadanJuzReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RAMADAN_JUZ_REMINDER] = enabled
            hour?.let { prefs[Keys.RAMADAN_JUZ_HOUR] = it.coerceIn(0, 23) }
            minute?.let { prefs[Keys.RAMADAN_JUZ_MIN] = it.coerceIn(0, 59) }
        }
    }

    suspend fun updateRamadanJuzCompletedHatimPlanId(planId: Long?) {
        context.dataStore.edit { prefs ->
            if (planId == null) prefs.remove(Keys.RAMADAN_JUZ_HATIM_ID)
            else prefs[Keys.RAMADAN_JUZ_HATIM_ID] = planId
        }
    }
}
