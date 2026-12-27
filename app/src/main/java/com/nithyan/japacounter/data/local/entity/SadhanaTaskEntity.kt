package com.nithyan.japacounter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sadhana_tasks",
    indices = [
        Index(value = ["isArchived"]),
        Index(value = ["createdAt"])
    ]
)
data class SadhanaTaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val targetValue: Int = 1,
    val unit: String = "Yes/No",
    val category: String = "General",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
