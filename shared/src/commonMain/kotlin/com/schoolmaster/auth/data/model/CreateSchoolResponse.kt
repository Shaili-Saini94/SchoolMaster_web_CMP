package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateSchoolResponse(
    @SerialName("statusCode")
    val statusCode: Int? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("data")
    val data: SchoolData? = null,
    @SerialName("timestamp")
    val timestamp: String? = null
)

@Serializable
data class SchoolData(
    @SerialName("id")
    val id: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("udisecode")
    val udisecode: String? = null,
    @SerialName("schoolcategoryid")
    val schoolcategoryid: String? = null,
    @SerialName("schooltypeid")
    val schooltypeid: String? = null,
    @SerialName("stateid")
    val stateid: String? = null,
    @SerialName("districtid")
    val districtid: String? = null,
    @SerialName("blockid")
    val blockid: String? = null,
    @SerialName("village")
    val village: String? = null,
    @SerialName("cluster")
    val cluster: String? = null,
    @SerialName("locationid")
    val locationid: String? = null,
    @SerialName("statemanagementid")
    val statemanagementid: String? = null,
    @SerialName("nationalmanagementid")
    val nationalmanagementid: String? = null,
    @SerialName("schoolstatusid")
    val schoolstatusid: String? = null,
    @SerialName("status")
    val status: Int? = null,
    @SerialName("createdby")
    val createdby: String? = null,
    @SerialName("createddate")
    val createddate: String? = null,
    @SerialName("updatedby")
    val updatedby: String? = null,
    @SerialName("updateddate")
    val updateddate: String? = null,
    @SerialName("regionid")
    val regionid: String? = null,
    @SerialName("ispmshri")
    val ispmshri: Boolean? = null,
    @SerialName("statename")
    val statename: String? = null,
    @SerialName("districtname")
    val districtname: String? = null,
    @SerialName("blockname")
    val blockname: String? = null
)
