package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val usernameOrEmail: String? = null,
    val password: String? = null
)
