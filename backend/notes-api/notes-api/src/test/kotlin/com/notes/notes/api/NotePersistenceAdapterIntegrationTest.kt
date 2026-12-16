package com.notes.notes.api

import com.notes.notes.api.adapter.NotePersistenceAdapter
import com.notes.notes.api.entity.NoteEntity
import com.notes.notes.api.repository.NoteJpaRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.OptimisticLockException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.springframework.boot.testcontainers.service.connection.ServiceConnection

@Testcontainers
@SpringBootTest
@Transactional
class NotePersistenceAdapterIntegrationTest {

    @Autowired
    lateinit var adapter: NotePersistenceAdapter

    @Autowired
    lateinit var repository: NoteJpaRepository

    @Autowired
    lateinit var entityManager: EntityManager

    @Test
    fun `when delete note then set deletedAt`() {
        // GIVEN
        val note = repository.save(NoteEntity(
            title = "Integration test title",
            content = "Integration test content",
            createdAt = Instant.now()
        ))
        // WHEN
        adapter.delete(note.id!!)

        entityManager.flush()
        entityManager.clear()

        // THEN
        val deletedNote = repository.findById(note.id!!)
        assertNotNull(deletedNote.get().deletedAt)
    }

    @Test
    fun `when note is soft deleted then return null`() {
        // GIVEN
        val note = repository.save(NoteEntity(
            title = "Integration test title",
            content = "Integration test content",
            createdAt = Instant.now(),
            deletedAt = Instant.now()
        ))

        // WHEN
        val expectedNote = adapter.findById(note.id!!)

        // THEN
        assertNull(expectedNote)
    }

    companion object {

        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
    }
}