package com.nithyan.japacounter.presentation.sadhana

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nithyan.japacounter.R
import com.nithyan.japacounter.core.designsystem.ErrorScreen
import com.nithyan.japacounter.core.designsystem.LoadingScreen
import com.nithyan.japacounter.domain.model.DEFAULT_SADHANA_SUGGESTIONS
import com.nithyan.japacounter.domain.model.SadhanaItem
import com.nithyan.japacounter.domain.model.SadhanaSuggestion
import com.nithyan.japacounter.domain.model.SadhanaTask

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SadhanaScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SadhanaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<SadhanaTask?>(null) }
    var taskToDelete by remember { mutableStateOf<SadhanaTask?>(null) }
    var itemToUpdateRecord by remember { mutableStateOf<SadhanaItem?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(id = R.string.sadhana_tracker),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(id = R.string.daily_sadhana_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(id = R.string.add_sadhana_task)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(id = R.string.add_sadhana_task)) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                uiState.isLoading -> LoadingScreen()
                uiState.error != null -> ErrorScreen(message = uiState.error!!)
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Date Bar Header
                        SadhanaDateBar(
                            dateDisplay = viewModel.formatDateForDisplay(uiState.selectedDate),
                            isToday = uiState.isToday,
                            onPreviousDay = { viewModel.goToPreviousDay() },
                            onNextDay = { viewModel.goToNextDay() },
                            onTodayClick = { viewModel.goToToday() }
                        )

                        // Progress Card Header
                        SadhanaDailyProgressCard(
                            completedCount = uiState.completedCount,
                            totalCount = uiState.totalCount,
                            progressPercentage = uiState.progressPercentage
                        )

                        // Tasks List
                        if (uiState.items.isEmpty()) {
                            SadhanaEmptyState(
                                onAddClick = { showAddDialog = true }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.items, key = { it.task.id }) { item ->
                                    SadhanaTaskCard(
                                        item = item,
                                        onToggleStatus = { viewModel.toggleStatus(item) },
                                        onIncrementCount = {
                                            viewModel.updateAchievedValue(item, item.achievedValue + 1)
                                        },
                                        onDecrementCount = {
                                            if (item.achievedValue > 0) {
                                                viewModel.updateAchievedValue(item, item.achievedValue - 1)
                                            }
                                        },
                                        onOpenDetail = { itemToUpdateRecord = item },
                                        onEditTask = { taskToEdit = item.task },
                                        onDeleteTask = { taskToDelete = item.task }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Sadhana Task Dialog
    if (showAddDialog) {
        CreateOrEditSadhanaTaskDialog(
            initialTask = null,
            onSave = { title, desc, target, unit, category ->
                viewModel.addSadhanaTask(title, desc, target, unit, category)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // Edit Sadhana Task Master Dialog
    taskToEdit?.let { task ->
        CreateOrEditSadhanaTaskDialog(
            initialTask = task,
            onSave = { title, desc, target, unit, category ->
                viewModel.updateSadhanaTask(
                    task.copy(
                        title = title,
                        description = desc,
                        targetValue = target,
                        unit = unit,
                        category = category
                    )
                )
                taskToEdit = null
            },
            onDismiss = { taskToEdit = null }
        )
    }

    // Delete Confirmation Dialog
    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text(stringResource(id = R.string.delete_sadhana_task)) },
            text = { Text(stringResource(id = R.string.delete_sadhana_task_confirm, task.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSadhanaTask(task)
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(id = R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text(stringResource(id = R.string.cancel))
                }
            }
        )
    }

    // Update Daily Record Dialog
    itemToUpdateRecord?.let { item ->
        UpdateDailySadhanaRecordDialog(
            item = item,
            onUpdateValue = { newValue ->
                viewModel.updateAchievedValue(item, newValue)
                itemToUpdateRecord = null
            },
            onToggleStatus = {
                viewModel.toggleStatus(item)
                itemToUpdateRecord = null
            },
            onDismiss = { itemToUpdateRecord = null }
        )
    }
}

@Composable
fun SadhanaDateBar(
    dateDisplay: String,
    isToday: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous Day"
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.clickable { if (!isToday) onTodayClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dateDisplay,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!isToday) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(id = R.string.go_to_today),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onNextDay) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next Day"
                )
            }
        }
    }
}

