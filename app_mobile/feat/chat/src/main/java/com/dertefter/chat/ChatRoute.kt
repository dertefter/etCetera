package com.dertefter.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dertefter.chat.presentation.ChatScreen
import com.dertefter.chat.presentation.ChatViewModel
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
    val scrollToMessageId by viewModel.scrollToMessageId.collectAsStateWithLifecycle()
    val messageNotFound by viewModel.messageNotFoundEvent.collectAsStateWithLifecycle()
    val replyingToMessage by viewModel.replyingToMessage.collectAsStateWithLifecycle()
    val paginator = viewModel.getPaginator(chatId)

    ChatScreen(
        chatState = chatState,
        paginatorUiState = uiState,
        paginator = paginator,
        meUserId = meUserId,
        attachedFiles = attachedFiles,
        scrollToMessageId = scrollToMessageId,
        messageNotFound = messageNotFound,
        replyingToMessage = replyingToMessage,
        onEvent = viewModel::onEvent
    )
}
