package com.nithyan.japacounter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sadhana_records",
    foreignKeys = [
        ForeignKey(
            entity = SadhanaTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["sadhanaTaskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sadhanaTaskId", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class SadhanaRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sadhanaTaskId: Long,
    val date: String,
    val isCompleted: Boolean = false,
    val achievedValue: Int = 0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
