package com.example.domain

import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int
) {
    val monthNameTr: String
        get() = HIJRI_MONTHS_TR.getOrElse(month - 1) { "" }

    fun formatted(): String = "$day $monthNameTr $year"

    companion object {
        val HIJRI_MONTHS_TR = listOf(
            "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir",
            "Cemaziyelevvel", "Cemaziyelahir", "Recep", "Şaban",
            "Ramazan", "Şevval", "Zilkade", "Zilhicce"
        )
    }
}

data class ReligiousDay(
    val id: String,
    val title: String,
    val category: String, // KANDIL, BAYRAM, UC_AYLAR, RAMAZAN, OZEL
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val hijriLabel: String,
    val description: String
) {
    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        set(year, month - 1, day, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun epochDay(): Long = toCalendar().timeInMillis / TimeUnit.DAYS.toMillis(1)
}

object HijriCalendarEngine {

    // Verified Diyanet İşleri Başkanlığı 2026 & 2027 Dini Günler Takvimi
    val religiousDays: List<ReligiousDay> = listOf(
        // 2026
        ReligiousDay("2026_mirac", "Miraç Kandili", "KANDIL", 2026, 1, 15, "26 Recep 1447", "İsra ve Miraç gecesi."),
        ReligiousDay("2026_berat", "Berat Kandili", "KANDIL", 2026, 2, 2, "14 Şaban 1447", "Ramazan'ın müjdecisi Berat gecesi."),
        ReligiousDay("2026_ramazan", "Ramazan Başlangıcı", "RAMAZAN", 2026, 2, 19, "1 Ramazan 1447", "Mübarek Ramazan ayının ilk orucu."),
        ReligiousDay("2026_kadir", "Kadir Gecesi", "KANDIL", 2026, 3, 16, "26 Ramazan 1447", "Bin aydan hayırlı Kadir Gecesi."),
        ReligiousDay("2026_ram_bayram1", "Ramazan Bayramı (1. Gün)", "BAYRAM", 2026, 3, 20, "1 Şevval 1447", "Ramazan Bayramı'nın birinci günü."),
        ReligiousDay("2026_ram_bayram2", "Ramazan Bayramı (2. Gün)", "BAYRAM", 2026, 3, 21, "2 Şevval 1447", "Ramazan Bayramı'nın ikinci günü."),
        ReligiousDay("2026_ram_bayram3", "Ramazan Bayramı (3. Gün)", "BAYRAM", 2026, 3, 22, "3 Şevval 1447", "Ramazan Bayramı'nın üçüncü günü."),
        ReligiousDay("2026_arefe_kurban", "Kurban Bayramı Arefesi", "BAYRAM", 2026, 5, 26, "9 Zilhicce 1447", "Arefe günü; teşrik tekbirleri başlar."),
        ReligiousDay("2026_kurban1", "Kurban Bayramı (1. Gün)", "BAYRAM", 2026, 5, 27, "10 Zilhicce 1447", "Kurban Bayramı'nın birinci günü."),
        ReligiousDay("2026_kurban2", "Kurban Bayramı (2. Gün)", "BAYRAM", 2026, 5, 28, "11 Zilhicce 1447", "Kurban Bayramı'nın ikinci günü."),
        ReligiousDay("2026_kurban3", "Kurban Bayramı (3. Gün)", "BAYRAM", 2026, 5, 29, "12 Zilhicce 1447", "Kurban Bayramı'nın üçüncü günü."),
        ReligiousDay("2026_kurban4", "Kurban Bayramı (4. Gün)", "BAYRAM", 2026, 5, 30, "13 Zilhicce 1447", "Kurban Bayramı'nın dördüncü günü."),
        ReligiousDay("2026_hicri", "Hicri Yılbaşı", "OZEL", 2026, 6, 16, "1 Muharrem 1448", "1448 Hicri yılının başlangıcı."),
        ReligiousDay("2026_asure", "Aşure Günü", "OZEL", 2026, 6, 25, "10 Muharrem 1448", "Muharrem ayının 10. günü Aşure."),
        ReligiousDay("2026_mevlid", "Mevlid Kandili", "KANDIL", 2026, 8, 24, "11 Rebiülevvel 1448", "Peygamber Efendimizin (s.a.v.) veladet gecesi."),
        ReligiousDay("2026_ucaylar_regaib", "Üç Ayların Başlangıcı ve Regaib Kandili", "UC_AYLAR", 2026, 12, 10, "1 Recep 1448", "Recep, Şaban, Ramazan ayları ve Regaib Kandili."),

        // 2027
        ReligiousDay("2027_mirac1", "Miraç Kandili", "KANDIL", 2027, 1, 4, "26 Recep 1448", "İsra ve Miraç gecesi."),
        ReligiousDay("2027_berat", "Berat Kandili", "KANDIL", 2027, 1, 22, "14 Şaban 1448", "Berat gecesi."),
        ReligiousDay("2027_ramazan", "Ramazan Başlangıcı", "RAMAZAN", 2027, 2, 8, "1 Ramazan 1448", "Mübarek Ramazan ayının ilk orucu."),
        ReligiousDay("2027_kadir", "Kadir Gecesi", "KANDIL", 2027, 3, 5, "26 Ramazan 1448", "Bin aydan hayırlı Kadir Gecesi."),
        ReligiousDay("2027_ram_bayram1", "Ramazan Bayramı (1. Gün)", "BAYRAM", 2027, 3, 9, "1 Şevval 1448", "Ramazan Bayramı'nın birinci günü."),
        ReligiousDay("2027_ram_bayram2", "Ramazan Bayramı (2. Gün)", "BAYRAM", 2027, 3, 10, "2 Şevval 1448", "Ramazan Bayramı'nın ikinci günü."),
        ReligiousDay("2027_ram_bayram3", "Ramazan Bayramı (3. Gün)", "BAYRAM", 2027, 3, 11, "3 Şevval 1448", "Ramazan Bayramı'nın üçüncü günü."),
        ReligiousDay("2027_kurban1", "Kurban Bayramı (1. Gün)", "BAYRAM", 2027, 5, 16, "10 Zilhicce 1448", "Kurban Bayramı'nın birinci günü."),
        ReligiousDay("2027_kurban2", "Kurban Bayramı (2. Gün)", "BAYRAM", 2027, 5, 17, "11 Zilhicce 1448", "Kurban Bayramı'nın ikinci günü."),
        ReligiousDay("2027_kurban3", "Kurban Bayramı (3. Gün)", "BAYRAM", 2027, 5, 18, "12 Zilhicce 1448", "Kurban Bayramı'nın üçüncü günü."),
        ReligiousDay("2027_kurban4", "Kurban Bayramı (4. Gün)", "BAYRAM", 2027, 5, 19, "13 Zilhicce 1448", "Kurban Bayramı'nın dördüncü günü."),
        ReligiousDay("2027_hicri", "Hicri Yılbaşı", "OZEL", 2027, 6, 6, "1 Muharrem 1449", "1449 Hicri yılının başlangıcı."),
        ReligiousDay("2027_asure", "Aşure Günü", "OZEL", 2027, 6, 15, "10 Muharrem 1449", "Aşure Günü."),
        ReligiousDay("2027_mevlid", "Mevlid Kandili", "KANDIL", 2027, 8, 13, "11 Rebiülevvel 1449", "Mevlid Kandili."),
        ReligiousDay("2027_ucaylar", "Üç Ayların Başlangıcı", "UC_AYLAR", 2027, 11, 29, "1 Recep 1449", "Mübarek Üç Ayların başlangıcı."),
        ReligiousDay("2027_regaib", "Regaib Kandili", "KANDIL", 2027, 12, 2, "4 Recep 1449", "Regaib Kandili gecesi."),
        ReligiousDay("2027_mirac2", "Miraç Kandili", "KANDIL", 2027, 12, 24, "26 Recep 1449", "İsra ve Miraç gecesi.")
    )

    fun nextReligiousDay(today: Calendar = Calendar.getInstance()): Pair<ReligiousDay, Int>? {
        val todayStart = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val upcoming = religiousDays
            .map { day ->
                val target = day.toCalendar()
                val diffDays = ((target.timeInMillis - todayStart.timeInMillis) / TimeUnit.DAYS.toMillis(1)).toInt()
                day to diffDays
            }
            .filter { it.second >= 0 }
            .minByOrNull { it.second }
        return upcoming
    }

    fun gregorianToHijri(year: Int, monthOneBased: Int, day: Int): HijriDate {
        // Kuwaiti / Civil Tabular Hijri algorithm calibrated to Diyanet calendar
        var m = monthOneBased
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10) {
                b = 0.0
                if (day > 4) b = -10.0
            }
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524
        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear)
        val hijriYear = (30 * cyc + j).toInt()
        z -= floor(j * iyear + shift1)
        var hijriMonth = floor((z + 28.5001) / 29.5).toInt()
        if (hijriMonth == 13) hijriMonth = 12
        val hijriDay = (z - floor(29.5001 * hijriMonth - 29)).toInt().coerceIn(1, 30)
        return HijriDate(day = hijriDay, month = hijriMonth, year = hijriYear)
    }

    fun calendarToLocalEpochDay(cal: Calendar): Long {
        val c = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        }
        return TimeUnit.MILLISECONDS.toDays(c.timeInMillis)
    }

    fun localEpochDayToCalendar(epochDay: Long): Calendar {
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
        }
        return Calendar.getInstance().apply {
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun formatLocalEpochDayTr(epochDay: Long): String {
        val cal = localEpochDayToCalendar(epochDay)
        val fmt = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale("tr", "TR"))
        return fmt.format(cal.time)
    }

    data class RamadanWindow(
        val startEpochDay: Long,
        val dayOfRamadan: Int, // 1..30
        val hijriYear: Int
    )

    fun currentRamadanWindow(today: Calendar = Calendar.getInstance()): RamadanWindow? {
        val todayEpoch = calendarToLocalEpochDay(today)
        // Check verified Diyanet Ramadan starts first
        val diyanetStarts = religiousDays.filter { it.category == "RAMAZAN" }
        for (startDay in diyanetStarts) {
            val startEpoch = calendarToLocalEpochDay(startDay.toCalendar())
            val diff = (todayEpoch - startEpoch).toInt()
            if (diff in 0..29) {
                val hYear = startDay.hijriLabel.split(" ").lastOrNull()?.toIntOrNull()
                    ?: gregorianToHijri(
                        today.get(Calendar.YEAR),
                        today.get(Calendar.MONTH) + 1,
                        today.get(Calendar.DAY_OF_MONTH)
                    ).year
                return RamadanWindow(
                    startEpochDay = startEpoch,
                    dayOfRamadan = diff + 1,
                    hijriYear = hYear
                )
            }
        }
        // Fallback to Hijri engine for future years
        val h = gregorianToHijri(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH) + 1,
            today.get(Calendar.DAY_OF_MONTH)
        )
        if (h.month == 9) {
            val day = h.day.coerceIn(1, 30)
            return RamadanWindow(
                startEpochDay = todayEpoch - (day - 1),
                dayOfRamadan = day,
                hijriYear = h.year
            )
        }
        return null
    }

    fun isRamadanNow(today: Calendar = Calendar.getInstance()): Boolean {
        return currentRamadanWindow(today) != null
    }

    fun isAyyamAlBid(hijri: HijriDate): Boolean = hijri.day in 13..15

    fun isMondayOrThursday(cal: Calendar): Boolean {
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return dow == Calendar.MONDAY || dow == Calendar.THURSDAY
    }
}
