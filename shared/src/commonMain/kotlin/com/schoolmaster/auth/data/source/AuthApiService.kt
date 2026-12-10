package com.schoolmaster.auth.data.source

import com.schoolmaster.auth.data.model.BlockMasterResponse
import com.schoolmaster.auth.data.model.CreateSchoolRequest
import com.schoolmaster.auth.data.model.CreateSchoolResponse
import com.schoolmaster.auth.data.model.DistrictMasterResponse
import com.schoolmaster.auth.data.model.LocationMasterResponse
import com.schoolmaster.auth.data.model.LoginApiResponse
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.auth.data.model.NationalManagementMasterResponse
import com.schoolmaster.auth.data.model.RegionMasterResponse
import com.schoolmaster.auth.data.model.SchoolCategoryMasterResponse
import com.schoolmaster.auth.data.model.SchoolFilterResponse
import com.schoolmaster.auth.data.model.SchoolSearchResponse
import com.schoolmaster.auth.data.model.SchoolStatusMasterResponse
import com.schoolmaster.auth.data.model.SchoolTypeMasterResponse
import com.schoolmaster.auth.data.model.StateManagementMasterResponse
import com.schoolmaster.auth.data.model.StateMasterResponse
import com.schoolmaster.network.ApiConstants
import com.schoolmaster.network.ApiConstants.appendAuth
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.http.appendPathSegments


class AuthApiService(private val client: HttpClient) {

    private val SCHOOL_BASE_URL = ApiConstants.SCHOOL_BASE_URL

    suspend fun getUserLoginWithPassword(request: LoginRequest): LoginApiResponse = client.post {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments(appendAuth, "login") // api end points
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
        }
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<LoginApiResponse>()

    suspend fun getSchoolCategoryMasters(stToken: String = ""): SchoolCategoryMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("school-category-masters") // api end points
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<SchoolCategoryMasterResponse>()

    suspend fun getSchoolTypeMasters(stToken: String = ""): SchoolTypeMasterResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("school-type-masters") // api end points
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<SchoolTypeMasterResponse>()

    suspend fun getStateMasters(stToken: String = ""): StateMasterResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("state-masters") // api end points
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<StateMasterResponse>()

    suspend fun getDistrictMasters(stateId: String, stToken: String = ""): DistrictMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("state-masters", stateId, "districts") // api end points
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<DistrictMasterResponse>()

    suspend fun getBlockMasters(districtId: String, stToken: String = ""): BlockMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("district-masters", districtId, "blocks") // api end points
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<BlockMasterResponse>()

    suspend fun getLocationMasters(stToken: String = ""): LocationMasterResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("location-masters")
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<LocationMasterResponse>()

    suspend fun getStateManagementMasters(stToken: String = ""): StateManagementMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("state-management-masters")
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<StateManagementMasterResponse>()

    suspend fun getNationalManagementMasters(stToken: String = ""): NationalManagementMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("national-management-masters")
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<NationalManagementMasterResponse>()

    suspend fun getSchoolStatusMasters(stToken: String = ""): SchoolStatusMasterResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("school-status-masters")
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<SchoolStatusMasterResponse>()

    suspend fun getRegionMasters(stToken: String = ""): RegionMasterResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("region-master")
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<RegionMasterResponse>()

    suspend fun createSchool(
        request: CreateSchoolRequest,
        stToken: String = ""
    ): CreateSchoolResponse = client.post {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("school-masters")
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<CreateSchoolResponse>()

    suspend fun getSchoolById(schoolId: String, stToken: String = ""): CreateSchoolResponse =
        client.get {
            url {
                takeFrom(SCHOOL_BASE_URL)
                appendPathSegments("school-masters", schoolId)
            }
            headers {
                append(HttpHeaders.Accept, "application/json")
                if (stToken.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $stToken")
                }
            }
            contentType(ContentType.Application.Json)
        }.body<CreateSchoolResponse>()

    suspend fun updateSchool(
        request: CreateSchoolRequest,
        schoolId: String,
        stToken: String = ""
    ): CreateSchoolResponse = client.put {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("school-masters", schoolId)
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<CreateSchoolResponse>()

    // get school by udise code
    suspend fun getSchoolByUdiseCode(
        udisecode: String,
        stToken: String = ""
    ): SchoolSearchResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("school-masters", "udisecode", udisecode)
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<SchoolSearchResponse>()

    suspend fun getSchoolByBlock(
        blockId: String,
        stToken: String = ""
    ): SchoolFilterResponse = client.get {
        url {
            takeFrom(SCHOOL_BASE_URL)
            appendPathSegments("block-masters", blockId, "schools")
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
            if (stToken.isNotBlank()) {
                append(HttpHeaders.Authorization, "Bearer $stToken")
            }
        }
        contentType(ContentType.Application.Json)
    }.body<SchoolFilterResponse>()
}
