package com.dertefter.chat.presentation

import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.DeliveryStatus
import com.dertefter.data.dto.messenger.MessageAttachmentDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.MessageReplyToDto
import com.dertefter.data.repository.MeRepository
import com.dertefter.data.repository.MessangerRepository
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
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.time.Instant
import java.util.UUID

data class AttachedFile(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val size: Long = 0L
) {
    val isImage: Boolean
        get() = mimeType.startsWith("image/")
}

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
    private var combinedUiState: StateFlow<PaginatorUiState<MessageDto>>? = null

    private val _attachedFiles = MutableStateFlow<List<AttachedFile>>(emptyList())
    val attachedFiles: StateFlow<List<AttachedFile>> = _attachedFiles.asStateFlow()
    private val _localMessages = MutableStateFlow<List<MessageDto>>(emptyList())

    private val _scrollToMessageId = MutableStateFlow<String?>(null)
    val scrollToMessageId: StateFlow<String?> = _scrollToMessageId.asStateFlow()

    private val _messageNotFoundEvent = MutableStateFlow<Unit?>(null)
    val messageNotFoundEvent: StateFlow<Unit?> = _messageNotFoundEvent.asStateFlow()

    private val _replyingToMessage = MutableStateFlow<MessageDto?>(null)
    val replyingToMessage: StateFlow<MessageDto?> = _replyingToMessage.asStateFlow()

    private fun ensureInitialized(chatId: String) {
        if (currentChatId == chatId && paginator != null && combinedUiState != null) return

        paginator?.release()
        currentChatId = chatId

        val p = messangerRepository.getMessagesPaginatorForChat(chatId)
        paginator = p
        viewModelScope.launch { p.restart() }

        val pUiState = p.uiState.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PaginatorUiState.Idle
        )
        paginatorUiState = pUiState

        chatState = messangerRepository.getChat(chatId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        combinedUiState = combine(pUiState, _localMessages) { uiState, local ->
            val existingItems = when (uiState) {
                is PaginatorUiState.Loading -> uiState.state.data
                is PaginatorUiState.Error -> uiState.state.data
                is PaginatorUiState.Content -> uiState.items
                else -> emptyList()
            }
            val existingIds = existingItems.map { it.messageId }.toSet()
            val filteredLocal = local.filter { localMsg ->
                localMsg.messageId !in existingIds && existingItems.none { existing ->
                    existing.text == localMsg.text && existing.senderId == localMsg.senderId
                }
            }

            val combined = (filteredLocal + existingItems).distinctBy { it.messageId }
            if (combined.isNotEmpty()) {
                PaginatorUiState.Content(
                    prependState = (uiState as? PaginatorUiState.Content)?.prependState,
                    items = combined,
                    appendState = (uiState as? PaginatorUiState.Content)?.appendState
                )
            } else {
                uiState
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PaginatorUiState.Idle
        )

        viewModelScope.launch {
            messangerRepository.updateChat(chatId)
        }
    }

    fun getPaginator(chatId: String): MutableCursorPaginator<String, MessageDto> {
        ensureInitialized(chatId)
        return paginator!!
    }

    fun getCombinedUiState(chatId: String): StateFlow<PaginatorUiState<MessageDto>> {
        ensureInitialized(chatId)
        return combinedUiState!!
    }

    fun getChatState(chatId: String): StateFlow<ChatDto?> {
        ensureInitialized(chatId)
        return chatState!!
    }

    private fun generateUUIDv7(): String {
        val millis = System.currentTimeMillis()
        val randomBytes = ByteArray(10)
        SecureRandom().nextBytes(randomBytes)

        val msb = (millis and 0xFFFFFFFFFFFFL shl 16) or
                (7L shl 12) or
                (randomBytes[0].toLong() and 0x0FL shl 8) or
                (randomBytes[1].toLong() and 0xFFL)

        val lsb = ((randomBytes[2].toLong() and 0x3FL or 0x80L) shl 56) or
                ((randomBytes[3].toLong() and 0xFFL) shl 48) or
                ((randomBytes[4].toLong() and 0xFFL) shl 40) or
                ((randomBytes[5].toLong() and 0xFFL) shl 32) or
                ((randomBytes[6].toLong() and 0xFFL) shl 24) or
                ((randomBytes[7].toLong() and 0xFFL) shl 16) or
                ((randomBytes[8].toLong() and 0xFFL) shl 8) or
                (randomBytes[9].toLong() and 0xFFL)

        return UUID(msb, lsb).toString()
    }

    private fun updateLocalMessageStatus(chatId: String, messageId: String, status: DeliveryStatus) {
        _localMessages.value = _localMessages.value.map { msg ->
            if (msg.messageId == messageId) {
                val updated = msg.copy(deliveryStatus = status)
                viewModelScope.launch {
                    messangerRepository.saveMessage(chatId, updated)
                }
                updated
            } else {
                msg
            }
        }
    }

    fun onEvent(event: Event) {
        when (event) {
            is Event.OnOpenUser -> {
                navigator.navigate(Routes.User(event.userId))
            }

            Event.OnRefresh -> {
                viewModelScope.launch {
                    paginator?.refreshAll()
                }
            }

            Event.OnNavigateBack -> {
                navigator.navigateUp()
            }

            is Event.OnOpenAttachmentsViewer -> {
                navigator.openAsDialog(
                    Routes.AttachmentsViewer(
                        attachments = event.attachments.map { it.toNavigationModel() },
                        viewPosition = event.position
                    )
                )
            }

            is Event.OnAttachFiles -> {
                val newAttached = event.uris.map { uri ->
                    var name = "file"
                    val mime = event.context.contentResolver.getType(uri) ?: "application/octet-stream"
                    var size = 0L

                    try {
                        event.context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (nameIndex != -1) {
                                    val displayName = cursor.getString(nameIndex)
                                    if (!displayName.isNullOrBlank()) name = displayName
                                }
                                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                                if (sizeIndex != -1) {
                                    size = cursor.getLong(sizeIndex)
                                }
                            }
                        }
                    } catch (_: Exception) { }

                    AttachedFile(uri = uri, name = name, mimeType = mime, size = size)
                }
                _attachedFiles.value += newAttached
            }

            is Event.OnRemoveAttachment -> {
                _attachedFiles.value = _attachedFiles.value.filter { it.uri != event.uri }
            }

            is Event.OnSelectReplyMessage -> {
                _replyingToMessage.value = event.message
            }

            Event.OnCancelReply -> {
                _replyingToMessage.value = null
            }

            is Event.OnSendMessage -> {
                val chatId = currentChatId ?: return
                val textToSend = event.text.trim()
                val attachmentsToUpload = _attachedFiles.value
                val replyMessage = _replyingToMessage.value
                if (textToSend.isEmpty() && attachmentsToUpload.isEmpty()) return

                _replyingToMessage.value = null

                val tempMessageId = generateUUIDv7()
                val optimisticAttachments = attachmentsToUpload.map { att ->
                    MessageAttachmentDto(
                        filename = att.name,
                        mime = att.mimeType,
                        sizePlain = att.size,
                        url = att.uri.toString()
                    )
                }

                val optimisticReplyTo = replyMessage?.let {
                    MessageReplyToDto(
                        messageId = it.messageId,
                        senderId = it.senderId,
                        text = it.text,
                        attachments = it.attachments
                    )
                }

                val optimisticMessage = MessageDto(
                    messageId = tempMessageId,
                    senderId = meUserId.value,
                    text = textToSend,
                    attachments = optimisticAttachments,
                    replyTo = optimisticReplyTo,
                    createdAt = Instant.now().toString(),
                    deliveryStatus = DeliveryStatus.Sending(0f)
                )

                _localMessages.value = listOf(optimisticMessage) + _localMessages.value
                _attachedFiles.value = emptyList()

                viewModelScope.launch {
                    messangerRepository.saveMessage(chatId, optimisticMessage)

                    val uploadedFileIds = mutableListOf<String>()
                    var uploadSuccess = true
                    val totalFiles = attachmentsToUpload.size

                    for (index in attachmentsToUpload.indices) {
                        val attached = attachmentsToUpload[index]
                        val fileResult = messangerRepository.uploadMedia(event.context, attached.uri) { fileProgress ->
                            val overallProgress = (index + fileProgress) / maxOf(1, totalFiles).toFloat()
                            updateLocalMessageStatus(chatId, tempMessageId, DeliveryStatus.Sending(overallProgress))
                        }

                        fileResult.onSuccess { fileId ->
                            uploadedFileIds.add(fileId)
                        }.onFailure { error ->
                            uploadSuccess = false
                            updateLocalMessageStatus(chatId, tempMessageId, DeliveryStatus.Failed(error))
                        }
                        if (!uploadSuccess) break
                    }

                    if (uploadSuccess) {
                        updateLocalMessageStatus(chatId, tempMessageId, DeliveryStatus.Sending(0.95f))
                        val sendResult = messangerRepository.sendMessage(
                            chatId = chatId,
                            text = textToSend,
                            replyToId = replyMessage?.messageId,
                            attachments = uploadedFileIds
                        )
                        sendResult.onSuccess { res ->
                            val confirmedMessage = optimisticMessage.copy(
                                messageId = res.messageId,
                                createdAt = res.createdAt ?: optimisticMessage.createdAt,
                                attachments = res.attachments.ifEmpty { optimisticMessage.attachments },
                                deliveryStatus = DeliveryStatus.Sent
                            )
                            _localMessages.value = _localMessages.value.map { msg ->
                                if (msg.messageId == tempMessageId) confirmedMessage else msg
                            }
                            messangerRepository.saveMessage(chatId, confirmedMessage)
                            messangerRepository.updateChat(chatId)
                        }.onFailure { error ->
                            updateLocalMessageStatus(chatId, tempMessageId, DeliveryStatus.Failed(error))
                        }
                    }
                }
            }

            is Event.OnReplyClick -> {
                val targetId = event.messageId
                viewModelScope.launch {
                    val p = paginator ?: return@launch

                    var found = false
                    for (_ in 0 until 100) {
                        val currentItems = combinedUiState?.value?.let { uiState ->
                            when (uiState) {
                                is PaginatorUiState.Content -> uiState.items
                                is PaginatorUiState.Loading -> uiState.state.data
                                is PaginatorUiState.Error -> uiState.state.data
                                else -> emptyList()
                            }
                        } ?: emptyList()

                        if (currentItems.any { it.messageId == targetId }) {
                            found = true
                            break
                        }

                        try {
                            p.goNextPage()
                        } catch (_: Exception) {
                            ensureActive()
                            break
                        }
                    }

                    if (found) {
                        _scrollToMessageId.value = targetId
                    } else {
                        _messageNotFoundEvent.value = Unit
                    }
                }
            }

            is Event.OnMarkRead -> {
                val chatId = currentChatId ?: return
                viewModelScope.launch {
                    messangerRepository.markChatRead(chatId, event.messageId)
                }
            }

            Event.OnClearScrollToMessage -> {
                _scrollToMessageId.value = null
            }

            Event.OnClearMessageNotFound -> {
                _messageNotFoundEvent.value = null
            }
        }
    }

    override fun onCleared() {
        paginator?.release()
        paginator = null
        paginatorUiState = null
        chatState = null
        combinedUiState = null
    }
}
