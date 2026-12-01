package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.HijriCalendarEngine
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatGregorianDateTr
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.ToolsViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ReligiousDaysScreen(
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    modifier: Modifier = Modifier
) {
    var displayedYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) } // 0..11

    val monthTitle = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        SimpleDateFormat("MMMM yyyy", Locale("tr", "TR")).format(Date(c.timeInMillis))
            .replaceFirstChar { it.uppercase(Locale("tr", "TR")) }
    }

    val daysInMonth = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        c.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val startWeekdayOffset = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        // Convert Sunday=1..Saturday=7 to Monday=0..Sunday=6
        ((c.get(Calendar.DAY_OF_WEEK) + 5) % 7)
    }

    val relDaysThisMonth = remember(displayedYear, displayedMonth) {
        HijriCalendarEngine.religiousDays.filter { it.year == displayedYear && it.month == displayedMonth + 1 }
    }

    val todayCal = remember { Calendar.getInstance() }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(mainState.hijriDate.formatted(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(formatGregorianDateTr(mainState.nowMillis), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dini Günler Öncesi Hatırlatma", style = MaterialTheme.typography.labelLarge)
                            Switch(
                                checked = mainState.settings.religiousDaysReminderEnabled,
                                onCheckedChange = { mainViewModel.updateReligiousDaysReminder(it) }
                            )
                        }
                    }
                }
            }

            // Combined Gregorian + Hijri Calendar Grid
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (displayedMonth == 0) {
                                    displayedMonth = 11; displayedYear--
                                } else displayedMonth--
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Önceki Ay")
                            }
                            Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = {
                                if (displayedMonth == 11) {
                                    displayedMonth = 0; displayedYear++
                                } else displayedMonth++
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Sonraki Ay")
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))

                        val totalCells = startWeekdayOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                for (cIdx in 0 until 7) {
                                    val cellIndex = r * 7 + cIdx
                                    val dayNum = cellIndex - startWeekdayOffset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val isToday = displayedYear == todayCal.get(Calendar.YEAR) &&
                                            displayedMonth == todayCal.get(Calendar.MONTH) &&
                                            dayNum == todayCal.get(Calendar.DAY_OF_MONTH)
                                        val hijri = HijriCalendarEngine.gregorianToHijri(displayedYear, displayedMonth + 1, dayNum)
                                        val isRelDay = relDaysThisMonth.any { it.day == dayNum }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        isToday -> MaterialTheme.colorScheme.primary
                                                        isRelDay -> MaterialTheme.colorScheme.secondaryContainer
                                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                    }
                                                )
                                                .padding(vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isToday || isRelDay) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = hijri.day.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isToday) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Dini Günler Takvimi (${displayedYear})", style = MaterialTheme.typography.titleMedium)
            }

            val yearDays = HijriCalendarEngine.religiousDays.filter { it.year == displayedYear }
                .ifEmpty { HijriCalendarEngine.religiousDays }
            val todayEpoch = todayCal.timeInMillis / TimeUnit.DAYS.toMillis(1)
            val dateFmt = SimpleDateFormat("d MMMM yyyy", Locale("tr", "TR"))

            items(yearDays, key = { it.id }) { rel ->
                val diff = (rel.epochDay() - todayEpoch).toInt()
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rel.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${dateFmt.format(Date(rel.toCalendar().timeInMillis))} • ${rel.hijriLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(rel.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (diff >= 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (diff == 0) "Bugün" else "$diff gün",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyMosquesScreen(
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    toolsViewModel: ToolsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mosques by toolsViewModel.mosques.collectAsStateWithLifecycle()
    val loading by toolsViewModel.mosquesLoading.collectAsStateWithLifecycle()
    val errorMsg by toolsViewModel.mosqueError.collectAsStateWithLifecycle()
    var viewTab by remember { mutableIntStateOf(0) } // 0: Liste, 1: Harita

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) mainViewModel.refreshLocation()
    }

    LaunchedEffect(mainState.location.lat, mainState.location.lon) {
        toolsViewModel.loadNearbyMosques(mainState.location.lat, mainState.location.lon)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Merkez: ${mainState.location.cityName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        errorMsg?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Row {
                        IconButton(onClick = {
                            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        }) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Konumu güncelle")
                        }
                        IconButton(onClick = { toolsViewModel.loadNearbyMosques(mainState.location.lat, mainState.location.lon) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Yenile")
                        }
                    }
                }
            }

            TabRow(selectedTabIndex = viewTab) {
                Tab(selected = viewTab == 0, onClick = { viewTab = 0 }, text = { Text("Liste (${mosques.size})") })
                Tab(selected = viewTab == 1, onClick = { viewTab = 1 }, text = { Text("Harita") })
            }

            if (loading && mosques.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (viewTab == 0) {
                if (mosques.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        EmptyStateCard(
                            Icons.Default.Mosque,
                            "Yakında cami verisi yok",
                            "Konumunuzu güncelleyip yenileyerek çevrenizdeki camileri listeleyebilirsiniz."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(mosques, key = { it.id }) { mosque ->
                            val distText = if (mosque.distanceMeters < 1000) {
                                "${mosque.distanceMeters.toInt()} m"
                            } else {
                                String.format(Locale("tr", "TR"), "%.1f km", mosque.distanceMeters / 1000.0)
                            }
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mosque.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = listOfNotNull(distText, mosque.address.takeIf { it.isNotBlank() }).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            val uri = Uri.parse("geo:${mosque.lat},${mosque.lon}?q=${mosque.lat},${mosque.lon}(${Uri.encode(mosque.name)})")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                            runCatching { context.startActivity(mapIntent) }
                                        },
                                        modifier = Modifier.testTag("mosque_directions_${mosque.id}")
                                    ) {
                                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Yol Tarifi")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(14.5)
                        }
                    },
                    update = { map ->
                        map.overlays.clear()
                        val center = GeoPoint(mainState.location.lat, mainState.location.lon)
                        val meMarker = Marker(map).apply {
                            position = center
                            title = mainState.location.cityName
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        }
                        map.overlays.add(meMarker)
                        mosques.forEach { mosque ->
                            val m = Marker(map).apply {
                                position = GeoPoint(mosque.lat, mosque.lon)
                                title = mosque.name
                                snippet = "${mosque.distanceMeters.toInt()} m"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            }
                            map.overlays.add(m)
                        }
                        map.controller.setCenter(center)
                        map.invalidate()
                    }
                )
            }
        }
    }
}
