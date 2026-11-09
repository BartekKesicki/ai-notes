package com.sek.bar.ai_notes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sek.bar.ai_notes.data.local.dao.AiSummaryDao
import com.sek.bar.ai_notes.data.local.dao.NotesDao
import com.sek.bar.ai_notes.data.local.entity.AiSummaryEntity
import com.sek.bar.ai_notes.data.local.entity.NoteEntity

@Database(
    entities = [
        NoteEntity::class,
        AiSummaryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NotesDatabase : RoomDatabase() {
    abstract fun notesDao(): NotesDao
    abstract fun aiSummaryDao() : AiSummaryDao
}