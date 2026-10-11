package com.nithyan.dailytasks.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nithyan.dailytasks.data.local.dao.NoteDao
import com.nithyan.dailytasks.data.local.dao.TaskDao
import com.nithyan.dailytasks.data.local.entity.NoteEntity
import com.nithyan.dailytasks.data.local.entity.TaskDayEntity
import com.nithyan.dailytasks.data.local.entity.TaskEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity

@Database(
    entities = [
        TaskEntity::class,
        TaskDayEntity::class,
        TaskOccurrenceEntity::class,
        NoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
}
