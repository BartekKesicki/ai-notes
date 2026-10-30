package com.notes.notes.api.repository

import com.notes.notes.api.entity.NoteEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface NoteJpaRepository: JpaRepository<NoteEntity, Long> {
    fun findByIdAndDeletedAtIsNull(id: Long): Optional<NoteEntity>
    fun findAllByDeletedAtIsNull(): List<NoteEntity>
}