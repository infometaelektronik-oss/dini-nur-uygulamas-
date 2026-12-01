package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AsrMethod
import com.example.data.preferences.CalculationMethod
import com.example.data.preferences.EzanSoundChoice
import com.example.data.preferences.ThemeMode
import com.example.domain.VakitType
import com.example.ui.components.ArabicText
import com.example.ui.components.CitySelectorDialog
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    viewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    var showCityDialog by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) viewModel.refreshLocation() else showCityDialog = true
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportBackup(it) }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importBackup(it) }
    }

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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Konum & Hesaplama Yöntemi
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Konum ve Vakit Hesaplama", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Otomatik Konum (GPS)")
                            Switch(
                                checked = state.settings.useGpsLocation,
                                onCheckedChange = { useGps ->
                                    if (useGps) {
                                        locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                    } else {
                                        viewModel.setUseGps(false)
                                    }
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Konumu Al")
                            }
                            OutlinedButton(
                                onClick = { showCityDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(state.location.cityName)
                            }
                        }

                        Text("Hesaplama Yöntemi", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CalculationMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = state.settings.calculationMethod == method,
                                    onClick = { viewModel.setCalculationMethod(method) },
                                    label = { Text(method.labelTr) }
                                )
                            }
                        }

                        Text("İkindi Vakti Mezhebi", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsrMethod.entries.forEach { asr ->
                                FilterChip(
                                    selected = state.settings.asrMethod == asr,
                                    onClick = { viewModel.setAsrMethod(asr) },
                                    label = { Text(asr.labelTr) }
                                )
                            }
                        }
                    }
                }
            }

            // 2. Nafile Vakit Hesaplama Süreleri
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Nafile Vakit Süre Ayarları", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Kuşluk başlangıcı (Güneşten sonra): ${state.settings.kuslukStartOffsetMin} dk", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = state.settings.kuslukStartOffsetMin.toFloat(),
                            onValueChange = {
                                viewModel.updateNafileOffsets(
                                    kuslukStart = it.roundToInt(),
                                    kuslukEnd = state.settings.kuslukEndBeforeDhuhrMin,
                                    evvabinOffset = state.settings.evvabinOffsetAfterMaghribMin
                                )
                            },
                            valueRange = 20f..75f
                        )
                        Text("Kuşluk bitişi (Öğleden önce): ${state.settings.kuslukEndBeforeDhuhrMin} dk", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = state.settings.kuslukEndBeforeDhuhrMin.toFloat(),
                            onValueChange = {
                                viewModel.updateNafileOffsets(
                                    kuslukStart = state.settings.kuslukStartOffsetMin,
                                    kuslukEnd = it.roundToInt(),
                                    evvabinOffset = state.settings.evvabinOffsetAfterMaghribMin
                                )
                            },
                            valueRange = 20f..75f
                        )
                        Text("Evvâbîn başlangıcı (Akşamdan sonra): ${state.settings.evvabinOffsetAfterMaghribMin} dk", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = state.settings.evvabinOffsetAfterMaghribMin.toFloat(),
                            onValueChange = {
                                viewModel.updateNafileOffsets(
                                    kuslukStart = state.settings.kuslukStartOffsetMin,
                                    kuslukEnd = state.settings.kuslukEndBeforeDhuhrMin,
                                    evvabinOffset = it.roundToInt()
                                )
                            },
                            valueRange = 10f..40f
                        )
                    }
                }
            }

            // 3. Tema ve Yazı Boyutu
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Görünüm ve Yazı Boyutu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(mode.labelTr) }
                                )
                            }
                        }
                        Text("Yazı Boyutu Ölçeği: ${(state.settings.fontSizeScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = state.settings.fontSizeScale,
                            onValueChange = { viewModel.setFontScale(it) },
                            valueRange = 0.85f..1.6f
                        )
                        ArabicText(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontScale = state.settings.fontSizeScale,
                            baseSize = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Rahmân ve Rahîm olan Allah'ın adıyla.",
                            fontSize = (14f * state.settings.fontSizeScale).sp
                        )
                    }
                }
            }

            // 4. Tek Ekrandan Toplu Bildirim Yönetimi
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Toplu Bildirim Yönetimi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))

                        Text("Namaz Vakitleri", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        VakitType.entries.forEach { vakit ->
                            val enabled = state.settings.enabledPrayerNotifications.contains(vakit.key)
                            SettingsSwitchRow("${vakit.labelTr} Bildirimi", enabled) {
                                viewModel.togglePrayerNotify(vakit.key, it)
                            }
                        }
                        Text("Ezan Sesi: ${state.settings.ezanSoundChoice.labelTr}", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EzanSoundChoice.entries.forEach { choice ->
                                FilterChip(
                                    selected = state.settings.ezanSoundChoice == choice,
                                    onClick = { viewModel.setEzanSound(choice) },
                                    label = { Text(choice.labelTr) }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("Diğer İbadet Hatırlatmaları", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        SettingsSwitchRow("Kuşluk Başlangıcı", state.settings.nafileNotifyKuslukStart) { viewModel.updateNafileNotify(kuslukStart = it) }
                        SettingsSwitchRow("Kuşluk Bitişine 30 dk Kala", state.settings.nafileNotifyKuslukEnd30) { viewModel.updateNafileNotify(kuslukEnd30 = it) }
                        SettingsSwitchRow("Evvâbîn Vakti", state.settings.nafileNotifyEvvabin) { viewModel.updateNafileNotify(evvabin = it) }
                        SettingsSwitchRow("Teheccüd Vakti", state.settings.nafileNotifyTeheccud) { viewModel.updateNafileNotify(teheccud = it) }
                        SettingsSwitchRow("Günlük Hatim Hatırlatması", state.settings.hatimReminderEnabled) { viewModel.updateHatimReminder(it) }
                        SettingsSwitchRow("Ramazan Cüz Takvimi Hatırlatması", state.settings.ramadanJuzReminderEnabled) { viewModel.updateRamadanJuzReminder(it) }
                        SettingsSwitchRow("Sahur Bildirimi", state.settings.sahurReminderEnabled) { viewModel.updateFastingReminders(sahur = it) }
                        SettingsSwitchRow("İftar Bildirimi", state.settings.iftarReminderEnabled) { viewModel.updateFastingReminders(iftar = it) }
                        SettingsSwitchRow("Pazartesi-Perşembe / Eyyâm-ı Bîz", state.settings.nafileFastingReminderEnabled) { viewModel.updateFastingReminders(nafile = it) }
                        SettingsSwitchRow("Sabah ve Akşam Zikri", state.settings.morningEveningZikirEnabled) { viewModel.updateMorningEveningZikir(it) }
                        SettingsSwitchRow("Dini Günler Hatırlatması", state.settings.religiousDaysReminderEnabled) { viewModel.updateReligiousDaysReminder(it) }
                    }
                }
            }

            // 5. Yedekleme (JSON Dışa / İçe Aktar)
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Veri Yedekleme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Kaza namazı, hatim, aile hatmi, oruç ve zikir verilerinizi JSON dosyası olarak yedekleyin veya geri yükleyin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { exportLauncher.launch("nur_yedek.json") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_backup_button")
                            ) {
                                Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Dışa Aktar")
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_backup_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("İçe Aktar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
