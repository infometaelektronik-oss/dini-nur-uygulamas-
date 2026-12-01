package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.content.DuaHadisData
import com.example.data.content.EsmaulHusnaData
import com.example.ui.components.ArabicText
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.ToolsViewModel
import java.util.Locale

@Composable
fun EsmaulHusnaScreen(
    mainState: MainUiState,
    toolsViewModel: ToolsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Liste, 1: Ezber Modu (Kart Çevir)
    var search by remember { mutableStateOf("") }
    var cardIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val memorizedSet by toolsViewModel.memorizedEsmaKeys.collectAsStateWithLifecycle()
    val dailyName = remember { EsmaulHusnaData.nameOfTheDay() }
    val fontScale = mainState.settings.fontSizeScale

    val filtered = remember(search) {
        val q = search.trim().lowercase(Locale("tr", "TR"))
        if (q.isEmpty()) EsmaulHusnaData.allNames
        else EsmaulHusnaData.allNames.filter {
            it.reading.lowercase(Locale("tr", "TR")).contains(q) ||
                it.meaningTr.lowercase(Locale("tr", "TR")).contains(q) ||
                it.number.toString() == q
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("99 İsim") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Ezber Modu (${memorizedSet.size}/99)") })
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Günün İsmi • ${dailyName.number}/99", style = MaterialTheme.typography.labelMedium)
                                    Text(dailyName.reading, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(dailyName.meaningTr, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    ArabicText(text = dailyName.arabic, fontScale = fontScale, baseSize = 26.sp)
                                    IconButton(onClick = {
                                        toolsViewModel.audioPlayer.speakText("esma_${dailyName.number}", dailyName.arabic, dailyName.reading)
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Sesli okunuş")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("İsim veya anlam ara...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    items(filtered, key = { it.number }) { item ->
                        val isMem = memorizedSet.contains("esma_${item.number}")
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.number}. ${item.reading}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(2.dp))
                                    Text(item.meaningTr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ArabicText(text = item.arabic, fontScale = fontScale, baseSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = {
                                        toolsViewModel.audioPlayer.speakText("esma_${item.number}", item.arabic, item.reading)
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "${item.reading} dinle", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { toolsViewModel.toggleMemorizedEsma(item.number, memorizedSet) }) {
                                        Icon(
                                            imageVector = if (isMem) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = "Ezberlendi",
                                            tint = if (isMem) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Flip-Card Memorization Mode
                val current = EsmaulHusnaData.allNames[cardIndex.coerceIn(0, 98)]
                val isMem = memorizedSet.contains("esma_${current.number}")
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("${current.number} / 99", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clickable { flipped = !flipped }
                            .testTag("esma_flip_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            if (!flipped) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    ArabicText(
                                        text = current.arabic,
                                        fontScale = fontScale,
                                        baseSize = 42.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(current.reading, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Flip, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Anlamını görmek için karta dokunun", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(current.reading, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = current.meaningTr,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            toolsViewModel.audioPlayer.speakText("esma_${current.number}", current.arabic, current.reading)
                        }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Dinle")
                        }
                        Button(onClick = { toolsViewModel.toggleMemorizedEsma(current.number, memorizedSet) }) {
                            Text(if (isMem) "Ezberlendi ✓" else "Ezberledim")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = {
                            flipped = false
                            cardIndex = if (cardIndex > 0) cardIndex - 1 else 98
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Önceki")
                        }
                        OutlinedButton(onClick = {
                            flipped = false
                            cardIndex = (cardIndex + 1) % 99
                        }) {
                            Text("Sonraki")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuaHadisScreen(
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    toolsViewModel: ToolsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Dualar, 1: Hadisler, 2: Favoriler
    var selectedCategory by remember { mutableStateOf("Tümü") }
    val favorites by toolsViewModel.favorites.collectAsStateWithLifecycle()
    val fontScale = mainState.settings.fontSizeScale

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dualar") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Hadisler") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Favoriler (${favorites.size})") })
            }

            when (selectedTab) {
                0 -> {
                    val filteredDuas = remember(selectedCategory) {
                        if (selectedCategory == "Tümü") DuaHadisData.duas
                        else DuaHadisData.duas.filter { it.category == selectedCategory }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Sabah ve Akşam Zikri Hatırlatması", style = MaterialTheme.typography.titleSmall)
                                        Text("08:00 ve 19:30'da hatırlatıcı gönderilir.", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Switch(
                                        checked = mainState.settings.morningEveningZikirEnabled,
                                        onCheckedChange = { mainViewModel.updateMorningEveningZikir(it) }
                                    )
                                }
                            }
                        }
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DuaHadisData.categories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) }
                                    )
                                }
                            }
                        }
                        items(filteredDuas, key = { it.id }) { dua ->
                            val isFav = favorites.any { it.contentType == "DUA" && it.contentId == dua.id }
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(dua.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(dua.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                toolsViewModel.audioPlayer.speakText("d_${dua.id}", dua.arabic, dua.reading)
                                            }) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Dinle", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { toolsViewModel.toggleFavorite("DUA", dua.id, favorites) }) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "Favori",
                                                    tint = if (isFav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    ArabicText(text = dua.arabic, fontScale = fontScale, baseSize = 21.sp, modifier = Modifier.fillMaxWidth())
                                    Spacer(Modifier.height(8.dp))
                                    Text(dua.reading, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(6.dp))
                                    Text(dua.meaningTr, style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(4.dp))
                                    Text(dua.source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(DuaHadisData.hadisler, key = { it.id }) { hadis ->
                            val isFav = favorites.any { it.contentType == "HADIS" && it.contentId == hadis.id }
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(hadis.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        IconButton(onClick = { toolsViewModel.toggleFavorite("HADIS", hadis.id, favorites) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favori",
                                                tint = if (isFav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    ArabicText(text = hadis.arabic, fontScale = fontScale, baseSize = 20.sp, modifier = Modifier.fillMaxWidth())
                                    Spacer(Modifier.height(8.dp))
                                    Text(hadis.textTr, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (favorites.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            EmptyStateCard(
                                Icons.Default.FavoriteBorder,
                                "Favori listeniz boş",
                                "Beğendiğiniz dua ve hadislerin kalp simgesine dokunarak buraya ekleyebilirsiniz."
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(favorites, key = { it.id }) { fav ->
                                if (fav.contentType == "DUA") {
                                    DuaHadisData.duas.firstOrNull { it.id == fav.contentId }?.let { dua ->
                                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(dua.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    IconButton(onClick = { toolsViewModel.toggleFavorite("DUA", dua.id, favorites) }) {
                                                        Icon(Icons.Default.Favorite, contentDescription = "Çıkar", tint = MaterialTheme.colorScheme.secondary)
                                                    }
                                                }
                                                Text(dua.meaningTr, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                } else {
                                    DuaHadisData.hadisler.firstOrNull { it.id == fav.contentId }?.let { hadis ->
                                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(hadis.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                                    IconButton(onClick = { toolsViewModel.toggleFavorite("HADIS", hadis.id, favorites) }) {
                                                        Icon(Icons.Default.Favorite, contentDescription = "Çıkar", tint = MaterialTheme.colorScheme.secondary)
                                                    }
                                                }
                                                Text(hadis.textTr, style = MaterialTheme.typography.bodyMedium)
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
    }
}
