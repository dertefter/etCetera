package com.dertefter.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.design.components.post.Attachment
import com.dertefter.design.components.post.AttachmentUiModel
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme

@Composable
fun AttachmentStack(
    modifier: Modifier = Modifier,
    attachments: List<AttachmentUiModel>,
    onItemClick: (position: Int) -> Unit = {},
) {
    AttachmentsStack(
        modifier = modifier,
        attachments = attachments,
        onItemClick = onItemClick
    )
}

@Composable
fun AttachmentsStack(
    modifier: Modifier = Modifier,
    attachments: List<AttachmentUiModel>,
    onItemClick: (position: Int) -> Unit = {},
){
    if (attachments.isEmpty()) return

    val maxColumns = 3
    val maxRows = 2

    val indexedAttachments = attachments.withIndex().toList()
    val columns = indexedAttachments.chunked(maxRows)
    val hasMore = columns.count() > maxColumns
    val displayColumnsCount = if (hasMore) maxColumns else columns.count()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (colIndex in 0 until displayColumnsCount){
            val column = columns[colIndex]
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ){
                if (hasMore && colIndex == maxColumns - 1){
                    val [originalIndex, attachment] = column.first()
                    Attachment(
                        modifier = Modifier
                            .weight(1f),
                        attachment = attachment,
                        onClick = { onItemClick(originalIndex) }
                    )

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .weight(1f)
                            .fillMaxSize()
                            .clickable { onItemClick(originalIndex) },
                        contentAlignment = Alignment.Center
                    ){
                        Icon(
                            modifier = Modifier.size(44.dp),
                            imageVector = Icons.MoreHoriz,
                            contentDescription = "Ещё",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }



                } else {
                    column.forEach { [originalIndex, attachment] ->
                        Attachment(
                            modifier = Modifier
                                .weight(1f),
                            attachment = attachment,
                            onClick = { onItemClick(originalIndex) }
                        )
                    }
                }
            }


        }
    }

}

@Preview(showBackground = true)
@Composable
fun AttachmentsStackPreview() {
    AppTheme {
        AttachmentsStack(
            attachments = listOf(
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
                AttachmentUiModel(
                    id = "1",
                    type = "image",
                    url = "https://picsum.photos/400/300",
                    mimeType = "image/jpeg"
                ),
            )
        )
    }
}