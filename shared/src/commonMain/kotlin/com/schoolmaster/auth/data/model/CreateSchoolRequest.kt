package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateSchoolRequest(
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
    @SerialName("regionid")
    val regionid: String? = null,
    @SerialName("ispmshri")
    val ispmshri: Boolean? = null
)
