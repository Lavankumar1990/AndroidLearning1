package com.nithyan.japacounter.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nithyan.japacounter.data.local.dao.JapaSessionDao
import com.nithyan.japacounter.data.local.dao.MantraDao
import com.nithyan.japacounter.data.local.dao.SadhanaDao
import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import com.nithyan.japacounter.data.local.entity.MantraEntity
import com.nithyan.japacounter.data.local.entity.SadhanaRecordEntity
import com.nithyan.japacounter.data.local.entity.SadhanaTaskEntity

@Database(
    entities = [
        MantraEntity::class,
        JapaSessionEntity::class,
        SadhanaTaskEntity::class,
        SadhanaRecordEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class JapaDatabase : RoomDatabase() {
    abstract val mantraDao: MantraDao
    abstract val japaSessionDao: JapaSessionDao
    abstract val sadhanaDao: SadhanaDao
}
