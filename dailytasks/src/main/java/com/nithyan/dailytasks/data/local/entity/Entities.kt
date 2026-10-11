package com.nithyan.dailytasks.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val recurrenceType: String, // NONE, DAILY, SELECTED_DAYS
    val startDate: String, // YYYY-MM-DD
    val createdAt: Long,
    val updatedAt: Long,
    val active: Boolean = true,
    val syncStatus: String = "LOCAL_ONLY"
)

@Entity(
    tableName = "task_days",
    primaryKeys = ["taskId", "dayOfWeek"],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class TaskDayEntity(
    val taskId: String,
    val dayOfWeek: Int // 1 = Mon, 7 = Sun
)

@Entity(
    tableName = "task_occurrences",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId"), Index("occurrenceDate"), Index("taskId", "occurrenceDate", unique = true)]
)
data class TaskOccurrenceEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val occurrenceDate: String, // YYYY-MM-DD
    val status: String, // NOT_STARTED, STARTED, COMPLETED
    val comment: String = "",
    val completedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String = "LOCAL_ONLY"
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: String = "LOCAL_ONLY"
)
