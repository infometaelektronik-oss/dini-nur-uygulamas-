package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.example.domain.QiblaMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class CompassAccuracy {
    HIGH, MEDIUM, LOW, UNRELIABLE
}

data class QiblaSensorState(
    val magneticHeadingDeg: Float = 0f,
    val trueHeadingDeg: Float = 0f,
    val declinationDeg: Float = 0f,
    val accuracy: CompassAccuracy = CompassAccuracy.HIGH,
    val magneticInterference: Boolean = false,
    val sensorAvailable: Boolean = true,
    val hasReceivedReading: Boolean = false
) {
    val isReliable: Boolean
        get() = sensorAvailable &&
            hasReceivedReading &&
            accuracy != CompassAccuracy.UNRELIABLE &&
            accuracy != CompassAccuracy.LOW &&
            !magneticInterference
}

class QiblaSensorManager(private val context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _state = MutableStateFlow(QiblaSensorState())
    val state: StateFlow<QiblaSensorState> = _state.asStateFlow()

    private var userLat = 41.0082
    private var userLon = 28.9784

    // Circular EMA smoothing state
    private var sinEma = 0.0
    private var cosEma = 1.0
    private var initializedEma = false
    private val alpha = 0.14 // smooth low-pass filter

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val lastAccel = FloatArray(3)
    private val lastMag = FloatArray(3)
    private var hasAccel = false
    private var hasMag = false

    fun updateLocation(lat: Double, lon: Double) {
        userLat = lat
        userLon = lon
    }

    fun start() {
        initializedEma = false
        val hasRotation = rotationSensor != null
        val hasFallback = accelSensor != null && magnetSensor != null
        if (!hasRotation && !hasFallback) {
            _state.value = _state.value.copy(sensorAvailable = false)
            return
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (accelSensor != null && !hasRotation) {
            sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (magnetSensor != null) {
            // Also observe magnetometer for magnetic interference check & fallback
            sensorManager.registerListener(this, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_ROTATION_VECTOR || sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            val mapped = when (accuracy) {
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassAccuracy.HIGH
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> CompassAccuracy.MEDIUM
                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> CompassAccuracy.LOW
                else -> CompassAccuracy.UNRELIABLE
            }
            _state.value = _state.value.copy(accuracy = mapped)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, lastMag, 0, 3)
                hasMag = true
                val fieldStrengthMicroTesla = sqrt(
                    event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]
                )
                // Normal Earth magnetic field is ~25..65 uT; strong local interference > 85 uT or < 15 uT
                val interference = fieldStrengthMicroTesla < 15f || fieldStrengthMicroTesla > 85f
                _state.value = _state.value.copy(magneticInterference = interference)

                if (rotationSensor == null && hasAccel) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                        processRotationMatrix()
                    }
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, lastAccel, 0, 3)
                hasAccel = true
                if (rotationSensor == null && hasMag) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                        processRotationMatrix()
                    }
                }
            }
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                processRotationMatrix()
            }
        }
    }

    private fun processRotationMatrix() {
        val displayRotation = getDisplayRotation()
        when (displayRotation) {
            Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                rotationMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix
            )
            Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                rotationMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix
            )
            Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                rotationMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix
            )
            else -> System.arraycopy(rotationMatrix, 0, remappedMatrix, 0, 9)
        }

        SensorManager.getOrientation(remappedMatrix, orientationAngles)
        val rawRad = orientationAngles[0].toDouble()
        val s = sin(rawRad)
        val c = cos(rawRad)

        if (!initializedEma) {
            sinEma = s
            cosEma = c
            initializedEma = true
        } else {
            sinEma = alpha * s + (1.0 - alpha) * sinEma
            cosEma = alpha * c + (1.0 - alpha) * cosEma
        }

        val smoothedDeg = ((Math.toDegrees(atan2(sinEma, cosEma)) + 360.0) % 360.0).toFloat()
        val declination = QiblaMath.geomagneticDeclination(userLat, userLon)
        val trueHeading = ((smoothedDeg + declination) + 360f) % 360f

        _state.value = _state.value.copy(
            magneticHeadingDeg = smoothedDeg,
            trueHeadingDeg = trueHeading,
            declinationDeg = declination,
            hasReceivedReading = true
        )
    }

    @Suppress("DEPRECATION")
    private fun getDisplayRotation(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: Surface.ROTATION_0
        } else {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.defaultDisplay.rotation
        }
    }
}
