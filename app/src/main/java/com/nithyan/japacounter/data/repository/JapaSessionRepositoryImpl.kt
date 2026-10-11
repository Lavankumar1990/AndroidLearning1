package com.nithyan.japacounter.data.repository

import com.nithyan.japacounter.data.local.dao.JapaSessionDao
import com.nithyan.japacounter.data.mapper.toDomainModel
import com.nithyan.japacounter.data.mapper.toEntity
import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class JapaSessionRepositoryImpl @Inject constructor(
    private val dao: JapaSessionDao
) : JapaSessionRepository {

    override fun getAllSessions(): Flow<List<JapaSession>> {
        return dao.getAllSessions().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<JapaSession>> {
        return dao.getSessionsForDay(startOfDay, endOfDay).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getSessionById(id: Long): Flow<JapaSession?> {
        return dao.getSessionById(id).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun insertSession(session: JapaSession): Long {
        return dao.insertSession(session.toEntity())
    }

    override suspend fun deleteSession(session: JapaSession) {
        dao.deleteSession(session.toEntity())
    }

    override suspend fun deleteSessionById(id: Long) {
        dao.deleteSessionById(id)
    }
}
