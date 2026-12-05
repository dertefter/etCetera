package com.dertefter.data.dto.messenger

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WebSocketEventDto(
    val type: String,
    @SerialName("chat_id") val chatId: String? = null,
    val messages: List<MessageDto>? = null,
    @SerialName("user_id") val userId: String? = null,
    val online: Boolean? = null,
    @SerialName("last_read_message") val lastReadMessage: String? = null
)
