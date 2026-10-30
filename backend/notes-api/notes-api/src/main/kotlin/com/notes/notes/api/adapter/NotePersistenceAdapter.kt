package com.notes.notes.api.adapter

import com.notes.notes.api.mapper.toEntity
import com.notes.notes.api.mapper.toNote
import com.notes.notes.api.mapper.toNotes
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.NoteJpaRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
class NotePersistenceAdapter(
    private val noteJpaRepository: NoteJpaRepository
) {

    fun save(note: Note): Note {
        val entity = note.toEntity()
        val savedEntity = noteJpaRepository.save(entity)
        return savedEntity.toNote()
    }

    fun findById(id: Long): Note? {
        val noteEntityOptional = noteJpaRepository.findByIdAndDeletedAtIsNull(id)
        val noteEntity = noteEntityOptional.orElse(null)
            ?: return null
        val note = noteEntity.toNote()
        return note
    }

    fun getAll(): List<Note> {
        val allEntityNotes = noteJpaRepository.findAllByDeletedAtIsNull()
        val notes = allEntityNotes.toNotes()
        return notes
    }

    @Transactional
    fun delete(id: Long) {
        val noteEntity = noteJpaRepository.findByIdAndDeletedAtIsNull(id).orElse(null) ?: return
        noteEntity.deletedAt = Instant.now()
    }
}