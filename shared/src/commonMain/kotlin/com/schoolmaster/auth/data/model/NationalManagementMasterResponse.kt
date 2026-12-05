package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NationalManagementMasterResponse(
    @SerialName("statusCode")
    val statusCode: Int? = null,

    @SerialName("message")
    val message: String? = null,

    @SerialName("data")
    val data: List<NationalManagementMaster> = emptyList(),

    @SerialName("timestamp")
    val timestamp: String? = null
)

@Serializable
data class NationalManagementMaster(
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("id")
    val id: String? = null,

    @SerialName("name")
    val name: String = "",

    @SerialName("priority")
    val priority: Int? = null,

    @SerialName("status")
    val status: Int? = null,

    @SerialName("createdby")
    val createdBy: String? = null,

    @SerialName("createddate")
    val createdDate: String? = null,

    @SerialName("updatedby")
    val updatedBy: String? = null,

    @SerialName("updateddate")
    val updatedDate: String? = null
)
