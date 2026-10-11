package com.nithyan.japacounter.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nithyan.japacounter.data.local.dao.JapaSessionDao
import com.nithyan.japacounter.data.local.dao.MantraDao
import com.nithyan.japacounter.data.local.database.JapaDatabase
import com.nithyan.japacounter.data.local.datastore.SettingsRepositoryImpl
import com.nithyan.japacounter.data.repository.JapaSessionRepositoryImpl
import com.nithyan.japacounter.data.repository.MantraRepositoryImpl
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import com.nithyan.japacounter.domain.repository.MantraRepository
import com.nithyan.japacounter.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE mantras ADD COLUMN audioFilePath TEXT")
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJapaDatabase(
        @ApplicationContext context: Context
    ): JapaDatabase {
        return Room.databaseBuilder(
            context,
            JapaDatabase::class.java,
            "japa_counter_db"
        )
        .addMigrations(MIGRATION_1_2)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    @Provides
    @Singleton
    fun provideMantraDao(database: JapaDatabase): MantraDao {
        return database.mantraDao
    }

    @Provides
    @Singleton
    fun provideJapaSessionDao(database: JapaDatabase): JapaSessionDao {
        return database.japaSessionDao
    }

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.dataStore
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindMantraRepository(
        mantraRepositoryImpl: MantraRepositoryImpl
    ): MantraRepository

    @Binds
    @Singleton
    abstract fun bindJapaSessionRepository(
        japaSessionRepositoryImpl: JapaSessionRepositoryImpl
    ): JapaSessionRepository
}
