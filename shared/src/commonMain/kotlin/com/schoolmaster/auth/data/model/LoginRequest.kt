package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val userName: String? = null,
    val password: String? = null,
    val usertypeId: Int? = null,
    val languageId: Int? = null,
    val os: String? = null,
    val platform: String? = null,
    val androidVersion: String? = null,
    val deviceModel: String? = null
)
