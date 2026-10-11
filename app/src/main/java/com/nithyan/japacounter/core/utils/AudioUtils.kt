package com.nithyan.japacounter.core.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.nithyan.japacounter.domain.model.Mantra
import java.io.File
import java.util.Locale

class MantraAudioRecorder(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null

    fun startRecording(outputFile: File): Boolean {
        stopRecording()
        
        return try {
            outputFile.parentFile?.mkdirs()

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            stopRecording()
            false
        }
    }

    fun stopRecording(): Boolean {
        return try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
            true
        } catch (e: Exception) {
            e.printStackTrace()
            try { mediaRecorder?.release() } catch (_: Exception) {}
            mediaRecorder = null
            false
        }
    }
}

class MantraAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    var isPlaying by mutableStateOf(false)
        private set

    fun playAudio(file: File, onCompletion: (() -> Unit)? = null) {
        stopAudio()
        if (!file.exists() || file.length() == 0L) {
            isPlaying = false
            onCompletion?.invoke()
            return
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    this@MantraAudioPlayer.isPlaying = false
                    onCompletion?.invoke()
                }
                start()
            }
            isPlaying = true
        } catch (e: Exception) {
            e.printStackTrace()
            isPlaying = false
            onCompletion?.invoke()
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            isPlaying = false
        }
    }

    fun getAudioDurationMs(filePath: String?): Long {
        if (filePath.isNullOrBlank()) return 0L
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) return 0L

        return try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
            }
            val duration = mp.duration.toLong()
            mp.release()
            duration
        } catch (_: Exception) {
            0L
        }
    }
}

@Composable
fun rememberSmartAudioPlayer(): SmartAudioPlayer {
    val context = LocalContext.current
    val player = remember { SmartAudioPlayer(context) }

    DisposableEffect(context) {
        onDispose {
            player.release()
        }
    }

    return player
}

class SmartAudioPlayer(context: Context) {
    private val audioPlayer = MantraAudioPlayer()
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    var isPlaying by mutableStateOf(false)
        private set

    private var currentlyPlayingId by mutableStateOf<String?>(null)

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                tts?.language = Locale.getDefault()
            }
        }
    }

    fun toggleMantra(mantra: Mantra, onCompletion: (() -> Unit)? = null) {
        val mantraIdentifier = mantra.audioFilePath ?: mantra.name
        if (isPlaying && currentlyPlayingId == mantraIdentifier) {
            stop()
            return
        }
        playMantra(mantra, onCompletion)
    }

    fun playMantra(mantra: Mantra, onCompletion: (() -> Unit)? = null) {
        stop()
        val mantraIdentifier = mantra.audioFilePath ?: mantra.name
        currentlyPlayingId = mantraIdentifier

        val audioPath = mantra.audioFilePath
        if (!audioPath.isNullOrBlank()) {
            val file = File(audioPath)
            if (file.exists() && file.length() > 0L) {
                isPlaying = true
                audioPlayer.playAudio(file) {
                    isPlaying = false
                    currentlyPlayingId = null
                    onCompletion?.invoke()
                }
                return
            }
        }

        // Fallback to Text-To-Speech
        val speechText = if (mantra.text.isNotBlank()) mantra.text else mantra.name
        if (isTtsReady && tts != null && speechText.isNotBlank()) {
            isPlaying = true
            tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "SMART_MANTRA_SPEECH")
            isPlaying = false
            currentlyPlayingId = null
            onCompletion?.invoke()
        } else {
            isPlaying = false
            currentlyPlayingId = null
            onCompletion?.invoke()
        }
    }

    fun isMantraPlaying(mantra: Mantra?): Boolean {
        if (mantra == null) return isPlaying
        val identifier = mantra.audioFilePath ?: mantra.name
        return isPlaying && currentlyPlayingId == identifier
    }

    fun getMantraDurationMs(mantra: Mantra?): Long {
        if (mantra == null) return 2000L
        val recordedDuration = audioPlayer.getAudioDurationMs(mantra.audioFilePath)
        if (recordedDuration > 0L) {
            return recordedDuration
        }
        val textLength = (if (mantra.text.isNotBlank()) mantra.text else mantra.name).length
        return (textLength * 120L).coerceAtLeast(1800L)
    }

    fun stop() {
        audioPlayer.stopAudio()
        if (isTtsReady) {
            tts?.stop()
        }
        isPlaying = false
        currentlyPlayingId = null
    }

    fun release() {
        stop()
        if (isTtsReady) {
            tts?.shutdown()
        }
    }
}
