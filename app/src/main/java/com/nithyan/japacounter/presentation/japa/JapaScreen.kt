package com.nithyan.japacounter.presentation.japa

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nithyan.japacounter.R
import com.nithyan.japacounter.core.designsystem.ErrorScreen
import com.nithyan.japacounter.core.designsystem.LoadingScreen
import com.nithyan.japacounter.core.designsystem.NoMantraSelectedScreen
import com.nithyan.japacounter.core.utils.rememberSmartAudioPlayer
import com.nithyan.japacounter.presentation.autojapa.AutoJapaContent
import com.nithyan.japacounter.presentation.history.formatDurationMs
import com.nithyan.japacounter.service.AutoJapaService
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExitDialogTrigger {
    BACK_NAVIGATION, // Shows "Save & Exit", "Discard & Exit", "Cancel"
    COMPLETE_BUTTON  // Shows "Save & Exit", "Cancel"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JapaScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAutoJapa: () -> Unit,
    modifier: Modifier = Modifier,
    initialAutoMode: Boolean = false,
    viewModel: JapaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val smartAudioPlayer = rememberSmartAudioPlayer()

    var exitDialogTrigger by remember { mutableStateOf<ExitDialogTrigger?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    var pendingActionAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingActionAfterPermission?.invoke()
        }
        pendingActionAfterPermission = null
    }

    val handleBackNavigation = {
        if (uiState.isSessionActive && uiState.currentCount > 0 && !uiState.isSessionComplete) {
            exitDialogTrigger = ExitDialogTrigger.BACK_NAVIGATION
        } else {
            onNavigateBack()
        }
    }

    BackHandler(enabled = uiState.isSessionActive && !uiState.isSessionComplete && uiState.currentCount > 0) {
        exitDialogTrigger = ExitDialogTrigger.BACK_NAVIGATION
    }

    LaunchedEffect(initialAutoMode) {
        if (initialAutoMode) {
            viewModel.setInitialAutoJapaMode(true)
        }
    }

    LaunchedEffect(uiState.isAutoJapaMode) {
        if (uiState.isAutoJapaMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val toneGenerator = remember {
        ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    }

    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
            smartAudioPlayer.stop()
            if (!viewModel.uiState.value.runInBackground) {
                AutoJapaService.stopService(context)
            }
        }
    }

    val triggerHaptic = {
        if (uiState.hapticEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } catch (_: Exception) { }
            } else {
                @Suppress("DEPRECATION")
                try {
                    vibrator.vibrate(50)
                } catch (_: Exception) { }
            }
        }
    }

    val triggerMalaHaptic = {
        if (uiState.hapticEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                } catch (_: Exception) { }
            } else {
                @Suppress("DEPRECATION")
                try {
                    vibrator.vibrate(500)
                } catch (_: Exception) { }
            }
        }
    }

    val triggerSound = {
        if (uiState.soundEnabled) {
            try {
                toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
            } catch (_: Exception) { }
        }
    }

    val triggerMalaSound = {
        if (uiState.malaCompletionSoundEnabled) {
            try {
                toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
            } catch (_: Exception) { }
        }
    }

    val isAnyDialogVisible = exitDialogTrigger != null || showResetConfirmDialog || uiState.showMalaCongratsDialog

    // Local Auto-Japa fallback loop when background service is not running
    LaunchedEffect(
        uiState.isAutoJapaMode, 
        uiState.isAutoCounting, 
        uiState.currentCount, 
        uiState.isSessionActive,
        uiState.bufferTimeMs,
        isAnyDialogVisible
    ) {
        val isServiceRunning = AutoJapaService.serviceState.value.isRunning
        if (!isServiceRunning && uiState.isAutoJapaMode && uiState.isAutoCounting && uiState.mantra != null && !isAnyDialogVisible) {
            val audioDuration = smartAudioPlayer.getMantraDurationMs(uiState.mantra)

            if (uiState.isVoiceEnabled) {
                smartAudioPlayer.playMantra(uiState.mantra!!)
            }

            delay(audioDuration + uiState.bufferTimeMs)

            if (!isAnyDialogVisible) {
                val malaCompleted = viewModel.incrementCount()
                if (malaCompleted) {
                    triggerMalaHaptic()
                    triggerMalaSound()
                } else {
                    triggerHaptic()
                    triggerSound()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = handleBackNavigation) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                },
                actions = {
                    if (uiState.mantra != null) {
                        IconButton(onClick = {
                            smartAudioPlayer.toggleMantra(uiState.mantra!!)
                        }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Play Mantra Voice")
                        }
                    }
                    if (uiState.isSessionActive) {
                        IconButton(onClick = { showResetConfirmDialog = true }) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Session")
                        }
                        IconButton(onClick = { exitDialogTrigger = ExitDialogTrigger.COMPLETE_BUTTON }) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Complete Session")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingScreen()
                uiState.mantra == null -> NoMantraSelectedScreen(onNavigateBack = onNavigateBack, isAutoJapa = uiState.isAutoJapaMode)
                uiState.error != null -> ErrorScreen(message = uiState.error!!)
                uiState.isSessionComplete -> {
                    SessionCompleteSummary(
                        mantraName = uiState.mantra?.name ?: "",
                        repetitionCount = uiState.currentCount,
                        malaCount = uiState.completedMalas,
                        durationMs = uiState.sessionDurationMs,
                        startTimeMs = uiState.sessionStartTimeMs,
                        endTimeMs = uiState.sessionStartTimeMs + uiState.sessionDurationMs,
                        onDone = onNavigateBack
                    )
                }
                uiState.isAutoJapaMode -> {
                    AutoJapaContent(
                        uiState = uiState,
                        audioPlayer = smartAudioPlayer,
                        onNavigateToManualJapa = { viewModel.toggleJapaMode(context) },
                        onToggleAutoCount = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                pendingActionAfterPermission = { viewModel.toggleAutoCounting(context) }
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.toggleAutoCounting(context)
                            }
                        },
                        onToggleVoice = { viewModel.toggleVoiceEnabled(context) },
                        onToggleRunInBackground = { viewModel.toggleRunInBackground(context) },
                        onConfirmRunInBackgroundAndMinimize = {
                            val runAction: () -> Unit = {
                                viewModel.enableAndStartBackgroundJapa(context)
                                (context as? Activity)?.moveTaskToBack(true)
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                pendingActionAfterPermission = runAction
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                runAction()
                            }
                        },
                        onStopBackgroundJapa = {
                            viewModel.stopBackgroundJapa(context)
                        },
                        onBufferChange = { viewModel.updateBufferTimeMs(it, context) },
                        isDialogVisible = isAnyDialogVisible
                    )
                }
                else -> {
                    JapaCounterContent(
                        uiState = uiState,
                        onNavigateToAutoJapa = { viewModel.toggleJapaMode(context) },
                        onCount = {
                            val malaCompleted = viewModel.incrementCount()
                            if (malaCompleted) {
                                triggerMalaHaptic()
                                triggerMalaSound()
                            } else {
                                triggerHaptic()
                                triggerSound()
                            }
                        },
                        onUndo = {
                            viewModel.undoCount()
                            triggerHaptic()
                        },
                        onDismissTutorial = {
                            viewModel.dismissTapTutorial()
                        }
                    )
                }
            }
        }
    }

    if (uiState.showMalaCongratsDialog) {
        AlertDialog(
            onDismissRequest = { /* Cannot close without action */ },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎉", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(id = R.string.congratulations))
                }
            },
            text = {
                Text(
                    text = "You have completed ${uiState.completedMalas} Mala${if (uiState.completedMalas > 1) "s" else ""} (${uiState.completedMalas * uiState.malaSize} Japa repetitions)!\nYour progress has been automatically saved.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissMalaCongratsDialog() }) {
                    Text(stringResource(id = R.string.continue_japa))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.dismissMalaCongratsDialog()
                    viewModel.completeSession(context)
                }) {
                    Text(stringResource(id = R.string.finish_session))
                }
            }
        )
    }

    if (exitDialogTrigger != null) {
        val isBackNav = exitDialogTrigger == ExitDialogTrigger.BACK_NAVIGATION
        AlertDialog(
            onDismissRequest = { exitDialogTrigger = null },
            title = {
                Text(
                    text = stringResource(id = R.string.exit_japa_session_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.exit_japa_session_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        exitDialogTrigger = null
                        viewModel.completeSession(context)
                    }
                ) {
                    Text(stringResource(id = R.string.save_and_exit))
                }
            },
            dismissButton = {
                if (isBackNav) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                exitDialogTrigger = null
                                viewModel.resetSession(context)
                                onNavigateBack()
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(stringResource(id = R.string.discard_and_exit))
                        }
                        TextButton(onClick = { exitDialogTrigger = null }) {
                            Text(stringResource(id = R.string.cancel))
                        }
                    }
                } else {
                    TextButton(onClick = { exitDialogTrigger = null }) {
                        Text(stringResource(id = R.string.cancel))
                    }
                }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text(stringResource(id = R.string.reset_session_title)) },
            text = { Text(stringResource(id = R.string.reset_session_desc)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetSession(context)
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(id = R.string.reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(stringResource(id = R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun JapaCounterContent(
    uiState: JapaUiState,
    onNavigateToAutoJapa: () -> Unit,
    onCount: () -> Unit,
    onUndo: () -> Unit,
    onDismissTutorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val goldColor = Color(0xFFFFD700)
    val scale = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "tutorialBounce")
    val tutorialOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounceY"
    )

    val handleTap = {
        if (!uiState.hasSeenTapTutorial) {
            onDismissTutorial()
        }
        onCount()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top section: Mode Switcher Button & Mantra Name Above Circle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onNavigateToAutoJapa,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "⚡ " + stringResource(id = R.string.switch_to_auto_japa),
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.mantra != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = uiState.mantra.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if (uiState.mantra.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.mantra.text,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }

        // Center Section: Big Sacred Gold Circular Tap Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // First-time tutorial animation above circle
                if (!uiState.hasSeenTapTutorial) {
                    Card(
                        modifier = Modifier
                            .offset(y = tutorialOffsetY.dp)
                            .padding(bottom = 12.dp)
                            .wrapContentWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 8.dp, end = 6.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "👇 " + stringResource(id = R.string.tap_circle_tutorial_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onDismissTutorial,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Tutorial Hint",
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(280.dp)
                        .scale(scale.value)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            handleTap()
                        },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(4.dp, goldColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SelfImprovement,
                            contentDescription = "Chanting Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // BIGGER COUNT NUMBER inside circle
                        Text(
                            text = "${uiState.currentCount}",
                            fontSize = 68.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(id = R.string.total_japa),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = stringResource(id = R.string.tap_to_count),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }

        // Bottom section: Round side count & Total count breakdown + Undo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = stringResource(id = R.string.total_japa) + ": ${uiState.currentCount}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(id = R.string.round_count) + ": ${uiState.completedMalas} " + stringResource(id = R.string.total_malas) + " (${uiState.currentMalaRepetition}/${uiState.malaSize})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (uiState.mantra != null) {
                    val targetMalas = if (uiState.malaSize > 0) uiState.mantra.targetCount / uiState.malaSize else 0
                    Text(
                        text = stringResource(id = R.string.target) + ": ${uiState.mantra.targetCount} " + stringResource(id = R.string.total_japa) + " ($targetMalas " + stringResource(id = R.string.total_malas) + ")",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onUndo,
                enabled = uiState.currentCount > 0,
                modifier = Modifier
                    .background(
                        color = if (uiState.currentCount > 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo Last Count",
                    tint = if (uiState.currentCount > 0) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SessionCompleteSummary(
    mantraName: String,
    repetitionCount: Int,
    malaCount: Int,
    durationMs: Long,
    startTimeMs: Long = 0L,
    endTimeMs: Long = 0L,
    onDone: () -> Unit
) {
    val formattedDuration = formatDurationMs(durationMs)
    val timeFormatter = SimpleDateFormat("h:mm:ss a", Locale.getDefault())
    val startTimeString = if (startTimeMs > 0L) timeFormatter.format(Date(startTimeMs)) else "N/A"
    val endTimeString = if (endTimeMs > 0L) timeFormatter.format(Date(endTimeMs)) else "N/A"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🙏",
            fontSize = 64.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.session_complete),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = mantraName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(28.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatItem(label = stringResource(id = R.string.total_repetitions), value = "$repetitionCount " + stringResource(id = R.string.total_japa))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                StatItem(label = stringResource(id = R.string.completed_malas_rounds), value = "$malaCount " + stringResource(id = R.string.total_malas))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                StatItem(label = stringResource(id = R.string.start_time), value = startTimeString)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                StatItem(label = stringResource(id = R.string.end_time), value = endTimeString)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                StatItem(label = stringResource(id = R.string.duration), value = formattedDuration)
            }
        }
        
        Spacer(modifier = Modifier.height(28.dp))
        
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = CircleShape
        ) {
            Text(stringResource(id = R.string.done), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
