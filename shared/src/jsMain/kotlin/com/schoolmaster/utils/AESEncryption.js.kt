package com.schoolmaster.utils

actual fun encryptAESPlatform(plainText: String): String? {
    return plainText
}

actual fun decryptPlatform(encryptedText: String): String {
    return encryptedText
}
