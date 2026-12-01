package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.KazaNamazEntity
import com.example.domain.HijriCalendarEngine
import com.example.domain.VakitType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatTimeHHmm
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.WorshipViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun KazaTrackerScreen(
    worshipViewModel: WorshipViewModel,
    modifier: Modifier = Modifier
) {
    val kazaList by worshipViewModel.kazaList.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<KazaNamazEntity?>(null) }

    val totalRemaining = kazaList.sumOf { it.remainingCount }
    val totalCompleted = kazaList.sumOf { it.completedCount }
    val grandTotal = (totalRemaining + totalCompleted).coerceAtLeast(1)

    if (showAddDialog) {
        var amountInput by remember { mutableStateOf("1") }
        var isYears by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Kaza Namazı Hesapla ve Ekle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isYears, onClick = { isYears = true }, label = { Text("Yıl Olarak") })
                        FilterChip(selected = !isYears, onClick = { isYears = false }, label = { Text("Gün Olarak") })
                    }
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                        label = { Text(if (isYears) "Kaç yıl?" else "Kaç gün?") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    val previewDays = (amountInput.toIntOrNull() ?: 0) * (if (isYears) 365 else 1)
                    Text("Her vakit için eklenecek sayı: $previewDays", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val raw = amountInput.toIntOrNull() ?: 0
                    val days = if (isYears) raw * 365 else raw
                    worshipViewModel.addKazaDays(days)
                    showAddDialog = false
                }) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("İptal") } }
        )
    }

    editingItem?.let { item ->
        var countInput by remember(item.vakitKey) { mutableStateOf(item.remainingCount.toString()) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("${item.labelTr} Kalan Kaza") },
            text = {
                OutlinedTextField(
                    value = countInput,
                    onValueChange = { countInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Kalan sayı") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    worshipViewModel.setKazaCountForVakit(item.vakitKey, countInput.toIntOrNull() ?: 0)
                    editingItem = null
                }) { Text("Güncelle") }
            },
            dismissButton = { TextButton(onClick = { editingItem = null }) { Text("İptal") } }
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
                            Column {
                                Text("Toplam Kalan: $totalRemaining", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Toplam Kılınan: $totalCompleted",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.testTag("add_kaza_debt_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Borç Ekle")
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text("İlerleme Grafiği", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))

                        val completedColor = MaterialTheme.colorScheme.primary
                        val remainingColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                        ) {
                            drawRoundRect(
                                color = remainingColor,
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val ratio = if (totalRemaining == 0 && totalCompleted == 0) 0f
                            else (totalCompleted.toFloat() / grandTotal.toFloat()).coerceIn(0f, 1f)
                            if (ratio > 0f) {
                                drawRoundRect(
                                    color = completedColor,
                                    size = Size(size.width * ratio, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        // Per-vakit mini bar chart
                        val maxCount = (kazaList.maxOfOrNull { it.remainingCount + it.completedCount } ?: 1).coerceAtLeast(1)
                        val barBg = MaterialTheme.colorScheme.surfaceVariant
                        val barFill = MaterialTheme.colorScheme.secondary
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            kazaList.forEach { item ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .height(40.dp)
                                    ) {
                                        drawRoundRect(
                                            color = barBg,
                                            size = Size(size.width, size.height),
                                            cornerRadius = CornerRadius(6f, 6f)
                                        )
                                        val hRatio = (item.remainingCount.toFloat() / maxCount).coerceIn(0f, 1f)
                                        if (hRatio > 0f) {
                                            val barH = size.height * hRatio
                                            drawRoundRect(
                                                color = barFill,
                                                topLeft = Offset(0f, size.height - barH),
                                                size = Size(size.width, barH),
                                                cornerRadius = CornerRadius(6f, 6f)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.labelTr.take(3), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            items(kazaList, key = { it.vakitKey }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.labelTr, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Kalan: ${item.remainingCount} • Kılınan: ${item.completedCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { editingItem = item }) {
                                Icon(Icons.Default.Edit, contentDescription = "Düzenle")
                            }
                            FilledTonalButton(
                                onClick = { worshipViewModel.completeOneKaza(item.vakitKey) },
                                enabled = item.remainingCount > 0,
                                modifier = Modifier.testTag("kaza_decrement_${item.vakitKey}")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("-1 Kıldım")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FastingTrackerScreen(
    worshipViewModel: WorshipViewModel,
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    val logs by worshipViewModel.fastingLogs.collectAsStateWithLifecycle()
    val settings by worshipViewModel.settings.collectAsStateWithLifecycle()

    val todayEpoch = remember {
        Calendar.getInstance().let { c ->
            (c.timeInMillis + c.timeZone.getOffset(c.timeInMillis)) / TimeUnit.DAYS.toMillis(1)
        }
    }
    val todayLog = logs.firstOrNull { it.epochDay == todayEpoch }

    val tutulanCount = logs.count { it.type == "RAMAZAN_TUTULAN" }
    val nafileCount = logs.count { it.type == "NAFILE" }
    val kazaOdenen = logs.count { it.type == "KAZA_ODENEN" }
    val kazaEklenen = logs.count { it.type == "KAZA_BORC" }
    val netRamadanKaza = (settings.ramadanKazaDebtCount + kazaEklenen - kazaOdenen).coerceAtLeast(0)

    val imsakMs = mainState.todayTimes?.get(VakitType.IMSAK)
    val aksamMs = mainState.todayTimes?.get(VakitType.AKSAM)
    val now = mainState.nowMillis

    val dateFmt = remember { SimpleDateFormat("d MMM yyyy", Locale("tr", "TR")) }
    val isRamadan = HijriCalendarEngine.isRamadanNow()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // İmsak & İftar Countdown Card
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isRamadan) "Ramazan İmsak & İftar Vakitleri" else "Oruç Vakitleri (İmsak ve İftar)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        val tz = mainState.location.timeZoneId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("İmsak (Sahur Bitişi)", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = if (imsakMs != null) formatTimeHHmm(imsakMs, tz) else "--:--",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (imsakMs != null && imsakMs > now) {
                                    Text("Kalan: ${formatCountdown(imsakMs - now)}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("İftar (Akşam)", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = if (aksamMs != null) formatTimeHHmm(aksamMs, tz) else "--:--",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (aksamMs != null && aksamMs > now) {
                                    Text("Kalan: ${formatCountdown(aksamMs - now)}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Today's Fasting Log + Kaza Counter
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Bugünü Kaydet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "RAMAZAN_TUTULAN" to "Oruç Tutuldu",
                                "KAZA_BORC" to "Tutulamadı (Kaza)",
                                "KAZA_ODENEN" to "Kaza Orucu Tutuldu",
                                "NAFILE" to "Nafile Oruç"
                            ).forEach { (typeKey, label) ->
                                FilterChip(
                                    selected = todayLog?.type == typeKey,
                                    onClick = {
                                        if (todayLog?.type == typeKey) worshipViewModel.removeFastingLog(todayEpoch)
                                        else worshipViewModel.logFastingDay(todayEpoch, typeKey)
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Ramazan'dan Kalan Kaza Orucu", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "$netRamadanKaza gün",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                OutlinedButton(onClick = { worshipViewModel.adjustRamadanKazaDebt(-1) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Azalt", modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                OutlinedButton(onClick = { worshipViewModel.adjustRamadanKazaDebt(1) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Artır", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Özet: $tutulanCount Ramazan • $kazaOdenen Kaza Ödenen • $nafileCount Nafile",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bildirim Ayarları
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Oruç Hatırlatmaları", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sahur bildirimi (İmsaktan 35 dk önce)")
                            Switch(
                                checked = mainState.settings.sahurReminderEnabled,
                                onCheckedChange = { mainViewModel.updateFastingReminders(sahur = it) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("İftar bildirimi (Akşam vakti)")
                            Switch(
                                checked = mainState.settings.iftarReminderEnabled,
                                onCheckedChange = { mainViewModel.updateFastingReminders(iftar = it) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pazartesi-Perşembe & Eyyâm-ı Bîz")
                            Switch(
                                checked = mainState.settings.nafileFastingReminderEnabled,
                                onCheckedChange = { mainViewModel.updateFastingReminders(nafile = it) }
                            )
                        }
                    }
                }
            }

            if (logs.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.NightsStay,
                        title = "Henüz oruç kaydı yok",
                        subtitle = "Yukarıdaki seçeneklerden günlük orucunuzu kaydedebilirsiniz."
                    )
                }
            } else {
                item {
                    Text("Son Oruç Kayıtları", style = MaterialTheme.typography.titleMedium)
                }
                items(logs.take(30), key = { it.id }) { log ->
                    val label = when (log.type) {
                        "RAMAZAN_TUTULAN" -> "Ramazan Orucu Tutuldu"
                        "KAZA_BORC" -> "Tutulamadı (Kaza)"
                        "KAZA_ODENEN" -> "Kaza Orucu Tutuldu"
                        else -> "Nafile Oruç"
                    }
                    val dateStr = dateFmt.format(Date(log.epochDay * TimeUnit.DAYS.toMillis(1)))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(label, style = MaterialTheme.typography.titleSmall)
                                Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { worshipViewModel.removeFastingLog(log.epochDay) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Sil")
                            }
                        }
                    }
                }
            }
        }
    }
}
