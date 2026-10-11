package com.nithyan.japacounter.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nithyan.japacounter.data.local.dao.JapaSessionDao
import com.nithyan.japacounter.data.local.dao.MantraDao
import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import com.nithyan.japacounter.data.local.entity.MantraEntity

@Database(
    entities = [MantraEntity::class, JapaSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class JapaDatabase : RoomDatabase() {
    abstract val mantraDao: MantraDao
    abstract val japaSessionDao: JapaSessionDao
}