@Composable
fun SadhanaDailyProgressCard(
    completedCount: Int,
    totalCount: Int,
    progressPercentage: Float
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.sadhana_progress_today),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "$completedCount / $totalCount " + stringResource(id = R.string.tasks_completed),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${(progressPercentage * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progressPercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SadhanaTaskCard(
    item: SadhanaItem,
    onToggleStatus: () -> Unit,
    onIncrementCount: () -> Unit,
    onDecrementCount: () -> Unit,
    onOpenDetail: () -> Unit,
    onEditTask: () -> Unit,
    onDeleteTask: () -> Unit
) {
    val task = item.task
    val isCompleted = item.isCompleted
    val isNumericTarget = task.targetValue > 1 || task.unit != "Yes/No"
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onOpenDetail,
                onLongClick = { showMenu = true }
            ),
        colors = if (isCompleted) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
        } else {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 1.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Toggle Button (Yes/No or Checkbox)
                IconButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.size(40.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Pending",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title and Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Category Chip
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = task.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Target Info
                        Text(
                            text = if (task.unit == "Yes/No") stringResource(id = R.string.daily_status_yes_no) else "${item.achievedValue} / ${task.targetValue} ${task.unit}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Action / Options Menu
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options"
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.update_today_status)) },
                            leadingIcon = { Icon(Icons.Default.Check, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onOpenDetail()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.edit_sadhana_task)) },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onEditTask()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.delete_sadhana_task)) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onDeleteTask()
                            }
                        )
                    }
                }
            }

            // Numeric Target Quick Stepper Controls
            if (isNumericTarget) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.quick_count_update),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedIconButton(
                            onClick = onDecrementCount,
                            enabled = item.achievedValue > 0,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "${item.achievedValue} ${task.unit}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedIconButton(
                            onClick = onIncrementCount,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("+", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SadhanaEmptyState(
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(id = R.string.no_sadhana_tasks_yet),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = R.string.sadhana_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onAddClick) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(id = R.string.create_first_sadhana_task))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrEditSadhanaTaskDialog(
    initialTask: SadhanaTask?,
    onSave: (title: String, description: String, targetValue: Int, unit: String, category: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var targetValueText by remember { mutableStateOf(initialTask?.targetValue?.toString() ?: "1") }
    var unit by remember { mutableStateOf(initialTask?.unit ?: "Yes/No") }
    var category by remember { mutableStateOf(initialTask?.category ?: "Reading") }
    var titleError by remember { mutableStateOf(false) }

    val isEditing = initialTask != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) stringResource(id = R.string.edit_sadhana_task) else stringResource(id = R.string.add_sadhana_task),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Predefined Auto-Suggestions Section (Only shown when creating new task)
                if (!isEditing) {
                    item {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(id = R.string.suggested_sadhana_tasks),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                items(DEFAULT_SADHANA_SUGGESTIONS) { suggestion ->
                                    SuggestionChip(
                                        onClick = {
                                            title = suggestion.title
                                            description = suggestion.description
                                            category = suggestion.category
                                            targetValueText = suggestion.defaultTarget.toString()
                                            unit = suggestion.defaultUnit
                                            titleError = false
                                        },
                                        label = {
                                            Text(
                                                text = suggestion.title,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = if (title == suggestion.title)
                                                MaterialTheme.colorScheme.primaryContainer
                                            else
                                                MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }

                // Task Title Field
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = false
                        },
                        label = { Text(stringResource(id = R.string.task_title_required)) },
                        isError = titleError,
                        supportingText = if (titleError) {
                            { Text(stringResource(id = R.string.title_cannot_be_empty)) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Category Selection Chips
                item {
                    Column {
                        Text(
                            text = stringResource(id = R.string.category),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Reading", "Worship", "Chanting", "Routine", "Traditional", "Meditation").forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                // Target Type / Unit
                item {
                    Column {
                        Text(
                            text = stringResource(id = R.string.tracking_type_unit),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Yes/No", "Pages", "Minutes", "Times", "Slokas").forEach { u ->
                                FilterChip(
                                    selected = unit == u,
                                    onClick = {
                                        unit = u
                                        if (u == "Yes/No") targetValueText = "1"
                                    },
                                    label = { Text(u, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                // Target Count (If numeric unit)
                if (unit != "Yes/No") {
                    item {
                        OutlinedTextField(
                            value = targetValueText,
                            onValueChange = { targetValueText = it.filter { char -> char.isDigit() } },
                            label = { Text(stringResource(id = R.string.daily_target_goal, unit)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Description Field
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(stringResource(id = R.string.description_optional)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }
                    val targetVal = targetValueText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    onSave(title.trim(), description.trim(), targetVal, unit, category)
                }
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

@Composable
fun UpdateDailySadhanaRecordDialog(
    item: SadhanaItem,
    onUpdateValue: (Int) -> Unit,
    onToggleStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    val task = item.task
    var currentValText by remember { mutableStateOf(item.achievedValue.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = task.title,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (task.description.isNotBlank()) task.description else stringResource(id = R.string.update_daily_sadhana_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick Status Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isCompleted)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(id = R.string.status),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (item.isCompleted) stringResource(id = R.string.status_completed_yes) else stringResource(id = R.string.status_pending_no),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = onToggleStatus,
                            colors = if (item.isCompleted)
                                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            else
                                ButtonDefaults.buttonColors()
                        ) {
                            Icon(
                                imageVector = if (item.isCompleted) Icons.Default.Close else Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (item.isCompleted) stringResource(id = R.string.mark_as_no) else stringResource(id = R.string.mark_as_yes))
                        }
                    }
                }

                // Numeric Count update if target is not Yes/No
                if (task.unit != "Yes/No") {
                    Column {
                        Text(
                            text = stringResource(id = R.string.enter_achieved_count, task.unit, task.targetValue),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedIconButton(
                                onClick = {
                                    val current = currentValText.toIntOrNull() ?: 0
                                    if (current > 0) currentValText = (current - 1).toString()
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedTextField(
                                value = currentValText,
                                onValueChange = { currentValText = it.filter { c -> c.isDigit() } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            )

                            OutlinedIconButton(
                                onClick = {
                                    val current = currentValText.toIntOrNull() ?: 0
                                    currentValText = (current + 1).toString()
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (task.unit != "Yes/No") {
                Button(
                    onClick = {
                        val valInt = currentValText.toIntOrNull() ?: 0
                        onUpdateValue(valInt)
                    }
                ) {
                    Text(stringResource(id = R.string.save_count))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.close))
            }
        }
    )
}
