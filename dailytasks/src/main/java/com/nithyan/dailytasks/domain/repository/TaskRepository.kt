package com.nithyan.dailytasks.domain.repository

import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    suspend fun createTask(task: Task, selectedDays: Set<Int> = emptySet())
    suspend fun updateTask(task: Task, selectedDays: Set<Int> = emptySet())
    suspend fun deleteTask(taskId: String)
    fun getTaskById(taskId: String): Flow<Task?>
    fun getLatestOccurrenceForTask(taskId: String): Flow<TaskOccurrence?>
    fun getOccurrencesForDate(date: String): Flow<List<TaskOccurrence>>
    fun getOccurrencesForDateRange(startDate: String, endDate: String): Flow<List<TaskOccurrence>>
    suspend fun updateOccurrenceStatus(occurrenceId: String, newStatus: TaskStatus)
    suspend fun updateOccurrenceStatusAndComment(occurrenceId: String, newStatus: TaskStatus, comment: String)
    suspend fun updateTaskActiveStatus(taskId: String, active: Boolean)
    suspend fun generateOccurrencesForDate(date: String)
}

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    fun getNoteById(id: String): Flow<Note?>
    fun searchNotes(query: String): Flow<List<Note>>
    suspend fun insertOrUpdateNote(note: Note)
    suspend fun deleteNote(id: String)
}
