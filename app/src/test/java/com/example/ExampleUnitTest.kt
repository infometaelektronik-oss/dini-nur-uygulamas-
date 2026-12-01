package com.example

import com.example.data.content.EsmaulHusnaData
import com.example.data.content.PrayerGuideData
import com.example.data.content.RawSurah
import com.example.data.preferences.AsrMethod
import com.example.data.preferences.CalculationMethod
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaMath
import com.example.domain.TurkeyCities
import com.example.domain.VakitType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun `istanbul qibla bearing and prayer times are valid`() {
        val istanbul = TurkeyCities.findById(34)
        val bearing = QiblaMath.qiblaBearingTrueNorth(istanbul.lat, istanbul.lon)
        assertTrue("Expected bearing ~151.6, got $bearing", bearing in 148f..155f)

        val times = PrayerTimeCalculator.calculate(
            year = 2026,
            monthZeroBased = 11,
            dayOfMonth = 1,
            lat = istanbul.lat,
            lon = istanbul.lon,
            timeZoneId = istanbul.timeZoneId,
            cityName = istanbul.name,
            method = CalculationMethod.DIYANET,
            asrMethod = AsrMethod.HANAFI
        )
        assertTrue(times.get(VakitType.IMSAK) < times.get(VakitType.GUNES))
        assertTrue(times.get(VakitType.GUNES) < times.kuslukStartMillis)
        assertTrue(times.kuslukStartMillis < times.kuslukEndMillis)
        assertTrue(times.kuslukEndMillis < times.get(VakitType.OGLE))
        assertTrue(times.get(VakitType.OGLE) < times.get(VakitType.IKINDI))
        assertTrue(times.get(VakitType.IKINDI) < times.get(VakitType.AKSAM))
        assertTrue(times.get(VakitType.AKSAM) < times.evvabinStartMillis)
        assertTrue(times.evvabinStartMillis <= times.get(VakitType.YATSI))
    }

    @Test
    fun `offline quran esma and prayer guide datasets are complete`() {
        val candidates = listOf(
            File("src/main/assets/quran.json"),
            File("app/src/main/assets/quran.json")
        )
        val quranFile = candidates.first { it.exists() }
        val json = Json { ignoreUnknownKeys = true }
        val surahs = json.decodeFromString<List<RawSurah>>(quranFile.readText(Charsets.UTF_8))

        assertEquals(114, surahs.size)
        assertEquals(6236, surahs.sumOf { it.ayahs.size })
        val allAyahs = surahs.flatMap { it.ayahs }
        assertTrue("Every ayah must have Turkish reading (ro)", allAyahs.all { it.ro.isNotBlank() })
        assertTrue("Turkish reading must be distinct from Arabic", allAyahs.all { it.ro != it.ar })
        assertEquals((1..30).toSet(), allAyahs.map { it.j }.toSet())
        assertEquals(99, EsmaulHusnaData.allNames.size)
        assertTrue(PrayerGuideData.prayerDuas.size >= 18)
        assertTrue(PrayerGuideData.namazGuides.size >= 8)
        assertTrue(HijriCalendarEngine.religiousDays.isNotEmpty())
        assertEquals(88, TurkeyCities.cities.size)
    }

    @Test
    fun `ramadan window detects diyanet dates accurately`() {
        val day1 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.FEBRUARY, 19, 12, 0, 0)
        }
        val window1 = HijriCalendarEngine.currentRamadanWindow(day1)
        assertEquals(1, window1?.dayOfRamadan)
        assertEquals(1447, window1?.hijriYear)

        val day26 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.MARCH, 16, 12, 0, 0)
        }
        assertEquals(26, HijriCalendarEngine.currentRamadanWindow(day26)?.dayOfRamadan)

        val nonRamadan = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 1, 12, 0, 0)
        }
        assertEquals(null, HijriCalendarEngine.currentRamadanWindow(nonRamadan))
    }
}
