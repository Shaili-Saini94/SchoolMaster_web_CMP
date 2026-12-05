package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SchoolSearchResponse(
    @SerialName("status")
    val status: Int? = null,
    @SerialName("errorCode")
    val errorCode: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("response")
    val response: List<SchoolSearchItem>? = null
)

@Serializable
data class SchoolSearchItem(
    @SerialName("schoolId")
    val schoolId: Long? = null,
    @SerialName("schoolName")
    val schoolName: String? = null,
    @SerialName("stateId")
    val stateId: Int? = null,
    @SerialName("stateName")
    val stateName: String? = null,
    @SerialName("districtId")
    val districtId: Int? = null,
    @SerialName("districtName")
    val districtName: String? = null,
    @SerialName("udiseCode")
    val udiseCode: String? = null,
    @SerialName("blockId")
    val blockId: Int? = null,
    @SerialName("blockName")
    val blockName: String? = null,
    @SerialName("clusterName")
    val clusterName: String? = null,
    @SerialName("villageName")
    val villageName: String? = null,
    @SerialName("schoolTypeId")
    val schoolTypeId: Int? = null,
    @SerialName("status")
    val status: Int? = null,
    @SerialName("regionId")
    val regionId: Int? = null,
    @SerialName("regionName")
    val regionName: String? = null
)
