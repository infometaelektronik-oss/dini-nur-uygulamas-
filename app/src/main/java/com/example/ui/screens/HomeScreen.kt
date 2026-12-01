package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.DuaHadisData
import com.example.data.content.EsmaulHusnaData
import com.example.domain.VakitType
import com.example.ui.components.ArabicText
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatGregorianDateTr
import com.example.ui.components.formatTimeHHmm
import com.example.ui.theme.EmeraldGradientEnd
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyGradientStart
import com.example.ui.viewmodel.MainUiState

@Composable
fun HomeScreen(
    state: MainUiState,
    onOpenPrayers: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenJuz: (Int) -> Unit,
    onToggleTodayJuzDone: (Int) -> Unit,
    onOpenRamadanCalendar: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenZikir: () -> Unit,
    onOpenPrayerGuide: () -> Unit,
    onOpenReligiousDays: () -> Unit,
    onOpenEsma: () -> Unit,
    onOpenDuaHadis: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyAyet = remember { DuaHadisData.dailyAyet() }
    val dailyHadis = remember { DuaHadisData.dailyHadis() }
    val dailyDua = remember { DuaHadisData.dailyDua() }
    val dailyEsma = remember { EsmaulHusnaData.nameOfTheDay() }
    val fontScale = state.settings.fontSizeScale

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Prayer Countdown Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPrayers() }
                        .testTag("home_hero_vakit_card"),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavyGradientStart, Color(0xFF0C353B), EmeraldGradientEnd)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = state.location.cityName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = state.hijriDate.formatted(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldAccent
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            val next = state.nextVakit
                            Text(
                                text = if (next != null) "Sonraki Vakit: ${next.vakit.labelTr}" else "Namaz Vakitleri",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (next != null) formatCountdown(next.remainingMillis) else "--:--:--",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (next != null) {
                                    Text(
                                        text = formatTimeHHmm(next.targetMillis, state.location.timeZoneId),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = formatGregorianDateTr(state.nowMillis),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )

                            state.todayTimes?.let { times ->
                                Spacer(Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    VakitType.entries.forEach { v ->
                                        val isNext = next?.vakit == v
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isNext) Color.White.copy(alpha = 0.16f)
                                                    else Color.Transparent
                                                )
                                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = v.labelTr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isNext) GoldAccent else Color.White.copy(alpha = 0.72f)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = formatTimeHHmm(times.get(v), state.location.timeZoneId),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Bugünün Ramazan Cüzü Büyük Kartı
            item {
                val ramadan = state.ramadanToday
                val juzStart = ramadan.currentJuzStart
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenJuz(ramadan.currentJuzNumber) }
                        .testTag("home_ramadan_juz_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        ramadan.isAutoRamadan -> "Ramazan • ${ramadan.currentDayNumber}. Gün"
                                        ramadan.hasActivePlan -> "Cüz Planı • ${ramadan.currentDayNumber}. Gün"
                                        else -> "30 Günde 30 Cüz • ${ramadan.currentDayNumber}. Gün"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${ramadan.completedCount}/30 Cüz",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Bugünün Cüzü: ${ramadan.currentJuzNumber}. Cüz",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (juzStart != null) {
                                "Başlangıç: ${juzStart.surahNameTr} Suresi, ${juzStart.ayahNumber}. Ayet • Arapça, okunuş ve meal ile oku"
                            } else {
                                "${ramadan.currentJuzNumber}. Cüzün başından okumak için dokunun"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )

                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { ramadan.completedCount / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onToggleTodayJuzDone(ramadan.currentDayNumber) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_ramadan_toggle_done")
                            ) {
                                Icon(
                                    imageVector = if (ramadan.isTodayDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (ramadan.isTodayDone) "Okundu" else "Okundu İşaretle",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenRamadanCalendar,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_ramadan_open_calendar")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "30 Günlük Takvim",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. Next Religious Day Countdown Banner
            state.nextReligiousDay?.let { (relDay, daysLeft) ->
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReligiousDays() }
                            .testTag("home_religious_day_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = relDay.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = relDay.hijriLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            AssistChip(
                                onClick = onOpenReligiousDays,
                                label = {
                                    Text(
                                        text = if (daysLeft == 0) "Bugün" else "$daysLeft gün kaldı",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }
            }

            // 3. Nafile Prayer Windows Summary (Kuşluk, Evvabin, Teheccüd)
            state.todayTimes?.let { times ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPrayers() }
                            .testTag("home_nafile_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.WbTwilight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Bugünün Nafile Vakitleri",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val tz = state.location.timeZoneId
                                NafileTimePill(
                                    title = "Kuşluk",
                                    range = "${formatTimeHHmm(times.kuslukStartMillis, tz)} - ${formatTimeHHmm(times.kuslukEndMillis, tz)}",
                                    modifier = Modifier.weight(1f)
                                )
                                NafileTimePill(
                                    title = "Evvâbîn",
                                    range = "${formatTimeHHmm(times.evvabinStartMillis, tz)} - ${formatTimeHHmm(times.evvabinEndMillis, tz)}",
                                    modifier = Modifier.weight(1f)
                                )
                                NafileTimePill(
                                    title = "Teheccüd",
                                    range = "${formatTimeHHmm(times.teheccudStartMillis, tz)} - ${formatTimeHHmm(times.teheccudEndMillis, tz)}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Quick Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile("Kıble", Icons.Default.Explore, Modifier.weight(1f), "shortcut_qibla", onOpenQibla)
                    QuickActionTile("Zikirmatik", Icons.Default.TouchApp, Modifier.weight(1f), "shortcut_zikir", onOpenZikir)
                    QuickActionTile("Kuran", Icons.Default.MenuBook, Modifier.weight(1f), "shortcut_quran", onOpenQuran)
                    QuickActionTile("Namaz", Icons.Default.Book, Modifier.weight(1f), "shortcut_guide", onOpenPrayerGuide)
                }
            }

            // 5. Günün Ayeti
            item {
                DailyHighlightCard(
                    badge = "Günün Ayeti • ${dailyAyet.surahAndAyah}",
                    arabic = dailyAyet.arabic,
                    turkish = dailyAyet.textTr,
                    fontScale = fontScale,
                    onClick = onOpenQuran
                )
            }

            // 6. Günün Hadisi
            item {
                DailyHighlightCard(
                    badge = "Günün Hadisi • ${dailyHadis.source}",
                    arabic = dailyHadis.arabic,
                    turkish = dailyHadis.textTr,
                    fontScale = fontScale,
                    onClick = onOpenDuaHadis
                )
            }

            // 7. Günün Duası
            item {
                DailyHighlightCard(
                    badge = "Günün Duası • ${dailyDua.title}",
                    arabic = dailyDua.arabic,
                    turkish = "${dailyDua.reading}\n\n${dailyDua.meaningTr}",
                    fontScale = fontScale,
                    onClick = onOpenDuaHadis
                )
            }

            // 8. Günün İsmi (Esmaül Hüsna)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEsma() }
                        .testTag("home_daily_esma_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Günün İsmi (${dailyEsma.number}/99)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dailyEsma.reading,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dailyEsma.meaningTr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        ArabicText(
                            text = dailyEsma.arabic,
                            fontScale = fontScale,
                            baseSize = 28.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NafileTimePill(title: String, range: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(3.dp))
        Text(
            text = range,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyHighlightCard(
    badge: String,
    arabic: String,
    turkish: String,
    fontScale: Float,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            ArabicText(
                text = arabic,
                fontScale = fontScale,
                baseSize = 21.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = turkish,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = (14f * fontScale).sp,
                lineHeight = (21f * fontScale).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
