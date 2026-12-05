package com.dertefter.messanger.chat

import android.content.Context
import android.net.Uri
import com.dertefter.design.components.post.AttachmentUiModel

sealed interface ChatEvent {
    data object OnRefresh : ChatEvent
    data object OnNavigateBack : ChatEvent

    data class OnOpenUser(val userId: String) : ChatEvent
    data class OnOpenAttachmentsViewer(val attachments: List<AttachmentUiModel>, val position: Int = 0) : ChatEvent

    data class OnAttachFiles(val uris: List<Uri>, val context: Context) : ChatEvent
    data class OnRemoveAttachment(val uri: Uri) : ChatEvent
    data class OnSendMessage(val text: String, val context: Context) : ChatEvent
}
