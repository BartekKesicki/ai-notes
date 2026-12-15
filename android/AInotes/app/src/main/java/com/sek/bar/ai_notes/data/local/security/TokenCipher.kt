package com.sek.bar.ai_notes.data.local.security

interface TokenCipher {

    fun encrypt(plaintext: String): EncryptedData

    fun decrypt(encryptedData: EncryptedData): String
}