package com.dertefter.chat.presentation

import android.content.Context
import android.net.Uri
import com.dertefter.design.components.post.AttachmentUiModel

sealed interface Event {
    data object OnRefresh : Event
    data object OnNavigateBack : Event

    data class OnOpenUser(val userId: String) : Event
    data class OnOpenAttachmentsViewer(val attachments: List<AttachmentUiModel>, val position: Int = 0) : Event

    data class OnAttachFiles(val uris: List<Uri>, val context: Context) : Event
    data class OnRemoveAttachment(val uri: Uri) : Event
    data class OnSendMessage(val text: String, val context: Context) : Event
}
