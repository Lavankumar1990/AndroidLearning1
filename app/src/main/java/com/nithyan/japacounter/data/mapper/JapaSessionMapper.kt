package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import com.nithyan.japacounter.domain.model.JapaSession

fun JapaSessionEntity.toDomainModel(): JapaSession {
    return JapaSession(
        id = id,
        mantraId = mantraId,
        startTime = startTime,
        endTime = endTime,
        repetitionCount = repetitionCount,
        malaCount = malaCount,
        duration = duration
    )
}

fun JapaSession.toEntity(): JapaSessionEntity {
    return JapaSessionEntity(
        id = id,
        mantraId = mantraId,
        startTime = startTime,
        endTime = endTime,
        repetitionCount = repetitionCount,
        malaCount = malaCount,
        duration = duration
    )
}
