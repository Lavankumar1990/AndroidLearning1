package com.nithyan.japacounter.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.nithyan.japacounter.MainActivity
import com.nithyan.japacounter.R
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.repository.MantraRepository
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.CompleteJapaSessionUseCase
import com.nithyan.japacounter.domain.usecase.StartJapaSessionUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject

data class AutoJapaServiceState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val mantra: Mantra? = null,
    val currentCount: Int = 0,
    val currentMalaRepetition: Int = 0,
    val completedMalas: Int = 0,
    val malaSize: Int = 108,
    val bufferTimeMs: Long = 1000L,
    val isVoiceEnabled: Boolean = false,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val malaCompletionSoundEnabled: Boolean = true
)

@AndroidEntryPoint
class AutoJapaService : Service() {

    @Inject
    lateinit var mantraRepository: MantraRepository

    @Inject
    lateinit var startJapaSessionUseCase: StartJapaSessionUseCase

    @Inject
    lateinit var completeJapaSessionUseCase: CompleteJapaSessionUseCase

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var countingJob: Job? = null

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private var sessionId: Long = -1L
    private var sessionStartTimeMs: Long = -1L

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    private val toneGenerator: ToneGenerator by lazy {
        ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                tts?.language = Locale.getDefault()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val mantraId = intent.getLongExtra(EXTRA_MANTRA_ID, -1L)
                val bufferMs = intent.getLongExtra(EXTRA_BUFFER_MS, 1000L)
                val isVoice = intent.getBooleanExtra(EXTRA_IS_VOICE, false)
                startAutoJapa(mantraId, bufferMs, isVoice)
            }
            ACTION_PLAY -> resumeAutoJapa()
            ACTION_PAUSE -> pauseAutoJapa()
            ACTION_TOGGLE_PLAY_PAUSE -> {
                if (_serviceState.value.isPaused) resumeAutoJapa() else pauseAutoJapa()
            }
            ACTION_TOGGLE_VOICE -> {
                val newVoice = !_serviceState.value.isVoiceEnabled
                _serviceState.value = _serviceState.value.copy(isVoiceEnabled = newVoice)
                updateNotification()
            }
            ACTION_STOP -> stopAutoJapa()
            ACTION_UPDATE_SETTINGS -> {
                val bufferMs = intent.getLongExtra(EXTRA_BUFFER_MS, _serviceState.value.bufferTimeMs)
                val isVoice = intent.getBooleanExtra(EXTRA_IS_VOICE, _serviceState.value.isVoiceEnabled)
                _serviceState.value = _serviceState.value.copy(bufferTimeMs = bufferMs, isVoiceEnabled = isVoice)
            }
        }
        return START_NOT_STICKY
    }

    private fun startAutoJapa(mantraId: Long, bufferMs: Long, isVoice: Boolean) {
        serviceScope.launch {
            val settings = settingsRepository.userSettings.first()
            val mantra = if (mantraId != -1L) {
                mantraRepository.getMantraById(mantraId).first()
            } else {
                mantraRepository.getMantraById(settings.selectedMantraId).first()
            } ?: mantraRepository.getAllMantras().first().firstOrNull()

            if (mantra == null) {
                stopSelf()
                return@launch
            }

            sessionStartTimeMs = System.currentTimeMillis()
            val malaSize = if (mantra.malaSize > 0) mantra.malaSize else settings.defaultMalaSize

            _serviceState.value = AutoJapaServiceState(
                isRunning = true,
                isPaused = false,
                mantra = mantra,
                currentCount = 0,
                currentMalaRepetition = 0,
                completedMalas = 0,
                malaSize = malaSize,
                bufferTimeMs = bufferMs,
                isVoiceEnabled = isVoice,
                hapticEnabled = settings.hapticEnabled,
                soundEnabled = settings.soundEnabled,
                malaCompletionSoundEnabled = settings.malaCompletionSoundEnabled
            )

            sessionId = startJapaSessionUseCase(mantra.id)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    buildNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, buildNotification())
            }

            runCountingLoop()
        }
    }

    private fun resumeAutoJapa() {
        if (!_serviceState.value.isRunning) return
        _serviceState.value = _serviceState.value.copy(isPaused = false)
        updateNotification()
        runCountingLoop()
    }

    private fun pauseAutoJapa() {
        _serviceState.value = _serviceState.value.copy(isPaused = true)
        countingJob?.cancel()
        updateNotification()
    }

    private fun stopAutoJapa() {
        countingJob?.cancel()
        persistSession()
        _serviceState.value = AutoJapaServiceState(isRunning = false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun runCountingLoop() {
        countingJob?.cancel()
        countingJob = serviceScope.launch {
            while (isActive && _serviceState.value.isRunning && !_serviceState.value.isPaused) {
                val state = _serviceState.value
                val mantra = state.mantra ?: break

                val duration = getMantraDurationMs(mantra)
                if (state.isVoiceEnabled) {
                    playMantraAudioOrTts(mantra)
                }

                delay(duration + state.bufferTimeMs)

                if (isActive && !_serviceState.value.isPaused) {
                    val newCount = state.currentCount + 1
                    var newRep = state.currentMalaRepetition + 1
                    var newMalas = state.completedMalas
                    var malaCompleted = false

                    if (newRep >= state.malaSize) {
                        newRep = 0
                        newMalas += 1
                        malaCompleted = true
                    }

                    _serviceState.value = state.copy(
                        currentCount = newCount,
                        currentMalaRepetition = newRep,
                        completedMalas = newMalas
                    )

                    if (malaCompleted) {
                        triggerHaptic(500)
                        triggerMalaSound()
                    } else {
                        triggerHaptic(50)
                        triggerSound()
                    }

                    persistSession()
                    updateNotification()
                }
            }
        }
    }

    private fun persistSession() {
        val state = _serviceState.value
        val mantra = state.mantra ?: return
        if (sessionId == -1L || state.currentCount <= 0) return

        serviceScope.launch {
            completeJapaSessionUseCase(
                sessionId = sessionId,
                mantraId = mantra.id,
                startTime = sessionStartTimeMs,
                repetitionCount = state.currentCount,
                malaCount = state.completedMalas
            )
        }
    }

    private fun getMantraDurationMs(mantra: Mantra): Long {
        val audioPath = mantra.audioFilePath
        if (!audioPath.isNullOrBlank()) {
            val file = File(audioPath)
            if (file.exists() && file.length() > 0L) {
                return try {
                    val mp = MediaPlayer().apply {
                        setDataSource(file.absolutePath)
                        prepare()
                    }
                    val dur = mp.duration.toLong()
                    mp.release()
                    dur
                } catch (_: Exception) { 2000L }
            }
        }
        val textLength = (if (mantra.text.isNotBlank()) mantra.text else mantra.name).length
        return (textLength * 120L).coerceAtLeast(1800L)
    }

    private fun playMantraAudioOrTts(mantra: Mantra) {
        val audioPath = mantra.audioFilePath
        if (!audioPath.isNullOrBlank()) {
            val file = File(audioPath)
            if (file.exists() && file.length() > 0L) {
                try {
                    MediaPlayer().apply {
                        setDataSource(file.absolutePath)
                        prepare()
                        start()
                        setOnCompletionListener { release() }
                    }
                    return
                } catch (_: Exception) {}
            }
        }

        val speechText = if (mantra.text.isNotBlank()) mantra.text else mantra.name
        if (isTtsReady && tts != null && speechText.isNotBlank()) {
            tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "AUTO_JAPA_SERVICE_SPEECH")
        }
    }

    private fun triggerHaptic(durationMs: Long) {
        if (!_serviceState.value.hapticEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    private fun triggerSound() {
        if (!_serviceState.value.soundEnabled) return
        try {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
        } catch (_: Exception) {}
    }

    private fun triggerMalaSound() {
        if (!_serviceState.value.malaCompletionSoundEnabled) return
        try {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
        } catch (_: Exception) {}
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Auto Japa Service",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ongoing Auto Japa background counting and controls"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(true)
            }
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val state = _serviceState.value
        val mantraName = state.mantra?.name ?: "Mantra"

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_AUTO_JAPA
            putExtra(EXTRA_MANTRA_ID, state.mantra?.id ?: -1L)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val togglePlayPauseIntent = Intent(this, AutoJapaService::class.java).apply {
            action = ACTION_TOGGLE_PLAY_PAUSE
        }
        val togglePendingIntent = PendingIntent.getService(
            this, 1, togglePlayPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleVoiceIntent = Intent(this, AutoJapaService::class.java).apply {
            action = ACTION_TOGGLE_VOICE
        }
        val voicePendingIntent = PendingIntent.getService(
            this, 2, toggleVoiceIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AutoJapaService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 3, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (state.isPaused) "⏸️ Auto Japa Paused - $mantraName" else "⚡ Auto Japa: $mantraName"
        val text = "Total: ${state.currentCount} | Malas: ${state.completedMalas} (${state.currentMalaRepetition}/${state.malaSize})"
        val playPauseIcon = if (state.isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        val playPauseLabel = if (state.isPaused) "Play" else "Pause"

        val voiceIcon = if (state.isVoiceEnabled) android.R.drawable.ic_lock_silent_mode_off else android.R.drawable.ic_lock_silent_mode
        val voiceLabel = if (state.isVoiceEnabled) "Voice On" else "Voice Off"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_japa_counter)
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(playPauseIcon, playPauseLabel, togglePendingIntent)
            .addAction(voiceIcon, voiceLabel, voicePendingIntent)
            .addAction(android.R.drawable.ic_delete, "Stop", stopPendingIntent)
            .build()
    }

    @SuppressLint("MissingPermission")
    private fun updateNotification() {
        if (_serviceState.value.isRunning) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            try {
                manager.notify(NOTIFICATION_ID, buildNotification())
            } catch (_: Exception) {}
        }
    }

    override fun onDestroy() {
        countingJob?.cancel()
        serviceScope.cancel()
        try { toneGenerator.release() } catch (_: Exception) {}
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "auto_japa_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.nithyan.japacounter.ACTION_START"
        const val ACTION_PLAY = "com.nithyan.japacounter.ACTION_PLAY"
        const val ACTION_PAUSE = "com.nithyan.japacounter.ACTION_PAUSE"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.nithyan.japacounter.ACTION_TOGGLE_PLAY_PAUSE"
        const val ACTION_TOGGLE_VOICE = "com.nithyan.japacounter.ACTION_TOGGLE_VOICE"
        const val ACTION_STOP = "com.nithyan.japacounter.ACTION_STOP"
        const val ACTION_UPDATE_SETTINGS = "com.nithyan.japacounter.ACTION_UPDATE_SETTINGS"
        const val ACTION_OPEN_AUTO_JAPA = "com.nithyan.japacounter.ACTION_OPEN_AUTO_JAPA"

        const val EXTRA_MANTRA_ID = "extra_mantra_id"
        const val EXTRA_BUFFER_MS = "extra_buffer_ms"
        const val EXTRA_IS_VOICE = "extra_is_voice"

        private val _serviceState = MutableStateFlow(AutoJapaServiceState())
        val serviceState: StateFlow<AutoJapaServiceState> = _serviceState.asStateFlow()

        fun startService(context: Context, mantraId: Long, bufferMs: Long, isVoice: Boolean) {
            val intent = Intent(context, AutoJapaService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MANTRA_ID, mantraId)
                putExtra(EXTRA_BUFFER_MS, bufferMs)
                putExtra(EXTRA_IS_VOICE, isVoice)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun playService(context: Context) {
            val intent = Intent(context, AutoJapaService::class.java).apply {
                action = ACTION_PLAY
            }
            context.startService(intent)
        }

        fun pauseService(context: Context) {
            val intent = Intent(context, AutoJapaService::class.java).apply {
                action = ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun stopService(context: Context) {
            val intent = Intent(context, AutoJapaService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun updateSettings(context: Context, bufferMs: Long, isVoice: Boolean) {
            val intent = Intent(context, AutoJapaService::class.java).apply {
                action = ACTION_UPDATE_SETTINGS
                putExtra(EXTRA_BUFFER_MS, bufferMs)
                putExtra(EXTRA_IS_VOICE, isVoice)
            }
            context.startService(intent)
        }
    }
}
