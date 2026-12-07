package com.dertefter.chat.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.dertefter.data.DownloadManager
import com.dertefter.design.components.post.AttachmentUiModel
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.spacing
import java.util.Locale

@Composable
fun OtherAttachments(
    modifier: Modifier = Modifier,
    attachments: List<AttachmentUiModel>,
    onItemClick: (attachment: AttachmentUiModel) -> Unit = {}
) {
    val context = LocalContext.current
    var pendingAttachment by remember { mutableStateOf<AttachmentUiModel?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingAttachment?.let { att ->
            downloadAttachment(context, att)
            pendingAttachment = null
        }
    }

    val requestDownloadWithPermission = { attachment: AttachmentUiModel ->
        onItemClick(attachment)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingAttachment = attachment
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            downloadAttachment(context, attachment)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        for (attachment in attachments) {
            val handleItemClick = {
                requestDownloadWithPermission(attachment)
            }

            Row(
                modifier = Modifier
                    .padding(all = MaterialTheme.spacing.small)
                    .fillMaxWidth()
                    .clickable(onClick = handleItemClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
            ) {
                FilledIconButton(
                    onClick = handleItemClick
                ) {
                    Icon(
                        imageVector = Icons.Download,
                        contentDescription = "Скачать"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = attachment.filename ?: "Файл",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val formattedSize = formatFileSize(attachment.sizePlain)
                    if (formattedSize.isNotEmpty()) {
                        Text(
                            text = formattedSize,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun downloadAttachment(context: Context, attachment: AttachmentUiModel) {
    val url = attachment.url ?: return
    val downloadManager = DownloadManager(context)
    downloadManager.requestDownload(
        url = url,
        filename = attachment.filename,
        mimeType = attachment.mimeType
    )
}

private fun formatFileSize(bytes: Long?): String {
    if (bytes == null || bytes <= 0) return ""
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
        bytes < 1024 * 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
        else -> String.format(Locale.getDefault(), "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }
}

@Preview(showBackground = true)
@Composable
fun OtherAttachmentsPreview() {
    AppTheme {
        OtherAttachments(
            attachments = listOf(
                AttachmentUiModel(
                    id = "1",
                    type = "file",
                    url = null,
                    mimeType = "application/pdf",
                    filename = "Document.pdf",
                    sizePlain = 1048576
                ),
                AttachmentUiModel(
                    id = "2",
                    type = "file",
                    url = null,
                    mimeType = "text/plain",
                    filename = "OFL.txt",
                    sizePlain = 4445
                )
            )
        )
    }
}
