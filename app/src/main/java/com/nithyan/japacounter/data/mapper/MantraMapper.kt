package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.MantraEntity
import com.nithyan.japacounter.domain.model.Mantra

fun MantraEntity.toDomainModel(): Mantra {
    return Mantra(
        id = id,
        name = name,
        text = text,
        targetCount = targetCount,
        malaSize = malaSize,
        isFavorite = isFavorite,
        audioFilePath = audioFilePath,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Mantra.toEntity(): MantraEntity {
    return MantraEntity(
        id = id,
        name = name,
        text = text,
        targetCount = targetCount,
        malaSize = malaSize,
        isFavorite = isFavorite,
        audioFilePath = audioFilePath,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
