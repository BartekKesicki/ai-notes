package com.sek.bar.ai_notes.data.local.di

import android.content.Context
import androidx.room.Room
import com.sek.bar.ai_notes.data.local.NotesDatabase
import com.sek.bar.ai_notes.data.local.dao.AiSummaryDao
import com.sek.bar.ai_notes.data.local.dao.NotesDao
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
    fun provideNotesDatabase(
        @ApplicationContext context: Context
    ): NotesDatabase {
        return Room.databaseBuilder(
            context,
            NotesDatabase::class.java,
            "notes.db"
        ).build()
    }

    @Provides
    fun provideNotesDao(
        database: NotesDatabase
    ): NotesDao = database.notesDao()

    @Provides
    fun provideAiSummaryNotesDao(
        database: NotesDatabase
    ): AiSummaryDao = database.aiSummaryDao()
}