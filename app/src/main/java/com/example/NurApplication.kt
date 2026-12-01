package com.example

import android.app.Application
import com.example.audio.AudioPlayerManager
import com.example.data.backup.BackupManager
import com.example.data.content.QuranRepository
import com.example.data.local.NurDatabase
import com.example.data.preferences.SettingsRepository
import com.example.location.LocationAndMosqueRepository
import com.example.notifications.NotificationConstants
import com.example.notifications.NotificationScheduler
import com.example.sensors.QiblaSensorManager
import org.osmdroid.config.Configuration
import java.io.File

class NurApplication : Application() {
    lateinit var database: NurDatabase
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var quranRepository: QuranRepository
        private set
    lateinit var audioPlayerManager: AudioPlayerManager
        private set
    lateinit var locationMosqueRepository: LocationAndMosqueRepository
        private set
    lateinit var qiblaSensorManager: QiblaSensorManager
        private set
    lateinit var backupManager: BackupManager
        private set
    lateinit var notificationScheduler: NotificationScheduler
        private set

    override fun onCreate() {
        super.onCreate()
        // Configure osmdroid to store tiles strictly in private cacheDir (no storage permissions needed)
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
        }

        NotificationConstants.createChannels(this)

        database = NurDatabase.getInstance(this)
        settingsRepository = SettingsRepository(this)
        quranRepository = QuranRepository(this)
        audioPlayerManager = AudioPlayerManager(this)
        locationMosqueRepository = LocationAndMosqueRepository(this, database.nurDao(), settingsRepository)
        qiblaSensorManager = QiblaSensorManager(this)
        backupManager = BackupManager(this, database.nurDao(), settingsRepository)
        notificationScheduler = NotificationScheduler(this)
    }
}
