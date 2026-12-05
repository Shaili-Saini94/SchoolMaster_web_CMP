package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StateMasterResponse(
    @SerialName("statusCode")
    val statusCode: Int? = null,

    @SerialName("message")
    val message: String? = null,

    @SerialName("data")
    val data: List<StateMaster> = emptyList(),

    @SerialName("timestamp")
    val timestamp: String? = null
)

@Serializable
data class StateMaster(
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("id")
    val id: String? = null,

    @SerialName("name")
    val name: String = "",

    @SerialName("code")
    val code: String? = null,

    @SerialName("countryid")
    val countryId: String? = null,

    @SerialName("status")
    val status: Int? = null,

    @SerialName("priority")
    val priority: Int? = null,

    @SerialName("createdby")
    val createdBy: String? = null,

    @SerialName("createddate")
    val createdDate: String? = null,

    @SerialName("updatedby")
    val updatedBy: String? = null,

    @SerialName("updateddate")
    val updatedDate: String? = null
)
