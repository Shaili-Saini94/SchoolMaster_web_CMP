package com.schoolmaster.auth.data.source

actual class PlatformStorage actual constructor() {
    private val map = mutableMapOf<String, String>()
    actual fun getItem(key: String): String? = map[key]
    actual fun setItem(key: String, value: String) { map[key] = value }
    actual fun removeItem(key: String) { map.remove(key) }
    actual fun clear() { map.clear() }
}
