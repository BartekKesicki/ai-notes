package com.notes.notes.api.adapter

import com.notes.notes.api.entity.User
import com.notes.notes.api.mapper.toEntity
import com.notes.notes.api.mapper.toNote
import com.notes.notes.api.mapper.toNotes
import com.notes.notes.api.model.Note
import com.notes.notes.api.repository.NoteJpaRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Repository
import java.time.Instant
import jakarta.persistence.EntityManager

@Repository
class NotePersistenceAdapter(
    private val noteJpaRepository: NoteJpaRepository,
    private val entityManager: EntityManager
) {

    fun save(note: Note): Note {
        val entity = note.toEntity().apply {
            user = entityManager.getReference(
                User::class.java,
                note.userId
            )
        }

        val savedEntity = noteJpaRepository.save(entity)
        return savedEntity.toNote()
    }

    @Transactional
    fun delete(id: Long, userId: Long) {
        val noteEntity = noteJpaRepository
            .findByIdAndUser_IdAndDeletedAtIsNull(id, userId)
            .orElse(null)
            ?: return

        noteEntity.deletedAt = Instant.now()
    }

    fun findById(id: Long, userId: Long): Note? {
        val noteEntity = noteJpaRepository
            .findByIdAndUser_IdAndDeletedAtIsNull(id, userId)
            .orElse(null)
            ?: return null

        return noteEntity.toNote()
    }

    fun getAll(userId: Long): List<Note> {
        return noteJpaRepository
            .findAllByUser_IdAndDeletedAtIsNull(userId)
            .toNotes()
    }


}