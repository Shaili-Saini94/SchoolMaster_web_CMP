package com.schoolmaster.auth.data.source

import kotlinx.browser.localStorage

actual class PlatformStorage actual constructor() {
    actual fun getItem(key: String): String? = localStorage.getItem(key)
    actual fun setItem(key: String, value: String) { localStorage.setItem(key, value) }
    actual fun removeItem(key: String) { localStorage.removeItem(key) }
    actual fun clear() { localStorage.clear() }
}
