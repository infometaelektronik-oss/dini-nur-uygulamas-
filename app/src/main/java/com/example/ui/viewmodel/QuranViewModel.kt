package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NurApplication
import com.example.data.content.JuzStartInfo
import com.example.data.content.QuranSearchHit
import com.example.data.content.SurahInfo
import com.example.data.local.QuranBookmarkEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuranNavigationTarget(
    val surahId: Int,
    val ayahNumber: Int,
    val juzNumber: Int? = null,
    val nonce: Long = System.nanoTime()
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NurApplication
    private val quranRepo = app.quranRepository
    private val dao = app.database.nurDao()
    private val settingsRepo = app.settingsRepository
    val audioPlayer = app.audioPlayerManager

    private val _surahs = MutableStateFlow<List<SurahInfo>>(emptyList())
    val surahs: StateFlow<List<SurahInfo>> = _surahs.asStateFlow()

    private val _juzStarts = MutableStateFlow<List<JuzStartInfo>>(emptyList())
    val juzStarts: StateFlow<List<JuzStartInfo>> = _juzStarts.asStateFlow()

    private val _pendingNavigation = MutableStateFlow<QuranNavigationTarget?>(null)
    val pendingNavigation: StateFlow<QuranNavigationTarget?> = _pendingNavigation.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _verseHits = MutableStateFlow<List<QuranSearchHit>>(emptyList())
    val verseHits: StateFlow<List<QuranSearchHit>> = _verseHits.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val downloadProgress: StateFlow<Pair<Int, Int>?> = _downloadProgress.asStateFlow()

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.preferences.UserSettings())

    init {
        viewModelScope.launch {
            _surahs.value = quranRepo.getAllSurahs()
            _juzStarts.value = quranRepo.getAllJuzStarts()
            _isLoading.value = false
        }
    }

    fun openAtJuz(juzNumber: Int) {
        viewModelScope.launch {
            val start = quranRepo.getJuzStart(juzNumber)
            _pendingNavigation.value = QuranNavigationTarget(
                surahId = start.surahId,
                ayahNumber = start.ayahNumber,
                juzNumber = start.juzNumber
            )
        }
    }

    fun openAtSurahAyah(surahId: Int, ayahNumber: Int = 1) {
        _pendingNavigation.value = QuranNavigationTarget(
            surahId = surahId,
            ayahNumber = ayahNumber,
            juzNumber = null
        )
    }

    fun clearPendingNavigation() {
        _pendingNavigation.value = null
    }

    fun setQuranDisplayOptions(
        showArabic: Boolean? = null,
        showReading: Boolean? = null,
        showMeal: Boolean? = null
    ) {
        viewModelScope.launch {
            settingsRepo.updateQuranDisplayOptions(showArabic, showReading, showMeal)
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _verseHits.value = if (query.trim().length >= 3) {
                quranRepo.searchVerses(query)
            } else {
                emptyList()
            }
        }
    }

    fun markLastRead(surahId: Int, ayahNumber: Int) {
        viewModelScope.launch {
            settingsRepo.updateLastRead(surahId, ayahNumber)
        }
    }

    fun toggleBookmark(surah: SurahInfo, ayahNumber: Int, existingBookmarks: List<QuranBookmarkEntity>) {
        viewModelScope.launch {
            val exists = existingBookmarks.any { it.surahId == surah.id && it.ayahNumber == ayahNumber }
            if (exists) {
                dao.deleteBookmark(surah.id, ayahNumber)
            } else {
                dao.upsertBookmark(
                    QuranBookmarkEntity(
                        surahId = surah.id,
                        ayahNumber = ayahNumber,
                        surahNameTr = surah.nameTr
                    )
                )
            }
        }
    }

    fun playAyah(surah: SurahInfo, ayahNumber: Int) {
        audioPlayer.playQuranAyah(
            surahId = surah.id,
            ayahNumber = ayahNumber,
            totalAyahs = surah.ayahCount,
            continuousFromHere = true,
            onPositionChanged = { sId, aNum ->
                viewModelScope.launch { settingsRepo.updateLastAudio(sId, aNum) }
            }
        )
    }

    fun downloadSurahOffline(surah: SurahInfo) {
        if (_downloadProgress.value != null) return
        viewModelScope.launch {
            _downloadProgress.value = 0 to surah.ayahCount
            audioPlayer.downloadSurahForOffline(surah.id, surah.ayahCount) { current, total ->
                _downloadProgress.value = current to total
            }
            _downloadProgress.value = null
        }
    }
}
