package com.nithyan.dailytasks.domain.usecase

import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.repository.NoteRepository
import com.nithyan.dailytasks.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(task: Task, selectedDays: Set<Int> = emptySet()) {
        taskRepository.createTask(task, selectedDays)
    }
}

class GetTasksForDateUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(date: String): Flow<List<TaskOccurrence>> {
        return taskRepository.getOccurrencesForDate(date)
    }

    suspend fun generateOccurrences(date: String) {
        taskRepository.generateOccurrencesForDate(date)
    }
}

class UpdateTaskStatusUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(occurrenceId: String, newStatus: TaskStatus) {
        taskRepository.updateOccurrenceStatus(occurrenceId, newStatus)
    }
}

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String) {
        taskRepository.deleteTask(taskId)
    }
}

class GetNotesUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    operator fun invoke(query: String = ""): Flow<List<Note>> {
        return if (query.isBlank()) {
            noteRepository.getNotes()
        } else {
            noteRepository.searchNotes(query)
        }
    }

    fun getById(id: String): Flow<Note?> = noteRepository.getNoteById(id)
}

class CreateNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        noteRepository.insertOrUpdateNote(note)
    }
}

class DeleteNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(id: String) {
        noteRepository.deleteNote(id)
    }
}

data class CompletionStats(
    val totalScheduled: Int,
    val completedCount: Int,
    val startedCount: Int,
    val notStartedCount: Int,
    val percentage: Float // 0.0f to 100.0f
)

class CalculateCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(occurrences: List<TaskOccurrence>): CompletionStats {
        if (occurrences.isEmpty()) {
            return CompletionStats(0, 0, 0, 0, 0f)
        }
        val total = occurrences.size
        val completed = occurrences.count { it.status == TaskStatus.COMPLETED }
        val started = occurrences.count { it.status == TaskStatus.STARTED }
        val notStarted = occurrences.count { it.status == TaskStatus.NOT_STARTED }
        val percentage = (completed.toFloat() / total.toFloat()) * 100f

        return CompletionStats(
            totalScheduled = total,
            completedCount = completed,
            startedCount = started,
            notStartedCount = notStarted,
            percentage = percentage
        )
    }

    fun getOccurrencesForDateRange(startDate: String, endDate: String): Flow<List<TaskOccurrence>> {
        return taskRepository.getOccurrencesForDateRange(startDate, endDate)
    }
}
