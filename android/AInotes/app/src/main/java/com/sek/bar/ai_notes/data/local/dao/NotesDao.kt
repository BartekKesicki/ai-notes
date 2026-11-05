package com.sek.bar.ai_notes.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotesDao {

    @Query("SELECT * FROM notes ORDER BY localId DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Upsert
    suspend fun insertNote(note: NoteEntity): Long

    @Upsert
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE localId = :noteId")
    suspend fun deleteNote(noteId: Long)

    @Query("SELECT * FROM notes WHERE isSynced = 0 ORDER BY localId ASC")
    suspend fun getUnsyncedNotes(): List<NoteEntity>

    @Query("""
        UPDATE notes
        SET serverId = :serverId, isSynced = 1
        WHERE localId = :localId
    """)
    suspend fun markNoteSynced(
        localId: Long,
        serverId: Long
    )

    @Query("SELECT * FROM notes WHERE serverId = :serverId LIMIT 1")
    suspend fun getNoteByServerId(serverId: Long): NoteEntity?
}