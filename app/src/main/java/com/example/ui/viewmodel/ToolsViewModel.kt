package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NurApplication
import com.example.data.local.CachedMosqueEntity
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.MemorizedItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ToolsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NurApplication
    private val dao = app.database.nurDao()
    private val mosqueRepo = app.locationMosqueRepository
    val qiblaSensor = app.qiblaSensorManager
    val audioPlayer = app.audioPlayerManager

    val favorites: StateFlow<List<FavoriteContentEntity>> = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memorizedEsmaKeys: StateFlow<Set<String>> = dao.observeMemorizedItems()
        .map { list -> list.filter { it.memorized && it.itemKey.startsWith("esma_") }.map { it.itemKey }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val mosques: StateFlow<List<CachedMosqueEntity>> = mosqueRepo.cachedMosques
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _mosquesLoading = MutableStateFlow(false)
    val mosquesLoading: StateFlow<Boolean> = _mosquesLoading.asStateFlow()

    private val _mosqueError = MutableStateFlow<String?>(null)
    val mosqueError: StateFlow<String?> = _mosqueError.asStateFlow()

    fun toggleFavorite(contentType: String, contentId: String, currentFavs: List<FavoriteContentEntity>) {
        viewModelScope.launch {
            val exists = currentFavs.any { it.contentType == contentType && it.contentId == contentId }
            if (exists) {
                dao.deleteFavorite(contentType, contentId)
            } else {
                dao.upsertFavorite(FavoriteContentEntity(contentType = contentType, contentId = contentId))
            }
        }
    }

    fun toggleMemorizedEsma(number: Int, currentSet: Set<String>) {
        val key = "esma_$number"
        viewModelScope.launch {
            dao.upsertMemorizedItem(MemorizedItemEntity(itemKey = key, memorized = !currentSet.contains(key)))
        }
    }

    fun loadNearbyMosques(lat: Double, lon: Double) {
        viewModelScope.launch {
            _mosquesLoading.value = true
            _mosqueError.value = null
            mosqueRepo.fetchNearbyMosques(lat, lon)
                .onSuccess { list ->
                    if (list.isEmpty()) {
                        _mosqueError.value = "5 km çevrede kayıtlı cami bulunamadı."
                    }
                }
                .onFailure {
                    _mosqueError.value = "Çevrimdışı veya ağ hatası: son kayıtlı liste gösteriliyor."
                }
            _mosquesLoading.value = false
        }
    }
}
