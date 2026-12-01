package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NurDao {
    // Kaza Namazı
    @Query("SELECT * FROM kaza_namaz ORDER BY orderIndex ASC")
    fun observeKazaNamaz(): Flow<List<KazaNamazEntity>>

    @Query("SELECT * FROM kaza_namaz ORDER BY orderIndex ASC")
    suspend fun getKazaNamazOnce(): List<KazaNamazEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKazaList(items: List<KazaNamazEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKaza(item: KazaNamazEntity)

    @Query("SELECT * FROM kaza_history ORDER BY timestamp DESC LIMIT 100")
    fun observeKazaHistory(): Flow<List<KazaHistoryEntity>>

    @Query("SELECT * FROM kaza_history ORDER BY timestamp DESC")
    suspend fun getAllKazaHistoryOnce(): List<KazaHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKazaHistory(entry: KazaHistoryEntity)

    // Hatim Takibi
    @Query("SELECT * FROM hatim_plans ORDER BY id DESC")
    fun observeHatimPlans(): Flow<List<HatimPlanEntity>>

    @Query("SELECT * FROM hatim_plans ORDER BY id DESC")
    suspend fun getHatimPlansOnce(): List<HatimPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHatimPlan(plan: HatimPlanEntity): Long

    @Query("UPDATE hatim_plans SET isActive = 0 WHERE isActive = 1")
    suspend fun deactivateActiveHatims()

    @Query("SELECT * FROM hatim_days WHERE planId = :planId ORDER BY dayNumber ASC")
    fun observeHatimDays(planId: Long): Flow<List<HatimDayEntity>>

    @Query("SELECT * FROM hatim_days ORDER BY planId ASC, dayNumber ASC")
    suspend fun getAllHatimDaysOnce(): List<HatimDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHatimDays(days: List<HatimDayEntity>)

    @Query("UPDATE hatim_days SET isDone = :isDone, doneAt = :doneAt WHERE id = :dayId")
    suspend fun updateHatimDayDone(dayId: Long, isDone: Boolean, doneAt: Long?)

    @Query("SELECT COUNT(*) FROM hatim_days WHERE planId = :planId AND isDone = 0")
    suspend fun countRemainingHatimDays(planId: Long): Int

    @Query("UPDATE hatim_plans SET isCompleted = :completed, isActive = :active, completedAt = :completedAt WHERE id = :planId")
    suspend fun updateHatimCompletion(planId: Long, completed: Boolean, active: Boolean, completedAt: Long?)

    // Aile Hatim Sofrası
    @Query("SELECT * FROM family_hatim_juz ORDER BY juzNumber ASC")
    fun observeFamilyHatim(): Flow<List<FamilyHatimJuzEntity>>

    @Query("SELECT * FROM family_hatim_juz ORDER BY juzNumber ASC")
    suspend fun getFamilyHatimOnce(): List<FamilyHatimJuzEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyJuzList(items: List<FamilyHatimJuzEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyJuz(item: FamilyHatimJuzEntity)

    // Oruç & Ramazan
    @Query("SELECT * FROM fasting_logs ORDER BY epochDay DESC")
    fun observeFastingLogs(): Flow<List<FastingLogEntity>>

    @Query("SELECT * FROM fasting_logs ORDER BY epochDay DESC")
    suspend fun getFastingLogsOnce(): List<FastingLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFastingLog(log: FastingLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFastingLogs(logs: List<FastingLogEntity>)

    @Query("DELETE FROM fasting_logs WHERE epochDay = :epochDay")
    suspend fun deleteFastingByDay(epochDay: Long)

    // Zikirmatik
    @Query("SELECT * FROM zikir_history ORDER BY timestamp DESC LIMIT 100")
    fun observeZikirHistory(): Flow<List<ZikirHistoryEntity>>

    @Query("SELECT * FROM zikir_history ORDER BY timestamp DESC")
    suspend fun getZikirHistoryOnce(): List<ZikirHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikirHistory(item: ZikirHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikirHistoryList(items: List<ZikirHistoryEntity>)

    @Query("DELETE FROM zikir_history")
    suspend fun clearZikirHistory()

    // Nafile Namazlar
    @Query("SELECT * FROM nafile_logs WHERE epochDay >= :fromEpochDay ORDER BY epochDay DESC")
    fun observeNafileLogsSince(fromEpochDay: Long): Flow<List<NafileLogEntity>>

    @Query("SELECT * FROM nafile_logs ORDER BY epochDay DESC")
    suspend fun getAllNafileLogsOnce(): List<NafileLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNafileLog(log: NafileLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNafileLogs(logs: List<NafileLogEntity>)

    @Query("DELETE FROM nafile_logs WHERE epochDay = :epochDay AND nafileType = :nafileType")
    suspend fun deleteNafileLog(epochDay: Long, nafileType: String)

    // Kuran Yer İmleri
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    suspend fun getBookmarksOnce(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: QuranBookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(items: List<QuranBookmarkEntity>)

    @Query("DELETE FROM quran_bookmarks WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahId: Int, ayahNumber: Int)

    // Favori Dua & Hadis
    @Query("SELECT * FROM favorite_contents ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteContentEntity>>

    @Query("SELECT * FROM favorite_contents ORDER BY createdAt DESC")
    suspend fun getFavoritesOnce(): List<FavoriteContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteContentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(items: List<FavoriteContentEntity>)

    @Query("DELETE FROM favorite_contents WHERE contentType = :type AND contentId = :contentId")
    suspend fun deleteFavorite(type: String, contentId: String)

    // Ezber Durumu
    @Query("SELECT * FROM memorized_items")
    fun observeMemorizedItems(): Flow<List<MemorizedItemEntity>>

    @Query("SELECT * FROM memorized_items")
    suspend fun getMemorizedOnce(): List<MemorizedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemorizedItem(item: MemorizedItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemorizedItems(items: List<MemorizedItemEntity>)

    // Yakındaki Camiler Önbelleği
    @Query("SELECT * FROM cached_mosques ORDER BY distanceMeters ASC")
    fun observeCachedMosques(): Flow<List<CachedMosqueEntity>>

    @Query("DELETE FROM cached_mosques")
    suspend fun clearCachedMosques()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedMosques(mosques: List<CachedMosqueEntity>)

    @Transaction
    suspend fun replaceCachedMosques(mosques: List<CachedMosqueEntity>) {
        clearCachedMosques()
        insertCachedMosques(mosques)
    }

    // Backup clear helpers
    @Query("DELETE FROM kaza_namaz")
    suspend fun clearKazaNamaz()

    @Query("DELETE FROM kaza_history")
    suspend fun clearKazaHistory()

    @Query("DELETE FROM hatim_plans")
    suspend fun clearHatimPlans()

    @Query("DELETE FROM hatim_days")
    suspend fun clearHatimDays()

    @Query("DELETE FROM family_hatim_juz")
    suspend fun clearFamilyHatim()

    @Query("DELETE FROM fasting_logs")
    suspend fun clearFastingLogs()

    @Query("DELETE FROM nafile_logs")
    suspend fun clearNafileLogs()

    @Query("DELETE FROM quran_bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM favorite_contents")
    suspend fun clearFavorites()

    @Query("DELETE FROM memorized_items")
    suspend fun clearMemorized()

    @Transaction
    suspend fun insertKazaHistoryList(items: List<KazaHistoryEntity>) {
        items.forEach { insertKazaHistory(it) }
    }

    // Ramazan Cüz Takvimi (30 Günde 30 Cüz)
    @Query("SELECT * FROM ramadan_juz_days ORDER BY dayNumber ASC")
    fun observeRamadanJuzDays(): Flow<List<RamadanJuzDayEntity>>

    @Query("SELECT * FROM ramadan_juz_days ORDER BY dayNumber ASC")
    suspend fun getRamadanJuzDaysOnce(): List<RamadanJuzDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRamadanJuzDays(items: List<RamadanJuzDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRamadanJuzDay(item: RamadanJuzDayEntity)

    @Query("UPDATE ramadan_juz_days SET isDone = :isDone, doneAt = :doneAt WHERE dayNumber = :dayNumber")
    suspend fun updateRamadanJuzDone(dayNumber: Int, isDone: Boolean, doneAt: Long?)

    @Query("DELETE FROM ramadan_juz_days")
    suspend fun clearRamadanJuzDays()
}
