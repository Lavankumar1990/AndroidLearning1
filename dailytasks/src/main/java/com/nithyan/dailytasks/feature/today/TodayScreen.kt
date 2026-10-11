package com.nithyan.dailytasks.feature.today

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel = hiltViewModel(),
    onNavigateToAddTask: () -> Unit,
    onNavigateToTaskDetail: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val currentDate = try { LocalDate.parse(state.selectedDate) } catch (_: Exception) { LocalDate.now() }
    val isToday = state.selectedDate == LocalDate.now().toString()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            viewModel.handleIntent(TodayUiIntent.SelectDate(formattedDate))
        },
        currentDate.year,
        currentDate.monthValue - 1,
        currentDate.dayOfMonth
    )

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TodayUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
                is TodayUiEffect.NavigateToAddTaskWithTitle -> onNavigateToAddTask()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = { viewModel.handleIntent(TodayUiIntent.ToggleVoiceInput) },
                    containerColor = if (state.isListening) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        imageVector = if (state.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voice Input"
                    )
                }
                FloatingActionButton(onClick = onNavigateToAddTask) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header Date Section with Today shortcut & Date Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isToday) "Today" else currentDate.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = currentDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isToday) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                viewModel.handleIntent(TodayUiIntent.SelectDate(LocalDate.now().toString()))
                            },
                            label = { Text("Today") }
                        )
                    }
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Pick Date")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Completion Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Completion",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "${state.stats.completedCount} / ${state.stats.totalScheduled} (${state.stats.percentage.toInt()}%)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { if (state.stats.totalScheduled > 0) state.stats.percentage / 100f else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (state.occurrences.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isToday) "No tasks scheduled for today" else "No tasks scheduled for ${currentDate.format(DateTimeFormatter.ofPattern("MMM d"))}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.occurrences, key = { it.id }) { occurrence ->
                        TaskOccurrenceItem(
                            occurrence = occurrence,
                            onStatusChange = { newStatus ->
                                viewModel.handleIntent(TodayUiIntent.UpdateTaskStatus(occurrence.id, newStatus))
                            },
                            onClick = { onNavigateToTaskDetail(occurrence.taskId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskOccurrenceItem(
    occurrence: TaskOccurrence,
    onStatusChange: (TaskStatus) -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = when (occurrence.status) {
                TaskStatus.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                TaskStatus.STARTED -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                TaskStatus.NOT_STARTED -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val nextStatus = when (occurrence.status) {
                        TaskStatus.NOT_STARTED -> TaskStatus.STARTED
                        TaskStatus.STARTED -> TaskStatus.COMPLETED
                        TaskStatus.COMPLETED -> TaskStatus.NOT_STARTED
                    }
                    onStatusChange(nextStatus)
                }
            ) {
                val icon = when (occurrence.status) {
                    TaskStatus.COMPLETED -> Icons.Default.CheckCircle
                    TaskStatus.STARTED -> Icons.Default.Schedule
                    TaskStatus.NOT_STARTED -> Icons.Default.RadioButtonUnchecked
                }
                val tint = when (occurrence.status) {
                    TaskStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                    TaskStatus.STARTED -> MaterialTheme.colorScheme.secondary
                    TaskStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Icon(icon, contentDescription = "Status", tint = tint)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = occurrence.taskTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (occurrence.status == TaskStatus.COMPLETED) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                if (occurrence.taskDescription.isNotBlank()) {
                    Text(
                        text = occurrence.taskDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = occurrence.status.name.replace("_", " "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
