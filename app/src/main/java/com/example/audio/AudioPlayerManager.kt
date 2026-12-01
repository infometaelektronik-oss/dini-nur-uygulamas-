package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentKey: String? = null, // e.g. "quran_1_1", "dua_subhaneke", "esma_1"
    val surahId: Int? = null,
    val ayahNumber: Int? = null,
    val totalAyahsInSurah: Int = 0,
    val statusMessage: String? = null,
    val isOfflineCached: Boolean = false
)

class AudioPlayerManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val okHttp = OkHttpClient()
    private val audioCacheDir = File(context.filesDir, "audio_cache").apply { mkdirs() }

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var qiblaToneTrack: AudioTrack? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var activeSurahQueue: List<Int> = emptyList()
    private var activeSurahId: Int = 1
    private var onQuranPositionChanged: ((Int, Int) -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        scope.launch {
                            if (_state.value.currentKey == utteranceId) {
                                _state.value = _state.value.copy(isPlaying = false, currentKey = null)
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch {
                            _state.value = _state.value.copy(isPlaying = false, currentKey = null)
                        }
                    }
                })
            }
        }
    }

    fun isAyahCached(surahId: Int, ayahNumber: Int, reciter: String = "Alafasy_128kbps"): Boolean {
        return getAyahCacheFile(surahId, ayahNumber, reciter).exists()
    }

    fun isSurahCached(surahId: Int, ayahCount: Int, reciter: String = "Alafasy_128kbps"): Boolean {
        if (ayahCount <= 0) return false
        return (1..ayahCount).all { getAyahCacheFile(surahId, it, reciter).exists() }
    }

    private fun getAyahCacheFile(surahId: Int, ayahNumber: Int, reciter: String): File {
        val s = surahId.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return File(audioCacheDir, "${reciter}_${s}${a}.mp3")
    }

    fun playQuranAyah(
        surahId: Int,
        ayahNumber: Int,
        totalAyahs: Int,
        continuousFromHere: Boolean = true,
        onPositionChanged: ((Int, Int) -> Unit)? = null
    ) {
        this.onQuranPositionChanged = onPositionChanged
        this.activeSurahId = surahId
        this.activeSurahQueue = if (continuousFromHere) (ayahNumber..totalAyahs).toList() else listOf(ayahNumber)
        playNextInQueue(totalAyahs)
    }

    private fun playNextInQueue(totalAyahs: Int) {
        if (activeSurahQueue.isEmpty()) {
            _state.value = AudioPlaybackState(isPlaying = false)
            return
        }
        val ayah = activeSurahQueue.first()
        val surahId = activeSurahId
        val key = "quran_${surahId}_${ayah}"
        onQuranPositionChanged?.invoke(surahId, ayah)

        scope.launch {
            stopCurrentInternal(keepQuranContext = true)
            val cacheFile = getAyahCacheFile(surahId, ayah, "Alafasy_128kbps")
            _state.value = AudioPlaybackState(
                isPlaying = false,
                isLoading = !cacheFile.exists(),
                currentKey = key,
                surahId = surahId,
                ayahNumber = ayah,
                totalAyahsInSurah = totalAyahs,
                statusMessage = if (cacheFile.exists()) "Çevrimdışı önbellekten çalınıyor" else "Ses indiriliyor...",
                isOfflineCached = cacheFile.exists()
            )

            val fileToPlay = if (cacheFile.exists() && cacheFile.length() > 1000L) {
                cacheFile
            } else {
                downloadToCache(surahId, ayah, cacheFile)
            }

            if (fileToPlay != null) {
                startMediaPlayer(fileToPlay, key, surahId, ayah, totalAyahs)
            } else {
                _state.value = AudioPlaybackState(
                    isPlaying = false,
                    isLoading = false,
                    currentKey = null,
                    surahId = surahId,
                    ayahNumber = ayah,
                    totalAyahsInSurah = totalAyahs,
                    statusMessage = "Ses indirilemedi. İnternet bağlantısını kontrol edin."
                )
            }
        }
    }

    private suspend fun downloadToCache(surahId: Int, ayah: Int, target: File): File? = withContext(Dispatchers.IO) {
        runCatching {
            val s = surahId.toString().padStart(3, '0')
            val a = ayah.toString().padStart(3, '0')
            val url = "https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3"
            val req = Request.Builder().url(url).build()
            okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val bytes = resp.body?.bytes() ?: return@runCatching null
                if (bytes.size < 500) return@runCatching null
                val tmp = File(target.parentFile, "${target.name}.tmp")
                tmp.writeBytes(bytes)
                tmp.renameTo(target)
                target
            }
        }.getOrNull()
    }

    suspend fun downloadSurahForOffline(surahId: Int, totalAyahs: Int, onProgress: (Int, Int) -> Unit): Boolean {
        var successCount = 0
        for (ayah in 1..totalAyahs) {
            val file = getAyahCacheFile(surahId, ayah, "Alafasy_128kbps")
            if (file.exists() && file.length() > 1000L) {
                successCount++
            } else {
                if (downloadToCache(surahId, ayah, file) != null) successCount++
            }
            onProgress(ayah, totalAyahs)
        }
        return successCount == totalAyahs
    }

    private fun startMediaPlayer(file: File, key: String, surahId: Int, ayah: Int, totalAyahs: Int) {
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { player ->
                    player.start()
                    _state.value = AudioPlaybackState(
                        isPlaying = true,
                        isLoading = false,
                        currentKey = key,
                        surahId = surahId,
                        ayahNumber = ayah,
                        totalAyahsInSurah = totalAyahs,
                        statusMessage = "Okunuyor • ${surahId}. Sure ${ayah}. Ayet",
                        isOfflineCached = true
                    )
                }
                setOnCompletionListener {
                    if (activeSurahQueue.size > 1) {
                        activeSurahQueue = activeSurahQueue.drop(1)
                        playNextInQueue(totalAyahs)
                    } else {
                        activeSurahQueue = emptyList()
                        _state.value = AudioPlaybackState(
                            isPlaying = false,
                            surahId = surahId,
                            ayahNumber = ayah,
                            totalAyahsInSurah = totalAyahs,
                            statusMessage = "Tamamlandı"
                        )
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = AudioPlaybackState(isPlaying = false, statusMessage = "Oynatma hatası")
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.value = AudioPlaybackState(isPlaying = false, statusMessage = "Oynatma başlatılamadı")
        }
    }

    fun speakText(key: String, arabicText: String, fallbackTurkishText: String = "") {
        stopAll()
        if (!ttsReady) {
            _state.value = AudioPlaybackState(statusMessage = "Ses motoru hazırlanıyor...")
            return
        }
        val arLocale = Locale("ar")
        val langSupport = tts?.isLanguageAvailable(arLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        val textToSpeak: String
        if (langSupport >= TextToSpeech.LANG_AVAILABLE) {
            tts?.language = arLocale
            textToSpeak = arabicText
        } else {
            tts?.language = Locale("tr", "TR")
            textToSpeak = fallbackTurkishText.ifBlank { arabicText }
        }
        tts?.setSpeechRate(0.92f)
        _state.value = AudioPlaybackState(
            isPlaying = true,
            currentKey = key,
            statusMessage = "Sesli okunuyor..."
        )
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, key)
    }

    fun playQiblaAlignedCue() {
        playShortChime(freqHz = 880.0, durationMs = 160)
        if (ttsReady) {
            tts?.language = Locale("tr", "TR")
            tts?.setSpeechRate(1.0f)
            tts?.speak("Kıble bu yönde", TextToSpeech.QUEUE_FLUSH, null, "qibla_aligned")
        }
    }

    fun stopQiblaCue() {
        runCatching {
            qiblaToneTrack?.stop()
            qiblaToneTrack?.release()
            qiblaToneTrack = null
        }
        if (ttsReady) {
            tts?.stop()
        }
    }

    fun playShortChime(freqHz: Double = 660.0, durationMs: Int = 220) {
        scope.launch(Dispatchers.Default) {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs / 1000.0).toInt()
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val env = if (i < count / 10) i.toDouble() / (count / 10)
                    else 1.0 - (i.toDouble() / count)
                    samples[i] = (sin(2.0 * PI * i * freqHz / sampleRate) * 14000 * env).toInt().toShort()
                }
                val track = AudioTrack(
                    AudioManager.STREAM_NOTIFICATION,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    samples.size * 2,
                    AudioTrack.MODE_STATIC
                )
                track.write(samples, 0, samples.size)
                track.play()
                qiblaToneTrack = track
            }
        }
    }

    fun pauseOrResume() {
        val mp = mediaPlayer
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false, statusMessage = "Duraklatıldı")
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true, statusMessage = "Devam ediyor")
            }
        } else {
            stopAll()
        }
    }

    private fun stopCurrentInternal(keepQuranContext: Boolean) {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        if (ttsReady) tts?.stop()
        if (!keepQuranContext) {
            activeSurahQueue = emptyList()
        }
    }

    fun stopAll() {
        stopCurrentInternal(keepQuranContext = false)
        _state.value = AudioPlaybackState(isPlaying = false)
    }

    fun release() {
        stopAll()
        stopQiblaCue()
        tts?.shutdown()
    }
}
