package com.nithyan.japacounter.domain.repository

import com.nithyan.japacounter.domain.model.JapaSession
import kotlinx.coroutines.flow.Flow

interface JapaSessionRepository {
    fun getAllSessions(): Flow<List<JapaSession>>
    fun getSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<JapaSession>>
    fun getSessionById(id: Long): Flow<JapaSession?>
    suspend fun insertSession(session: JapaSession): Long
    suspend fun deleteSession(session: JapaSession)
    suspend fun deleteSessionById(id: Long)
}
