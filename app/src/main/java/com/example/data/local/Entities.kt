package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "kaza_namaz")
data class KazaNamazEntity(
    @PrimaryKey val vakitKey: String,
    val labelTr: String,
    val remainingCount: Int,
    val completedCount: Int,
    val orderIndex: Int
)

@Serializable
@Entity(tableName = "kaza_history")
data class KazaHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vakitKey: String,
    val delta: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "hatim_plans")
data class HatimPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val totalDays: Int,
    val startEpochDay: Long,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Serializable
@Entity(
    tableName = "hatim_days",
    indices = [Index(value = ["planId", "dayNumber"], unique = true)]
)
data class HatimDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayNumber: Int,
    val startPage: Int,
    val endPage: Int,
    val startJuz: Int,
    val endJuz: Int,
    val isDone: Boolean = false,
    val doneAt: Long? = null
)

@Serializable
@Entity(tableName = "family_hatim_juz")
data class FamilyHatimJuzEntity(
    @PrimaryKey val juzNumber: Int,
    val assigneeName: String = "",
    val status: String = "BEKLIYOR", // BEKLIYOR, OKUNUYOR, OKUNDU
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "fasting_logs",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class FastingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val type: String, // RAMAZAN_TUTULAN, KAZA_BORC, KAZA_ODENEN, NAFILE
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "zikir_history")
data class ZikirHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetCount: Int,
    val completedCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "nafile_logs",
    indices = [Index(value = ["epochDay", "nafileType"], unique = true)]
)
data class NafileLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val nafileType: String, // KUSLUK, EVVABIN, TEHECCUD
    val completed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "quran_bookmarks",
    indices = [Index(value = ["surahId", "ayahNumber"], unique = true)]
)
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameTr: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "favorite_contents",
    indices = [Index(value = ["contentType", "contentId"], unique = true)]
)
data class FavoriteContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contentType: String, // DUA, HADIS
    val contentId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "memorized_items")
data class MemorizedItemEntity(
    @PrimaryKey val itemKey: String,
    val memorized: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_mosques")
data class CachedMosqueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val distanceMeters: Double,
    val address: String = "",
    val fetchedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "ramadan_juz_days")
data class RamadanJuzDayEntity(
    @PrimaryKey val dayNumber: Int,
    val isDone: Boolean = false,
    val doneAt: Long? = null
)
