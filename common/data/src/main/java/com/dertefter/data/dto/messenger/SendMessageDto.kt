package com.dertefter.data.dto.messenger

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendMessageRequestDto(
    @SerialName("client_message_id") val clientMessageId: String,
    val text: String = "",
    @SerialName("reply_to_id") val replyToId: String? = null,
    val attachments: List<String>? = null
)

@Serializable
data class SendMessageResponseDto(
    @SerialName("client_message_id") val clientMessageId: String,
    @SerialName("message_id") val messageId: String,
    @SerialName("created_at") val createdAt: String? = null,
    val attachments: List<MessageAttachmentDto> = emptyList(),
    @SerialName("event_seq") val eventSeq: Long? = null,
    @SerialName("event_seq_count") val eventSeqCount: Int? = null
)
