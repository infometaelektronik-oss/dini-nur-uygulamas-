package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AudioPlayerManager
import com.example.data.content.NamazDuaItem
import com.example.data.content.NamazGuideItem
import com.example.data.content.PrayerGuideData
import com.example.ui.components.ArabicText
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.WorshipViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZikirmatikScreen(
    worshipViewModel: WorshipViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by worshipViewModel.settings.collectAsStateWithLifecycle()
    val history by worshipViewModel.zikirHistory.collectAsStateWithLifecycle()

    var tesbihatMode by remember { mutableStateOf(true) }
    var targetBanner by remember { mutableStateOf<String?>(null) }
    var showTargetDialog by remember { mutableStateOf(false) }

    val preset = worshipViewModel.zikirPresets.getOrElse(settings.zikirPresetIndex) {
        worshipViewModel.zikirPresets.first()
    }

    if (showTargetDialog) {
        var input by remember { mutableStateOf(settings.zikirTargetCount.toString()) }
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text("Hedef Sayı Belirle") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { c -> c.isDigit() } },
                    label = { Text("Hedef sayı") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    worshipViewModel.setZikirTarget(input.toIntOrNull() ?: 33)
                    showTargetDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showTargetDialog = false }) { Text("İptal") } }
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Namaz Tesbihatı (33-33-33)", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = tesbihatMode, onCheckedChange = { tesbihatMode = it })
                        }
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            worshipViewModel.zikirPresets.forEachIndexed { index, item ->
                                FilterChip(
                                    selected = settings.zikirPresetIndex == index,
                                    onClick = { worshipViewModel.selectZikirPreset(index) },
                                    label = { Text(item.title) }
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        ArabicText(
                            text = preset.arabic,
                            fontScale = settings.fontSizeScale,
                            baseSize = 26.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(preset.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                        targetBanner?.let { msg ->
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(msg, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Large touch-target digital counter
                        val progressColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .clip(CircleShape)
                                .clickable {
                                    targetBanner = null
                                    if (settings.zikirVibrationEnabled) vibrateShort(context, 18L)
                                    worshipViewModel.incrementZikir(tesbihatMode) {
                                        vibrateShort(context, 120L)
                                        targetBanner = "${preset.title} (${settings.zikirTargetCount}) tamamlandı!"
                                    }
                                }
                                .testTag("zikir_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 14.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                val ratio = (settings.zikirCurrentCount.toFloat() / settings.zikirTargetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                                drawArc(
                                    color = progressColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * ratio,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = settings.zikirCurrentCount.toString(),
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "/ ${settings.zikirTargetCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text("Dokun", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showTargetDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Hedef: ${settings.zikirTargetCount}")
                            }
                            OutlinedButton(
                                onClick = {
                                    targetBanner = null
                                    worshipViewModel.resetZikirCounter()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sıfırla")
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dokunuş Titreşimi", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = settings.zikirVibrationEnabled,
                                onCheckedChange = { worshipViewModel.setZikirVibration(it) }
                            )
                        }
                        Text(
                            text = "Toplam Zikir Sayacı: ${settings.zikirTotalCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (history.isNotEmpty()) {
                item { Text("Son Tamamlanan Zikirler", style = MaterialTheme.typography.titleMedium) }
                items(history.take(15), key = { it.id }) { h ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(h.title, style = MaterialTheme.typography.titleSmall)
                            Text("${h.completedCount} kez", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrayerGuideScreen(
    worshipViewModel: WorshipViewModel,
    mainState: MainUiState,
    audioPlayer: AudioPlayerManager,
    onStartZikirTesbihat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Dualar & Sureler, 1: Namaz Kılınışı, 2: Tesbihat
    var memorizationMode by remember { mutableStateOf(false) }
    val memorizedKeys by worshipViewModel.memorizedKeys.collectAsStateWithLifecycle()
    val fontScale = mainState.settings.fontSizeScale

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dualar & Sureler") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Namaz Rehberi") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Tesbihat") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Ezber Modu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Arapça metni gizleyip tekrar edin ve ezberlediklerinizi işaretleyin.", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Switch(
                                        checked = memorizationMode,
                                        onCheckedChange = { memorizationMode = it },
                                        modifier = Modifier.testTag("prayer_dua_memorization_switch")
                                    )
                                }
                            }
                        }

                        val duasAndSurahs = PrayerGuideData.prayerDuas.filter { it.group != "TESBIHAT" }
                        items(duasAndSurahs, key = { it.id }) { item ->
                            val memKey = "namaz_dua_${item.id}"
                            val isMemorized = memorizedKeys.contains(memKey)
                            NamazDuaCard(
                                item = item,
                                fontScale = fontScale,
                                hideArabicInitially = memorizationMode,
                                isMemorized = isMemorized,
                                onToggleMemorized = { worshipViewModel.toggleMemorized(memKey, isMemorized) },
                                onPlay = { audioPlayer.speakText("dua_${item.id}", item.arabic, item.reading) }
                            )
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Hanefi fıkhına göre rekât rekât namaz kılınışı",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(PrayerGuideData.namazGuides, key = { it.id }) { guide ->
                            NamazGuideExpandableCard(guide)
                        }
                    }
                }
                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Namaz Sonrası Tesbihat Akışı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Selamdan sonra Allâhümme entesselâm okunur, Âyetel Kürsî okunur ve 33 Sübhânallâh, 33 Elhamdülillâh, 33 Allâhu Ekber çekilir.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = onStartZikirTesbihat,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("start_tesbihat_zikir_button")
                                    ) {
                                        Icon(Icons.Default.TouchApp, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Zikirmatik ile Tesbihatı Başlat (33-33-33)")
                                    }
                                }
                            }
                        }
                        val tesbihatItems = PrayerGuideData.prayerDuas.filter { it.group == "TESBIHAT" }
                        items(tesbihatItems, key = { it.id }) { item ->
                            val memKey = "namaz_dua_${item.id}"
                            val isMemorized = memorizedKeys.contains(memKey)
                            NamazDuaCard(
                                item = item,
                                fontScale = fontScale,
                                hideArabicInitially = false,
                                isMemorized = isMemorized,
                                onToggleMemorized = { worshipViewModel.toggleMemorized(memKey, isMemorized) },
                                onPlay = { audioPlayer.speakText("dua_${item.id}", item.arabic, item.reading) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NamazDuaCard(
    item: NamazDuaItem,
    fontScale: Float,
    hideArabicInitially: Boolean,
    isMemorized: Boolean,
    onToggleMemorized: () -> Unit,
    onPlay: () -> Unit
) {
    var revealArabic by remember(hideArabicInitially) { mutableStateOf(!hideArabicInitially) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Row {
                    if (hideArabicInitially) {
                        IconButton(onClick = { revealArabic = !revealArabic }) {
                            Icon(
                                imageVector = if (revealArabic) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Arapça metni göster/gizle"
                            )
                        }
                    }
                    IconButton(onClick = onPlay) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "${item.title} sesli dinle", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onToggleMemorized) {
                        Icon(
                            imageVector = if (isMemorized) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Ezberlendi olarak işaretle",
                            tint = if (isMemorized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (revealArabic) {
                Spacer(Modifier.height(8.dp))
                ArabicText(
                    text = item.arabic,
                    fontScale = fontScale,
                    baseSize = 22.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { revealArabic = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Arapça Metni Kontrol Et")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.reading,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(text = item.meaningTr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NamazGuideExpandableCard(guide: NamazGuideItem) {
    var expanded by remember { mutableStateOf(guide.id == "sabah") }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(guide.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(guide.totalRekatLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                guide.sections.forEach { section ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(12.dp)
                    ) {
                        Text(section.sectionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Niyet: ${section.niyet}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        section.steps.forEach { step ->
                            Text(step.summary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            step.details.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp, top = 2.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun vibrateShort(context: Context, durationMs: Long) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                v.vibrate(durationMs)
            }
        }
    }
}
