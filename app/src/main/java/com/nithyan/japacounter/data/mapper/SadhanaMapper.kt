package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.SadhanaRecordEntity
import com.nithyan.japacounter.data.local.entity.SadhanaTaskEntity
import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask

fun SadhanaTaskEntity.toDomainModel(): SadhanaTask {
    return SadhanaTask(
        id = id,
        title = title,
        description = description,
        targetValue = targetValue,
        unit = unit,
        category = category,
        isArchived = isArchived,
        createdAt = createdAt
    )
}

fun SadhanaTask.toEntity(): SadhanaTaskEntity {
    return SadhanaTaskEntity(
        id = id,
        title = title,
        description = description,
        targetValue = targetValue,
        unit = unit,
        category = category,
        isArchived = isArchived,
        createdAt = createdAt
    )
}

fun SadhanaRecordEntity.toDomainModel(): SadhanaRecord {
    return SadhanaRecord(
        id = id,
        sadhanaTaskId = sadhanaTaskId,
        date = date,
        isCompleted = isCompleted,
        achievedValue = achievedValue,
        notes = notes,
        updatedAt = updatedAt
    )
}

fun SadhanaRecord.toEntity(): SadhanaRecordEntity {
    return SadhanaRecordEntity(
        id = id,
        sadhanaTaskId = sadhanaTaskId,
        date = date,
        isCompleted = isCompleted,
        achievedValue = achievedValue,
        notes = notes,
        updatedAt = updatedAt
    )
}
