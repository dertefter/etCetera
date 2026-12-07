package com.dertefter.chat_list

import com.dertefter.design.components.post.AttachmentUiModel
import com.dertefter.navigation.AttachmentNavigationModel

fun AttachmentUiModel.toNavigationModel() = AttachmentNavigationModel(id, type, url, mimeType)