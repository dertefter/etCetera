package com.dertefter.messanger.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel

@Composable
fun ChatRoute(
    chatId: String,
    viewModel: ChatViewModel = metroViewModel()
) {
    val uiState by viewModel.getCombinedUiState(chatId).collectAsStateWithLifecycle()
    val chatState by viewModel.getChatState(chatId).collectAsStateWithLifecycle()
    val meUserId by viewModel.meUserId.collectAsStateWithLifecycle()
    val attachedFiles by viewModel.attachedFiles.collectAsStateWithLifecycle()
    val paginator = viewModel.getPaginator(chatId)

    ChatScreen(
        chatState = chatState,
        paginatorUiState = uiState,
        paginator = paginator,
        meUserId = meUserId,
        attachedFiles = attachedFiles,
        onEvent = viewModel::onEvent
    )
}
