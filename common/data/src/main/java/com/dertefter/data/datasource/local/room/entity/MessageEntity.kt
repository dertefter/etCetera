package com.dertefter.data.datasource.local.room.entity

import androidx.room.Entity
import com.dertefter.data.dto.messenger.DeliveryStatus
import com.dertefter.data.dto.messenger.MessageAttachmentDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.MessageReplyToDto

@Entity(tableName = "messages", primaryKeys = ["messageId"])
data class MessageEntity(
    val messageId: String,
    val chatId: String,
    val senderId: String?,
    val text: String?,
    val attachments: List<MessageAttachmentDto>,
    val replyTo: MessageReplyToDto?,
    val createdAt: String?,
    val deliveryStatus: DeliveryStatus,
    val isDeleted: Boolean
)

@Entity(
    tableName = "page_messages",
    primaryKeys = ["type", "tab", "self", "messageId"]
)
data class PageMessageEntity(
    val type: PageType,
    val tab: String,
    val self: String,
    val messageId: String,
    val orderIndex: Int
)

fun MessageDto.asEntity(chatId: String): MessageEntity = MessageEntity(
    messageId = messageId,
    chatId = chatId,
    senderId = senderId,
    text = text,
    attachments = attachments,
    replyTo = replyTo,
    createdAt = createdAt,
    deliveryStatus = deliveryStatus,
    isDeleted = isDeleted
)

fun MessageEntity.asExternalModel(): MessageDto = MessageDto(
    messageId = messageId,
    senderId = senderId,
    text = text,
    attachments = attachments,
    replyTo = replyTo,
    createdAt = createdAt,
    deliveryStatus = deliveryStatus,
    isDeleted = isDeleted
)
