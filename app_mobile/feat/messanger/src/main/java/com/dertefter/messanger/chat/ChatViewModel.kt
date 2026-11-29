package com.dertefter.messanger.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.repository.MeRepository
import com.dertefter.data.repository.MessangerRepository
import com.dertefter.messanger.toNavigationModel
import com.dertefter.navigation.Navigator
import com.dertefter.navigation.Routes
import com.jamal_aliev.paginator.core.page.PaginatorUiState
import com.jamal_aliev.paginator.cursor.MutableCursorPaginator
import com.jamal_aliev.paginator.cursor.extension.refreshAll
import com.jamal_aliev.paginator.cursor.extension.uiState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@ViewModelKey
@ContributesIntoMap(AppScope::class)
@Inject
class ChatViewModel(
    private val messangerRepository: MessangerRepository,
    meRepository: MeRepository,
    private val navigator: Navigator
) : ViewModel() {

    val meUserId: StateFlow<String?> = meRepository.me
        .map { it?.id }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private var currentChatId: String? = null
    private var paginator: MutableCursorPaginator<String, MessageDto>? = null
    private var paginatorUiState: StateFlow<PaginatorUiState<MessageDto>>? = null
    private var chatState: StateFlow<ChatDto?>? = null

    fun getPaginator(chatId: String): MutableCursorPaginator<String, MessageDto> {
        if (currentChatId != chatId || paginator == null) {
            paginator?.release()
            currentChatId = chatId
            val p = messangerRepository.getMessagesPaginatorForChat(chatId).also { setupPaginator(it) }
            paginator = p
            paginatorUiState = p.uiState.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = PaginatorUiState.Idle
            )
            chatState = messangerRepository.getChat(chatId).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
            viewModelScope.launch {
                messangerRepository.updateChat(chatId)
            }
        }
        return paginator!!
    }

    fun getUiState(chatId: String): StateFlow<PaginatorUiState<MessageDto>> {
        getPaginator(chatId)
        return paginatorUiState!!
    }

    fun getChatState(chatId: String): StateFlow<ChatDto?> {
        getPaginator(chatId)
        return chatState!!
    }

    private fun setupPaginator(paginator: MutableCursorPaginator<String, MessageDto>) {
        viewModelScope.launch {
            paginator.restart()
        }
    }

    fun onEvent(event: ChatEvent) {
        when (event) {

            is ChatEvent.OnOpenUser -> {
                navigator.navigate(Routes.User(event.userId))
            }

            ChatEvent.OnRefresh -> {
                viewModelScope.launch {
                    paginator?.refreshAll()
                }
            }
            ChatEvent.OnNavigateBack -> {
                navigator.navigateUp()
            }
            is ChatEvent.OnOpenAttachmentsViewer -> {
                navigator.navigate(
                    Routes.AttachmentsViewer(
                        attachments = event.attachments.map { it.toNavigationModel() },
                        viewPosition = event.position
                    )
                )
            }
        }
    }

    override fun onCleared() {
        paginator?.release()
        paginator = null
        paginatorUiState = null
        chatState = null
    }
}

