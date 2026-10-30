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

    @Test
    fun `when two transactions update same note then second update fails`() {
        // GIVEN
        val note = repository.save(
            NoteEntity(
                title = "Original",
                content = "Content",
                createdAt = Instant.now()
            )
        )

        entityManager.flush()
        entityManager.clear()

        // A pobiera wersję 0
        val noteA = repository.findById(note.id!!).get()

        // Symulujemy niezależny persistence context dla B
        entityManager.clear()

        // B pobiera również wersję 0
        val noteB = repository.findById(note.id!!).get()

        // WHEN
        noteA.title = "Changed by A"
        entityManager.flush()

        // A zmienił lockVersion z 0 -> 1
        assertEquals(1, noteA.lockVersion)

        // B nadal ma starą wersję
        noteB.title = "Changed by B"

        // THEN
        assertThrows<OptimisticLockException> {
            entityManager.flush()
        }
    }

    companion object {

        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16")
    }
}