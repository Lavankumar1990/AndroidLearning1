package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StartJapaSessionUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    suspend operator fun invoke(mantraId: Long): Long {
        val session = JapaSession(
            mantraId = mantraId,
            startTime = System.currentTimeMillis(),
            endTime = 0L,
            repetitionCount = 0,
            malaCount = 0,
            duration = 0L
        )
        return repository.insertSession(session)
    }
}

class CompleteJapaSessionUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    suspend operator fun invoke(
        sessionId: Long, 
        mantraId: Long, 
        startTime: Long, 
        repetitionCount: Int, 
        malaCount: Int
    ) {
        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime
        
        val session = JapaSession(
            id = sessionId,
            mantraId = mantraId,
            startTime = startTime,
            endTime = endTime,
            repetitionCount = repetitionCount,
            malaCount = malaCount,
            duration = duration
        )
        repository.insertSession(session)
    }
}

class GetSessionsForDayUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(startOfDay: Long, endOfDay: Long): Flow<List<JapaSession>> {
        return repository.getSessionsForDay(startOfDay, endOfDay)
    }
}
