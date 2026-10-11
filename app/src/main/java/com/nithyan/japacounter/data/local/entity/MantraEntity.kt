package com.nithyan.japacounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mantras",
    indices = [
        Index(value = ["isFavorite"]),
        Index(value = ["createdAt"])
    ]
)
data class MantraEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val text: String,
    val targetCount: Int,
    val malaSize: Int = 108,
    val isFavorite: Boolean = false,
    val audioFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
