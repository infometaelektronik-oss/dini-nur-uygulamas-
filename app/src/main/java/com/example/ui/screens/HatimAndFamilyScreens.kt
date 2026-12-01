package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.FamilyHatimJuzEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.WorshipViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HatimTrackerScreen(
    worshipViewModel: WorshipViewModel,
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    val plans by worshipViewModel.hatimPlans.collectAsStateWithLifecycle()
    val days by worshipViewModel.activeHatimDays.collectAsStateWithLifecycle()
    val activePlan = plans.firstOrNull { it.isActive } ?: plans.firstOrNull()
    val completedPlans = plans.filter { it.isCompleted }

    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        var titleInput by remember { mutableStateOf("Yeni Hatim Planım") }
        var daysInput by remember { mutableStateOf("30") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Hatim Planı Oluştur") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Plan Adı") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = daysInput,
                        onValueChange = { daysInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Kaç günde bitirmek istersiniz?") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60, 90).forEach { preset ->
                            FilterChip(
                                selected = daysInput == preset.toString(),
                                onClick = { daysInput = preset.toString() },
                                label = { Text("$preset Gün") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val d = daysInput.toIntOrNull()?.coerceIn(1, 365) ?: 30
                    worshipViewModel.createHatimPlan(titleInput, d)
                    showCreateDialog = false
                }) { Text("Planı Başlat") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("İptal") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activePlan?.title ?: "Aktif Hatim Planı Yok",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (activePlan != null) {
                                    val doneCount = days.count { it.isDone }
                                    Text(
                                        text = "$doneCount / ${days.size} gün tamamlandı",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Button(
                                onClick = { showCreateDialog = true },
                                modifier = Modifier.testTag("create_hatim_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Yeni Plan")
                            }
                        }

                        if (activePlan != null && days.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            val progress = days.count { it.isDone }.toFloat() / days.size.coerceAtLeast(1)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Günlük Hatim Hatırlatması", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Her gün ${String.format("%02d:%02d", mainState.settings.hatimReminderHour, mainState.settings.hatimReminderMinute)} hatırlat",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = mainState.settings.hatimReminderEnabled,
                                onCheckedChange = { mainViewModel.updateHatimReminder(it) }
                            )
                        }
                    }
                }
            }

            if (days.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.AutoStories,
                        title = "Henüz hatim planı başlatılmadı",
                        subtitle = "Hedef gün sayısını seçerek günlük sayfa ve cüz planınızı oluşturabilirsiniz."
                    )
                }
            } else {
                items(days, key = { it.id }) { day ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { worshipViewModel.toggleHatimDay(day) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (day.isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${day.dayNumber}. Gün",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sayfa ${day.startPage}–${day.endPage} (${day.startJuz}.–${day.endJuz}. Cüz)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (day.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (day.isDone) "Tamamlandı" else "Tamamlanmadı",
                                tint = if (day.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (completedPlans.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Geçmiş Tamamlanan Hatimler (${completedPlans.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(completedPlans, key = { "done_${it.id}" }) { p ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(p.title, style = MaterialTheme.typography.titleSmall)
                            Text("${p.totalDays} gün • Tamamlandı", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyHatimScreen(
    worshipViewModel: WorshipViewModel,
    onOpenRamadanCalendar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val juzList by worshipViewModel.familyHatimJuzList.collectAsStateWithLifecycle()
    var editingJuz by remember { mutableStateOf<FamilyHatimJuzEntity?>(null) }

    editingJuz?.let { item ->
        var nameInput by remember(item.juzNumber) { mutableStateOf(item.assigneeName) }
        var statusInput by remember(item.juzNumber) { mutableStateOf(item.status) }
        AlertDialog(
            onDismissRequest = { editingJuz = null },
            title = { Text("${item.juzNumber}. Cüz Ataması") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Kişi Adı (ör. Ayşe Teyze)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Durum", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BEKLIYOR" to "Bekliyor", "OKUNUYOR" to "Okunuyor", "OKUNDU" to "Okundu").forEach { (key, label) ->
                            FilterChip(
                                selected = statusInput == key,
                                onClick = { statusInput = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    worshipViewModel.updateFamilyJuz(item.juzNumber, nameInput, statusInput)
                    editingJuz = null
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { editingJuz = null }) { Text("İptal") }
            }
        )
    }

    val doneCount = juzList.count { it.status == "OKUNDU" }
    val readingCount = juzList.count { it.status == "OKUNUYOR" }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Aile Hatim Sofrası (30 Cüz)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Veriler yalnızca cihazınızda tutulur; sunucu gerekmez.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { doneCount / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$doneCount Okundu • $readingCount Okunuyor • ${30 - doneCount - readingCount} Bekliyor",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val shareText = worshipViewModel.buildFamilyShareText(juzList)
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Hatim Durumunu Paylaş"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("family_hatim_share_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paylaş")
                            }
                            OutlinedButton(
                                onClick = { worshipViewModel.resetFamilyHatim() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sıfırla")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenRamadanCalendar,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("30 Günlük Ramazan Cüz Takvimi")
                        }
                    }
                }
            }

            items(juzList, key = { it.juzNumber }) { juz ->
                val (statusLabel, badgeColor) = when (juz.status) {
                    "OKUNDU" -> "Okundu" to MaterialTheme.colorScheme.primaryContainer
                    "OKUNUYOR" -> "Okunuyor" to MaterialTheme.colorScheme.secondaryContainer
                    else -> "Bekliyor" to MaterialTheme.colorScheme.surfaceVariant
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingJuz = juz }
                        .testTag("family_juz_${juz.juzNumber}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${juz.juzNumber}. Cüz", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = juz.assigneeName.ifBlank { "Kişi atamak için dokunun" },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (juz.assigneeName.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(badgeColor)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
