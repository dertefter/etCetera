package com.dertefter.data.datasource.local.room.converters

import androidx.room.TypeConverter
import com.dertefter.data.dto.comments.ReplyToDto
import com.dertefter.data.dto.event.ActiveNicknameDto
import com.dertefter.data.dto.feed.AttachmentDto
import com.dertefter.data.dto.feed.AuthorDto
import com.dertefter.data.dto.feed.OriginalPostDto
import com.dertefter.data.dto.feed.Pin
import com.dertefter.data.dto.feed.PollDto
import com.dertefter.data.dto.feed.SpanDto
import com.dertefter.data.dto.new_post.NewPollDto
import com.dertefter.data.dto.notifications.ActorDto
import com.dertefter.data.dto.user.LastSeenDto
import com.dertefter.data.dto.user.SubscriptionDto
import com.dertefter.data.dto.user.VisibilityDto
import com.dertefter.data.dto.messenger.DeliveryStatus
import com.dertefter.data.dto.messenger.MessageAttachmentDto
import com.dertefter.data.dto.messenger.MessageReplyToDto
import kotlinx.serialization.json.Json

class RoomConverters {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @TypeConverter
    fun fromSubscription(subscriptionDto: SubscriptionDto?): String? {
        return subscriptionDto?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toSubscription(subscriptionString: String?): SubscriptionDto? {
        return subscriptionString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromPinDto(pin: Pin?): String? {
        return pin?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toPinDto(pinDtoString: String?): Pin? {
        return pinDtoString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromLastSeenDto(lastSeenDto: LastSeenDto?): String? {
        return lastSeenDto?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toLastSeenDto(lastSeenDtoString: String?): LastSeenDto? {
        return lastSeenDtoString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromVisibilityDto(visibilityDto: VisibilityDto?): String? {
        return visibilityDto?.name?.lowercase()
    }

    @TypeConverter
    fun toVisibilityDto(value: String?): VisibilityDto {
        return value?.let {
            try {
                VisibilityDto.valueOf(it.uppercase())
            } catch (_: Exception) {
                VisibilityDto.EVERYONE
            }
        } ?: VisibilityDto.EVERYONE
    }

    @TypeConverter
    fun fromSpanList(spans: List<SpanDto>): String {
        return json.encodeToString(spans)
    }

    @TypeConverter
    fun toSpanList(spansString: String): List<SpanDto> {
        return json.decodeFromString(spansString)
    }

    @TypeConverter
    fun fromAuthorDto(author: AuthorDto): String {
        return json.encodeToString(author)
    }

    @TypeConverter
    fun toAuthorDto(authorString: String): AuthorDto {
        return json.decodeFromString(authorString)
    }

    @TypeConverter
    fun fromAttachmentList(attachments: List<AttachmentDto>): String {
        return json.encodeToString(attachments)
    }

    @TypeConverter
    fun toAttachmentList(attachmentsString: String): List<AttachmentDto> {
        return json.decodeFromString(attachmentsString)
    }

    @TypeConverter
    fun fromOriginalPostDto(originalPost: OriginalPostDto?): String? {
        return originalPost?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toOriginalPostDto(originalPostString: String?): OriginalPostDto? {
        return originalPostString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromPollDto(poll: PollDto?): String? {
        return poll?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toPollDto(pollString: String?): PollDto? {
        return pollString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromReplyToDto(replyTo: ReplyToDto?): String? {
        return replyTo?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toReplyToDto(replyToString: String?): ReplyToDto? {
        return replyToString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromActorDto(actor: ActorDto?): String? {
        return actor?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toActorDto(actorString: String?): ActorDto? {
        return actorString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromActiveNicknameDto(activeNicknameDto: ActiveNicknameDto?): String? {
        return activeNicknameDto?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toActiveNicknameDto(activeNicknameString: String?): ActiveNicknameDto? {
        return activeNicknameString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromNewPollDto(poll: NewPollDto?): String? {
        return poll?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toNewPollDto(pollString: String?): NewPollDto? {
        return pollString?.let { json.decodeFromString(it) }
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return json.encodeToString(list)
    }

    @TypeConverter
    fun toStringList(string: String): List<String> {
        return json.decodeFromString(string)
    }

    @TypeConverter
    fun fromMessageAttachmentList(attachments: List<MessageAttachmentDto>): String {
        return json.encodeToString(attachments)
    }

    @TypeConverter
    fun toMessageAttachmentList(attachmentsString: String): List<MessageAttachmentDto> {
        return try {
            json.decodeFromString(attachmentsString)
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromDeliveryStatus(status: DeliveryStatus): String {
        return json.encodeToString(status)
    }

    @TypeConverter
    fun toDeliveryStatus(statusString: String): DeliveryStatus {
        return try {
            json.decodeFromString(statusString)
        } catch (_: Exception) {
            DeliveryStatus.Sent
        }
    }

    @TypeConverter
    fun fromMessageReplyToDto(replyTo: MessageReplyToDto?): String? {
        return replyTo?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toMessageReplyToDto(replyToString: String?): MessageReplyToDto? {
        return replyToString?.let {
            try {
                json.decodeFromString(it)
            } catch (_: Exception) {
                null
            }
        }
    }

}
