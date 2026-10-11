package com.nithyan.japacounter.presentation.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nithyan.japacounter.R
import com.nithyan.japacounter.core.designsystem.EmptyScreen
import com.nithyan.japacounter.core.designsystem.ErrorScreen
import com.nithyan.japacounter.core.designsystem.LoadingScreen
import com.nithyan.japacounter.core.utils.shareTextReport
import com.nithyan.japacounter.domain.model.Mantra
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSessionDetail: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAddManualDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.japa_history)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                },
                actions = {
                    if (uiState.groupedSessions.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val reportText = buildJapaHistoryReport(uiState.groupedSessions)
                                shareTextReport(
                                    context = context,
                                    reportTitle = "Japa Practice History Report",
                                    reportText = reportText
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(id = R.string.share_japa_report)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.mantras.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddManualDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(stringResource(id = R.string.add_manual_count)) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingScreen()
                uiState.error != null -> ErrorScreen(message = uiState.error!!)
                uiState.groupedSessions.isEmpty() -> EmptyScreen(
                    title = "No Japa History Yet",
                    message = "Your completed Japa sessions, daily repetitions, and Malas will be recorded here as you practice."
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        uiState.groupedSessions.forEach { (dateInMillis, sessionsWithMantra) ->
                            stickyHeader {
                                DateHeader(dateInMillis = dateInMillis)
                            }
                            items(sessionsWithMantra, key = { it.session.id }) { item ->
                                SessionHistoryCard(
                                    sessionWithMantra = item,
                                    onClick = { onNavigateToSessionDetail(item.session.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddManualDialog) {
        AddManualJapaDialog(
            mantras = uiState.mantras,
            onAddManualSession = { mantraId, count ->
                viewModel.addManualSession(mantraId, count, System.currentTimeMillis())
                showAddManualDialog = false
            },
            onDismiss = { showAddManualDialog = false }
        )
    }
}

@Composable
fun AddManualJapaDialog(
    mantras: List<Mantra>,
    onAddManualSession: (Long, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMantraId by remember(mantras) { mutableLongStateOf(mantras.firstOrNull()?.id ?: -1L) }
    var countText by remember { mutableStateOf("108") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(id = R.string.add_manual_japa_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Select Mantra
                Text(
                    text = stringResource(id = R.string.select_japa_mantra),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(mantras, key = { it.id }) { mantra ->
                        val isSelected = mantra.id == selectedMantraId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMantraId = mantra.id },
                            colors = if (isSelected)
                                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            else
                                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedMantraId = mantra.id }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = mantra.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Japa Count Field
                OutlinedTextField(
                    value = countText,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            countText = newValue
                        }
                    },
                    label = { Text(stringResource(id = R.string.japa_count)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = countText.toIntOrNull() ?: 0
                    if (selectedMantraId != -1L && count > 0) {
                        onAddManualSession(selectedMantraId, count)
                    }
                },
                enabled = selectedMantraId != -1L && (countText.toIntOrNull() ?: 0) > 0
            ) {
                Text(stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel))
            }
        }
    )
}

private fun buildJapaHistoryReport(
    groupedSessions: Map<Long, List<JapaSessionWithMantra>>
): String {
    val dateFormatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

    val totalSessions = groupedSessions.values.sumOf { it.size }
    val totalRepetitions = groupedSessions.values.flatten().sumOf { it.session.repetitionCount }
    val totalMalas = groupedSessions.values.flatten().sumOf { it.session.malaCount }

    val sb = StringBuilder()
    sb.append("🙏 *Japa Counter - Spiritual Practice Report* 🙏\n\n")
    sb.append("📊 *Summary Overview*\n")
    sb.append("• Practice Days Recorded: ${groupedSessions.size}\n")
    sb.append("• Total Sessions Completed: $totalSessions\n")
    sb.append("• Total Japa Repetitions: $totalRepetitions\n")
    sb.append("• Total Malas Completed: $totalMalas\n\n")

    sb.append("📅 *Session Breakdown by Date*\n")
    groupedSessions.forEach { (dateInMillis, sessions) ->
        val dateStr = dateFormatter.format(Date(dateInMillis))
        val dayReps = sessions.sumOf { it.session.repetitionCount }
        val dayMalas = sessions.sumOf { it.session.malaCount }
        sb.append("━━━━ $dateStr ━━━━\n")
        sb.append("Daily Total: $dayReps Japa ($dayMalas Malas)\n")
        sessions.forEach { item ->
            val startTime = if (item.session.startTime > 0L) timeFormatter.format(Date(item.session.startTime)) else "-"
            val duration = formatDurationMs(item.session.duration)
            sb.append(" • ${item.mantraName}: ${item.session.repetitionCount} Japa (${item.session.malaCount} Malas) at $startTime [⏱️ $duration]\n")
        }
        sb.append("\n")
    }

    sb.append("✨ Tracked with peace and devotion using Japa Counter app 🙏")
    return sb.toString()
}

@Composable
fun DateHeader(dateInMillis: Long) {
    val formatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    val dateString = formatter.format(Date(dateInMillis))

    Text(
        text = dateString,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun SessionHistoryCard(
    sessionWithMantra: JapaSessionWithMantra,
    onClick: () -> Unit = {}
) {
    val session = sessionWithMantra.session
    val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    val startTimeString = if (session.startTime > 0L) timeFormatter.format(Date(session.startTime)) else "-"
    val endTimeString = if (session.endTime > 0L) timeFormatter.format(Date(session.endTime)) else "-"
    val timeRangeText = if (startTimeString == "-" && endTimeString == "-") "-" else "$startTimeString - $endTimeString"
    val formattedDuration = formatDurationMs(session.duration)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = sessionWithMantra.mantraName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${session.repetitionCount} " + stringResource(id = R.string.total_japa),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🕒 $timeRangeText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${session.malaCount} " + stringResource(id = R.string.total_malas),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape
            ) {
                Text(
                    text = "⏱️ " + stringResource(id = R.string.duration) + ": $formattedDuration",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
