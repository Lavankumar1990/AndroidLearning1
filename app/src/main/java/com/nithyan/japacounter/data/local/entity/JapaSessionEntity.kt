package com.nithyan.japacounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "japa_sessions",
    indices = [
        Index(value = ["startTime"]),
        Index(value = ["mantraId"])
    ]
)
data class JapaSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mantraId: Long,
    val startTime: Long,
    val endTime: Long,
    val repetitionCount: Int,
    val malaCount: Int,
    val duration: Long
)
