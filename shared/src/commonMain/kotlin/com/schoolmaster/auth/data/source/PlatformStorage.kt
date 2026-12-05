package com.schoolmaster.auth.data.source

expect class PlatformStorage() {
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
    fun removeItem(key: String)
    fun clear()
}
