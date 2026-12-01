package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.preferences.EzanSoundChoice
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.UserSettings
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerTimeCalculator
import com.example.domain.TurkeyCities
import com.example.domain.VakitType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationConstants {
    const val CHANNEL_PRAYER = "nur_prayer_channel"
    const val CHANNEL_REMINDER = "nur_reminder_channel"
    const val ACTION_PRAYER = "com.example.nur.ACTION_PRAYER"
    const val ACTION_SILENT_START = "com.example.nur.ACTION_SILENT_START"
    const val ACTION_SILENT_RESTORE = "com.example.nur.ACTION_SILENT_RESTORE"
    const val ACTION_NAFILE = "com.example.nur.ACTION_NAFILE"
    const val ACTION_HATIM = "com.example.nur.ACTION_HATIM"
    const val ACTION_SAHUR = "com.example.nur.ACTION_SAHUR"
    const val ACTION_IFTAR = "com.example.nur.ACTION_IFTAR"
    const val ACTION_NAFILE_FAST = "com.example.nur.ACTION_NAFILE_FAST"
    const val ACTION_ZIKIR_MORNING = "com.example.nur.ACTION_ZIKIR_MORNING"
    const val ACTION_ZIKIR_EVENING = "com.example.nur.ACTION_ZIKIR_EVENING"
    const val ACTION_RELIGIOUS_DAY = "com.example.nur.ACTION_RELIGIOUS_DAY"
    const val ACTION_RAMADAN_JUZ = "com.example.nur.ACTION_RAMADAN_JUZ"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_SOUND_CHOICE = "extra_sound_choice"
    const val EXTRA_SILENT_MINUTES = "extra_silent_minutes"

    private const val PREF_NAME = "nur_dnd_restore_prefs"
    private const val KEY_PREV_FILTER = "prev_interruption_filter"

    fun savePrevInterruptionFilter(context: Context, filter: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_PREV_FILTER, filter).apply()
    }

    fun getPrevInterruptionFilter(context: Context): Int {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_PREV_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
    }

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            "Namaz Vakitleri ve Ezan",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Namaz vakti ve ezan bildirimleri"
            setSound(
                alarmUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDER,
            "İbadet Hatırlatıcıları",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Hatim, oruç, nafile namaz, zikir ve dini gün hatırlatmaları"
        }

        nm.createNotificationChannel(prayerChannel)
        nm.createNotificationChannel(reminderChannel)
    }
}

class NotificationScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExact(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true
    }

    suspend fun rescheduleAll(settings: UserSettings) {
        NotificationConstants.createChannels(context)
        val (lat, lon, cityName, tzId) = resolveCoordinates(settings)
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()

        // Schedule prayer, nafile, sahur/iftar, and auto-silent for today & tomorrow
        for (dayOffset in 0..1) {
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            val times = PrayerTimeCalculator.calculateForCalendar(
                cal = dayCal,
                lat = lat,
                lon = lon,
                timeZoneId = tzId,
                cityName = cityName,
                method = settings.calculationMethod,
                asrMethod = settings.asrMethod,
                kuslukStartOffsetMin = settings.kuslukStartOffsetMin,
                kuslukEndBeforeDhuhrMin = settings.kuslukEndBeforeDhuhrMin,
                evvabinOffsetAfterMaghribMin = settings.evvabinOffsetAfterMaghribMin
            )

            VakitType.entries.forEachIndexed { idx, vakit ->
                val vakitTime = times.get(vakit)
                val reqCode = 1000 + dayOffset * 20 + idx
                if (settings.enabledPrayerNotifications.contains(vakit.key)) {
                    val triggerAt = vakitTime - settings.prayerLeadMinutes * 60_000L
                    if (triggerAt > now) {
                        val title = if (settings.prayerLeadMinutes > 0) {
                            "${vakit.labelTr} vaktine ${settings.prayerLeadMinutes} dk kaldı"
                        } else {
                            "${vakit.labelTr} Vakti Girdi"
                        }
                        val body = "$cityName için ${vakit.labelTr} vakti"
                        scheduleExact(
                            reqCode = reqCode,
                            triggerAtMillis = triggerAt,
                            action = NotificationConstants.ACTION_PRAYER,
                            title = title,
                            body = body,
                            soundChoice = settings.ezanSoundChoice.name
                        )
                    }
                } else {
                    cancelAlarm(reqCode, NotificationConstants.ACTION_PRAYER)
                }

                // Auto-Silent mode at exact prayer time
                val silentReqCode = 2000 + dayOffset * 20 + idx
                if (settings.autoSilentEnabled && settings.autoSilentVakits.contains(vakit.key) && vakitTime > now) {
                    scheduleExact(
                        reqCode = silentReqCode,
                        triggerAtMillis = vakitTime,
                        action = NotificationConstants.ACTION_SILENT_START,
                        title = "${vakit.labelTr} Sessiz Mod",
                        body = "Namaz süresince (${settings.autoSilentDurationMin} dk) sessiz moda geçildi.",
                        silentMinutes = settings.autoSilentDurationMin
                    )
                } else {
                    cancelAlarm(silentReqCode, NotificationConstants.ACTION_SILENT_START)
                }
            }

            // Nafile notifications
            scheduleIfEnabled(
                enabled = settings.nafileNotifyKuslukStart,
                triggerAt = times.kuslukStartMillis,
                now = now,
                reqCode = 3000 + dayOffset * 10 + 1,
                action = NotificationConstants.ACTION_NAFILE,
                title = "Kuşluk (Duhâ) Vakti Başladı",
                body = "Güneşin yükselmesiyle kuşluk namazı vakti girdi."
            )
            scheduleIfEnabled(
                enabled = settings.nafileNotifyKuslukEnd30,
                triggerAt = times.kuslukEndMillis - 30 * 60_000L,
                now = now,
                reqCode = 3000 + dayOffset * 10 + 2,
                action = NotificationConstants.ACTION_NAFILE,
                title = "Kuşluk Vakti Bitiyor",
                body = "Kuşluk namazı vaktinin bitmesine 30 dakika kaldı."
            )
            scheduleIfEnabled(
                enabled = settings.nafileNotifyEvvabin,
                triggerAt = times.evvabinStartMillis,
                now = now,
                reqCode = 3000 + dayOffset * 10 + 3,
                action = NotificationConstants.ACTION_NAFILE,
                title = "Evvâbîn Namazı Vakti",
                body = "Akşam namazı sonrası evvâbîn vakti girdi."
            )
            scheduleIfEnabled(
                enabled = settings.nafileNotifyTeheccud,
                triggerAt = times.teheccudEndMillis - 75 * 60_000L,
                now = now,
                reqCode = 3000 + dayOffset * 10 + 4,
                action = NotificationConstants.ACTION_NAFILE,
                title = "Teheccüd Vakti",
                body = "İmsak vaktinden önce gece namazı ve seher vakti."
            )

            // Sahur & İftar
            scheduleIfEnabled(
                enabled = settings.sahurReminderEnabled,
                triggerAt = times.get(VakitType.IMSAK) - 35 * 60_000L,
                now = now,
                reqCode = 4000 + dayOffset * 10 + 1,
                action = NotificationConstants.ACTION_SAHUR,
                title = "Sahur Hatırlatması",
                body = "İmsak vaktine 35 dakika kaldı."
            )
            scheduleIfEnabled(
                enabled = settings.iftarReminderEnabled,
                triggerAt = times.get(VakitType.AKSAM),
                now = now,
                reqCode = 4000 + dayOffset * 10 + 2,
                action = NotificationConstants.ACTION_IFTAR,
                title = "İftar Vakti",
                body = "$cityName için akşam ezanı vakti, hayırlı iftarlar."
            )

            // Nafile Fasting (Monday/Thursday or Ayyam al-Bid)
            val hijri = HijriCalendarEngine.gregorianToHijri(
                dayCal.get(Calendar.YEAR),
                dayCal.get(Calendar.MONTH) + 1,
                dayCal.get(Calendar.DAY_OF_MONTH)
            )
            val isNafileFastDay = HijriCalendarEngine.isMondayOrThursday(dayCal) || HijriCalendarEngine.isAyyamAlBid(hijri)
            val fastRemindAt = (dayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -1)
                set(Calendar.HOUR_OF_DAY, 21)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
            scheduleIfEnabled(
                enabled = settings.nafileFastingReminderEnabled && isNafileFastDay,
                triggerAt = fastRemindAt,
                now = now,
                reqCode = 4500 + dayOffset,
                action = NotificationConstants.ACTION_NAFILE_FAST,
                title = "Yarın Nafile Oruç Günü",
                body = if (HijriCalendarEngine.isAyyamAlBid(hijri)) "Yarın Eyyâm-ı Bîz orucu günüdür." else "Yarın Pazartesi/Perşembe sünnet orucu günüdür."
            )
        }

        // Daily Hatim Reminder
        val hatimCal = nextOccurrenceOf(settings.hatimReminderHour, settings.hatimReminderMinute)
        scheduleIfEnabled(
            enabled = settings.hatimReminderEnabled,
            triggerAt = hatimCal.timeInMillis,
            now = now,
            reqCode = 5001,
            action = NotificationConstants.ACTION_HATIM,
            title = "Günlük Hatim Okuma Vakti",
            body = "Bugünkü Kur'an-ı Kerim okuma hedefinizi tamamlamayı unutmayın."
        )

        // Daily Ramadan Juz Reminder
        val ramadanJuzCal = nextOccurrenceOf(settings.ramadanJuzReminderHour, settings.ramadanJuzReminderMinute)
        val ramadanStart = HijriCalendarEngine.currentRamadanWindow()?.startEpochDay ?: settings.ramadanJuzManualStartEpochDay
        val todayEpoch = HijriCalendarEngine.calendarToLocalEpochDay(Calendar.getInstance())
        val todayJuzNum = if (ramadanStart != null) {
            val d = (todayEpoch - ramadanStart).toInt() + 1
            if (d in 1..30) d else null
        } else null
        val juzBody = if (todayJuzNum != null) {
            "Bugünün cüzü: $todayJuzNum. Cüz. Okumanızı tamamlamayı unutmayın."
        } else {
            "Bugünkü cüz okumanızı tamamlamayı unutmayın."
        }
        scheduleIfEnabled(
            enabled = settings.ramadanJuzReminderEnabled,
            triggerAt = ramadanJuzCal.timeInMillis,
            now = now,
            reqCode = 5002,
            action = NotificationConstants.ACTION_RAMADAN_JUZ,
            title = "Ramazan Cüz Takvimi Hatırlatması",
            body = juzBody
        )

        // Morning & Evening Zikir
        scheduleIfEnabled(
            enabled = settings.morningEveningZikirEnabled,
            triggerAt = nextOccurrenceOf(8, 0).timeInMillis,
            now = now,
            reqCode = 6001,
            action = NotificationConstants.ACTION_ZIKIR_MORNING,
            title = "Sabah Zikirleri",
            body = "Güne sabah dua ve zikirleriyle bereket katın."
        )
        scheduleIfEnabled(
            enabled = settings.morningEveningZikirEnabled,
            triggerAt = nextOccurrenceOf(19, 30).timeInMillis,
            now = now,
            reqCode = 6002,
            action = NotificationConstants.ACTION_ZIKIR_EVENING,
            title = "Akşam Zikirleri",
            body = "Akşam zikirlerinizi ve tesbihatınızı okuyabilirsiniz."
        )

        // Upcoming Religious Day (1 day before at 09:00)
        val nextRel = HijriCalendarEngine.nextReligiousDay()
        if (settings.religiousDaysReminderEnabled && nextRel != null) {
            val (relDay, _) = nextRel
            val remindCal = relDay.toCalendar().apply {
                add(Calendar.DAY_OF_YEAR, -1)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            }
            if (remindCal.timeInMillis > now) {
                scheduleExact(
                    reqCode = 7001,
                    triggerAtMillis = remindCal.timeInMillis,
                    action = NotificationConstants.ACTION_RELIGIOUS_DAY,
                    title = "Yarın ${relDay.title}",
                    body = "${relDay.hijriLabel} — ${relDay.description}"
                )
            }
        }
    }

    private fun nextOccurrenceOf(hour: Int, minute: Int): Calendar {
        val now = Calendar.getInstance()
        return (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    private fun scheduleIfEnabled(
        enabled: Boolean,
        triggerAt: Long,
        now: Long,
        reqCode: Int,
        action: String,
        title: String,
        body: String
    ) {
        if (enabled && triggerAt > now) {
            scheduleExact(reqCode, triggerAt, action, title, body)
        } else {
            cancelAlarm(reqCode, action)
        }
    }

    private fun scheduleExact(
        reqCode: Int,
        triggerAtMillis: Long,
        action: String,
        title: String,
        body: String,
        soundChoice: String = EzanSoundChoice.DIYANET_MAKAM.name,
        silentMinutes: Int = 20
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            this.action = action
            putExtra(NotificationConstants.EXTRA_TITLE, title)
            putExtra(NotificationConstants.EXTRA_BODY, body)
            putExtra(NotificationConstants.EXTRA_NOTIF_ID, reqCode)
            putExtra(NotificationConstants.EXTRA_SOUND_CHOICE, soundChoice)
            putExtra(NotificationConstants.EXTRA_SILENT_MINUTES, silentMinutes)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            if (canScheduleExact()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    private fun cancelAlarm(reqCode: Int, action: String) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply { this.action = action }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
        }
    }

    private data class ResolvedLoc(val lat: Double, val lon: Double, val city: String, val tz: String)

    private fun resolveCoordinates(settings: UserSettings): ResolvedLoc {
        val city = TurkeyCities.findById(settings.selectedCityId)
        return if (settings.useGpsLocation && settings.gpsLat != null && settings.gpsLon != null) {
            ResolvedLoc(
                lat = settings.gpsLat,
                lon = settings.gpsLon,
                city = settings.gpsCityName ?: city.name,
                tz = java.util.TimeZone.getDefault().id
            )
        } else {
            ResolvedLoc(city.lat, city.lon, city.name, city.timeZoneId)
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationConstants.createChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            NotificationConstants.ACTION_SILENT_START -> {
                if (nm.isNotificationPolicyAccessGranted) {
                    val prev = nm.currentInterruptionFilter
                    NotificationConstants.savePrevInterruptionFilter(context, prev)
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)

                    val durationMin = intent.getIntExtra(NotificationConstants.EXTRA_SILENT_MINUTES, 20)
                    val restoreAt = System.currentTimeMillis() + durationMin * 60_000L
                    val restoreIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = NotificationConstants.ACTION_SILENT_RESTORE
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        9999,
                        restoreIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, restoreAt, pi)
                    } else {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, restoreAt, pi)
                    }
                }
                showNotification(
                    context,
                    nm,
                    NotificationConstants.CHANNEL_REMINDER,
                    intent.getIntExtra(NotificationConstants.EXTRA_NOTIF_ID, 2001),
                    intent.getStringExtra(NotificationConstants.EXTRA_TITLE) ?: "Sessiz Mod",
                    intent.getStringExtra(NotificationConstants.EXTRA_BODY) ?: "Namaz süresince sessize alındı."
                )
            }
            NotificationConstants.ACTION_SILENT_RESTORE -> {
                if (nm.isNotificationPolicyAccessGranted) {
                    val prev = NotificationConstants.getPrevInterruptionFilter(context)
                    nm.setInterruptionFilter(prev)
                }
            }
            else -> {
                val isPrayer = intent.action == NotificationConstants.ACTION_PRAYER
                val channel = if (isPrayer) NotificationConstants.CHANNEL_PRAYER else NotificationConstants.CHANNEL_REMINDER
                val soundChoice = intent.getStringExtra(NotificationConstants.EXTRA_SOUND_CHOICE)
                val silent = soundChoice == EzanSoundChoice.SESSIZ.name
                showNotification(
                    context = context,
                    nm = nm,
                    channelId = channel,
                    notifId = intent.getIntExtra(NotificationConstants.EXTRA_NOTIF_ID, 1001),
                    title = intent.getStringExtra(NotificationConstants.EXTRA_TITLE) ?: "Nur",
                    body = intent.getStringExtra(NotificationConstants.EXTRA_BODY) ?: "",
                    silent = silent
                )
            }
        }
    }

    private fun showNotification(
        context: Context,
        nm: NotificationManager,
        channelId: String,
        notifId: Int,
        title: String,
        body: String,
        silent: Boolean = false
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_nur)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSilent(silent)

        nm.notify(notifId, builder.build())
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val settings = SettingsRepository(context.applicationContext).settingsFlow.first()
                NotificationScheduler(context.applicationContext).rescheduleAll(settings)
            }
            pendingResult.finish()
        }
    }
}
