package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.EzanSoundChoice
import com.example.domain.VakitType
import com.example.ui.components.CitySelectorDialog
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatTimeHHmm
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(
    state: MainUiState,
    viewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showEzanMenu by remember { mutableStateOf(false) }
    var showDndGuideDialog by remember { mutableStateOf(false) }

    val nm = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }
    val am = remember { context.getSystemService(Context.ALARM_SERVICE) as AlarmManager }
    val hasDndPermission = nm.isNotificationPolicyAccessGranted
    val canExactAlarm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.refreshLocation()
        } else {
            showCityDialog = true
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    if (showCityDialog) {
        CitySelectorDialog(
            selectedCityId = state.settings.selectedCityId,
            onSelectCity = {
                viewModel.selectCity(it.id)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }

    if (showDndGuideDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDndGuideDialog = false },
            icon = { Icon(Icons.Default.DoNotDisturbOn, contentDescription = null) },
            title = { Text("Rahatsız Etmeyin İzni") },
            text = {
                Text(
                    "Namaz vakti girdiğinde telefonunuzu otomatik sessize alıp belirlediğiniz süre sonunda eski ses düzeyine döndürebilmemiz için \"Rahatsız Etmeyin Erişimi\" iznine ihtiyaç vardır.\n\nAçılan ekranda \"Nur\" uygulamasını bulup izni etkinleştirebilirsiniz."
                )
            },
            confirmButton = {
                Button(onClick = {
                    showDndGuideDialog = false
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }) {
                    Text("Ayarlara Git")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDndGuideDialog = false }) { Text("İptal") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Location Card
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
                                    text = state.location.cityName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${state.settings.calculationMethod.labelTr} • ${state.settings.asrMethod.labelTr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            state.nextVakit?.let { next ->
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${next.vakit.labelTr} kalan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = formatCountdown(next.remainingMillis),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_gps_button")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Konumu Güncelle")
                            }
                            OutlinedButton(
                                onClick = { showCityDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_city_button")
                            ) {
                                Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Şehir Seç")
                            }
                        }
                    }
                }
            }

            // Permission hints for reliable alarms / Android 13 notifications
            if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tam zamanlı ezan alarmı için izin verin.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            }) {
                                Text("İzin Ver")
                            }
                        }
                    }
                }
            }

            // Daily 6 Prayer Times + Per-Vakit Notification Switch
            state.todayTimes?.let { times ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Günlük Namaz Vakitleri", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            VakitType.entries.forEachIndexed { idx, vakit ->
                                val isNext = state.nextVakit?.vakit == vakit
                                val notifyEnabled = state.settings.enabledPrayerNotifications.contains(vakit.key)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else androidx.compose.ui.graphics.Color.Transparent
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = vakit.labelTr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                            modifier = Modifier.width(72.dp)
                                        )
                                        Text(
                                            text = formatTimeHHmm(times.get(vakit), state.location.timeZoneId),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifyEnabled) {
                                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            viewModel.togglePrayerNotify(vakit.key, !notifyEnabled)
                                        },
                                        modifier = Modifier.testTag("vakit_notify_${vakit.key}")
                                    ) {
                                        Icon(
                                            imageVector = if (notifyEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                            contentDescription = "${vakit.labelTr} bildirimi",
                                            tint = if (notifyEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (idx < VakitType.entries.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Vakit Öncesi Uyarı: ${if (state.settings.prayerLeadMinutes == 0) "Tam Vaktinde" else "${state.settings.prayerLeadMinutes} dk önce"}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = state.settings.prayerLeadMinutes.toFloat(),
                                onValueChange = { viewModel.setPrayerLeadMinutes(it.roundToInt()) },
                                valueRange = 0f..45f,
                                steps = 8
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Ezan Sesi", style = MaterialTheme.typography.labelLarge)
                                }
                                Box {
                                    OutlinedButton(onClick = { showEzanMenu = true }) {
                                        Text(state.settings.ezanSoundChoice.labelTr)
                                    }
                                    DropdownMenu(
                                        expanded = showEzanMenu,
                                        onDismissRequest = { showEzanMenu = false }
                                    ) {
                                        EzanSoundChoice.entries.forEach { choice ->
                                            DropdownMenuItem(
                                                text = { Text(choice.labelTr) },
                                                onClick = {
                                                    viewModel.setEzanSound(choice)
                                                    showEzanMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Nafile Namazlar: Kuşluk, Evvabin, Teheccüd + Haftalık Görünüm
                item {
                    val tz = state.location.timeZoneId
                    val todayEpoch = times.epochDay
                    val completedToday = state.nafileLogsLast7Days
                        .filter { it.epochDay == todayEpoch && it.completed }
                        .map { it.nafileType }
                        .toSet()

                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Nafile Namazlar ve Vakitleri", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))

                            NafileCheckRow(
                                title = "Kuşluk (Duhâ)",
                                timeRange = "${formatTimeHHmm(times.kuslukStartMillis, tz)} - ${formatTimeHHmm(times.kuslukEndMillis, tz)}",
                                checked = completedToday.contains("KUSLUK"),
                                onToggle = { viewModel.toggleNafileLog(todayEpoch, "KUSLUK", completedToday.contains("KUSLUK")) }
                            )
                            NafileCheckRow(
                                title = "Evvâbîn",
                                timeRange = "${formatTimeHHmm(times.evvabinStartMillis, tz)} - ${formatTimeHHmm(times.evvabinEndMillis, tz)}",
                                checked = completedToday.contains("EVVABIN"),
                                onToggle = { viewModel.toggleNafileLog(todayEpoch, "EVVABIN", completedToday.contains("EVVABIN")) }
                            )
                            NafileCheckRow(
                                title = "Teheccüd (Gece)",
                                timeRange = "${formatTimeHHmm(times.teheccudStartMillis, tz)} - ${formatTimeHHmm(times.teheccudEndMillis, tz)}",
                                checked = completedToday.contains("TEHECCUD"),
                                onToggle = { viewModel.toggleNafileLog(todayEpoch, "TEHECCUD", completedToday.contains("TEHECCUD")) }
                            )

                            Spacer(Modifier.height(10.dp))
                            Text("Haftalık Takip (Son 7 Gün)", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            WeeklyNafileGrid(todayEpoch = todayEpoch, logs = state.nafileLogsLast7Days)

                            Spacer(Modifier.height(10.dp))
                            Text("Nafile Hatırlatmaları", style = MaterialTheme.typography.labelLarge)
                            NafileSwitchRow("Kuşluk başlangıcı", state.settings.nafileNotifyKuslukStart) {
                                viewModel.updateNafileNotify(kuslukStart = it)
                            }
                            NafileSwitchRow("Kuşluk bitişine 30 dk kala", state.settings.nafileNotifyKuslukEnd30) {
                                viewModel.updateNafileNotify(kuslukEnd30 = it)
                            }
                            NafileSwitchRow("Evvâbîn vakti", state.settings.nafileNotifyEvvabin) {
                                viewModel.updateNafileNotify(evvabin = it)
                            }
                            NafileSwitchRow("Teheccüd vakti", state.settings.nafileNotifyTeheccud) {
                                viewModel.updateNafileNotify(teheccud = it)
                            }
                        }
                    }
                }
            }

            // Namaz Sırasında Otomatik Sessiz Mod
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.DoNotDisturbOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Namazda Otomatik Sessiz Mod", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Vakit girince sessize al, süre bitince eski haline döndür.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = state.settings.autoSilentEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && !hasDndPermission) {
                                        showDndGuideDialog = true
                                    } else {
                                        viewModel.updateAutoSilent(enabled = enabled)
                                    }
                                },
                                modifier = Modifier.testTag("auto_silent_switch")
                            )
                        }

                        if (!hasDndPermission) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showDndGuideDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Rahatsız Etmeyin İznini Açıkla ve Ver")
                            }
                        }

                        if (state.settings.autoSilentEnabled) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Sessiz Kalma Süresi: ${state.settings.autoSilentDurationMin} dakika",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = state.settings.autoSilentDurationMin.toFloat(),
                                onValueChange = { viewModel.updateAutoSilent(durationMin = it.roundToInt()) },
                                valueRange = 5f..45f,
                                steps = 7
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VakitType.entries.filter { it.isFardPrayer }.forEach { vakit ->
                                    val selected = state.settings.autoSilentVakits.contains(vakit.key)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.updateAutoSilent(toggleVakit = vakit.key to !selected) },
                                        label = { Text(vakit.labelTr) }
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

@Composable
private fun NafileCheckRow(
    title: String,
    timeRange: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = timeRange,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (checked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Kılındı",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyNafileGrid(
    todayEpoch: Long,
    logs: List<com.example.data.local.NafileLogEntity>
) {
    val dayFmt = remember { SimpleDateFormat("EEE", Locale("tr", "TR")) }
    val days = (6 downTo 0).map { offset ->
        val epoch = todayEpoch - offset
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
        val count = logs.count { it.epochDay == epoch && it.completed }
        dayFmt.format(Date(cal.timeInMillis)).take(3) to count
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { (label, count) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                count >= 3 -> MaterialTheme.colorScheme.primary
                                count > 0 -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (count >= 3) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(text = label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun NafileSwitchRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
