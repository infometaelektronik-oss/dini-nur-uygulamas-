package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.WorshipViewModel

enum class WorshipSubSection(val title: String) {
    HUB("İbadet Takibi"),
    RAMADAN_JUZ("Ramazan Cüz Takvimi"),
    HATIM("Hatim Takibi"),
    FAMILY_HATIM("Aile Hatim Sofrası"),
    KAZA("Kaza Namazı Takibi"),
    FASTING("Oruç ve Ramazan"),
    ZIKIR("Zikirmatik ve Tesbih"),
    PRAYER_GUIDE("Namaz Duaları ve Rehberi")
}

@Composable
fun WorshipHubScreen(
    activeSection: WorshipSubSection,
    onSelectSection: (WorshipSubSection) -> Unit,
    onOpenJuzInQuran: (Int) -> Unit,
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    worshipViewModel: WorshipViewModel,
    modifier: Modifier = Modifier
) {
    if (activeSection != WorshipSubSection.HUB) {
        BackHandler { onSelectSection(WorshipSubSection.HUB) }
        when (activeSection) {
            WorshipSubSection.RAMADAN_JUZ -> RamadanJuzCalendarScreen(
                worshipViewModel = worshipViewModel,
                mainState = mainState,
                mainViewModel = mainViewModel,
                onOpenJuzInQuran = onOpenJuzInQuran,
                onOpenHatimHistory = { onSelectSection(WorshipSubSection.HATIM) },
                onOpenFamilyHatim = { onSelectSection(WorshipSubSection.FAMILY_HATIM) },
                modifier = modifier
            )
            WorshipSubSection.HATIM -> HatimTrackerScreen(
                worshipViewModel = worshipViewModel,
                mainState = mainState,
                mainViewModel = mainViewModel,
                modifier = modifier
            )
            WorshipSubSection.FAMILY_HATIM -> FamilyHatimScreen(
                worshipViewModel = worshipViewModel,
                onOpenRamadanCalendar = { onSelectSection(WorshipSubSection.RAMADAN_JUZ) },
                modifier = modifier
            )
            WorshipSubSection.KAZA -> KazaTrackerScreen(
                worshipViewModel = worshipViewModel,
                modifier = modifier
            )
            WorshipSubSection.FASTING -> FastingTrackerScreen(
                worshipViewModel = worshipViewModel,
                mainState = mainState,
                mainViewModel = mainViewModel,
                modifier = modifier
            )
            WorshipSubSection.ZIKIR -> ZikirmatikScreen(
                worshipViewModel = worshipViewModel,
                modifier = modifier
            )
            WorshipSubSection.PRAYER_GUIDE -> PrayerGuideScreen(
                worshipViewModel = worshipViewModel,
                mainState = mainState,
                audioPlayer = mainViewModel.audioPlayer,
                onStartZikirTesbihat = {
                    worshipViewModel.startNamazTesbihatFlow()
                    onSelectSection(WorshipSubSection.ZIKIR)
                },
                modifier = modifier
            )
            WorshipSubSection.HUB -> Unit
        }
        return
    }

    val kazaList by worshipViewModel.kazaList.collectAsStateWithLifecycle()
    val zikirSettings by worshipViewModel.settings.collectAsStateWithLifecycle()
    val familyList by worshipViewModel.familyHatimJuzList.collectAsStateWithLifecycle()
    val activeDays by worshipViewModel.activeHatimDays.collectAsStateWithLifecycle()
    val ramadanJuzDays by worshipViewModel.ramadanJuzDays.collectAsStateWithLifecycle()

    val totalKaza = kazaList.sumOf { it.remainingCount }
    val familyDone = familyList.count { it.status == "OKUNDU" }
    val hatimDoneDays = activeDays.count { it.isDone }
    val ramadanDone = ramadanJuzDays.count { it.isDone }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "İbadet ve Takip Modülleri",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tüm verileriniz cihazınızda güvenle saklanır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                WorshipHubCard(
                    title = "Zikirmatik ve Tesbih",
                    subtitle = "Sayaç: ${zikirSettings.zikirCurrentCount}/${zikirSettings.zikirTargetCount} • Toplam: ${zikirSettings.zikirTotalCount}",
                    icon = Icons.Default.TouchApp,
                    tag = "hub_zikir",
                    onClick = { onSelectSection(WorshipSubSection.ZIKIR) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Namaz Duaları ve Namaz Rehberi",
                    subtitle = "Diyanet metinleri, sesli okunuş, rekât rehberi ve ezber modu",
                    icon = Icons.Default.MenuBook,
                    tag = "hub_prayer_guide",
                    onClick = { onSelectSection(WorshipSubSection.PRAYER_GUIDE) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Kaza Namazı Takibi",
                    subtitle = "Kalan toplam kaza: $totalKaza vakit",
                    icon = Icons.Default.CheckCircleOutline,
                    tag = "hub_kaza",
                    onClick = { onSelectSection(WorshipSubSection.KAZA) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Ramazan Cüz Takvimi (30 Günde 30 Cüz)",
                    subtitle = "${mainState.ramadanToday.currentDayNumber}. Gün • ${mainState.ramadanToday.currentJuzNumber}. Cüz • $ramadanDone/30 okundu",
                    icon = Icons.Default.CalendarMonth,
                    tag = "hub_ramadan_juz",
                    onClick = { onSelectSection(WorshipSubSection.RAMADAN_JUZ) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Hatim Takibi",
                    subtitle = if (activeDays.isEmpty()) "Yeni hatim planı oluştur" else "İlerleme: $hatimDoneDays / ${activeDays.size} gün",
                    icon = Icons.Default.AutoStories,
                    tag = "hub_hatim",
                    onClick = { onSelectSection(WorshipSubSection.HATIM) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Aile Hatim Sofrası",
                    subtitle = "30 cüz paylaşımı • $familyDone/30 okundu",
                    icon = Icons.Default.Groups,
                    tag = "hub_family_hatim",
                    onClick = { onSelectSection(WorshipSubSection.FAMILY_HATIM) }
                )
            }
            item {
                WorshipHubCard(
                    title = "Oruç ve Ramazan Takibi",
                    subtitle = "Kaza borcu: ${zikirSettings.ramadanKazaDebtCount} gün • İmsak/iftar & nafile",
                    icon = Icons.Default.NightsStay,
                    tag = "hub_fasting",
                    onClick = { onSelectSection(WorshipSubSection.FASTING) }
                )
            }
        }
    }
}

@Composable
private fun WorshipHubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
