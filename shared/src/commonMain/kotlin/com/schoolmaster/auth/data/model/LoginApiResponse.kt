package com.schoolmaster.auth.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class LoginApiResponse(
    @SerialName("methodType")
    val methodType: String? = null,

    @SerialName("status")
    val status: Boolean? = null,

    @SerialName("statusCode")
    val statusCode: Int? = null,

    @SerialName("message")
    val message: String? = null,

    @SerialName("error")
    val error: String? = null,

    @Serializable(with = VerifyOtpResponseSerializer::class)
    @SerialName("response")
    val response: LoginResponse? = null,

    @Serializable(with = VerifyOtpResponseSerializer::class)
    @SerialName("data")
    val data: LoginResponse? = null,

    @SerialName("timestamp")
    val timestamp: String? = null,

    @SerialName("path")
    val path: String? = null,
) {
    @Serializable
    data class LoginResponse(
        @SerialName("accessToken")
        val accessToken: String? = null,

        @SerialName("access_token")
        val legacyAccessToken: String? = null,

        @SerialName("refreshToken")
        val refreshToken: String? = null,

        @SerialName("tokenType")
        val tokenType: String? = null,

        @SerialName("user")
        val user: User? = null,
    ) {
        val effectiveAccessToken: String?
            get() = accessToken ?: legacyAccessToken
    }

    @Serializable
    data class User(
        @SerialName("id")
        val id: String? = null,

        @SerialName("name")
        val name: String? = null,

        @SerialName("username")
        val username: String? = null,

        @SerialName("password")
        val password: String? = null,

        @SerialName("email")
        val email: String? = null,

        @SerialName("mobile")
        val mobile: String? = null,

        @SerialName("role")
        val role: String? = null,

        @SerialName("authprovider")
        val authprovider: String? = null,

        @SerialName("loginAttempt")
        val loginAttempt: Int? = null,

        @SerialName("lastlogin")
        val lastLogin: String? = null,

        @SerialName("loginflag")
        val loginFlag: Int? = null,

        @SerialName("userExpInDays")
        val userExpInDays: Int? = null,

        @SerialName("passwordExpInDays")
        val passwordExpInDays: Int? = null,

        @SerialName("isProfileLocked")
        val isProfileLocked: Int? = null,

        @SerialName("registrationSource")
        val registrationSource: String? = null,

        @Serializable(with = FlexibleStringSerializer::class)
        @SerialName("userTypeId")
        val userTypeId: String? = null,

        @SerialName("roleId")
        val roleId: String? = null,

        @SerialName("createdDate")
        val createdDate: String? = null,

        @SerialName("updatedDate")
        val updatedDate: String? = null,

        @SerialName("createdBy")
        val createdBy: String? = null,

        @SerialName("updatedBy")
        val updatedBy: String? = null,

        @SerialName("status")
        val status: Int? = null,

        @SerialName("lastAccountInactiveDate")
        val lastAccountInactiveDate: String? = null,

        @SerialName("lastAccountRestoredDate")
        val lastAccountRestoredDate: String? = null,

        @SerialName("userId")
        var userId: String? = null,

        @SerialName("userDemographicId")
        var userDemographicId: String? = null,

        @SerialName("firstname")
        var firstname: String? = null,

        @SerialName("middlename")
        var middlename: String? = null,

        @SerialName("lastname")
        var lastname: String? = null,

        @SerialName("fullName")
        var fullName: String? = null,

        @SerialName("dob")
        var dob: String? = null,

        @SerialName("fathername")
        var fathername: String? = null,

        @SerialName("mothername")
        var mothername: String? = null,

        @SerialName("address")
        var address: String? = null,

        @SerialName("whatsapp")
        var whatsapp: String? = null,

        @SerialName("gender")
        var gender: String? = null,

        @SerialName("countryId")
        var countryId: String? = null,

        @SerialName("stateId")
        var stateId: String? = null,

        @SerialName("districtId")
        var districtId: String? = null,

        @SerialName("divisionId")
        var divisionId: String? = null,

        @SerialName("blockId")
        var blockId: String? = null,

        @SerialName("villageId")
        var villageId: String? = null,

        @SerialName("schoolId")
        var schoolId: String? = null,

        @SerialName("schoolTypeId")
        var schoolTypeId: String? = null,

        @SerialName("udicecode")
        var udicecode: String? = null,

        @SerialName("qualificationId")
        var qualificationId: String? = null,

        @SerialName("designationId")
        var designationId: String? = null,

        @SerialName("languageId")
        var languageId: String? = null,

        @SerialName("languageName")
        var languageName: String? = null,

        @SerialName("professionId")
        var professionId: String? = null,

        @SerialName("specializationId")
        var specializationId: String? = null,

        @SerialName("registrationDate")
        var registrationDate: String? = null,

        @SerialName("profilepic")
        var profilepic: String? = null,

        @SerialName("occupationId")
        var occupationId: String? = null,

        @SerialName("deviceId")
        var deviceId: String? = null,

        @SerialName("deviceToken")
        var deviceToken: String? = null,

        @SerialName("CRRNum")
        var CRRNum: String? = null,

        @SerialName("reasonId")
        var reasonId: String? = null,

        @SerialName("userTypeName")
        var userTypeName: String? = null,

        @SerialName("roleName")
        var roleName: String? = null,

        @SerialName("teacherId")
        var teacherId: String? = null,
    )
}

@OptIn(ExperimentalSerializationApi::class)
object VerifyOtpResponseSerializer : KSerializer<LoginApiResponse.LoginResponse?> {
    override val descriptor: SerialDescriptor =
        LoginApiResponse.LoginResponse.serializer().descriptor

    override fun deserialize(decoder: Decoder): LoginApiResponse.LoginResponse? {
        val input = decoder as? JsonDecoder ?: error("")
        val element = input.decodeJsonElement()

        return when (element) {
            is JsonObject -> input.json.decodeFromJsonElement(LoginApiResponse.LoginResponse.serializer(), element)
            is JsonArray -> null  // [] → null
            is JsonNull -> null   // null → null
            else -> null
        }
    }

    override fun serialize(encoder: Encoder, value: LoginApiResponse.LoginResponse?) {
        if (value == null) {
            encoder.encodeNull()
        } else {
            encoder.encodeSerializableValue(LoginApiResponse.LoginResponse.serializer(), value)
        }
    }
}

@OptIn(ExperimentalSerializationApi::class)
object FlexibleStringSerializer : KSerializer<String?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleStringSerializer", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String? {
        val input = decoder as? JsonDecoder ?: return decoder.decodeString()
        return when (val element = input.decodeJsonElement()) {
            is JsonPrimitive -> element.contentOrNull
            else -> null
        }
    }

    override fun serialize(encoder: Encoder, value: String?) {
        if (value == null) {
            encoder.encodeNull()
        } else {
            encoder.encodeString(value)
        }
    }
}
