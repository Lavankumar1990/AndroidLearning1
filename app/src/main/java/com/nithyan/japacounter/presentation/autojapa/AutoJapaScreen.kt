package com.nithyan.japacounter.presentation.autojapa

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.japacounter.R
import com.nithyan.japacounter.core.utils.SmartAudioPlayer
import com.nithyan.japacounter.presentation.japa.JapaScreen
import com.nithyan.japacounter.presentation.japa.JapaUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AutoJapaScreen(
    onNavigateBack: () -> Unit,
    onNavigateToManualJapa: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    JapaScreen(
        onNavigateBack = onNavigateBack,
        onNavigateToAutoJapa = {},
        initialAutoMode = true,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoJapaContent(
    uiState: JapaUiState,
    audioPlayer: SmartAudioPlayer,
    onNavigateToManualJapa: () -> Unit,
    onToggleAutoCount: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleRunInBackground: () -> Unit,
    onConfirmRunInBackgroundAndMinimize: () -> Unit = {},
    onStopBackgroundJapa: () -> Unit = {},
    onBufferChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isDialogVisible: Boolean = false
) {
    var showBackgroundBottomSheet by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val audioDuration = audioPlayer.getMantraDurationMs(uiState.mantra)
    val totalTimePerRepMs = (audioDuration + uiState.bufferTimeMs).coerceAtLeast(500L)
    val totalTimePerRepSeconds = totalTimePerRepMs / 1000.0
    val autoBorderColor = Color(0xFFFF9800) // Saffron Amber

    // Single Japa Completion Timer & Progress Ring
    val cycleProgress = remember { Animatable(0f) }
    var remainingTimeMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(uiState.isAutoCounting, uiState.currentCount, isDialogVisible) {
        if (uiState.isAutoCounting && !isDialogVisible) {
            cycleProgress.snapTo(0f)
            remainingTimeMs = totalTimePerRepMs
            
            val animJob = launch {
                cycleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = totalTimePerRepMs.toInt(),
                        easing = LinearEasing
                    )
                )
            }

            var elapsed = 0L
            val step = 100L
            while (elapsed < totalTimePerRepMs && uiState.isAutoCounting && !isDialogVisible) {
                remainingTimeMs = (totalTimePerRepMs - elapsed).coerceAtLeast(0L)
                delay(step)
                elapsed += step
            }
            animJob.cancel()
        } else {
            cycleProgress.snapTo(0f)
            remainingTimeMs = 0L
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section: Mode Switch Button & Mantra Details
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = onNavigateToManualJapa,
                    label = { Text("📿 " + stringResource(id = R.string.switch_to_manual_japa), fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    shape = CircleShape,
                    modifier = Modifier.height(36.dp)
                )
            }

            Text(
                text = uiState.mantra?.name ?: "",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
            if (uiState.mantra?.text?.isNotBlank() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.mantra.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Central Visualizer Circle with Saffron Amber Border & Single Japa Progress Ring
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Sweep Progress Ring for One Japa
            if (uiState.isAutoCounting) {
                CircularProgressIndicator(
                    progress = { cycleProgress.value },
                    modifier = Modifier.fillMaxSize(),
                    color = autoBorderColor,
                    trackColor = autoBorderColor.copy(alpha = 0.2f),
                    strokeWidth = 8.dp
                )
            }

            Box(
                modifier = Modifier
                    .size(256.dp)
                    .scale(if (uiState.isAutoCounting) pulseScale else 1f)
                    .clip(CircleShape)
                    .background(
                        if (uiState.isAutoCounting) 
                            MaterialTheme.colorScheme.tertiaryContainer 
                        else 
                            MaterialTheme.colorScheme.primaryContainer
                    )
                    .border(
                        width = 4.dp,
                        color = autoBorderColor,
                        shape = CircleShape
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (uiState.isAutoCounting) "⚡ " + stringResource(id = R.string.auto_playing) else "⏸️ " + stringResource(id = R.string.auto_japa_paused),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.total_malas) + " ${uiState.completedMalas + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${uiState.currentMalaRepetition}",
                            fontSize = 58.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = " / ${uiState.malaSize}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(id = R.string.total_japa) + ": ${uiState.currentCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }

                    if (uiState.isAutoCounting) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "⏱️ " + stringResource(id = R.string.next_japa_in) + ": ${String.format(Locale.getDefault(), "%.1f", remainingTimeMs / 1000.0)}s",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auto Japa Controls Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Speak Voice Audio Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.mantra_voice_audio),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (uiState.isVoiceEnabled) "Voice Speech On" else "Voice Speech Off (Default)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleVoice) {
                        Icon(
                            imageVector = if (uiState.isVoiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Voice Toggle",
                            tint = if (uiState.isVoiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                }

                HorizontalDivider()

                // Run in Background Button Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(id = R.string.run_in_background),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(id = R.string.run_in_background_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showBackgroundBottomSheet = true },
                        shape = CircleShape,
                        border = BorderStroke(
                            1.5.dp, 
                            if (uiState.runInBackground && uiState.isAutoCounting) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(
                            text = if (uiState.runInBackground && uiState.isAutoCounting) "⚡ Active" else "🔔 Run",
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.runInBackground && uiState.isAutoCounting) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider()

                // Buffer Delay Controls
                Column {
                    Text(
                        text = stringResource(id = R.string.buffer_delay),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(0L to "0s", 500L to "0.5s", 1000L to "1.0s", 2000L to "2.0s", 3000L to "3.0s")
                        options.forEach { (bufferMs, label) ->
                            FilterChip(
                                selected = uiState.bufferTimeMs == bufferMs,
                                onClick = { onBufferChange(bufferMs) },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(id = R.string.single_japa_timer),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", totalTimePerRepSeconds)}s " + stringResource(id = R.string.per_chant),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.voice) + " (${String.format(Locale.getDefault(), "%.1f", audioDuration / 1000.0)}s) + " + stringResource(id = R.string.buffer) + " (${String.format(Locale.getDefault(), "%.1f", uiState.bufferTimeMs / 1000.0)}s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (uiState.isAutoCounting) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { cycleProgress.value },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = autoBorderColor,
                            trackColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Start / Pause Floating Control Button
        Button(
            onClick = onToggleAutoCount,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.isAutoCounting) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (uiState.isAutoCounting) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (uiState.isAutoCounting) stringResource(id = R.string.pause_auto_japa) else stringResource(id = R.string.start_auto_japa),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Modal Bottom Sheet Dialog for "Run in Background"
    if (showBackgroundBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBackgroundBottomSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.run_in_background_bottom_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(id = R.string.run_in_background_bottom_sheet_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        showBackgroundBottomSheet = false
                        onConfirmRunInBackgroundAndMinimize()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.confirm_run_background_close_app),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState.runInBackground) {
                    OutlinedButton(
                        onClick = {
                            showBackgroundBottomSheet = false
                            onStopBackgroundJapa()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(
                            text = stringResource(id = R.string.stop_background_japa),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = { showBackgroundBottomSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(id = R.string.cancel))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
