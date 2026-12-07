package com.schoolmaster.auth.data.source

import kotlinx.browser.sessionStorage

actual class PlatformStorage actual constructor() {
    actual fun getItem(key: String): String? = sessionStorage.getItem(key)
    actual fun setItem(key: String, value: String) { sessionStorage.setItem(key, value) }
    actual fun removeItem(key: String) { sessionStorage.removeItem(key) }
    actual fun clear() { sessionStorage.clear() }
}
