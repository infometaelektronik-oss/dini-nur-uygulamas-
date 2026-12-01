package com.example.data.content

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RawAyah(
    val n: Int,
    val j: Int,
    val p: Int,
    val ar: String,
    val tr: String,
    val ro: String = ""
)

@Serializable
data class RawSurah(
    val id: Int,
    val arName: String,
    val type: String,
    val ayahs: List<RawAyah>
)

data class SurahInfo(
    val id: Int,
    val nameTr: String,
    val nameAr: String,
    val revelationTypeTr: String,
    val ayahCount: Int,
    val startJuz: Int,
    val ayahs: List<RawAyah>
)

data class JuzStartInfo(
    val juzNumber: Int,
    val surahId: Int,
    val surahNameTr: String,
    val ayahNumber: Int
)

data class QuranSearchHit(
    val surahId: Int,
    val surahNameTr: String,
    val ayahNumber: Int,
    val textAr: String,
    val textTr: String,
    val textReading: String = ""
)

class QuranRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    @Volatile
    private var cachedSurahs: List<SurahInfo>? = null
    @Volatile
    private var cachedJuzStarts: List<JuzStartInfo>? = null

    suspend fun getAllSurahs(): List<SurahInfo> {
        cachedSurahs?.let { return it }
        return mutex.withLock {
            cachedSurahs?.let { return it }
            withContext(Dispatchers.IO) {
                val rawJson = context.assets.open("quran.json").bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val parsed = json.decodeFromString<List<RawSurah>>(rawJson)
                val mapped = parsed.map { s ->
                    SurahInfo(
                        id = s.id,
                        nameTr = TURKISH_SURAH_NAMES.getOrElse(s.id - 1) { "Sure ${s.id}" },
                        nameAr = s.arName,
                        revelationTypeTr = if (s.type.equals("Meccan", true)) "Mekkî" else "Medenî",
                        ayahCount = s.ayahs.size,
                        startJuz = s.ayahs.firstOrNull()?.j ?: 1,
                        ayahs = s.ayahs
                    )
                }
                cachedSurahs = mapped
                mapped
            }
        }
    }

    suspend fun getSurah(surahId: Int): SurahInfo? {
        return getAllSurahs().firstOrNull { it.id == surahId }
    }

    suspend fun getAllJuzStarts(): List<JuzStartInfo> {
        cachedJuzStarts?.let { return it }
        val surahs = getAllSurahs()
        val found = linkedMapOf<Int, JuzStartInfo>()
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                if (ayah.j in 1..30 && !found.containsKey(ayah.j)) {
                    found[ayah.j] = JuzStartInfo(
                        juzNumber = ayah.j,
                        surahId = surah.id,
                        surahNameTr = surah.nameTr,
                        ayahNumber = ayah.n
                    )
                    if (found.size == 30) break
                }
            }
            if (found.size == 30) break
        }
        val list = (1..30).map { j ->
            found[j] ?: JuzStartInfo(j, 1, "Fâtiha", 1)
        }
        cachedJuzStarts = list
        return list
    }

    suspend fun getJuzStart(juzNumber: Int): JuzStartInfo {
        val safe = juzNumber.coerceIn(1, 30)
        return getAllJuzStarts().first { it.juzNumber == safe }
    }

    suspend fun searchVerses(query: String, limit: Int = 60): List<QuranSearchHit> = withContext(Dispatchers.Default) {
        val trimmed = query.trim().lowercase()
        if (trimmed.length < 2) return@withContext emptyList()
        val results = mutableListOf<QuranSearchHit>()
        for (surah in getAllSurahs()) {
            for (ayah in surah.ayahs) {
                if (ayah.tr.lowercase().contains(trimmed) ||
                    ayah.ro.lowercase().contains(trimmed) ||
                    ayah.ar.contains(query.trim())
                ) {
                    results.add(
                        QuranSearchHit(
                            surahId = surah.id,
                            surahNameTr = surah.nameTr,
                            ayahNumber = ayah.n,
                            textAr = ayah.ar,
                            textTr = ayah.tr,
                            textReading = ayah.ro
                        )
                    )
                    if (results.size >= limit) return@withContext results
                }
            }
        }
        results
    }

    fun getEveryAyahUrl(surahId: Int, ayahNumber: Int, reciter: String = "Alafasy_128kbps"): String {
        val s = surahId.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$reciter/$s$a.mp3"
    }

    companion object {
        val TURKISH_SURAH_NAMES = listOf(
            "Fâtiha", "Bakara", "Âl-i İmrân", "Nisâ", "Mâide", "En'âm", "A'râf", "Enfâl", "Tevbe", "Yûnus",
            "Hûd", "Yûsuf", "Ra'd", "İbrâhim", "Hicr", "Nahl", "İsrâ", "Kehf", "Meryem", "Tâhâ",
            "Enbiyâ", "Hac", "Mü'minûn", "Nûr", "Furkân", "Şuarâ", "Neml", "Kasas", "Ankebût", "Rûm",
            "Lokmân", "Secde", "Ahzâb", "Sebe'", "Fâtır", "Yâsîn", "Sâffât", "Sâd", "Zümer", "Mü'min",
            "Fussilet", "Şûrâ", "Zuhruf", "Duhân", "Câsiye", "Ahkâf", "Muhammed", "Fetih", "Hucurât", "Kâf",
            "Zâriyât", "Tûr", "Necm", "Kamer", "Rahmân", "Vâkıa", "Hadîd", "Mücâdele", "Haşr", "Mümtehine",
            "Saff", "Cum'a", "Münâfikûn", "Tegâbün", "Talâk", "Tahrîm", "Mülk", "Kalem", "Hâkka", "Meâric",
            "Nûh", "Cin", "Müzzemmil", "Müddessir", "Kıyâmet", "İnsân", "Mürselât", "Nebe'", "Nâziât", "Abese",
            "Tekvîr", "İnfitâr", "Mutaffifîn", "İnşikâk", "Bürûc", "Târık", "A'lâ", "Gâşiye", "Fecr", "Beled",
            "Şems", "Leyl", "Duhâ", "İnşirâh", "Tîn", "Alak", "Kadir", "Beyyine", "Zilzâl", "Âdiyât",
            "Kâria", "Tekâsür", "Asr", "Hümeze", "Fîl", "Kureyş", "Mâûn", "Kevser", "Kâfirûn", "Nasr",
            "Tebbet", "İhlâs", "Felak", "Nâs"
        )
    }
}
