package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.QiblaMath
import com.example.sensors.CompassAccuracy
import com.example.ui.components.CitySelectorDialog
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QiblaAlignedGreen
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.ToolsViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
    mainState: MainUiState,
    mainViewModel: NurMainViewModel,
    toolsViewModel: ToolsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sensorState by toolsViewModel.qiblaSensor.state.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Pusula, 1: Harita Doğrulama
    var showCityDialog by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) mainViewModel.refreshLocation() else showCityDialog = true
    }

    LaunchedEffect(mainState.location.lat, mainState.location.lon) {
        toolsViewModel.qiblaSensor.updateLocation(mainState.location.lat, mainState.location.lon)
    }

    DisposableEffect(Unit) {
        toolsViewModel.qiblaSensor.start()
        onDispose {
            toolsViewModel.qiblaSensor.stop()
            toolsViewModel.audioPlayer.stopQiblaCue()
        }
    }

    val qiblaBearing = remember(mainState.location.lat, mainState.location.lon) {
        QiblaMath.qiblaBearingTrueNorth(mainState.location.lat, mainState.location.lon)
    }
    val distanceKm = remember(mainState.location.lat, mainState.location.lon) {
        QiblaMath.distanceKm(mainState.location.lat, mainState.location.lon, QiblaMath.KAABA_LAT, QiblaMath.KAABA_LON)
    }

    val angleDiff = QiblaMath.signedAngleDiff(sensorState.trueHeadingDeg, qiblaBearing)
    val isAligned = sensorState.isReliable && abs(angleDiff) <= 3.0f

    // Trigger haptic + audio cue when entering +-3 deg, stop audio immediately when leaving
    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned, mainState.settings.qiblaSoundEnabled, mainState.settings.qiblaVibrationEnabled) {
        if (isAligned && !wasAligned) {
            if (mainState.settings.qiblaVibrationEnabled) vibrateQibla(context)
            if (mainState.settings.qiblaSoundEnabled) toolsViewModel.audioPlayer.playQiblaAlignedCue()
        } else if (!isAligned && wasAligned) {
            toolsViewModel.audioPlayer.stopQiblaCue()
        }
        wasAligned = isAligned
    }

    if (showCityDialog) {
        CitySelectorDialog(
            selectedCityId = mainState.settings.selectedCityId,
            onSelectCity = {
                mainViewModel.selectCity(it.id)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }

    val bgColor by animateColorAsState(
        targetValue = if (isAligned && selectedTab == 0) QiblaAlignedGreen.copy(alpha = 0.22f)
        else MaterialTheme.colorScheme.background,
        label = "qiblaBg"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Pusula") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Harita Doğrulama") })
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stale or low-accuracy location warning
                    if (mainState.location.isStaleOrLowAccuracy || !mainState.location.isGps) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (!mainState.location.isGps) {
                                        "Şehir konumu kullanılıyor (${mainState.location.cityName}). Daha hassas sonuç için GPS'i güncelleyebilirsiniz."
                                    } else {
                                        "Konum bilgisi eski veya düşük hassasiyetli (${mainState.location.accuracyMeters?.roundToInt() ?: "?"} m). Konumu yenileyin veya şehir seçin."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            locLauncher.launch(
                                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("GPS Yenile")
                                    }
                                    OutlinedButton(
                                        onClick = { showCityDialog = true },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Şehir Seç")
                                    }
                                }
                            }
                        }
                    }

                    // Sensor Reliability Gate
                    if (!sensorState.sensorAvailable) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Bu cihazda pusula sensörü bulunamadı. Kıble açısı (${qiblaBearing.roundToInt()}°) için Harita Doğrulama sekmesini kullanabilirsiniz.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (!sensorState.isReliable) {
                        // Hide direction until reliable!
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qibla_calibration_warning")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ScreenRotation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (sensorState.magneticInterference) "Manyetik Parazit Algılandı"
                                    else "Sensör Kalibrasyonu Gerekli",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Doğruluk güvenilir seviyeye gelene kadar yön gizlenmiştir.\nLütfen metal/mıknatıslı kılıflardan uzaklaşın ve telefonu havada 8 (sekiz) çizecek şekilde yavaşça döndürün.",
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    } else {
                        // Reliable Compass Dial
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAligned) QiblaAlignedGreen else MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qibla_compass_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isAligned) "Kıble Bu Yönde!" else "Telefonu Kâbe simgesine çevirin",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAligned) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kıble Açısı: ${qiblaBearing.roundToInt()}° • Kâbe Mesafesi: ${distanceKm.roundToInt()} km",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isAligned) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(Modifier.height(20.dp))

                                val dialRingColor = if (isAligned) Color.White else MaterialTheme.colorScheme.outline
                                val northColor = if (isAligned) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                                val needleColor = if (isAligned) GoldAccent else MaterialTheme.colorScheme.primary

                                Box(
                                    modifier = Modifier.size(250.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val r = size.minDimension / 2f - 12.dp.toPx()
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f

                                        // Outer dial ring
                                        drawCircle(
                                            color = dialRingColor,
                                            radius = r,
                                            center = Offset(cx, cy),
                                            style = Stroke(width = 3.dp.toPx())
                                        )

                                        // Rotate dial according to true heading
                                        rotate(-sensorState.trueHeadingDeg, pivot = Offset(cx, cy)) {
                                            for (deg in 0 until 360 step 15) {
                                                rotate(deg.toFloat(), pivot = Offset(cx, cy)) {
                                                    val tickLen = if (deg % 90 == 0) 14.dp.toPx() else 7.dp.toPx()
                                                    drawLine(
                                                        color = if (deg == 0) northColor else dialRingColor.copy(alpha = 0.55f),
                                                        start = Offset(cx, cy - r),
                                                        end = Offset(cx, cy - r + tickLen),
                                                        strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                                                    )
                                                }
                                            }

                                            // Qibla pointer rotated to qiblaBearing on compass rose
                                            rotate(qiblaBearing, pivot = Offset(cx, cy)) {
                                                val arrowPath = Path().apply {
                                                    moveTo(cx, cy - r + 20.dp.toPx())
                                                    lineTo(cx - 14.dp.toPx(), cy + 16.dp.toPx())
                                                    lineTo(cx, cy + 4.dp.toPx())
                                                    lineTo(cx + 14.dp.toPx(), cy + 16.dp.toPx())
                                                    close()
                                                }
                                                drawPath(arrowPath, color = needleColor)
                                            }
                                        }

                                        // Fixed top reference marker (phone direction)
                                        drawLine(
                                            color = if (isAligned) GoldAccent else Color(0xFFD97706),
                                            start = Offset(cx, cy - r - 8.dp.toPx()),
                                            end = Offset(cx, cy - r + 8.dp.toPx()),
                                            strokeWidth = 4.dp.toPx()
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Sapma: ${if (angleDiff >= 0) "+" else ""}${angleDiff.roundToInt()}° (Manyetik Düzeltme: ${String.format("%.1f", sensorState.declinationDeg)}°)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAligned) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Audio & Vibration Controls
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sesli Uyarı (±3° hizalamada)", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = mainState.settings.qiblaSoundEnabled,
                                    onCheckedChange = { mainViewModel.updateQiblaAudio(sound = it) }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Hizalama Titreşimi", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = mainState.settings.qiblaVibrationEnabled,
                                    onCheckedChange = { mainViewModel.updateQiblaAudio(vibration = it) }
                                )
                            }
                            Text(
                                text = "Sensör Doğruluğu: ${
                                    when (sensorState.accuracy) {
                                        CompassAccuracy.HIGH -> "Yüksek"
                                        CompassAccuracy.MEDIUM -> "Orta"
                                        CompassAccuracy.LOW -> "Düşük"
                                        CompassAccuracy.UNRELIABLE -> "Güvenilir Değil"
                                    }
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Harita Doğrulama Tab (OpenStreetMap line from User to Kaaba)
                Column(modifier = Modifier.fillMaxSize()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "${mainState.location.cityName} konumundan Kâbe'ye (21.4225, 39.8262) çizilen büyük daire doğrultusu • Açısı: ${qiblaBearing.roundToInt()}°",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                controller.setZoom(4.5)
                            }
                        },
                        update = { map ->
                            map.overlays.clear()
                            val userPt = GeoPoint(mainState.location.lat, mainState.location.lon)
                            val kaabaPt = GeoPoint(QiblaMath.KAABA_LAT, QiblaMath.KAABA_LON)

                            val line = Polyline().apply {
                                addPoint(userPt)
                                addPoint(kaabaPt)
                                outlinePaint.color = AndroidColor.rgb(15, 76, 58)
                                outlinePaint.strokeWidth = 7f
                            }
                            map.overlays.add(line)

                            val userMarker = Marker(map).apply {
                                position = userPt
                                title = mainState.location.cityName
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            }
                            val kaabaMarker = Marker(map).apply {
                                position = kaabaPt
                                title = "Kâbe-i Muazzama"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            }
                            map.overlays.add(userMarker)
                            map.overlays.add(kaabaMarker)
                            map.controller.setCenter(userPt)
                            map.invalidate()
                        }
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun vibrateQibla(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(70L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(70L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                v.vibrate(70L)
            }
        }
    }
}
