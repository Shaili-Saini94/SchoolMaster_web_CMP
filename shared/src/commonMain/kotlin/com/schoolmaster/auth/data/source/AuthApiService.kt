package com.schoolmaster.auth.data.source

import com.schoolmaster.auth.data.model.LoginApiResponse
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.network.ApiConstants
import com.schoolmaster.network.ApiConstants.appendAuth
import io.ktor.client.HttpClient
import io.ktor.client.call.body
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
    private val ROOT_URL = ApiConstants.ROOT_URL

    suspend fun getUserLoginWithPassword(request: LoginRequest): LoginApiResponse = client.post {
        url {
            takeFrom(ROOT_URL)
            appendPathSegments(appendAuth, "login") // api end points
        }
        headers {
            append(HttpHeaders.Accept, "application/json")
        }
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<LoginApiResponse>()
}
