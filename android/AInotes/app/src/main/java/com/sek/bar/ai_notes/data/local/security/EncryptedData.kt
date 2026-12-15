package com.sek.bar.ai_notes.data.local.security

data class EncryptedData(
    val ciphertext: String,
    val iv: String
)