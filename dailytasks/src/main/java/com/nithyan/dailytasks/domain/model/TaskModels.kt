package com.nithyan.dailytasks.domain.model

enum class TaskStatus {
    NOT_STARTED,
    STARTED,
    COMPLETED
}

enum class RecurrenceType {
    NONE,
    DAILY,
    SELECTED_DAYS
}

data class Task(
    val id: String,
    val title: String,
    val description: String = "",
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val selectedDays: Set<Int> = emptySet(), // 1 = Monday, 7 = Sunday
    val startDate: String, // ISO date string YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val active: Boolean = true
)

data class TaskOccurrence(
    val id: String,
    val taskId: String,
    val occurrenceDate: String, // ISO date string YYYY-MM-DD
    val status: TaskStatus = TaskStatus.NOT_STARTED,
    val comment: String = "",
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // Embedded task details for presentation
    val taskTitle: String = "",
    val taskDescription: String = "",
    val recurrenceType: RecurrenceType = RecurrenceType.NONE
)

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
