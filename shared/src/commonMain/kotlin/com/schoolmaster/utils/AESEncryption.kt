package com.schoolmaster.utils

object AESEncryption {

    const val ALGORITHM = "AES"
    const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    const val KEY = "hVmYq3t6w9zB&E)H@McQfTjWnZr4u7x(" // Use the same key on both ends
    const val INITVECTOR = "0000000000000000" // Use the same IV on both ends

    fun String.encryptAES(): String? {
        if (this.isBlank()) {
            return this
        }
        if (this.contains("=")) {
            return this
        }
        return encryptAESPlatform(this)
    }

    // Decrypt the provided encrypted text
    fun decrypt(encryptedText: String? = ""): String {
        if (encryptedText.isNullOrBlank()) return ""
        return decryptPlatform(encryptedText)
    }

    fun decryptIfNeeded(text: String?): String {
        if (text.isNullOrBlank()) return ""
        val isEncrypted = text.contains("=") || text.length > 15
        return if (isEncrypted) decrypt(text) else text
    }
}

expect fun encryptAESPlatform(plainText: String): String?
expect fun decryptPlatform(encryptedText: String): String
