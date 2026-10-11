package com.nithyan.dailytasks.core.di

import android.content.Context
import androidx.room.Room
import com.nithyan.dailytasks.core.common.DefaultDispatcherProvider
import com.nithyan.dailytasks.core.common.DispatcherProvider
import com.nithyan.dailytasks.core.speech.AndroidSpeechToTextController
import com.nithyan.dailytasks.core.speech.SpeechToTextController
import com.nithyan.dailytasks.data.local.AppDatabase
import com.nithyan.dailytasks.data.local.dao.NoteDao
import com.nithyan.dailytasks.data.local.dao.TaskDao
import com.nithyan.dailytasks.data.repository.NoteRepositoryImpl
import com.nithyan.dailytasks.data.repository.TaskRepositoryImpl
import com.nithyan.dailytasks.domain.repository.NoteRepository
import com.nithyan.dailytasks.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "daily_tasks.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideNoteDao(database: AppDatabase): NoteDao = database.noteDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SpeechModule {

    @Binds
    @Singleton
    abstract fun bindSpeechToTextController(impl: AndroidSpeechToTextController): SpeechToTextController
}
