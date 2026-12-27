package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.DEFAULT_SADHANA_SUGGESTIONS
import com.nithyan.japacounter.domain.model.SadhanaItem
import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask
import com.nithyan.japacounter.domain.repository.SadhanaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetSadhanaItemsForDateUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    operator fun invoke(date: String): Flow<List<SadhanaItem>> {
        return combine(
            repository.getActiveTasks(),
            repository.getRecordsForDate(date)
        ) { tasks, records ->
            val recordMap = records.associateBy { it.sadhanaTaskId }
            tasks.map { task ->
                SadhanaItem(
                    task = task,
                    record = recordMap[task.id]
                )
            }
        }
    }
}

class ToggleSadhanaStatusUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke(sadhanaItem: SadhanaItem, date: String) {
        val currentRecord = sadhanaItem.record
        val newIsCompleted = !sadhanaItem.isCompleted
        val targetValue = sadhanaItem.task.targetValue

        val updatedRecord = if (currentRecord != null) {
            currentRecord.copy(
                isCompleted = newIsCompleted,
                achievedValue = if (newIsCompleted) targetValue else 0,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            SadhanaRecord(
                sadhanaTaskId = sadhanaItem.task.id,
                date = date,
                isCompleted = newIsCompleted,
                achievedValue = if (newIsCompleted) targetValue else 0,
                updatedAt = System.currentTimeMillis()
            )
        }

        repository.upsertRecord(updatedRecord)
    }
}

class UpdateSadhanaAchievedValueUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke(sadhanaItem: SadhanaItem, date: String, newValue: Int) {
        val currentRecord = sadhanaItem.record
        val targetValue = sadhanaItem.task.targetValue
        val sanitizedValue = newValue.coerceAtLeast(0)
        val isCompleted = sanitizedValue >= targetValue

        val updatedRecord = if (currentRecord != null) {
            currentRecord.copy(
                achievedValue = sanitizedValue,
                isCompleted = isCompleted,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            SadhanaRecord(
                sadhanaTaskId = sadhanaItem.task.id,
                date = date,
                achievedValue = sanitizedValue,
                isCompleted = isCompleted,
                updatedAt = System.currentTimeMillis()
            )
        }

        repository.upsertRecord(updatedRecord)
    }
}

class AddSadhanaTaskUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke(task: SadhanaTask): Long {
        return repository.insertTask(task)
    }
}

class UpdateSadhanaTaskUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke(task: SadhanaTask) {
        repository.updateTask(task)
    }
}

class DeleteSadhanaTaskUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke(task: SadhanaTask) {
        repository.deleteTask(task)
    }
}

class SeedDefaultSadhanaTasksUseCase @Inject constructor(
    private val repository: SadhanaRepository
) {
    suspend operator fun invoke() {
        // Seed default initial tasks if none exist
        val topDefaults = DEFAULT_SADHANA_SUGGESTIONS.take(3)
        topDefaults.forEach { suggestion ->
            repository.insertTask(
                SadhanaTask(
                    title = suggestion.title,
                    description = suggestion.description,
                    category = suggestion.category,
                    targetValue = suggestion.defaultTarget,
                    unit = suggestion.defaultUnit
                )
            )
        }
    }
}
