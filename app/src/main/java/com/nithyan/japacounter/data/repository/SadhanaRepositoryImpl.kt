package com.nithyan.japacounter.data.repository

import com.nithyan.japacounter.data.local.dao.SadhanaDao
import com.nithyan.japacounter.data.mapper.toDomainModel
import com.nithyan.japacounter.data.mapper.toEntity
import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask
import com.nithyan.japacounter.domain.repository.SadhanaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SadhanaRepositoryImpl @Inject constructor(
    private val dao: SadhanaDao
) : SadhanaRepository {

    override fun getAllTasks(): Flow<List<SadhanaTask>> {
        return dao.getAllTasks().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getActiveTasks(): Flow<List<SadhanaTask>> {
        return dao.getActiveTasks().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getTaskById(id: Long): Flow<SadhanaTask?> {
        return dao.getTaskById(id).map { it?.toDomainModel() }
    }

    override suspend fun insertTask(task: SadhanaTask): Long {
        return dao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(task: SadhanaTask) {
        dao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(task: SadhanaTask) {
        dao.deleteRecordsForTask(task.id)
        dao.deleteTask(task.toEntity())
    }

    override fun getRecordsForDate(date: String): Flow<List<SadhanaRecord>> {
        return dao.getRecordsForDate(date).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getRecordForTaskAndDate(sadhanaTaskId: Long, date: String): Flow<SadhanaRecord?> {
        return dao.getRecordForTaskAndDate(sadhanaTaskId, date).map { it?.toDomainModel() }
    }

    override suspend fun upsertRecord(record: SadhanaRecord): Long {
        return dao.upsertRecord(record.toEntity())
    }

    override suspend fun deleteRecord(record: SadhanaRecord) {
        dao.deleteRecord(record.toEntity())
    }
}
