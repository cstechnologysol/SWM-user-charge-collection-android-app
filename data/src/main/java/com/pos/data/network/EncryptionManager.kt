package com.pos.data.network

import android.util.Base64
import com.pos.data.BuildConfig
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import kotlin.random.Random

class EncryptionManager @Inject constructor() {

    companion object {
        private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    }

    private fun sha256(): ByteArray {
        return MessageDigest.getInstance("SHA-256")
            .digest((BuildConfig.KEY).toByteArray(Charsets.UTF_8))
    }

    private fun generateRandomIV(): ByteArray {
        return Random.Default.nextBytes(16) // AES block size
    }

    fun encrypt(plainText: String): String {
        val secretKey = SecretKeySpec(sha256(), "AES")
        val iv = generateRandomIV() // AES block size
        val ivSpec = IvParameterSpec(iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)

        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        val combined = iv + encrypted // prepend IV
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }


    fun decrypt(base64Encoded: String): String {
        val combined = Base64.decode(base64Encoded, Base64.NO_WRAP)
        val iv = combined.copyOfRange(0, 16)
        val cipherText = combined.copyOfRange(16, combined.size)

        val secretKey = SecretKeySpec(sha256(), "AES")
        val ivSpec = IvParameterSpec(iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)

        val decryptedBytes = cipher.doFinal(cipherText)
        return String(decryptedBytes, Charsets.UTF_8)
    }
}