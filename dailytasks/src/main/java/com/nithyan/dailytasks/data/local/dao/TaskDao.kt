package com.nithyan.dailytasks.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nithyan.dailytasks.data.local.entity.NoteEntity
import com.nithyan.dailytasks.data.local.entity.TaskDayEntity
import com.nithyan.dailytasks.data.local.entity.TaskEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity
import kotlinx.coroutines.flow.Flow

data class TaskWithDetails(
    val task: TaskEntity,
    val selectedDays: List<Int>,
    val occurrence: TaskOccurrenceEntity?
)

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskDays(taskDays: List<TaskDayEntity>)

    @Query("DELETE FROM task_days WHERE taskId = :taskId")
    suspend fun deleteTaskDays(taskId: String)

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskById(taskId: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE active = 1")
    suspend fun getAllActiveTasks(): List<TaskEntity>

    @Query("SELECT dayOfWeek FROM task_days WHERE taskId = :taskId")
    suspend fun getTaskDays(taskId: String): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOccurrence(occurrence: TaskOccurrenceEntity)

    @Query("UPDATE task_occurrences SET status = :status, completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :occurrenceId")
    suspend fun updateOccurrenceStatus(occurrenceId: String, status: String, completedAt: Long?, updatedAt: Long)

    @Query("UPDATE task_occurrences SET status = :status, comment = :comment, completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :occurrenceId")
    suspend fun updateOccurrenceStatusAndComment(occurrenceId: String, status: String, comment: String, completedAt: Long?, updatedAt: Long)

    @Query("UPDATE tasks SET active = :active, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateTaskActiveStatus(taskId: String, active: Boolean, updatedAt: Long)

    @Query("SELECT * FROM task_occurrences WHERE taskId = :taskId ORDER BY occurrenceDate DESC LIMIT 1")
    fun getLatestOccurrenceForTask(taskId: String): Flow<TaskOccurrenceEntity?>

    @Query("SELECT * FROM task_occurrences WHERE occurrenceDate = :date")
    fun getOccurrencesForDate(date: String): Flow<List<TaskOccurrenceEntity>>

    @Query("SELECT * FROM task_occurrences WHERE occurrenceDate BETWEEN :startDate AND :endDate")
    fun getOccurrencesForDateRange(startDate: String, endDate: String): Flow<List<TaskOccurrenceEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskEntityById(taskId: String): TaskEntity?

    @Query("UPDATE tasks SET active = 0 WHERE id = :taskId")
    suspend fun deactivateTask(taskId: String)
}

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    fun getNoteById(id: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)
}
