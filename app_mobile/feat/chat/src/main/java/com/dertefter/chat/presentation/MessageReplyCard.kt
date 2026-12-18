package com.dertefter.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.data.dto.messenger.MessageReplyToDto
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.spacing


enum class MessageReplyCardStyle {
    PRIMARY, NORMAL, TRANSPARENT
}

@Composable
fun MessageReplyCard(
    replyTo: MessageReplyToDto,
    modifier: Modifier = Modifier,
    meUserId: String? = null,
    onReplyClick: (messageId: String) -> Unit = {},
    style: MessageReplyCardStyle = MessageReplyCardStyle.NORMAL
) {

    val bgColor = when (style) {
        MessageReplyCardStyle.PRIMARY -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        MessageReplyCardStyle.NORMAL -> MaterialTheme.colorScheme.surfaceContainerHighest
        MessageReplyCardStyle.TRANSPARENT -> Color.Transparent
    }

    val highlightColor = when (style) {
        MessageReplyCardStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimaryContainer
        MessageReplyCardStyle.NORMAL -> MaterialTheme.colorScheme.primary
        MessageReplyCardStyle.TRANSPARENT -> MaterialTheme.colorScheme.onBackground
    }

    val textColor = when (style) {
        MessageReplyCardStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimaryContainer
        MessageReplyCardStyle.NORMAL -> MaterialTheme.colorScheme.onSurface
        MessageReplyCardStyle.TRANSPARENT -> MaterialTheme.colorScheme.onBackground
    }

    val replyText = remember(replyTo) {
        when {
            !replyTo.text.isNullOrEmpty() -> replyTo.text
            replyTo.attachments.any { it.isImage } -> "Фото"
            replyTo.attachments.any { it.isVideo } -> "Видео"
            replyTo.attachments.isNotEmpty() -> "Вложение"
            else -> ""
        }
    }
    val replySender = if (replyTo.senderId == meUserId) "Вы" else (replyTo.senderId ?: "Сообщение")

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .then(
                if (!replyTo.messageId.isNullOrEmpty()) {
                    Modifier.clickable {
                        replyTo.messageId?.let { id -> onReplyClick(id) }
                    }
                } else Modifier
            )
            .background(bgColor)
            .padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 32.dp)
                .clip(CircleShape)
                .background(highlightColor)
        )
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
        Column {
            Text(
                text = replySender,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = highlightColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!replyText.isNullOrEmpty()) {
                Text(
                    text = replyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MessageReplyCardPreview() {
    AppTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MessageReplyCard(
                replyTo = MessageReplyToDto(
                    messageId = "1",
                    senderId = "user1",
                    text = "Это отвеченное сообщение!"
                ),
                meUserId = "me"
            )
            MessageReplyCard(
                replyTo = MessageReplyToDto(
                    messageId = "2",
                    senderId = "me",
                    text = "Мой ответ на сообщение собеседника"
                ),
                meUserId = "me",
                style = MessageReplyCardStyle.PRIMARY
            )
        }
    }
}
