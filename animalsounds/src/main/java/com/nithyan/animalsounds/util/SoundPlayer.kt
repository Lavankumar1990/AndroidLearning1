package com.nithyan.animalsounds.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.RawRes
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lifecycle-aware audio manager using [MediaPlayer] for full-length raw MP3 playback.
 *
 * Ensures clean, guaranteed audio playback for toddlers:
 * - Uses USAGE_MEDIA so sound plays over standard device media volume.
 * - Uses MediaPlayer directly so longer real recordings (up to 13s+) never truncate
 *   or exceed SoundPool's per-clip decoded buffer limit.
 * - Clears playing state automatically when the actual audio finishes (no fixed 1.2s cutoff).
 * - Stops active playback immediately when a new sound is tapped.
 */
class SoundPlayer : DefaultLifecycleObserver {

    private val TAG = "SoundPlayer"

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private var mediaPlayer: MediaPlayer? = null

    private val _currentlyPlayingId = MutableStateFlow<String?>(null)
    val currentlyPlayingId: StateFlow<String?> = _currentlyPlayingId.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var stopRunnable: Runnable? = null

    /**
     * Kept for API compatibility. Raw MP3s are streamed directly via [MediaPlayer]
     * on demand so app startup stays fast and memory usage stays low.
     */
    fun preloadSounds(context: Context, soundResList: List<Int>) {
        // No-op: MediaPlayer plays local raw resources with minimal latency and full length.
    }

    /**
     * Plays the audio associated with [soundItemId].
     */
    fun playSound(
        context: Context,
        soundItemId: String,
        @RawRes soundRes: Int,
        durationMs: Long = 15000L,
        onComplete: () -> Unit = {}
    ) {
        stopCurrentSound()

        _currentlyPlayingId.value = soundItemId
        var safetyTimeoutMs = durationMs

        if (soundRes != 0) {
            var played = false
            try {
                val mp = MediaPlayer.create(context, soundRes)
                if (mp != null) {
                    mediaPlayer = mp
                    if (mp.duration > 0) {
                        safetyTimeoutMs = mp.duration.toLong() + 300L
                    }
                    mp.setOnCompletionListener { player ->
                        if (mediaPlayer == player) {
                            stopRunnable?.let { handler.removeCallbacks(it) }
                            stopRunnable = null
                            mediaPlayer = null
                            if (_currentlyPlayingId.value == soundItemId) {
                                _currentlyPlayingId.value = null
                            }
                            onComplete()
                        }
                        try {
                            player.release()
                        } catch (_: Exception) {}
                    }
                    mp.setOnErrorListener { player, _, _ ->
                        if (mediaPlayer == player) {
                            stopRunnable?.let { handler.removeCallbacks(it) }
                            stopRunnable = null
                            mediaPlayer = null
                            if (_currentlyPlayingId.value == soundItemId) {
                                _currentlyPlayingId.value = null
                            }
                        }
                        try {
                            player.release()
                        } catch (_: Exception) {}
                        true
                    }
                    mp.start()
                    played = true
                } else {
                    // Secondary fallback using Uri resource string
                    val soundUri = "android.resource://${context.packageName}/$soundRes".toUri()
                    val fallbackMp = MediaPlayer().apply {
                        setAudioAttributes(audioAttributes)
                        setDataSource(context, soundUri)
                        prepare()
                        if (duration > 0) {
                            safetyTimeoutMs = duration.toLong() + 300L
                        }
                        setOnCompletionListener { player ->
                            if (mediaPlayer == player) {
                                stopRunnable?.let { handler.removeCallbacks(it) }
                                stopRunnable = null
                                mediaPlayer = null
                                if (_currentlyPlayingId.value == soundItemId) {
                                    _currentlyPlayingId.value = null
                                }
                                onComplete()
                            }
                            try {
                                player.release()
                            } catch (_: Exception) {}
                        }
                        start()
                    }
                    mediaPlayer = fallbackMp
                    played = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "MediaPlayer playback failed: ${e.message}")
            }

            if (!played) {
                playSyntheticTone(frequencyHz = 440.0, durationMs = 600)
                safetyTimeoutMs = 700L
            }
        } else {
            playSyntheticTone(frequencyHz = 440.0, durationMs = 600)
            safetyTimeoutMs = 700L
        }

        // Safety timeout in case a completion callback never arrives
        stopRunnable = Runnable {
            if (_currentlyPlayingId.value == soundItemId) {
                _currentlyPlayingId.value = null
            }
            onComplete()
        }
        handler.postDelayed(stopRunnable!!, safetyTimeoutMs)
    }

    /**
     * Plays a victory jingle for correct answers in Quiz Mode.
     */
    fun playVictorySound() {
        stopCurrentSound()
        _currentlyPlayingId.value = "quiz_victory"
        playSyntheticJingle(frequencies = doubleArrayOf(523.25, 659.25, 783.99, 1046.50), stepDurationMs = 150)
        stopRunnable = Runnable {
            if (_currentlyPlayingId.value == "quiz_victory") {
                _currentlyPlayingId.value = null
            }
        }
        handler.postDelayed(stopRunnable!!, 800)
    }

    /**
     * Plays a try-again tone for incorrect choices in Quiz Mode.
     */
    fun playTryAgainSound() {
        stopCurrentSound()
        _currentlyPlayingId.value = "quiz_retry"
        playSyntheticJingle(frequencies = doubleArrayOf(300.0, 240.0), stepDurationMs = 200)
        stopRunnable = Runnable {
            if (_currentlyPlayingId.value == "quiz_retry") {
                _currentlyPlayingId.value = null
            }
        }
        handler.postDelayed(stopRunnable!!, 500)
    }

    /**
     * Stops current active streams cleanly.
     */
    fun stopCurrentSound() {
        stopRunnable?.let { handler.removeCallbacks(it) }
        stopRunnable = null

        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            } catch (_: Exception) {}
            mediaPlayer = null
        }

        _currentlyPlayingId.value = null
    }

    /**
     * Releases audio resources.
     */
    fun release() {
        stopCurrentSound()
        Log.d(TAG, "SoundPlayer released successfully.")
    }

    override fun onStop(owner: LifecycleOwner) {
        stopCurrentSound()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        release()
    }

    private fun playSyntheticTone(frequencyHz: Double, durationMs: Long) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val angle = 2.0 * PI * frequencyHz * t
                samples[i] = (sin(angle) * 20000).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            handler.postDelayed({
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }, durationMs + 100)
        } catch (e: Exception) {
            Log.e(TAG, "Synthetic tone failed: ${e.message}")
        }
    }

    private fun playSyntheticJingle(frequencies: DoubleArray, stepDurationMs: Long) {
        Thread {
            for (freq in frequencies) {
                playSyntheticTone(freq, stepDurationMs)
                try {
                    Thread.sleep(stepDurationMs)
                } catch (_: InterruptedException) {}
            }
        }.start()
    }
}
