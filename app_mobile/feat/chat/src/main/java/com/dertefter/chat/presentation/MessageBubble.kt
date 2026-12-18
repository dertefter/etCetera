package com.dertefter.chat.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dertefter.data.dto.messenger.DeliveryStatus
import com.dertefter.data.dto.messenger.MessageAttachmentDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.MessageReplyToDto
import com.dertefter.design.common.DateParser
import com.dertefter.design.components.post.AttachmentUiModel
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.spacing
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MessageBubble(
    modifier: Modifier = Modifier,
    message: MessageDto,
    meUserId: String? = null,
    isRead: Boolean = false,
    onAttachmentClick: (attachments: List<AttachmentUiModel>, position: Int) -> Unit = { _, _ -> },
    onSlide: () -> Unit = {},
    onReplyClick: (messageId: String) -> Unit = {},
) {
    val isMe = message.senderId == meUserId

    val timeText = remember(message.createdAt) {
        val instant = DateParser.parseToInstant(message.createdAt)
        val time = instant?.atZone(ZoneId.systemDefault())?.toLocalTime()
        time?.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) ?: ""
    }

    val containerColor by animateColorAsState(
        if (isMe) {
            when (message.deliveryStatus) {
                is DeliveryStatus.Failed -> MaterialTheme.colorScheme.surfaceVariant
                is DeliveryStatus.Sending -> MaterialTheme.colorScheme.secondaryContainer
                DeliveryStatus.Sent -> MaterialTheme.colorScheme.primaryContainer
            }
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    )

    val contentColor by animateColorAsState(
        if (isMe) {
            when (message.deliveryStatus) {
                is DeliveryStatus.Failed -> MaterialTheme.colorScheme.onSurfaceVariant
                is DeliveryStatus.Sending -> MaterialTheme.colorScheme.onSecondaryContainer
                DeliveryStatus.Sent -> MaterialTheme.colorScheme.onPrimaryContainer
            }
        } else {
            MaterialTheme.colorScheme.onBackground
        }
    )

    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val swipeOffsetX = remember { Animatable(0f) }
    val maxSwipePx = with(density) { 80.dp.toPx() }
    val thresholdPx = with(density) { 48.dp.toPx() }

    val currentOffset = swipeOffsetX.value
    val absOffset = abs(currentOffset)
    val progress = (absOffset / thresholdPx).coerceIn(0f, 1f)
    val isThresholdReached = absOffset >= thresholdPx

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        if (absOffset > 0f) {
            Box(
                modifier = Modifier
                    .align(if (isMe) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = MaterialTheme.spacing.small)
                    .graphicsLayer {
                        alpha = progress
                        scaleX = 0.6f + 0.4f * progress
                        scaleY = 0.6f + 0.4f * progress
                    }, contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isThresholdReached) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (isThresholdReached) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Reply,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .align(if (isMe) Alignment.CenterEnd else Alignment.CenterStart)
                .widthIn(max = 320.dp)
                .offset { IntOffset(swipeOffsetX.value.roundToInt(), 0) }
                .pointerInput(isMe) {
                    detectHorizontalDragGestures(onDragEnd = {
                        coroutineScope.launch {
                            if (abs(swipeOffsetX.value) >= thresholdPx) {
                                onSlide()
                            }
                            swipeOffsetX.animateTo(
                                0f, spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    }, onDragCancel = {
                        coroutineScope.launch {
                            swipeOffsetX.animateTo(
                                0f, spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    }, onHorizontalDrag = { change, dragAmount ->
                        val current = swipeOffsetX.value
                        val target = if (isMe) {
                            (current + dragAmount).coerceIn(-maxSwipePx, 0f)
                        } else {
                            (current + dragAmount).coerceIn(0f, maxSwipePx)
                        }
                        if (target != current) {
                            change.consume()
                            coroutineScope.launch {
                                swipeOffsetX.snapTo(target)
                            }
                        }
                    })
                }) {
            Box {
                MessageBubbleLayout(
                    hasText = !message.text.isNullOrEmpty(),
                    modifier = Modifier.padding(
                        if (message.text.isNullOrEmpty() && message.replyTo == null) {
                            0.dp
                        } else {
                            MaterialTheme.spacing.medium
                        }
                    ),
                    replyCard = message.replyTo?.let { replyTo ->
                        {
                            MessageReplyCard(
                                replyTo = replyTo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = MaterialTheme.spacing.extraSmall),
                                meUserId = meUserId,
                                onReplyClick = onReplyClick,
                                style = if (isMe){
                                    MessageReplyCardStyle.PRIMARY
                                }else{
                                    MessageReplyCardStyle.NORMAL
                                }
                            )
                        }
                    },
                    attachments = if (message.attachments.isNotEmpty()) {
                        {
                            val mediaAttachments = message.attachments.filter { it.isImage || it.isVideo }
                            val otherAttachments = message.attachments.filter { it.isOther }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
                            ) {
                                if (mediaAttachments.isNotEmpty()) {
                                    val uiAttachments = mediaAttachments.map { att ->
                                        val inferredMime = when {
                                            att.isImage -> att.mime?.takeIf { it.startsWith("image") }
                                                ?: "image/jpeg"

                                            att.isVideo -> att.mime?.takeIf { it.startsWith("video") }
                                                ?: "video/mp4"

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
                                            })

                                        if (message.deliveryStatus is DeliveryStatus.Sending) {
                                            val progress =
                                                (message.deliveryStatus as DeliveryStatus.Sending).progress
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
                                                        modifier = Modifier.size(48.dp), color = Color.White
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
                        }
                    } else null,
                    textRow = {
                        FlowRow(
                            horizontalArrangement = Arrangement.End,
                            itemVerticalAlignment = Alignment.Bottom,
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
                            modifier = if (message.text.isNullOrEmpty()) Modifier.fillMaxWidth() else Modifier
                        ) {
                            if (message.text.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.fillMaxWidth())
                            } else {
                                message.text?.let { text ->
                                    Text(
                                        text = text, modifier = Modifier
                                            .then(
                                                if (message.attachments.isNotEmpty()) {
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

                            if (!message.text.isNullOrEmpty()) {
                                TimeText(
                                    timeText = timeText, isMe = isMe, deliveryStatus = message.deliveryStatus, isRead = isRead
                                )
                            }
                        }
                    }
                )

                if (message.text.isNullOrEmpty()) {
                    TimeText(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(MaterialTheme.spacing.small + MaterialTheme.spacing.extraSmall)
                            .clip(CircleShape)
                            .background(containerColor)
                            .padding(MaterialTheme.spacing.small),
                        timeText = timeText,
                        isMe = isMe,
                        deliveryStatus = message.deliveryStatus,
                        isRead = isRead
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubbleLayout(
    modifier: Modifier = Modifier,
    hasText: Boolean,
    replyCard: (@Composable () -> Unit)? = null,
    attachments: (@Composable () -> Unit)? = null,
    textRow: @Composable () -> Unit,
) {
    if (!hasText) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
        ) {
            replyCard?.invoke()
            attachments?.invoke()
            textRow()
        }
    } else {
        Layout(
            content = {
                replyCard?.invoke()
                attachments?.invoke()
                textRow()
            },
            modifier = modifier
        ) { measurables, constraints ->
            var index = 0
            val replyMeasurable = if (replyCard != null) measurables[index++] else null
            val attachmentsMeasurable = if (attachments != null) measurables[index++] else null
            val textMeasurable = measurables[index]

            val textPlaceable = textMeasurable.measure(constraints)
            val targetWidth = textPlaceable.width

            val attachmentsPlaceable = attachmentsMeasurable?.measure(constraints)

            val maxAllowedReplyWidth = maxOf(targetWidth, attachmentsPlaceable?.width ?: 0)
            val replyConstraints = constraints.copy(
                minWidth = minOf(maxAllowedReplyWidth, constraints.maxWidth),
                maxWidth = minOf(maxAllowedReplyWidth, constraints.maxWidth)
            )
            val replyPlaceable = replyMeasurable?.measure(replyConstraints)

            val totalWidth = maxOf(
                textPlaceable.width,
                replyPlaceable?.width ?: 0,
                attachmentsPlaceable?.width ?: 0
            ).coerceIn(constraints.minWidth, constraints.maxWidth)

            val replyHeight = replyPlaceable?.height ?: 0
            val attachmentsHeight = attachmentsPlaceable?.height ?: 0
            val textHeight = textPlaceable.height
            val totalHeight = (replyHeight + attachmentsHeight + textHeight).coerceIn(constraints.minHeight, constraints.maxHeight)

            layout(totalWidth, totalHeight) {
                var y = 0
                replyPlaceable?.placeRelative(0, y)
                y += replyHeight

                attachmentsPlaceable?.placeRelative(0, y)
                y += attachmentsHeight

                textPlaceable.placeRelative(0, y)
            }
        }
    }
}

@Composable
private fun TimeText(
    modifier: Modifier = Modifier, timeText: String, deliveryStatus: DeliveryStatus, isMe: Boolean, isRead: Boolean = false
) {
    Row(
        modifier = modifier.alpha(0.76f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (timeText.isNotEmpty()) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier.padding(start = MaterialTheme.spacing.small)
            )
        }
        if (isMe) {
            Crossfade(
                targetState = Pair(deliveryStatus, isRead), modifier = Modifier.size(14.dp)
            ) { [status, read] ->
                when (status) {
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
                            if (read) Icons.DoneAll else Icons.Check,
                            contentDescription = if (read) "Прочитано" else "Отправлено",
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true,
    wallpaper = Wallpapers.RED_DOMINATED_EXAMPLE
)
@Composable
fun MessageBubblePreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MessageBubble(
                message = MessageDto(
                    messageId = "1",
                    senderId = "user1",
                    text = "Hello! This is a message from someone else.",
                    createdAt = "2023-10-27T10:00:00Z"
                ), meUserId = "me"
            )

            MessageBubble(
                message = MessageDto(
                    messageId = "3",
                    senderId = "me",
                    text = "Да, согласен!",
                    replyTo = MessageReplyToDto(
                        senderId = "user1", text = "Hello! This is a very long message that was replied to earlier in the conversation."
                    ),
                    createdAt = "2023-10-27T10:05:00Z"
                ), meUserId = "me"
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
                ), meUserId = "me"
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
                ), meUserId = "me"
            )
        }
    }
}
