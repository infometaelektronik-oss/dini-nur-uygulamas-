package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.RamadanJuzDayEntity
import com.example.domain.HijriCalendarEngine
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.WorshipViewModel
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamadanJuzCalendarScreen(
    worshipViewModel: WorshipViewModel,
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    onOpenJuzInQuran: (Int) -> Unit,
    onOpenHatimHistory: () -> Unit,
    onOpenFamilyHatim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val days by worshipViewModel.ramadanJuzDays.collectAsStateWithLifecycle()
    val juzStarts by worshipViewModel.juzStarts.collectAsStateWithLifecycle()
    val settings = mainState.settings
    val summary = mainState.ramadanToday
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showFamilySyncDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val effectiveDays = remember(days) {
        if (days.size == 30) days else (1..30).map { num ->
            days.firstOrNull { it.dayNumber == num } ?: RamadanJuzDayEntity(dayNumber = num)
        }
    }
    val doneCount = effectiveDays.count { it.isDone }
    val unreadCount = 30 - doneCount

    val todayEpoch = remember(mainState.nowMillis) {
        HijriCalendarEngine.calendarToLocalEpochDay(Calendar.getInstance())
    }

    if (showDatePicker) {
        val initialMs = remember(summary.startEpochDay) {
            TimeUnit.DAYS.toMillis(summary.startEpochDay ?: todayEpoch)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val chosenEpoch = TimeUnit.MILLISECONDS.toDays(ms)
                        worshipViewModel.setRamadanManualStartDate(chosenEpoch)
                    }
                    showDatePicker = false
                }) {
                    Text("Başlat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("İptal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = settings.ramadanJuzReminderHour,
            initialMinute = settings.ramadanJuzReminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Hatırlatma Saatini Seçin") },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    mainViewModel.updateRamadanJuzReminder(
                        enabled = true,
                        hour = timePickerState.hour,
                        minute = timePickerState.minute
                    )
                    showTimePicker = false
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("İptal") }
            }
        )
    }

    if (showFamilySyncDialog) {
        AlertDialog(
            onDismissRequest = { showFamilySyncDialog = false },
            icon = { Icon(Icons.Default.Groups, contentDescription = null) },
            title = { Text("Aile Hatim Sofrası ile Bağla") },
            text = {
                Text(
                    "Bu 30 cüzü günlere değil aile bireylerine dağıtabilirsiniz. İsterseniz burada okundu olarak işaretlediğiniz cüz durumlarını Aile Hatim Sofrası'na aktarabilirsiniz."
                )
            },
            confirmButton = {
                Button(onClick = {
                    worshipViewModel.syncRamadanToFamilyHatim(copyCompletionStatus = true)
                    showFamilySyncDialog = false
                    onOpenFamilyHatim()
                }) {
                    Text("Durumları Aktar ve Aç")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFamilySyncDialog = false
                    onOpenFamilyHatim()
                }) {
                    Text("Sadece Aç")
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("30 Günlük Takvimi Sıfırla") },
            text = { Text("Tüm günlerin okundu işaretleri temizlenecek ve yeni bir 30 cüzlük takip başlatılacak. Emin misiniz?") },
            confirmButton = {
                Button(onClick = {
                    worshipViewModel.resetRamadanJuzPlan()
                    showResetConfirm = false
                }) {
                    Text("Sıfırla")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("İptal") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Plan Summary, Progress & Date Selection
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ramazan Cüz Takvimi (30 Günde 30 Cüz)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        val statusSubtitle = when {
                            summary.isAutoRamadan ->
                                "Hicri takvime göre Ramazan ayı otomatik algılandı • ${summary.currentDayNumber}. Gün (${summary.currentJuzNumber}. Cüz)"
                            settings.ramadanJuzManualStartEpochDay != null ->
                                "Özel plan başlangıcı: ${HijriCalendarEngine.formatLocalEpochDayTr(settings.ramadanJuzManualStartEpochDay)} • ${summary.currentDayNumber}. Gün"
                            else ->
                                "Ramazan ayı başladığında otomatik algılanır. Dilerseniz şimdi başlangıç tarihi seçip 30 günlük planı başlatabilirsiniz."
                        }
                        Text(
                            text = statusSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { doneCount / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$doneCount / 30 Cüz Okundu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$unreadCount Gün Okunmadı",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unreadCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                        }

                        if (doneCount == 30) {
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Tebrikler! 30 günde 30 cüz planı tamamlandı ve Hatim Takibi geçmişine eklendi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ramadan_pick_start_date")
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (settings.ramadanJuzManualStartEpochDay != null) "Tarihi Değiştir" else "Başlangıç Seç")
                            }
                            if (settings.ramadanJuzManualStartEpochDay != null) {
                                OutlinedButton(
                                    onClick = { worshipViewModel.setRamadanManualStartDate(null) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Otomatik Mod")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sıfırla")
                                }
                            }
                        }
                        if (settings.ramadanJuzManualStartEpochDay != null) {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("30 Günlük İşaretleri Sıfırla")
                            }
                        }
                    }
                }
            }

            // 2. Daily Reading Reminder Card
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Günlük Cüz Okuma Hatırlatması", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Her gün saat ${String.format("%02d:%02d", settings.ramadanJuzReminderHour, settings.ramadanJuzReminderMinute)} bildirim gönderilir.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.ramadanJuzReminderEnabled,
                                onCheckedChange = { mainViewModel.updateRamadanJuzReminder(it) },
                                modifier = Modifier.testTag("ramadan_reminder_switch")
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ramadan_reminder_time_button")
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Hatırlatma Saatini Ayarla (${String.format("%02d:%02d", settings.ramadanJuzReminderHour, settings.ramadanJuzReminderMinute)})"
                            )
                        }
                    }
                }
            }

            // 3. 30-Day Visual Calendar Grid
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("30 Günlük Takvim Görünümü", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Yeşil: Okundu • İşaretli: Okunmayan günler • Dokunarak güne gidin",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))

                        val startEpoch = summary.startEpochDay
                        for (row in 0 until 6) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 5) {
                                    val dayNum = row * 5 + col + 1
                                    val entity = effectiveDays[dayNum - 1]
                                    val isToday = summary.hasActivePlan && summary.currentDayNumber == dayNum
                                    val isPastUnread = startEpoch != null && !entity.isDone && (startEpoch + dayNum - 1) <= todayEpoch

                                    val bgColor = when {
                                        entity.isDone -> MaterialTheme.colorScheme.primaryContainer
                                        isPastUnread -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    }
                                    val borderMod = if (isToday) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                                    } else if (!entity.isDone) {
                                        Modifier.border(
                                            1.dp,
                                            if (isPastUnread) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(10.dp)
                                        )
                                    } else Modifier

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bgColor)
                                            .then(borderMod)
                                            .clickable {
                                                // Scroll to the day item (header items occupy indices 0..4)
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(4 + dayNum)
                                                }
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (entity.isDone) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            if (entity.isDone) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Okundu",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isPastUnread) MaterialTheme.colorScheme.secondary
                                                            else MaterialTheme.colorScheme.outline
                                                        )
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

            // 4. Hatim & Family Connections Card
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Bağlantılı Modüller", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenHatimHistory,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hatim Geçmişi", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showFamilySyncDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ramadan_to_family_hatim")
                            ) {
                                Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Aileye Dağıt", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 5. Day-by-day 30 Juz List
            item {
                Text(
                    text = "Günlük Cüz Listesi (1. Gün - 30. Gün)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(effectiveDays, key = { it.dayNumber }) { day ->
                val juzStart = juzStarts.firstOrNull { it.juzNumber == day.dayNumber }
                val isToday = summary.hasActivePlan && summary.currentDayNumber == day.dayNumber
                val dayDateStr = summary.startEpochDay?.let { start ->
                    HijriCalendarEngine.formatLocalEpochDayTr(start + day.dayNumber - 1)
                }
                val isPastUnread = summary.startEpochDay != null &&
                    !day.isDone &&
                    (summary.startEpochDay + day.dayNumber - 1) <= todayEpoch

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ramadan_day_card_${day.dayNumber}"),
                    border = if (isToday) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            day.isDone -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            isPastUnread -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${day.dayNumber}. Gün • ${day.dayNumber}. Cüz",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Bugün",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                            if (dayDateStr != null) {
                                Text(
                                    text = dayDateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (juzStart != null) {
                                Text(
                                    text = "${juzStart.surahNameTr} Suresi, ${juzStart.ayahNumber}. Ayet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (day.isDone) "Durum: Okundu" else "Durum: Okunmadı",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (day.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalButton(
                                onClick = { onOpenJuzInQuran(day.dayNumber) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("ramadan_open_juz_${day.dayNumber}")
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Oku")
                            }
                            IconButton(
                                onClick = { worshipViewModel.toggleRamadanJuzDay(day.dayNumber) },
                                modifier = Modifier.testTag("ramadan_toggle_day_${day.dayNumber}")
                            ) {
                                Icon(
                                    imageVector = if (day.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (day.isDone) "Okundu işaretini kaldır" else "Okundu işaretle",
                                    tint = if (day.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
