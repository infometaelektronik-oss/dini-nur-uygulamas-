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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.ToolsViewModel

enum class ToolsSubSection(val title: String) {
    HUB("Araçlar"),
    QIBLA("Kıble Pusulası"),
    ESMA("Esmaül Hüsna"),
    DUA_HADIS("Dua ve Hadis"),
    RELIGIOUS_DAYS("Dini Günler ve Takvim"),
    MOSQUES("Yakındaki Camiler")
}

@Composable
fun ToolsHubScreen(
    activeSection: ToolsSubSection,
    onSelectSection: (ToolsSubSection) -> Unit,
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    toolsViewModel: ToolsViewModel,
    modifier: Modifier = Modifier
) {
    if (activeSection != ToolsSubSection.HUB) {
        BackHandler { onSelectSection(ToolsSubSection.HUB) }
        when (activeSection) {
            ToolsSubSection.QIBLA -> QiblaScreen(
                mainState = mainState,
                mainViewModel = mainViewModel,
                toolsViewModel = toolsViewModel,
                modifier = modifier
            )
            ToolsSubSection.ESMA -> EsmaulHusnaScreen(
                mainState = mainState,
                toolsViewModel = toolsViewModel,
                modifier = modifier
            )
            ToolsSubSection.DUA_HADIS -> DuaHadisScreen(
                mainState = mainState,
                mainViewModel = mainViewModel,
                toolsViewModel = toolsViewModel,
                modifier = modifier
            )
            ToolsSubSection.RELIGIOUS_DAYS -> ReligiousDaysScreen(
                mainState = mainState,
                mainViewModel = mainViewModel,
                modifier = modifier
            )
            ToolsSubSection.MOSQUES -> NearbyMosquesScreen(
                mainState = mainState,
                mainViewModel = mainViewModel,
                toolsViewModel = toolsViewModel,
                modifier = modifier
            )
            ToolsSubSection.HUB -> Unit
        }
        return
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
                Text(
                    text = "Araçlar ve İslami İçerikler",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                ToolsHubCard(
                    title = "Kıble Pusulası ve Harita Doğrulama",
                    subtitle = "Gerçek kuzeye göre manyetik sapma düzeltmeli kıble yönü",
                    icon = Icons.Default.Explore,
                    tag = "tools_qibla",
                    onClick = { onSelectSection(ToolsSubSection.QIBLA) }
                )
            }
            item {
                ToolsHubCard(
                    title = "Esmaül Hüsna (99 İsim)",
                    subtitle = "Arapça, okunuş, anlam, sesli dinleme ve kart çevirme ezber modu",
                    icon = Icons.Default.AutoAwesome,
                    tag = "tools_esma",
                    onClick = { onSelectSection(ToolsSubSection.ESMA) }
                )
            }
            item {
                ToolsHubCard(
                    title = "Dua, Hadis ve Zikir Koleksiyonu",
                    subtitle = "Kategorilere göre dualar, hadisler, favoriler ve sabah-akşam uyarısı",
                    icon = Icons.Default.Favorite,
                    tag = "tools_dua_hadis",
                    onClick = { onSelectSection(ToolsSubSection.DUA_HADIS) }
                )
            }
            item {
                ToolsHubCard(
                    title = "Dini Günler ve Hicri Takvim",
                    subtitle = "Kandiller, bayramlar, üç aylar, Ramazan ve birleşik takvim",
                    icon = Icons.Default.CalendarMonth,
                    tag = "tools_religious_days",
                    onClick = { onSelectSection(ToolsSubSection.RELIGIOUS_DAYS) }
                )
            }
            item {
                ToolsHubCard(
                    title = "Yakındaki Camiler Haritası",
                    subtitle = "OpenStreetMap haritası, mesafe listesi ve yol tarifi",
                    icon = Icons.Default.Mosque,
                    tag = "tools_mosques",
                    onClick = { onSelectSection(ToolsSubSection.MOSQUES) }
                )
            }
        }
    }
}

@Composable
private fun ToolsHubCard(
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
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
