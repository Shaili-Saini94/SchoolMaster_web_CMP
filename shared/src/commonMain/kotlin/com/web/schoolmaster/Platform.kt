package com.web.schoolmaster

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform