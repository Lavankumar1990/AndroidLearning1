package com.nithyan.japacounter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nithyan.japacounter.data.local.entity.SadhanaRecordEntity
import com.nithyan.japacounter.data.local.entity.SadhanaTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SadhanaDao {

    @Query("SELECT * FROM sadhana_tasks ORDER BY isArchived ASC, id ASC")
    fun getAllTasks(): Flow<List<SadhanaTaskEntity>>

    @Query("SELECT * FROM sadhana_tasks WHERE isArchived = 0 ORDER BY id ASC")
    fun getActiveTasks(): Flow<List<SadhanaTaskEntity>>

    @Query("SELECT * FROM sadhana_tasks WHERE id = :id LIMIT 1")
    fun getTaskById(id: Long): Flow<SadhanaTaskEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: SadhanaTaskEntity): Long

    @Update
    suspend fun updateTask(task: SadhanaTaskEntity)

    @Delete
    suspend fun deleteTask(task: SadhanaTaskEntity)

    @Query("SELECT * FROM sadhana_records WHERE date = :date")
    fun getRecordsForDate(date: String): Flow<List<SadhanaRecordEntity>>

    @Query("SELECT * FROM sadhana_records WHERE sadhanaTaskId = :sadhanaTaskId AND date = :date LIMIT 1")
    fun getRecordForTaskAndDate(sadhanaTaskId: Long, date: String): Flow<SadhanaRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: SadhanaRecordEntity): Long

    @Delete
    suspend fun deleteRecord(record: SadhanaRecordEntity)

    @Query("DELETE FROM sadhana_records WHERE sadhanaTaskId = :sadhanaTaskId")
    suspend fun deleteRecordsForTask(sadhanaTaskId: Long)
}
