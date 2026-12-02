package com.schoolmaster.auth.data.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

@Serializable
data class ValidateUserResponse(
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

    @SerialName("response")
    @Serializable(with = UserValidateFlexibleSerializer::class)
    val response: ValidateResponse? = null,
) {
    @Serializable
    data class ValidateResponse(
        @SerialName("message")
        val message: String? = null,

        @SerialName("daysLeft")
        val daysLeft: Int? = null,

        @SerialName("user")
        @Serializable(with = UserFlexibleSerializer::class)
        val user: ValidateUser? = null,
    )

    @Serializable
    data class ValidateUser(
        @SerialName("id")
        val id: String? = null,

        @SerialName("username")
        val username: String? = null,

        @SerialName("password")
        val password: String? = null,

        @SerialName("email")
        val email: String? = null,

        @SerialName("mobile")
        val mobile: String? = null,
    )
}

@OptIn(ExperimentalSerializationApi::class)
object UserFlexibleSerializer : KSerializer<ValidateUserResponse.ValidateUser?> {
    private val delegate = ValidateUserResponse.ValidateUser.serializer()

    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: ValidateUserResponse.ValidateUser?) {
        if (value != null) {
            encoder.encodeSerializableValue(delegate, value)
        } else {
            encoder.encodeNull()
        }
    }

    override fun deserialize(decoder: Decoder): ValidateUserResponse.ValidateUser? {
        val input = decoder as? JsonDecoder
            ?: throw SerializationException("This serializer only works with JSON")

        val element = input.decodeJsonElement()

        return when (element) {
            is JsonObject -> input.json.decodeFromJsonElement(delegate, element)
            is JsonArray -> {
                if (element.isNotEmpty())
                    input.json.decodeFromJsonElement(delegate, element.first())
                else
                    null
            }
            else -> null
        }
    }
}

@OptIn(ExperimentalSerializationApi::class)
object UserValidateFlexibleSerializer : KSerializer<ValidateUserResponse.ValidateResponse?> {
    private val delegate = ValidateUserResponse.ValidateResponse.serializer()

    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: ValidateUserResponse.ValidateResponse?) {
        if (value != null) {
            encoder.encodeSerializableValue(delegate, value)
        } else {
            encoder.encodeNull()
        }
    }

    override fun deserialize(decoder: Decoder): ValidateUserResponse.ValidateResponse? {
        val input = decoder as? JsonDecoder
            ?: throw SerializationException("This serializer only works with JSON")

        val element = input.decodeJsonElement()

        return when (element) {
            is JsonObject -> input.json.decodeFromJsonElement(delegate, element)
            is JsonArray -> {
                if (element.isNotEmpty())
                    input.json.decodeFromJsonElement(delegate, element.first())
                else
                    null
            }
            else -> null
        }
    }
}
