package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.content.SurahInfo
import com.example.ui.components.ArabicText
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.QuranViewModel
import java.util.Locale

@Composable
fun QuranScreen(
    quranViewModel: QuranViewModel,
    mainViewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    val surahs by quranViewModel.surahs.collectAsStateWithLifecycle()
    val isLoading by quranViewModel.isLoading.collectAsStateWithLifecycle()
    val searchQuery by quranViewModel.searchQuery.collectAsStateWithLifecycle()
    val verseHits by quranViewModel.verseHits.collectAsStateWithLifecycle()
    val bookmarks by quranViewModel.bookmarks.collectAsStateWithLifecycle()
    val settings by quranViewModel.settings.collectAsStateWithLifecycle()
    val audioState by quranViewModel.audioPlayer.state.collectAsStateWithLifecycle()
    val downloadProgress by quranViewModel.downloadProgress.collectAsStateWithLifecycle()
    val pendingNav by quranViewModel.pendingNavigation.collectAsStateWithLifecycle()

    var selectedSurahId by remember { mutableStateOf<Int?>(null) }
    var targetAyahScroll by remember { mutableIntStateOf(1) }
    var navNonce by remember { mutableIntStateOf(0) }
    var activeJuzLabel by remember { mutableStateOf<Int?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Sureler, 1: Yer İmleri

    LaunchedEffect(pendingNav, surahs) {
        val nav = pendingNav ?: return@LaunchedEffect
        if (surahs.isNotEmpty()) {
            selectedSurahId = nav.surahId
            targetAyahScroll = nav.ayahNumber
            activeJuzLabel = nav.juzNumber
            navNonce++
            quranViewModel.clearPendingNavigation()
        }
    }

    val selectedSurah = remember(selectedSurahId, surahs) {
        surahs.firstOrNull { it.id == selectedSurahId }
    }

    if (selectedSurah != null) {
        BackHandler {
            selectedSurahId = null
            activeJuzLabel = null
        }
        SurahDetailView(
            surah = selectedSurah,
            initialAyah = targetAyahScroll,
            scrollNonce = navNonce,
            juzHighlightLabel = activeJuzLabel,
            fontScale = settings.fontSizeScale,
            showArabic = settings.quranShowArabic,
            showReading = settings.quranShowReading,
            showMeal = settings.quranShowMeal,
            bookmarks = bookmarks,
            audioState = audioState,
            downloadProgress = downloadProgress,
            isOfflineCached = remember(selectedSurah.id, audioState.isOfflineCached, downloadProgress) {
                quranViewModel.audioPlayer.isSurahCached(selectedSurah.id, selectedSurah.ayahCount)
            },
            onBack = {
                selectedSurahId = null
                activeJuzLabel = null
            },
            onAdjustFont = { delta -> mainViewModel.setFontScale(settings.fontSizeScale + delta) },
            onToggleDisplay = { ar, ro, tr -> quranViewModel.setQuranDisplayOptions(ar, ro, tr) },
            onAyahVisible = { ayahNum -> quranViewModel.markLastRead(selectedSurah.id, ayahNum) },
            onToggleBookmark = { ayahNum -> quranViewModel.toggleBookmark(selectedSurah, ayahNum, bookmarks) },
            onPlayAyah = { ayahNum -> quranViewModel.playAyah(selectedSurah, ayahNum) },
            onPauseResume = { quranViewModel.audioPlayer.pauseOrResume() },
            onStopAudio = { quranViewModel.audioPlayer.stopAll() },
            onDownloadSurah = { quranViewModel.downloadSurahOffline(selectedSurah) },
            modifier = modifier
        )
        return
    }

    val filteredSurahs = remember(surahs, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale("tr", "TR"))
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.nameTr.lowercase(Locale("tr", "TR")).contains(q) ||
                it.id.toString() == q ||
                it.nameAr.contains(searchQuery.trim())
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Resume Last Read & Audio
                    item {
                        val lastReadSurah = surahs.firstOrNull { it.id == settings.lastReadSurahId }
                        val lastAudioSurah = surahs.firstOrNull { it.id == settings.lastAudioSurahId }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (lastReadSurah != null) {
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            targetAyahScroll = settings.lastReadAyahNumber
                                            activeJuzLabel = null
                                            navNonce++
                                            selectedSurahId = lastReadSurah.id
                                        }
                                        .testTag("quran_resume_read"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Kaldığın Yerden Oku", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = "${lastReadSurah.nameTr} • ${settings.lastReadAyahNumber}. Ayet",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (lastAudioSurah != null) {
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            targetAyahScroll = settings.lastAudioAyahNumber
                                            activeJuzLabel = null
                                            navNonce++
                                            selectedSurahId = lastAudioSurah.id
                                            quranViewModel.playAyah(lastAudioSurah, settings.lastAudioAyahNumber)
                                        }
                                        .testTag("quran_resume_audio"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Dinlemeye Devam Et", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = "${lastAudioSurah.nameTr} • ${settings.lastAudioAyahNumber}. Ayet",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Search Bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { quranViewModel.updateSearch(it) },
                            placeholder = { Text("Sure adı veya ayet kelimesi ara...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_search_input")
                        )
                    }

                    // Tabs
                    if (searchQuery.isBlank()) {
                        item {
                            TabRow(selectedTabIndex = selectedTab) {
                                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Sureler (114)") })
                                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Yer İmleri (${bookmarks.size})") })
                            }
                        }
                    }

                    if (searchQuery.isNotBlank()) {
                        if (filteredSurahs.isNotEmpty()) {
                            item {
                                Text("Sure Sonuçları", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            items(filteredSurahs, key = { "s_${it.id}" }) { surah ->
                                SurahRowCard(surah) {
                                    targetAyahScroll = 1
                                    activeJuzLabel = null
                                    navNonce++
                                    selectedSurahId = surah.id
                                }
                            }
                        }
                        if (verseHits.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Text("Ayet Sonuçları (${verseHits.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            items(verseHits, key = { "hit_${it.surahId}_${it.ayahNumber}" }) { hit ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            targetAyahScroll = hit.ayahNumber
                                            activeJuzLabel = null
                                            navNonce++
                                            selectedSurahId = hit.surahId
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${hit.surahNameTr} • ${hit.ayahNumber}. Ayet",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (hit.textReading.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = hit.textReading,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(text = hit.textTr, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        } else if (filteredSurahs.isEmpty()) {
                            item {
                                EmptyStateCard(Icons.Default.Search, "Sonuç bulunamadı", "Farklı bir sure adı veya kelime deneyin.")
                            }
                        }
                    } else if (selectedTab == 0) {
                        items(filteredSurahs, key = { it.id }) { surah ->
                            SurahRowCard(surah) {
                                targetAyahScroll = 1
                                activeJuzLabel = null
                                navNonce++
                                selectedSurahId = surah.id
                            }
                        }
                    } else {
                        if (bookmarks.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    Icons.Default.BookmarkBorder,
                                    "Henüz yer imi yok",
                                    "Okurken ayetlerin yanındaki yer imi simgesine dokunarak kaydedebilirsiniz."
                                )
                            }
                        } else {
                            items(bookmarks, key = { it.id }) { bm ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            targetAyahScroll = bm.ayahNumber
                                            activeJuzLabel = null
                                            navNonce++
                                            selectedSurahId = bm.surahId
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Text("${bm.surahNameTr} • ${bm.ayahNumber}. Ayet", style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text("Aç", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(surah: SurahInfo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("surah_card_${surah.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = surah.id.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = surah.nameTr, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${surah.revelationTypeTr} • ${surah.ayahCount} ayet • ${surah.startJuz}. cüz",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ArabicText(
                text = surah.nameAr,
                baseSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahDetailView(
    surah: SurahInfo,
    initialAyah: Int,
    scrollNonce: Int,
    juzHighlightLabel: Int?,
    fontScale: Float,
    showArabic: Boolean,
    showReading: Boolean,
    showMeal: Boolean,
    bookmarks: List<com.example.data.local.QuranBookmarkEntity>,
    audioState: com.example.audio.AudioPlaybackState,
    downloadProgress: Pair<Int, Int>?,
    isOfflineCached: Boolean,
    onBack: () -> Unit,
    onAdjustFont: (Float) -> Unit,
    onToggleDisplay: (Boolean?, Boolean?, Boolean?) -> Unit,
    onAyahVisible: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onPlayAyah: (Int) -> Unit,
    onPauseResume: () -> Unit,
    onStopAudio: () -> Unit,
    onDownloadSurah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(surah.id, initialAyah, scrollNonce) {
        val targetIdx = (initialAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
        listState.scrollToItem(targetIdx)
        onAyahVisible(initialAyah)
    }

    // Sesli dinleme sırasında okunan ayet değiştikçe listeyi otomatik kaydır
    LaunchedEffect(audioState.surahId, audioState.ayahNumber, audioState.isPlaying, audioState.isLoading) {
        if (audioState.surahId == surah.id && (audioState.isPlaying || audioState.isLoading)) {
            val activeAyah = audioState.ayahNumber ?: return@LaunchedEffect
            val idx = (activeAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
            listState.animateScrollToItem(idx)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Surah Header & Controls
            Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                            }
                            Column {
                                Text("${surah.id}. ${surah.nameTr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val sub = if (juzHighlightLabel != null) {
                                    "${juzHighlightLabel}. Cüz Başlangıcı • ${surah.ayahCount} Ayet"
                                } else {
                                    "${surah.ayahCount} Ayet • ${surah.revelationTypeTr}"
                                }
                                Text(sub, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onAdjustFont(-0.1f) }) { Text("A-") }
                            TextButton(onClick = { onAdjustFont(0.1f) }) { Text("A+") }
                            IconButton(onClick = onDownloadSurah) {
                                Icon(
                                    imageVector = if (isOfflineCached) Icons.Default.DownloadDone else Icons.Default.Download,
                                    contentDescription = "Surenin sesini indir",
                                    tint = if (isOfflineCached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Independent Arabic / Okunuş / Meal Toggles
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = showArabic,
                            onClick = { onToggleDisplay(!showArabic, null, null) },
                            leadingIcon = if (showArabic) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text("Arapça") },
                            modifier = Modifier.testTag("quran_toggle_arabic")
                        )
                        FilterChip(
                            selected = showReading,
                            onClick = { onToggleDisplay(null, !showReading, null) },
                            leadingIcon = if (showReading) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text("Okunuş") },
                            modifier = Modifier.testTag("quran_toggle_reading")
                        )
                        FilterChip(
                            selected = showMeal,
                            onClick = { onToggleDisplay(null, null, !showMeal) },
                            leadingIcon = if (showMeal) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text("Meal") },
                            modifier = Modifier.testTag("quran_toggle_meal")
                        )
                    }

                    if (downloadProgress != null) {
                        LinearProgressIndicator(
                            progress = { downloadProgress.first.toFloat() / downloadProgress.second.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Ses dosyaları indiriliyor: ${downloadProgress.first}/${downloadProgress.second}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Audio Player Bar
                    if (audioState.surahId == surah.id || audioState.isPlaying || audioState.isLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = audioState.statusMessage ?: "Ses oynatıcı",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(onClick = onPauseResume) {
                                    Icon(
                                        imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Oynat/Duraklat"
                                    )
                                }
                                IconButton(onClick = onStopAudio) {
                                    Icon(Icons.Default.Stop, contentDescription = "Durdur")
                                }
                            }
                        }
                    } else {
                        FilledTonalButton(
                            onClick = { onPlayAyah(initialAyah.coerceIn(1, surah.ayahCount.coerceAtLeast(1))) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isOfflineCached) "Sureyi Çevrimdışı Dinle" else "Sureyi Sesli Dinle")
                        }
                    }
                }
            }

            if (!showArabic && !showReading && !showMeal) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateCard(
                        icon = Icons.Default.Search,
                        title = "Görünüm seçeneği kapalı",
                        subtitle = "Ayetleri görmek için yukarıdan Arapça, Okunuş veya Meal seçeneklerinden en az birini açın."
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(surah.ayahs, key = { it.n }) { ayah ->
                        val isBookmarked = bookmarks.any { it.surahId == surah.id && it.ayahNumber == ayah.n }
                        val isPlayingThis = audioState.surahId == surah.id &&
                            audioState.ayahNumber == ayah.n &&
                            (audioState.isPlaying || audioState.isLoading)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAyahVisible(ayah.n) }
                                .testTag("ayah_card_${surah.id}_${ayah.n}"),
                            border = if (isPlayingThis) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPlayingThis) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isPlayingThis) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${surah.id}:${ayah.n} • ${ayah.j}. Cüz",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isPlayingThis) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isPlayingThis) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = if (audioState.isLoading) "Yükleniyor" else "Okunuyor",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onPlayAyah(ayah.n) }) {
                                            Icon(
                                                imageVector = if (isPlayingThis && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = "Ayeti dinle",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onToggleBookmark(ayah.n) }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Yer imi",
                                                tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (showArabic) {
                                    Spacer(Modifier.height(10.dp))
                                    ArabicText(
                                        text = ayah.ar,
                                        fontScale = fontScale,
                                        baseSize = 24.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (showReading && ayah.ro.isNotBlank()) {
                                    if (showArabic) Spacer(Modifier.height(10.dp)) else Spacer(Modifier.height(6.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isPlayingThis) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "Türkçe Okunuş",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = ayah.ro,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isPlayingThis) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = (15f * fontScale).sp,
                                            lineHeight = (23f * fontScale).sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                if (showMeal) {
                                    if (showArabic || showReading) {
                                        Spacer(Modifier.height(10.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                        Spacer(Modifier.height(8.dp))
                                    } else {
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    Text(
                                        text = "Türkçe Meal",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = ayah.tr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = (15f * fontScale).sp,
                                        lineHeight = (22f * fontScale).sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
