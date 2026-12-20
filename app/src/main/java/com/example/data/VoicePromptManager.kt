package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID

private const val TAG = "StoryPawsVoice"
private const val GEMINI_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val MAX_CACHE_FILES = 24

class VoicePromptManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var activeJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingFallback: Pair<String, VoiceOption>? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isGeneratingVoice = MutableStateFlow(false)
    val isGeneratingVoice: StateFlow<Boolean> = _isGeneratingVoice.asStateFlow()

    private val _activeVoiceId = MutableStateFlow<String?>(null)
    val activeVoiceId: StateFlow<String?> = _activeVoiceId.asStateFlow()

    private val _voiceStatusNotice = MutableStateFlow<String?>(null)
    val voiceStatusNotice: StateFlow<String?> = _voiceStatusNotice.asStateFlow()

    fun clearVoiceStatusNotice() {
        _voiceStatusNotice.value = null
    }

    fun speak(text: String, voice: VoiceOption = VoiceOption.KORE) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return

        stop()
        _activeVoiceId.value = voice.name
        _voiceStatusNotice.value = null

        activeJob = scope.launch {
            val cacheFile = cacheFileFor(voice, cleanText)
            if (cacheFile.exists() && cacheFile.length() > 44L) {
                playAudioFile(cacheFile, voice)
                return@launch
            }

            _isGeneratingVoice.value = true
            try {
                val wavBytes = withTimeout(20_000L) {
                    synthesizeGeminiAudio(cleanText, voice)
                }
                if (wavBytes != null && wavBytes.size > 44) {
                    withContext(Dispatchers.IO) {
                        writeCacheFile(cacheFile, wavBytes)
                    }
                    _isGeneratingVoice.value = false
                    playAudioFile(cacheFile, voice)
                } else {
                    _isGeneratingVoice.value = false
                    _voiceStatusNotice.value = "Using natural device voice while narrator warms up."
                    speakWithDeviceTts(cleanText, voice)
                }
            } catch (e: CancellationException) {
                _isGeneratingVoice.value = false
                throw e
            } catch (e: Exception) {
                _isGeneratingVoice.value = false
                Log.e(TAG, "Gemini TTS failed for voice=${voice.geminiVoiceName}", e)
                _voiceStatusNotice.value = "Using device voice right now. Check connection for studio voices."
                speakWithDeviceTts(cleanText, voice)
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeGeminiAudio(text: String, voice: VoiceOption): ByteArray? =
        withContext(Dispatchers.IO) {
            val model = Firebase.ai.generativeModel(
                modelName = GEMINI_TTS_MODEL,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(voice = Voice(voice.geminiVoiceName))
                }
            )
            val prompt = "Read aloud warmly and expressively for a young child, with natural storytelling pacing and gentle emotion:\n$text"
            val response = model.generateContent(prompt)
            val audioPart = response.candidates
                .firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull() ?: return@withContext null

            val rawBytes = audioPart.inlineData
            if (rawBytes.isEmpty()) return@withContext null

            val mime = audioPart.mimeType.lowercase(Locale.US)
            if (isWavContainer(rawBytes) || mime.contains("wav")) {
                rawBytes
            } else {
                val sampleRate = parseSampleRate(mime)
                wrapPcmAsWav(rawBytes, sampleRate)
            }
        }

    private fun playAudioFile(file: File, voice: VoiceOption) {
        releasePlayer()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    _isSpeaking.value = true
                    _activeVoiceId.value = voice.name
                    mp.start()
                }
                setOnCompletionListener {
                    _isSpeaking.value = false
                    _activeVoiceId.value = null
                    releasePlayer()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                    _isSpeaking.value = false
                    _activeVoiceId.value = null
                    releasePlayer()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play synthesized audio", e)
            _isSpeaking.value = false
            _activeVoiceId.value = null
            releasePlayer()
        }
    }

    private fun speakWithDeviceTts(text: String, voice: VoiceOption) {
        if (tts == null) {
            pendingFallback = text to voice
            initDeviceTts()
            return
        }
        if (!isTtsReady) {
            pendingFallback = text to voice
            return
        }
        applyBestDeviceVoice(voice)
        tts?.stop()
        _activeVoiceId.value = voice.name
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    private fun initDeviceTts() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) {
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeVoiceId.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeVoiceId.value = null
                    }
                })
                pendingFallback?.let { (queuedText, queuedVoice) ->
                    pendingFallback = null
                    applyBestDeviceVoice(queuedVoice)
                    _activeVoiceId.value = queuedVoice.name
                    tts?.speak(queuedText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
                }
            } else {
                pendingFallback = null
                _isSpeaking.value = false
                _activeVoiceId.value = null
            }
        }
    }

    private fun applyBestDeviceVoice(option: VoiceOption) {
        val engine = tts ?: return
        engine.setPitch(option.fallbackPitch)
        engine.setSpeechRate(option.fallbackRate)
        runCatching {
            val candidates = engine.voices
                ?.filter { it.locale?.language == Locale.US.language }
                .orEmpty()
            if (candidates.isNotEmpty()) {
                val sorted = candidates.sortedByDescending { v ->
                    var score = v.quality
                    if (!v.isNetworkConnectionRequired) score += 200
                    if (v.name.contains("neural", ignoreCase = true) ||
                        v.name.contains("wavenet", ignoreCase = true) ||
                        v.name.contains("sfg", ignoreCase = true) ||
                        v.name.contains("tpd", ignoreCase = true)
                    ) score += 150
                    score
                }
                val chosen: AndroidTtsVoice = when (option) {
                    VoiceOption.CHARON -> sorted.firstOrNull {
                        it.name.contains("male", true) || it.name.contains("iom", true) || it.name.contains("tpd", true)
                    } ?: sorted.first()
                    VoiceOption.PUCK -> sorted.getOrNull(1) ?: sorted.first()
                    VoiceOption.AOEDE -> sorted.getOrNull(2) ?: sorted.first()
                    VoiceOption.LEDA -> sorted.getOrNull(3) ?: sorted.first()
                    VoiceOption.KORE -> sorted.first()
                }
                engine.voice = chosen
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        pendingFallback = null
        _isGeneratingVoice.value = false
        releasePlayer()
        tts?.stop()
        _isSpeaking.value = false
        _activeVoiceId.value = null
    }

    fun release() {
        stop()
        scope.cancel()
        tts?.shutdown()
        tts = null
        isTtsReady = false
    }

    private fun releasePlayer() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    private fun cacheFileFor(voice: VoiceOption, text: String): File {
        val dir = File(appContext.cacheDir, "storypaws_tts").apply { mkdirs() }
        val key = "${voice.name}_${text.hashCode().toUInt().toString(16)}"
        return File(dir, "$key.wav")
    }

    private fun writeCacheFile(target: File, bytes: ByteArray) {
        FileOutputStream(target).use { it.write(bytes) }
        val dir = target.parentFile ?: return
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() }.orEmpty()
        if (files.size > MAX_CACHE_FILES) {
            files.drop(MAX_CACHE_FILES).forEach { runCatching { it.delete() } }
        }
    }

    private fun isWavContainer(bytes: ByteArray): Boolean =
        bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

    private fun parseSampleRate(mimeType: String): Int {
        val match = Regex("rate=(\\d+)").find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(8000, 48000) ?: 24000
    }

    private fun wrapPcmAsWav(pcmData: ByteArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()
        val dataSize = pcmData.size
        val totalChunkSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalChunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign)
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return header + pcmData
    }
}
