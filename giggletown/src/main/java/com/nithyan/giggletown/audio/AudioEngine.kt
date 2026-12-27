package com.nithyan.giggletown.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import kotlin.concurrent.thread

/**
 * Audio Engine for GiggleTown ABCs & 1-100.
 * Uses lightweight ToneGenerator for instant, zero-memory tap & pop sound effects,
 * TextToSpeech for toddler voiceovers, and MediaPlayer for real animal sound clips.
 * Completely crash-proof.
 */
class AudioEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private var toneGen: ToneGenerator? = null

    private var animalPlayer: MediaPlayer? = null
    private var stopAnimalRunnable: Runnable? = null

    @Volatile
    private var pendingUtteranceId: String? = null
    @Volatile
    private var pendingAnimalSoundResId: Int? = null
    @Volatile
    private var pendingAnimalMaxDurationMs: Long = DEFAULT_ANIMAL_MAX_DURATION_MS

    private val _isMuted = mutableStateOf(false)
    val isMutedState: State<Boolean> get() = _isMuted

    var isMuted: Boolean
        get() = _isMuted.value
        set(value) {
            _isMuted.value = value
            if (value) {
                stopSpeech()
                stopAnimalSound()
            }
        }

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Throwable) {
            isTtsReady = false
        }

        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 75)
        } catch (e: Throwable) {
            toneGen = null
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            try {
                val result = tts?.setLanguage(Locale.US)
                tts?.setSpeechRate(0.85f) // Slower friendly rate for toddlers
                tts?.setPitch(1.2f)       // High cheerful pitch
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}

                    override fun onDone(utteranceId: String?) {
                        triggerPendingAnimalSound(utteranceId)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        triggerPendingAnimalSound(utteranceId)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        triggerPendingAnimalSound(utteranceId)
                    }
                })
                isTtsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            } catch (e: Throwable) {
                isTtsReady = false
            }
        } else {
            isTtsReady = false
        }
    }

    private fun triggerPendingAnimalSound(completedUtteranceId: String?) {
        if (completedUtteranceId == null || completedUtteranceId != pendingUtteranceId) return
        val soundResId = pendingAnimalSoundResId
        val maxDurationMs = pendingAnimalMaxDurationMs
        clearPendingAnimalSound()
        if (soundResId != null && !_isMuted.value) {
            playAnimalSound(soundResId, maxDurationMs)
        }
    }

    private fun clearPendingAnimalSound() {
        pendingUtteranceId = null
        pendingAnimalSoundResId = null
    }

    private fun runOnMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    fun speak(text: String, queueMode: Int = TextToSpeech.QUEUE_FLUSH) {
        clearPendingAnimalSound()
        if (_isMuted.value || !isTtsReady || tts == null) return
        try {
            tts?.speak(text, queueMode, null, "GiggleTown_Speech_${System.nanoTime()}")
        } catch (e: Throwable) {
            // Fail-safe protection
        }
    }

    fun speakLetterPair(upper: String, lower: String, word: String) {
        speak("Big $upper, little $lower! $upper is for $word!")
    }

    fun speakNumber(number: Int) {
        speak("$number")
    }

    /**
     * Speaks a phrase and then plays a real animal sound immediately after TTS finishes.
     * Falls back to playing the animal sound right away if TTS is unavailable.
     */
    fun speakAndPlayAnimal(
        text: String,
        @RawRes soundResId: Int,
        maxDurationMs: Long = DEFAULT_ANIMAL_MAX_DURATION_MS
    ) {
        stopAnimalSound()
        clearPendingAnimalSound()
        if (_isMuted.value) return

        if (!isTtsReady || tts == null) {
            playAnimalSound(soundResId, maxDurationMs)
            return
        }

        val utteranceId = "GiggleTown_Animal_${System.nanoTime()}"
        pendingUtteranceId = utteranceId
        pendingAnimalSoundResId = soundResId
        pendingAnimalMaxDurationMs = maxDurationMs

        try {
            val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (result != TextToSpeech.SUCCESS) {
                clearPendingAnimalSound()
                playAnimalSound(soundResId, maxDurationMs)
            }
        } catch (e: Throwable) {
            clearPendingAnimalSound()
            playAnimalSound(soundResId, maxDurationMs)
        }
    }

    /**
     * Plays a real animal sound from res/raw, stopping any currently playing animal clip first.
     */
    fun playAnimalSound(
        @RawRes soundResId: Int,
        maxDurationMs: Long = DEFAULT_ANIMAL_MAX_DURATION_MS
    ) {
        if (_isMuted.value) return
        runOnMain {
            if (_isMuted.value) return@runOnMain
            stopAnimalSoundInternal()
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    val afd = appContext.resources.openRawResourceFd(soundResId) ?: return@runOnMain
                    afd.use { descriptor ->
                        setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                    }
                    setOnCompletionListener { mp ->
                        if (animalPlayer === mp) {
                            stopAnimalSoundInternal()
                        } else {
                            safeRelease(mp)
                        }
                    }
                    setOnErrorListener { mp, _, _ ->
                        if (animalPlayer === mp) {
                            stopAnimalSoundInternal()
                        } else {
                            safeRelease(mp)
                        }
                        true
                    }
                    prepare()
                    start()
                }
                animalPlayer = player

                if (maxDurationMs > 0L) {
                    val runnable = Runnable {
                        if (animalPlayer === player) {
                            stopAnimalSoundInternal()
                        }
                    }
                    stopAnimalRunnable = runnable
                    mainHandler.postDelayed(runnable, maxDurationMs)
                }
            } catch (e: Throwable) {
                stopAnimalSoundInternal()
            }
        }
    }

    fun stopAnimalSound() {
        clearPendingAnimalSound()
        runOnMain {
            stopAnimalSoundInternal()
        }
    }

    private fun stopAnimalSoundInternal() {
        stopAnimalRunnable?.let { mainHandler.removeCallbacks(it) }
        stopAnimalRunnable = null
        val player = animalPlayer
        animalPlayer = null
        safeRelease(player)
    }

    private fun safeRelease(player: MediaPlayer?) {
        if (player == null) return
        try {
            if (player.isPlaying) {
                player.stop()
            }
        } catch (e: Throwable) {
            // Safe cleanup
        }
        try {
            player.release()
        } catch (e: Throwable) {
            // Safe cleanup
        }
    }

    fun stopSpeech() {
        clearPendingAnimalSound()
        try {
            if (tts?.isSpeaking == true) {
                tts?.stop()
            }
        } catch (e: Throwable) {
            // Fail-safe protection
        }
    }

    fun playSoundEffect(type: String) {
        if (_isMuted.value) return
        thread {
            try {
                val tg = toneGen
                if (tg != null) {
                    when (type) {
                        "button_tap" -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
                        "pop" -> tg.startTone(ToneGenerator.TONE_CDMA_PIP, 80)
                        "success" -> {
                            tg.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
                            Thread.sleep(70)
                            tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                        }
                        "train_whistle" -> {
                            tg.startTone(ToneGenerator.TONE_DTMF_D, 180)
                        }
                        "star_chime" -> {
                            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 90)
                        }
                        else -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
                    }
                }
            } catch (e: Throwable) {
                // Fail-safe tone protection
            }
        }
    }

    fun shutdown() {
        stopAnimalSound()
        try {
            stopSpeech()
            tts?.shutdown()
        } catch (e: Throwable) {
            // Safe cleanup
        } finally {
            tts = null
            isTtsReady = false
        }

        try {
            toneGen?.release()
        } catch (e: Throwable) {
            // Safe cleanup
        } finally {
            toneGen = null
        }
    }

    companion object {
        const val DEFAULT_ANIMAL_MAX_DURATION_MS = 4500L
    }
}

@Composable
fun rememberAudioEngine(): AudioEngine {
    val context = LocalContext.current
    val audioEngine = remember { AudioEngine(context) }

    DisposableEffect(audioEngine) {
        onDispose {
            audioEngine.shutdown()
        }
    }

    return audioEngine
}