package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import java.util.Calendar

class GetAllSessionsUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(): Flow<List<JapaSession>> {
        return repository.getAllSessions()
    }
}

class GetJapaSessionByIdUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(id: Long): Flow<JapaSession?> {
        return repository.getSessionById(id)
    }
}

class DeleteJapaSessionUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteSessionById(id)
    }
}

class GetJapaHistoryGroupedByDateUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(): Flow<Map<Long, List<JapaSession>>> {
        return repository.getAllSessions().map { sessions ->
            sessions.groupBy { session ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = session.startTime
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                calendar.timeInMillis
            }
        }
    }
}
