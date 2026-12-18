package com.notes.notes.api.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import java.time.Instant

@Entity
@Table(name = "notes")
class NoteEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @Column(name = "title", nullable = false, length = 50) var title: String,
    @Column(name = "content", nullable = false) var content: String,
    @Column(name = "created_at", nullable = false) var createdAt: Instant,
    @Column(name = "updated_at") var updatedAt: Instant? = null,
    @Column(name = "deleted_at") var deletedAt: Instant? = null,
    @Column(name = "source", nullable = false) var source: String = "MANUAL",
    @Column(name = "version") var version: Long = 1,
    @Version @Column(name = "lock_version") var lockVersion: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: User? = null
    )