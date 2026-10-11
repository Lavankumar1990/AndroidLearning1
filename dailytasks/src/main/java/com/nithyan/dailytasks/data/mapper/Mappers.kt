package com.nithyan.dailytasks.data.mapper

import com.nithyan.dailytasks.data.local.entity.NoteEntity
import com.nithyan.dailytasks.data.local.entity.TaskEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity
import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.model.RecurrenceType
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus

fun TaskEntity.toDomain(selectedDays: Set<Int> = emptySet()): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        recurrenceType = try { RecurrenceType.valueOf(recurrenceType) } catch (_: Exception) { RecurrenceType.NONE },
        selectedDays = selectedDays,
        startDate = startDate,
        createdAt = createdAt,
        updatedAt = updatedAt,
        active = active
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        recurrenceType = recurrenceType.name,
        startDate = startDate,
        createdAt = createdAt,
        updatedAt = updatedAt,
        active = active
    )
}

fun TaskOccurrenceEntity.toDomain(
    taskTitle: String = "",
    taskDescription: String = "",
    recurrenceType: RecurrenceType = RecurrenceType.NONE
): TaskOccurrence {
    return TaskOccurrence(
        id = id,
        taskId = taskId,
        occurrenceDate = occurrenceDate,
        status = try { TaskStatus.valueOf(status) } catch (_: Exception) { TaskStatus.NOT_STARTED },
        comment = comment,
        completedAt = completedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        taskTitle = taskTitle,
        taskDescription = taskDescription,
        recurrenceType = recurrenceType
    )
}

fun NoteEntity.toDomain(): Note {
    return Note(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
