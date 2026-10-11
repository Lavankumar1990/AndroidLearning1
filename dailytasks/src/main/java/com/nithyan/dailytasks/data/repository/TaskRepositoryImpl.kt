package com.nithyan.dailytasks.data.repository

import com.nithyan.dailytasks.data.local.dao.NoteDao
import com.nithyan.dailytasks.data.local.dao.TaskDao
import com.nithyan.dailytasks.data.local.entity.TaskDayEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity
import com.nithyan.dailytasks.data.mapper.toDomain
import com.nithyan.dailytasks.data.mapper.toEntity
import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.model.RecurrenceType
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.repository.NoteRepository
import com.nithyan.dailytasks.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override suspend fun createTask(task: Task, selectedDays: Set<Int>) {
        taskDao.insertTask(task.toEntity())
        if (task.recurrenceType == RecurrenceType.SELECTED_DAYS && selectedDays.isNotEmpty()) {
            val dayEntities = selectedDays.map { day ->
                TaskDayEntity(taskId = task.id, dayOfWeek = day)
            }
            taskDao.insertTaskDays(dayEntities)
        }
        // Generate occurrence for start date
        generateOccurrencesForDate(task.startDate)
    }

    override suspend fun updateTask(task: Task, selectedDays: Set<Int>) {
        taskDao.insertTask(task.toEntity())
        taskDao.deleteTaskDays(task.id)
        if (task.recurrenceType == RecurrenceType.SELECTED_DAYS && selectedDays.isNotEmpty()) {
            val dayEntities = selectedDays.map { day ->
                TaskDayEntity(taskId = task.id, dayOfWeek = day)
            }
            taskDao.insertTaskDays(dayEntities)
        }
    }

    override suspend fun deleteTask(taskId: String) {
        taskDao.deactivateTask(taskId)
    }

    override fun getTaskById(taskId: String): Flow<Task?> {
        return taskDao.getTaskById(taskId).map { entity ->
            if (entity == null) null
            else {
                val days = taskDao.getTaskDays(taskId).toSet()
                entity.toDomain(days)
            }
        }
    }

    override fun getLatestOccurrenceForTask(taskId: String): Flow<TaskOccurrence?> {
        return taskDao.getLatestOccurrenceForTask(taskId).map { entity ->
            if (entity == null) null
            else {
                val task = taskDao.getTaskEntityById(taskId)
                entity.toDomain(
                    taskTitle = task?.title ?: "",
                    taskDescription = task?.description ?: "",
                    recurrenceType = try {
                        RecurrenceType.valueOf(task?.recurrenceType ?: "NONE")
                    } catch (_: Exception) { RecurrenceType.NONE }
                )
            }
        }
    }

    override fun getOccurrencesForDate(date: String): Flow<List<TaskOccurrence>> {
        return taskDao.getOccurrencesForDate(date).map { entities ->
            entities.map { entity ->
                val task = taskDao.getTaskEntityById(entity.taskId)
                entity.toDomain(
                    taskTitle = task?.title ?: "",
                    taskDescription = task?.description ?: "",
                    recurrenceType = try {
                        RecurrenceType.valueOf(task?.recurrenceType ?: "NONE")
                    } catch (_: Exception) { RecurrenceType.NONE }
                )
            }
        }
    }

    override fun getOccurrencesForDateRange(startDate: String, endDate: String): Flow<List<TaskOccurrence>> {
        return taskDao.getOccurrencesForDateRange(startDate, endDate).map { entities ->
            entities.map { entity ->
                val task = taskDao.getTaskEntityById(entity.taskId)
                entity.toDomain(
                    taskTitle = task?.title ?: "",
                    taskDescription = task?.description ?: "",
                    recurrenceType = try {
                        RecurrenceType.valueOf(task?.recurrenceType ?: "NONE")
                    } catch (_: Exception) { RecurrenceType.NONE }
                )
            }
        }
    }

    override suspend fun updateOccurrenceStatus(occurrenceId: String, newStatus: TaskStatus) {
        val completedAt = if (newStatus == TaskStatus.COMPLETED) System.currentTimeMillis() else null
        taskDao.updateOccurrenceStatus(
            occurrenceId = occurrenceId,
            status = newStatus.name,
            completedAt = completedAt,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateOccurrenceStatusAndComment(occurrenceId: String, newStatus: TaskStatus, comment: String) {
        val completedAt = if (newStatus == TaskStatus.COMPLETED) System.currentTimeMillis() else null
        taskDao.updateOccurrenceStatusAndComment(
            occurrenceId = occurrenceId,
            status = newStatus.name,
            comment = comment,
            completedAt = completedAt,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateTaskActiveStatus(taskId: String, active: Boolean) {
        taskDao.updateTaskActiveStatus(
            taskId = taskId,
            active = active,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun generateOccurrencesForDate(date: String) {
        val activeTasks = taskDao.getAllActiveTasks()
        val localDate = try { LocalDate.parse(date) } catch (_: Exception) { LocalDate.now() }
        val dayOfWeekValue = localDate.dayOfWeek.value // 1 = Monday, 7 = Sunday

        for (task in activeTasks) {
            val taskStartDate = try { LocalDate.parse(task.startDate) } catch (_: Exception) { null }
            if (taskStartDate != null && localDate.isBefore(taskStartDate)) {
                continue // Task hasn't started yet on this date
            }

            val recurrence = try { RecurrenceType.valueOf(task.recurrenceType) } catch (_: Exception) { RecurrenceType.NONE }
            val isScheduled = when (recurrence) {
                RecurrenceType.NONE -> task.startDate == date
                RecurrenceType.DAILY -> true
                RecurrenceType.SELECTED_DAYS -> {
                    val days = taskDao.getTaskDays(task.id)
                    days.contains(dayOfWeekValue)
                }
            }

            if (isScheduled) {
                val occurrenceId = UUID.nameUUIDFromBytes("${task.id}:$date".toByteArray()).toString()
                val occurrence = TaskOccurrenceEntity(
                    id = occurrenceId,
                    taskId = task.id,
                    occurrenceDate = date,
                    status = TaskStatus.NOT_STARTED.name,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                taskDao.insertOccurrence(occurrence)
            }
        }
    }
}

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun getNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getNoteById(id: String): Flow<Note?> {
        return noteDao.getNoteById(id).map { it?.toDomain() }
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return noteDao.searchNotes(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertOrUpdateNote(note: Note) {
        noteDao.insertNote(note.toEntity())
    }

    override suspend fun deleteNote(id: String) {
        noteDao.deleteNoteById(id)
    }
}
