package com.nithyan.japacounter.domain.repository

import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask
import kotlinx.coroutines.flow.Flow

interface SadhanaRepository {
    fun getAllTasks(): Flow<List<SadhanaTask>>
    fun getActiveTasks(): Flow<List<SadhanaTask>>
    fun getTaskById(id: Long): Flow<SadhanaTask?>
    suspend fun insertTask(task: SadhanaTask): Long
    suspend fun updateTask(task: SadhanaTask)
    suspend fun deleteTask(task: SadhanaTask)

    fun getRecordsForDate(date: String): Flow<List<SadhanaRecord>>
    fun getRecordForTaskAndDate(sadhanaTaskId: Long, date: String): Flow<SadhanaRecord?>
    suspend fun upsertRecord(record: SadhanaRecord): Long
    suspend fun deleteRecord(record: SadhanaRecord)
}
