package com.example.domain

import android.hardware.GeomagneticField
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaMath {
    const val KAABA_LAT = 21.4225
    const val KAABA_LON = 39.8262

    /**
     * Great-circle initial bearing from (lat, lon) to Kaaba relative to True North (0..360 deg).
     */
    fun qiblaBearingTrueNorth(lat: Double, lon: Double): Float {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LON - lon)

        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        val theta = atan2(y, x)
        val deg = (Math.toDegrees(theta) + 360.0) % 360.0
        return deg.toFloat()
    }

    /**
     * Geomagnetic declination at user's location and time (degrees East of True North).
     * TrueHeading = (MagneticHeading + declination + 360) % 360
     */
    fun geomagneticDeclination(lat: Double, lon: Double, altitudeMeters: Float = 50f): Float {
        val field = GeomagneticField(
            lat.toFloat(),
            lon.toFloat(),
            altitudeMeters,
            System.currentTimeMillis()
        )
        return field.declination
    }

    /**
     * Shortest signed angle difference from current heading to target bearing in [-180, 180].
     */
    fun signedAngleDiff(currentDeg: Float, targetDeg: Float): Float {
        var diff = (targetDeg - currentDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = (lat2 - lat1) * PI / 180.0
        val dLon = (lon2 - lon1) * PI / 180.0
        val a = sin(dLat / 2).pow(2) +
            cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
