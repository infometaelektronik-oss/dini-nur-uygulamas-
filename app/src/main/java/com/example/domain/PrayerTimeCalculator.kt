package com.example.domain

import com.example.data.preferences.AsrMethod
import com.example.data.preferences.CalculationMethod
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class VakitType(val key: String, val labelTr: String, val isFardPrayer: Boolean) {
    IMSAK("IMSAK", "İmsak", true),
    GUNES("GUNES", "Güneş", false),
    OGLE("OGLE", "Öğle", true),
    IKINDI("IKINDI", "İkindi", true),
    AKSAM("AKSAM", "Akşam", true),
    YATSI("YATSI", "Yatsı", true)
}

data class DailyPrayerTimes(
    val epochDay: Long,
    val cityName: String,
    val timesMillis: Map<VakitType, Long>,
    val kuslukStartMillis: Long,
    val kuslukEndMillis: Long,
    val evvabinStartMillis: Long,
    val evvabinEndMillis: Long,
    val teheccudStartMillis: Long,
    val teheccudEndMillis: Long
) {
    fun get(vakit: VakitType): Long = timesMillis.getValue(vakit)
}

object PrayerTimeCalculator {

    fun calculate(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        lat: Double,
        lon: Double,
        timeZoneId: String,
        cityName: String,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        kuslukStartOffsetMin: Int = 45,
        kuslukEndBeforeDhuhrMin: Int = 45,
        evvabinOffsetAfterMaghribMin: Int = 15
    ): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0
        val jd = julianDate(year, monthZeroBased + 1, dayOfMonth) - lon / (15.0 * 24.0)

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val decl = darcsin(dsin(e) * dsin(l))
        val eqt = (q / 15.0) - fixHour(ra)

        val dhuhrHour = fixHour(12.0 + tzOffsetHours - lon / 15.0 - eqt)

        val sunriseHour = dhuhrHour - sunAngleTime(0.833, lat, decl)
        val sunsetHour = dhuhrHour + sunAngleTime(0.833, lat, decl)

        val fajrHour = dhuhrHour - sunAngleTime(method.fajrAngle, lat, decl)
        val ishaHour = if (method == CalculationMethod.UMM_AL_QURA) {
            sunsetHour + 1.5
        } else {
            dhuhrHour + sunAngleTime(method.ishaAngle, lat, decl)
        }

        val asrAlt = darccot(asrMethod.shadowFactor.toDouble() + dtan(kotlin.math.abs(lat - decl)))
        val asrHour = dhuhrHour + sunAngleTime(-asrAlt, lat, decl)

        // Diyanet temkin adjustments (subtle standard margins: Güneş -6m, Öğle +5m, İkindi +3m, Akşam +5m)
        val imsakMinAdj = if (method == CalculationMethod.DIYANET) -2 else 0
        val gunesMinAdj = if (method == CalculationMethod.DIYANET) -5 else 0
        val ogleMinAdj = if (method == CalculationMethod.DIYANET) 5 else 0
        val ikindiMinAdj = if (method == CalculationMethod.DIYANET) 3 else 0
        val aksamMinAdj = if (method == CalculationMethod.DIYANET) 5 else 0
        val yatsiMinAdj = if (method == CalculationMethod.DIYANET) 2 else 0

        val baseMidnight = cal.timeInMillis
        fun toMillis(hours: Double, adjMin: Int): Long {
            val totalMinutes = kotlin.math.round(hours * 60.0).toLong() + adjMin
            return baseMidnight + totalMinutes * 60_000L
        }

        val imsakMs = toMillis(fajrHour, imsakMinAdj)
        val gunesMs = toMillis(sunriseHour, gunesMinAdj)
        val ogleMs = toMillis(dhuhrHour, ogleMinAdj)
        val ikindiMs = toMillis(asrHour, ikindiMinAdj)
        val aksamMs = toMillis(sunsetHour, aksamMinAdj)
        val yatsiMs = toMillis(ishaHour, yatsiMinAdj)

        // Nafile windows
        val kuslukStart = gunesMs + kuslukStartOffsetMin * 60_000L
        val kuslukEnd = (ogleMs - kuslukEndBeforeDhuhrMin * 60_000L).coerceAtLeast(kuslukStart + 15 * 60_000L)
        val evvabinStart = aksamMs + evvabinOffsetAfterMaghribMin * 60_000L
        val evvabinEnd = yatsiMs.coerceAtLeast(evvabinStart + 10 * 60_000L)

        // Teheccüd: Gece yarısı (00:00) ile imsak arası
        val teheccudStart = baseMidnight
        val teheccudEnd = imsakMs

        val epochDay = (baseMidnight + tz.getOffset(baseMidnight)) / 86_400_000L

        return DailyPrayerTimes(
            epochDay = epochDay,
            cityName = cityName,
            timesMillis = mapOf(
                VakitType.IMSAK to imsakMs,
                VakitType.GUNES to gunesMs,
                VakitType.OGLE to ogleMs,
                VakitType.IKINDI to ikindiMs,
                VakitType.AKSAM to aksamMs,
                VakitType.YATSI to yatsiMs
            ),
            kuslukStartMillis = kuslukStart,
            kuslukEndMillis = kuslukEnd,
            evvabinStartMillis = evvabinStart,
            evvabinEndMillis = evvabinEnd,
            teheccudStartMillis = teheccudStart,
            teheccudEndMillis = teheccudEnd
        )
    }

    fun calculateForCalendar(
        cal: Calendar,
        lat: Double,
        lon: Double,
        timeZoneId: String,
        cityName: String,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        kuslukStartOffsetMin: Int = 45,
        kuslukEndBeforeDhuhrMin: Int = 45,
        evvabinOffsetAfterMaghribMin: Int = 15
    ): DailyPrayerTimes = calculate(
        year = cal.get(Calendar.YEAR),
        monthZeroBased = cal.get(Calendar.MONTH),
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
        lat = lat,
        lon = lon,
        timeZoneId = timeZoneId,
        cityName = cityName,
        method = method,
        asrMethod = asrMethod,
        kuslukStartOffsetMin = kuslukStartOffsetMin,
        kuslukEndBeforeDhuhrMin = kuslukEndBeforeDhuhrMin,
        evvabinOffsetAfterMaghribMin = evvabinOffsetAfterMaghribMin
    )

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val num = -dsin(angle) - dsin(lat) * dsin(decl)
        val den = dcos(lat) * dcos(decl)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        return darccos(cosVal) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun dsin(d: Double) = sin(degToRad(d))
    private fun dcos(d: Double) = cos(degToRad(d))
    private fun dtan(d: Double) = tan(degToRad(d))
    private fun darcsin(x: Double) = radToDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun darccos(x: Double) = radToDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun darctan2(y: Double, x: Double) = radToDeg(atan2(y, x))
    private fun darccot(x: Double) = radToDeg(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        var r = a % 360.0
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(h: Double): Double {
        var r = h % 24.0
        if (r < 0) r += 24.0
        return r
    }
}
