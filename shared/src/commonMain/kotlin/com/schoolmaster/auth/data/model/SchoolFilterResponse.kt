package com.schoolmaster.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SchoolFilterResponse(
    @SerialName("statusCode") var statusCode: Int? = null,
    @SerialName("message") var message: String? = null,
    @SerialName("data") var data: ArrayList<SchoolFilterData>? = null,
    @SerialName("timestamp") var timestamp: String? = null
)

@Serializable
data class SchoolFilterData(

    @SerialName("id") var id: String? = null,
    @SerialName("name") var name: String? = null,
    @SerialName("udisecode") var udisecode: String? = null,
    @SerialName("schoolcategoryid") var schoolcategoryid: String? = null,
    @SerialName("schooltypeid") var schooltypeid: String? = null,
    @SerialName("stateid") var stateid: String? = null,
    @SerialName("districtid") var districtid: String? = null,
    @SerialName("blockid") var blockid: String? = null,
    @SerialName("village") var village: String? = null,
    @SerialName("cluster") var cluster: String? = null,
    @SerialName("locationid") var locationid: String? = null,
    @SerialName("statemanagementid") var statemanagementid: String? = null,
    @SerialName("nationalmanagementid") var nationalmanagementid: String? = null,
    @SerialName("schoolstatusid") var schoolstatusid: String? = null,
    @SerialName("status") var status: Int? = null,
    @SerialName("createdby") var createdby: String? = null,
    @SerialName("createddate") var createddate: String? = null,
    @SerialName("updatedby") var updatedby: String? = null,
    @SerialName("updateddate") var updateddate: String? = null,
    @SerialName("regionid") var regionid: String? = null,
    @SerialName("ispmshri") var ispmshri: Boolean? = null

)
