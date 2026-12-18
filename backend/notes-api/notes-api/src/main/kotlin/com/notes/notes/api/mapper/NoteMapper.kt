package com.notes.notes.api.mapper

import com.notes.notes.api.entity.NoteEntity
import com.notes.notes.api.model.Note

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = this.id,
    title = this.title,
    content = this.content,
    createdAt = this.createdAt,
    version = this.version
)

fun NoteEntity.toNote(): Note = Note(
    id = this.id,
    title = this.title,
    content = this.content,
    createdAt = this.createdAt,
    version = this.version,
    userId = this.user?.id
        ?: throw IllegalStateException("Note has no owner")
)

fun List<NoteEntity>.toNotes(): List<Note> = this.map { it.toNote() }