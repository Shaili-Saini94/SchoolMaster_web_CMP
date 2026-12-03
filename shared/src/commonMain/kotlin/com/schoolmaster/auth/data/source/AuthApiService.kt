package com.schoolmaster.auth.data.source

import com.schoolmaster.auth.data.model.LoginApiResponse
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.auth.data.model.ValidateUserResponse
import com.schoolmaster.network.ApiConstants
import com.schoolmaster.network.ApiConstants.appendUser
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.http.appendPathSegments

class AuthApiService(private val client: HttpClient) {

    private val BASE_URL = ApiConstants.SCHOOL_MASTER

    // Login API's
    suspend fun getValidateUser(
        userName: String,
        userTypeId: String,
        langId: Int,
    ): ValidateUserResponse = client.get {
        url {
            takeFrom(BASE_URL)
            appendPathSegments(appendUser, "validate-user") // api end points
            parameters.append("username", userName)
            parameters.append("userTypeId", userTypeId)
            parameters.append("languageId", langId.toString())
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
        }
    }.body<ValidateUserResponse>()

    suspend fun getUserLoginWithPassword(request: LoginRequest): LoginApiResponse = client.post {
        url {
            takeFrom(BASE_URL)
            appendPathSegments(appendUser, "login") // api end points
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
        }
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<LoginApiResponse>()
}
