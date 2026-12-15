package com.sek.bar.ai_notes.data.local.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

class AesGcmTokenCipher(
    private val keyStoreManager: AndroidKeyStoreManager
) : TokenCipher {

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE_BYTES = 12
        private const val TAG_SIZE_BITS = 128
    }

    override fun encrypt(plaintext: String): EncryptedData {
        val secretKey = keyStoreManager.getOrCreateSecretKey()

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val ciphertext = cipher.doFinal(
            plaintext.toByteArray(Charsets.UTF_8)
        )

        val iv = cipher.iv

        return EncryptedData(
            ciphertext = Base64.encodeToString(
                ciphertext,
                Base64.NO_WRAP
            ),
            iv = Base64.encodeToString(
                iv,
                Base64.NO_WRAP
            )
        )
    }

    override fun decrypt(encryptedData: EncryptedData): String {
        val secretKey = keyStoreManager.getOrCreateSecretKey()

        val iv = Base64.decode(
            encryptedData.iv,
            Base64.NO_WRAP
        )

        val ciphertext = Base64.decode(
            encryptedData.ciphertext,
            Base64.NO_WRAP
        )

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey,
            GCMParameterSpec(TAG_SIZE_BITS, iv)
        )

        val plaintext = cipher.doFinal(ciphertext)

        return String(plaintext, Charsets.UTF_8)
    }
}