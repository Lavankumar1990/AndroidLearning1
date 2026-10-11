package com.nithyan.japacounter.presentation.mantra

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nithyan.japacounter.R
import com.nithyan.japacounter.core.designsystem.EmptyScreen
import com.nithyan.japacounter.core.designsystem.ErrorScreen
import com.nithyan.japacounter.core.designsystem.LoadingScreen
import com.nithyan.japacounter.core.utils.MantraAudioRecorder
import com.nithyan.japacounter.core.utils.rememberSmartAudioPlayer
import com.nithyan.japacounter.domain.model.Mantra
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantraScreen(
    onNavigateBack: () -> Unit,
    onStartJapa: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: MantraViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val addEditError by viewModel.addEditMantraError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val audioPlayer = rememberSmartAudioPlayer()

    var showAddDialog by remember { mutableStateOf(false) }
    var mantraToView by remember { mutableStateOf<Mantra?>(null) }
    var mantraToEdit by remember { mutableStateOf<Mantra?>(null) }
    var mantraToDelete by remember { mutableStateOf<Mantra?>(null) }
    var voiceTargetField by remember { mutableStateOf<String?>(null) }
    var voiceCapturedData by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Speech to Text Launcher (used ONLY inside the Add/Edit dialog)
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()

            if (!spokenText.isNullOrBlank() && voiceTargetField != null) {
                voiceCapturedData = Pair(voiceTargetField!!, spokenText)
                showAddDialog = true
            }
        }
    }

    val launchVoiceInput = { targetField: String ->
        voiceTargetField = targetField
        val prompt = if (targetField == "NAME") "Speak Mantra Name..." else "Speak Full Mantra..."
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice speech recognition is not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.mantras)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Mantra")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingScreen()
                uiState.error != null -> ErrorScreen(message = uiState.error!!)
                uiState.mantras.isEmpty() -> EmptyScreen(
                    title = "Begin Your Spiritual Journey",
                    message = "You have no mantras saved yet. Tap '+' to add your first sacred mantra.",
                    actionLabel = "Add Mantra",
                    onActionClick = { showAddDialog = true }
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.mantras, key = { it.id }) { mantra ->
                            val isSelected = mantra.id == uiState.selectedMantraId
                            val isPlaying = audioPlayer.isMantraPlaying(mantra)
                            MantraCard(
                                mantra = mantra,
                                isSelected = isSelected,
                                isPlaying = isPlaying,
                                onSpeak = {
                                    audioPlayer.toggleMantra(mantra)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(mantra) },
                                onView = { mantraToView = mantra },
                                onStartJapa = {
                                    viewModel.selectMantra(mantra.id)
                                    onStartJapa(mantra.id)
                                },
                                onEdit = { mantraToEdit = mantra },
                                onDelete = { mantraToDelete = mantra },
                                onClick = {
                                    viewModel.selectMantra(mantra.id)
                                    mantraToView = mantra
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (mantraToView != null) {
        val mantra = mantraToView!!
        val isSelected = mantra.id == uiState.selectedMantraId
        val isPlaying = audioPlayer.isMantraPlaying(mantra)

        ViewMantraDetailsDialog(
            mantra = mantra,
            isSelected = isSelected,
            isPlaying = isPlaying,
            onSpeak = { audioPlayer.toggleMantra(mantra) },
            onStartJapa = {
                viewModel.selectMantra(mantra.id)
                val id = mantra.id
                mantraToView = null
                onStartJapa(id)
            },
            onEdit = {
                mantraToEdit = mantra
                mantraToView = null
            },
            onDismiss = { mantraToView = null }
        )
    }

    if (showAddDialog || mantraToEdit != null || voiceCapturedData != null) {
        AddEditMantraDialog(
            mantra = mantraToEdit,
            initialVoiceData = voiceCapturedData,
            error = addEditError,
            onLaunchVoice = launchVoiceInput,
            onDismiss = {
                showAddDialog = false
                mantraToEdit = null
                voiceCapturedData = null
                viewModel.clearError()
            },
            onSave = { name, text, target, malaSize, audioPath ->
                if (mantraToEdit != null) {
                    viewModel.updateMantra(mantraToEdit!!, name, text, target, malaSize, audioPath)
                } else {
                    viewModel.addMantra(name, text, target, malaSize, audioPath)
                }
                if (addEditError == null) {
                    showAddDialog = false
                    mantraToEdit = null
                    voiceCapturedData = null
                }
            }
        )
    }

    if (mantraToDelete != null) {
        AlertDialog(
            onDismissRequest = { mantraToDelete = null },
            title = { Text(stringResource(id = R.string.delete_mantra_title)) },
            text = { Text(stringResource(id = R.string.delete_mantra_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMantra(mantraToDelete!!)
                        mantraToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(id = R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { mantraToDelete = null }) {
                    Text(stringResource(id = R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun ViewMantraDetailsDialog(
    mantra: Mantra,
    isSelected: Boolean,
    isPlaying: Boolean,
    onSpeak: () -> Unit,
    onStartJapa: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit
) {
    val roundsGoal = if (mantra.malaSize > 0) mantra.targetCount / mantra.malaSize else 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_japa_counter),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = mantra.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(id = R.string.mantra_details),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (mantra.text.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mantra.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(id = R.string.target),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$roundsGoal " + stringResource(id = R.string.total_malas) + " (${mantra.targetCount} " + stringResource(id = R.string.total_japa) + ")",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(id = R.string.mala_size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${mantra.malaSize}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!mantra.audioFilePath.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🎙️ " + stringResource(id = R.string.voice_recorded),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            IconButton(onClick = onSpeak) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Play Mantra Voice",
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(id = R.string.edit_mantra))
                }
                Button(onClick = onStartJapa) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(id = R.string.start_japa))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel))
            }
        }
    )
}

@Composable
fun MantraCard(
    mantra: Mantra,
    isSelected: Boolean,
    isPlaying: Boolean = false,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit,
    onView: () -> Unit = {},
    onStartJapa: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = if (isSelected) 
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) 
        else 
            CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mantra.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                if (mantra.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mantra.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val roundsGoal = if (mantra.malaSize > 0) mantra.targetCount / mantra.malaSize else 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.target) + ": $roundsGoal " + stringResource(id = R.string.total_malas),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(id = R.string.mala_size) + ": ${mantra.malaSize}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (!mantra.audioFilePath.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "🎙️ " + stringResource(id = R.string.voice_recorded),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))

            // Action Buttons Row on the right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isPlaying) "Pause Mantra Audio" else "Speak / Play Mantra Audio",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (mantra.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (mantra.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (mantra.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Box {
                    IconButton(
                        onClick = { expanded = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.view_details)) },
                            onClick = {
                                expanded = false
                                onView()
                            },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.start_japa)) },
                            onClick = {
                                expanded = false
                                onStartJapa()
                            },
                            leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.edit_mantra)) },
                            onClick = {
                                expanded = false
                                onEdit()
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.delete)) },
                            onClick = {
                                expanded = false
                                onDelete()
                            },
                            leadingIcon = { 
                                Icon(
                                    Icons.Default.Delete, 
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                ) 
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditMantraDialog(
    mantra: Mantra?,
    initialVoiceData: Pair<String, String>? = null,
    error: String?,
    onLaunchVoice: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, text: String, target: Int, malaSize: Int, audioPath: String?) -> Unit
) {
    val context = LocalContext.current
    val audioRecorder = remember { MantraAudioRecorder(context) }
    val audioPlayer = rememberSmartAudioPlayer()

    var name by remember(mantra) {
        mutableStateOf(mantra?.name ?: "")
    }
    var text by remember(mantra) {
        mutableStateOf(mantra?.text ?: "")
    }

    LaunchedEffect(initialVoiceData) {
        if (initialVoiceData != null) {
            val (fieldTag, spokenText) = initialVoiceData
            if (fieldTag == "NAME") {
                name = spokenText
            } else if (fieldTag == "TEXT") {
                text = spokenText
            }
        }
    }

    var roundsCount by remember(mantra) {
        val initialRounds = if (mantra != null && mantra.malaSize > 0) {
            mantra.targetCount / mantra.malaSize
        } else {
            16
        }
        mutableStateOf(initialRounds.toString())
    }

    var malaSize by remember(mantra) {
        mutableStateOf(mantra?.malaSize?.toString() ?: "108")
    }

    val calculatedTarget = remember(roundsCount, malaSize) {
        val rounds = roundsCount.toIntOrNull() ?: 16
        val mala = malaSize.toIntOrNull() ?: 108
        rounds * mala
    }

    var audioPath by remember { mutableStateOf(mantra?.audioFilePath) }
    var currentRecFile by remember { mutableStateOf<File?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    val previewMantra = remember(name, text, audioPath) {
        Mantra(name = name, text = text, targetCount = 10800, audioFilePath = audioPath)
    }
    val isPlayingPreview = audioPlayer.isMantraPlaying(previewMantra)

    val startRecordingAction = {
        val recFile = File(context.filesDir, "mantra_audio_${System.currentTimeMillis()}.mp4")
        currentRecFile = recFile
        val success = audioRecorder.startRecording(recFile)
        if (success) {
            audioPath = recFile.absolutePath
            isRecording = true
        } else {
            Toast.makeText(context, "Could not start recording. Check microphone.", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startRecordingAction()
        } else {
            Toast.makeText(context, "Microphone permission is required to record audio", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopRecording()
            audioPlayer.stop()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (mantra == null) "Add Mantra" else "Edit Mantra") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (initialVoiceData != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Voice Recognized for ${if (initialVoiceData.first == "NAME") "Name" else "Full Mantra"}! Review & confirm.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(id = R.string.name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { onLaunchVoice("NAME") }) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input for Name"
                            )
                        }
                    }
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(id = R.string.full_mantra_optional)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    trailingIcon = {
                        IconButton(onClick = { onLaunchVoice("TEXT") }) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input for Full Mantra"
                            )
                        }
                    }
                )

                // Voice Recording for Mantra Section
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.record_mantra_voice),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (isRecording) {
                            RecordingAnimationIndicator()
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isRecording) {
                                Button(
                                    onClick = {
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED

                                        if (hasPermission) {
                                            startRecordingAction()
                                        } else {
                                            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (audioPath == null) stringResource(id = R.string.record_audio) else stringResource(id = R.string.re_record))
                                }
                            } else {
                                Button(
                                    onClick = {
                                        audioRecorder.stopRecording()
                                        isRecording = false
                                        val recFile = currentRecFile ?: audioPath?.let { File(it) }
                                        if (recFile != null && recFile.exists() && recFile.length() > 0L) {
                                            audioPath = recFile.absolutePath
                                            Toast.makeText(context, "Mantra voice recorded successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Recording was too short. Please try again.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(id = R.string.stop_recording))
                                }
                            }

                            if (!audioPath.isNullOrBlank() && !isRecording) {
                                IconButton(onClick = {
                                    audioPlayer.toggleMantra(previewMantra)
                                }) {
                                    Icon(
                                        imageVector = if (isPlayingPreview) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlayingPreview) "Pause Recorded Audio" else "Play Recorded Audio",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { 
                                    audioPlayer.stop()
                                    audioPath = null 
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Recorded Audio", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = roundsCount,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) roundsCount = it },
                        label = { Text(stringResource(id = R.string.round_count)) },
                        supportingText = {
                            Text("$calculatedTarget " + stringResource(id = R.string.total_japa) + " " + stringResource(id = R.string.target))
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = malaSize,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) malaSize = it },
                        label = { Text(stringResource(id = R.string.mala_size)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rounds = roundsCount.toIntOrNull() ?: 16
                    val mala = malaSize.toIntOrNull() ?: 108
                    val target = rounds * mala
                    onSave(name, text, target, mala, audioPath)
                },
                enabled = name.isNotBlank() && !isRecording
            ) {
                Text(if (initialVoiceData != null) stringResource(id = R.string.confirm_and_save) else stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel))
            }
        }
    )
}

@Composable
fun RecordingAnimationIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "recording_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = 8.dp.value,
        targetValue = 26.dp.value,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2Height by infiniteTransition.animateFloat(
        initialValue = 22.dp.value,
        targetValue = 10.dp.value,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3Height by infiniteTransition.animateFloat(
        initialValue = 12.dp.value,
        targetValue = 28.dp.value,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.small
            )
            .padding(10.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.error,
            shape = CircleShape,
            modifier = Modifier
                .size(14.dp)
                .scale(pulseScale)
        ) {}

        Text(
            text = "Recording Mantra Voice...",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.height(28.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.error,
                shape = CircleShape,
                modifier = Modifier
                    .width(4.dp)
                    .height(bar1Height.dp)
            ) {}
            Surface(
                color = MaterialTheme.colorScheme.error,
                shape = CircleShape,
                modifier = Modifier
                    .width(4.dp)
                    .height(bar2Height.dp)
            ) {}
            Surface(
                color = MaterialTheme.colorScheme.error,
                shape = CircleShape,
                modifier = Modifier
                    .width(4.dp)
                    .height(bar3Height.dp)
            ) {}
        }
    }
}
