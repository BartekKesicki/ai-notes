package com.notes.notes.api.model

import java.time.Instant

data class Note(
    var id: Long? = null,
    var title: String,
    var content: String,
    val version: Long,
    var createdAt: Instant,
    val userId: Long
)
