package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.data.local.FamilyHatimJuzEntity
import com.example.data.local.FastingLogEntity
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.HatimDayEntity
import com.example.data.local.HatimPlanEntity
import com.example.data.local.KazaHistoryEntity
import com.example.data.local.KazaNamazEntity
import com.example.data.local.MemorizedItemEntity
import com.example.data.local.NafileLogEntity
import com.example.data.local.NurDao
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.RamadanJuzDayEntity
import com.example.data.local.ZikirHistoryEntity
import com.example.data.preferences.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class NurBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val kazaNamaz: List<KazaNamazEntity> = emptyList(),
    val kazaHistory: List<KazaHistoryEntity> = emptyList(),
    val hatimPlans: List<HatimPlanEntity> = emptyList(),
    val hatimDays: List<HatimDayEntity> = emptyList(),
    val familyHatim: List<FamilyHatimJuzEntity> = emptyList(),
    val fastingLogs: List<FastingLogEntity> = emptyList(),
    val zikirHistory: List<ZikirHistoryEntity> = emptyList(),
    val zikirTotalCount: Long = 0L,
    val ramadanKazaDebtCount: Int = 0,
    val nafileLogs: List<NafileLogEntity> = emptyList(),
    val bookmarks: List<QuranBookmarkEntity> = emptyList(),
    val favorites: List<FavoriteContentEntity> = emptyList(),
    val memorized: List<MemorizedItemEntity> = emptyList(),
    val ramadanJuzDays: List<RamadanJuzDayEntity> = emptyList()
)

class BackupManager(
    private val context: Context,
    private val dao: NurDao,
    private val settingsRepo: SettingsRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val settings = settingsRepo.settingsFlow.first()
            val payload = NurBackupPayload(
                kazaNamaz = dao.getKazaNamazOnce(),
                kazaHistory = dao.getAllKazaHistoryOnce(),
                hatimPlans = dao.getHatimPlansOnce(),
                hatimDays = dao.getAllHatimDaysOnce(),
                familyHatim = dao.getFamilyHatimOnce(),
                fastingLogs = dao.getFastingLogsOnce(),
                zikirHistory = dao.getZikirHistoryOnce(),
                zikirTotalCount = settings.zikirTotalCount,
                ramadanKazaDebtCount = settings.ramadanKazaDebtCount,
                nafileLogs = dao.getAllNafileLogsOnce(),
                bookmarks = dao.getBookmarksOnce(),
                favorites = dao.getFavoritesOnce(),
                memorized = dao.getMemorizedOnce(),
                ramadanJuzDays = dao.getRamadanJuzDaysOnce()
            )
            val content = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            } ?: error("Dosya yazma akışı açılamadı.")
            "Yedek başarıyla dışa aktarıldı."
        }
    }

    suspend fun importFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Dosya okunamadı.")
            val payload = json.decodeFromString<NurBackupPayload>(raw)

            if (payload.kazaNamaz.isNotEmpty()) {
                dao.clearKazaNamaz()
                dao.upsertKazaList(payload.kazaNamaz)
            }
            if (payload.kazaHistory.isNotEmpty()) {
                dao.clearKazaHistory()
                dao.insertKazaHistoryList(payload.kazaHistory)
            }
            if (payload.hatimPlans.isNotEmpty()) {
                dao.clearHatimPlans()
                dao.clearHatimDays()
                payload.hatimPlans.forEach { dao.insertHatimPlan(it) }
                if (payload.hatimDays.isNotEmpty()) dao.insertHatimDays(payload.hatimDays)
            }
            if (payload.familyHatim.isNotEmpty()) {
                dao.clearFamilyHatim()
                dao.upsertFamilyJuzList(payload.familyHatim)
            }
            if (payload.fastingLogs.isNotEmpty()) {
                dao.clearFastingLogs()
                dao.insertFastingLogs(payload.fastingLogs)
            }
            if (payload.zikirHistory.isNotEmpty()) {
                dao.clearZikirHistory()
                dao.insertZikirHistoryList(payload.zikirHistory)
            }
            if (payload.nafileLogs.isNotEmpty()) {
                dao.clearNafileLogs()
                dao.insertNafileLogs(payload.nafileLogs)
            }
            if (payload.bookmarks.isNotEmpty()) {
                dao.clearBookmarks()
                dao.insertBookmarks(payload.bookmarks)
            }
            if (payload.favorites.isNotEmpty()) {
                dao.clearFavorites()
                dao.insertFavorites(payload.favorites)
            }
            if (payload.memorized.isNotEmpty()) {
                dao.clearMemorized()
                dao.insertMemorizedItems(payload.memorized)
            }
            if (payload.ramadanJuzDays.isNotEmpty()) {
                dao.clearRamadanJuzDays()
                dao.upsertRamadanJuzDays(payload.ramadanJuzDays)
            }

            settingsRepo.updateZikirState(totalCount = payload.zikirTotalCount)
            settingsRepo.updateRamadanKazaDebt(payload.ramadanKazaDebtCount)
            "Yedek başarıyla geri yüklendi."
        }
    }
}
