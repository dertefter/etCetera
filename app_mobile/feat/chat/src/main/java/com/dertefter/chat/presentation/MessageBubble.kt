package com.dertefter.chat.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.data.dto.messenger.DeliveryStatus
import com.dertefter.data.dto.messenger.MessageAttachmentDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.design.common.DateParser
import com.dertefter.design.components.post.AttachmentUiModel
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.spacing
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MessageBubble(
    modifier: Modifier = Modifier,
    message: MessageDto,
    meUserId: String? = null,
    onAttachmentClick: (attachments: List<AttachmentUiModel>, position: Int) -> Unit = { _, _ -> }
) {
    val isMe = message.senderId == meUserId

    val timeText = remember(message.createdAt) {
        val instant = DateParser.parseToInstant(message.createdAt)
        val time = instant?.atZone(ZoneId.systemDefault())?.toLocalTime()
        time?.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) ?: ""
    }

    val containerColor by animateColorAsState(
        if (isMe){
            when (message.deliveryStatus){
                is DeliveryStatus.Failed -> MaterialTheme.colorScheme.surfaceVariant
                is DeliveryStatus.Sending -> MaterialTheme.colorScheme.secondaryContainer
                DeliveryStatus.Sent -> MaterialTheme.colorScheme.primaryContainer
            }
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    )

    val contentColor by animateColorAsState(
        if (isMe){
            when (message.deliveryStatus){
                is DeliveryStatus.Failed -> MaterialTheme.colorScheme.onSurfaceVariant
                is DeliveryStatus.Sending -> MaterialTheme.colorScheme.onSecondaryContainer
                DeliveryStatus.Sent -> MaterialTheme.colorScheme.onPrimaryContainer
            }
        } else {
            MaterialTheme.colorScheme.onBackground
        }
    )


    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .align(if (isMe) Alignment.CenterEnd else Alignment.CenterStart)
                .widthIn(max = 320.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.End,
                itemVerticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .then(
                        if (message.text.isNullOrEmpty()){
                            Modifier
                        } else {
                            Modifier.padding(MaterialTheme.spacing.medium)
                        }
                    )

            )
            {

                if (message.attachments.isNotEmpty()) {
                    val mediaAttachments = message.attachments.filter { it.isImage || it.isVideo }
                    val otherAttachments = message.attachments.filter { it.isOther }

                    if (mediaAttachments.isNotEmpty()) {
                        val uiAttachments = mediaAttachments.map { att ->
                            val inferredMime = when {
                                att.isImage -> att.mime?.takeIf { it.startsWith("image") } ?: "image/jpeg"
                                att.isVideo -> att.mime?.takeIf { it.startsWith("video") } ?: "video/mp4"
                                else -> "unsupported"
                            }

                            AttachmentUiModel(
                                id = att.fileId ?: "",
                                type = inferredMime,
                                url = att.url,
                                mimeType = inferredMime,
                                filename = att.filename,
                                sizePlain = att.sizePlain
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .fillMaxWidth()
                                .height(320.dp)
                        ) {
                            AttachmentStack(
                                attachments = uiAttachments,
                                modifier = Modifier.fillMaxSize(),
                                onItemClick = { position ->
                                    onAttachmentClick(uiAttachments, position)
                                }
                            )

                            if (message.deliveryStatus is DeliveryStatus.Sending) {
                                val progress = (message.deliveryStatus as DeliveryStatus.Sending).progress
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.4f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (progress > 0f) {
                                        CircularProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.size(48.dp),
                                            color = Color.White
                                        )
                                    } else {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(48.dp),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (otherAttachments.isNotEmpty()) {
                        val uiOtherAttachments = otherAttachments.map { att ->
                            AttachmentUiModel(
                                id = att.fileId ?: "",
                                type = "file",
                                url = att.url,
                                mimeType = att.mime ?: "application/octet-stream",
                                filename = att.filename,
                                sizePlain = att.sizePlain
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OtherAttachments(
                                attachments = uiOtherAttachments
                            )

                            if (message.deliveryStatus is DeliveryStatus.Sending) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Color.Black.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(32.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                if (message.text.isNullOrEmpty()){
                    Spacer(modifier = Modifier.fillMaxWidth())
                } else {
                    message.text?.let { text ->
                        Text(
                            text = text,
                            modifier = Modifier.then(
                                if (message.attachments.isNotEmpty()){
                                    Modifier.weight(1f)
                                } else Modifier
                            )
                                .padding(
                                    horizontal = MaterialTheme.spacing.small,
                                    vertical = MaterialTheme.spacing.extraSmall
                                )
                        )
                    }

                }


                if (!message.text.isNullOrEmpty()){
                    TimeText(
                        timeText = timeText,
                        isMe = isMe,
                        deliveryStatus = message.deliveryStatus
                    )
                }

            }

            if (message.text.isNullOrEmpty()){
                TimeText(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(MaterialTheme.spacing.small + MaterialTheme.spacing.extraSmall)
                        .clip(CircleShape)
                        .background(containerColor)
                        .padding(MaterialTheme.spacing.small),
                    timeText = timeText,
                    isMe = isMe,
                    deliveryStatus = message.deliveryStatus
                )
            }


        }




    }
}


@Composable
private fun TimeText(
    modifier: Modifier = Modifier,
    timeText: String,
    deliveryStatus: DeliveryStatus,
    isMe: Boolean
){
    Row(
        modifier = modifier.alpha(0.76f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ){
        if (timeText.isNotEmpty()) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier
                    .padding(start = MaterialTheme.spacing.small)
            )
        }
        if (isMe){
            Crossfade(
                deliveryStatus,
                modifier = Modifier
                    .size(14.dp)
            ) { deliveryStatus ->
                when (deliveryStatus){
                    is DeliveryStatus.Failed -> {
                        Icon(
                            Icons.Error,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    is DeliveryStatus.Sending -> Icon(
                        Icons.Schedule,
                        contentDescription = "",
                    )
                    DeliveryStatus.Sent -> {
                        Icon(
                            Icons.DoneAll,
                            contentDescription = "Доставлено",
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MessageBubblePreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MessageBubble(
                message = MessageDto(
                    messageId = "1",
                    senderId = "user1",
                    text = "Hello! This is a message from someone else.",
                    createdAt = "2023-10-27T10:00:00Z"
                ),
                meUserId = "me"
            )


            MessageBubble(
                message = MessageDto(
                    messageId = "2",
                    senderId = "me",
                    text = null,
                    attachments = listOf(
                        MessageAttachmentDto(
                            mime = "image"
                        )
                    ),
                    createdAt = "2023-10-27T10:20:00Z",
                    deliveryStatus = DeliveryStatus.Sending(0.45f)
                ),
                meUserId = "me"
            )

            MessageBubble(
                message = MessageDto(
                    messageId = "2",
                    senderId = "me",
                    text = "e",
                    attachments = listOf(
                        MessageAttachmentDto(
                            mime = "image"
                        )
                    ),
                    createdAt = "2023-10-27T10:20:00Z",
                    deliveryStatus = DeliveryStatus.Sending(0.45f)
                ),
                meUserId = "me"
            )
        }
    }
}
