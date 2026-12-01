package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.example.data.local.CachedMosqueEntity
import com.example.data.local.NurDao
import com.example.data.preferences.SettingsRepository
import com.example.domain.QiblaMath
import com.example.domain.TurkeyCities
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class LocationAndMosqueRepository(
    private val context: Context,
    private val dao: NurDao,
    private val settingsRepo: SettingsRepository
) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    val cachedMosques: Flow<List<CachedMosqueEntity>> = dao.observeCachedMosques()

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun refreshGpsLocation(): Result<Pair<Double, Double>> {
        if (!hasLocationPermission()) {
            return Result.failure(IllegalStateException("Konum izni verilmedi."))
        }
        val location = suspendCancellableCoroutine<android.location.Location?> { cont ->
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
            cont.invokeOnCancellation { cts.cancel() }
        } ?: return Result.failure(IllegalStateException("Konum alınamadı."))

        val cityName = resolveCityName(location.latitude, location.longitude)
        settingsRepo.updateGpsLocation(
            lat = location.latitude,
            lon = location.longitude,
            cityName = cityName,
            accuracy = location.accuracy
        )
        return Result.success(location.latitude to location.longitude)
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityName(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(context, Locale("tr", "TR"))
            val results = geocoder.getFromLocation(lat, lon, 1)
            val addr = results?.firstOrNull()
            addr?.locality ?: addr?.adminArea ?: TurkeyCities.nearestCityName(lat, lon)
        }.getOrElse {
            TurkeyCities.nearestCityName(lat, lon)
        }
    }

    suspend fun fetchNearbyMosques(lat: Double, lon: Double, radiusMeters: Int = 5000): Result<List<CachedMosqueEntity>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val query = """
                    [out:json][timeout:15];
                    (
                      node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
                      way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
                    );
                    out center 30;
                """.trimIndent()
                val body = ("data=" + URLEncoder.encode(query, "UTF-8"))
                    .toRequestBody("application/x-www-form-urlencoded".toMediaType())
                val request = Request.Builder()
                    .url("https://overpass-api.de/api/interpreter")
                    .post(body)
                    .header("User-Agent", "NurIslamicAndroidApp/1.0")
                    .build()

                okHttp.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("Cami servisi yanıt vermedi (${resp.code})")
                    val raw = resp.body?.string() ?: error("Boş yanıt")
                    val root = JSONObject(raw)
                    val elements = root.optJSONArray("elements") ?: return@use emptyList()
                    val now = System.currentTimeMillis()
                    val mosques = mutableListOf<CachedMosqueEntity>()
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val elLat = if (el.has("lat")) el.getDouble("lat")
                        else el.optJSONObject("center")?.optDouble("lat") ?: continue
                        val elLon = if (el.has("lon")) el.getDouble("lon")
                        else el.optJSONObject("center")?.optDouble("lon") ?: continue
                        val tags = el.optJSONObject("tags")
                        val name = tags?.optString("name")?.takeIf { it.isNotBlank() } ?: "Cami / Mescit"
                        val street = tags?.optString("addr:street").orEmpty()
                        val district = tags?.optString("addr:suburb").orEmpty()
                        val address = listOf(street, district).filter { it.isNotBlank() }.joinToString(", ")
                        val distMeters = QiblaMath.distanceKm(lat, lon, elLat, elLon) * 1000.0
                        mosques.add(
                            CachedMosqueEntity(
                                id = "${el.optString("type")}_${el.optLong("id")}",
                                name = name,
                                lat = elLat,
                                lon = elLon,
                                distanceMeters = distMeters,
                                address = address,
                                fetchedAt = now
                            )
                        )
                    }
                    val sorted = mosques.sortedBy { it.distanceMeters }
                    dao.replaceCachedMosques(sorted)
                    sorted
                }
            }
        }
}
