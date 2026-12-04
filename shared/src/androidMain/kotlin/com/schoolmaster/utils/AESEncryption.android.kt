package com.schoolmaster.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

actual fun encryptAESPlatform(plainText: String): String? {
    return try {
        val iv = IvParameterSpec(AESEncryption.INITVECTOR.toByteArray(charset("UTF-8")))
        val skeySpec = SecretKeySpec(AESEncryption.KEY.toByteArray(charset("UTF-8")), AESEncryption.ALGORITHM)
        val cipher = Cipher.getInstance(AESEncryption.TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv)
        val encrypted = cipher.doFinal(plainText.toByteArray())
        val encryptedKey = Base64.encodeToString(encrypted, Base64.DEFAULT)
        if (encryptedKey.contains("\n")) {
            encryptedKey.removeSuffix("\n")
        } else {
            encryptedKey
        }
    } catch (e: Exception) {
        null
    }
}

actual fun decryptPlatform(encryptedText: String): String {
    return try {
        val iv = IvParameterSpec(AESEncryption.INITVECTOR.toByteArray(charset("UTF-8")))
        val skeySpec = SecretKeySpec(AESEncryption.KEY.toByteArray(charset("UTF-8")), AESEncryption.ALGORITHM)

        val cipher = Cipher.getInstance(AESEncryption.TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv)

        val decodedValue = Base64.decode(encryptedText, Base64.DEFAULT)
        val decryptedValue = cipher.doFinal(decodedValue)

        String(decryptedValue)
    } catch (e: Exception) {
        e.printStackTrace()
        println("Error of decrypted data :- ${e.message}")
        ""
    }
}
