package com.dertefter.chat.presentation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.design.common.DateParser
import com.dertefter.design.components.appbar.AppTopBar
import com.dertefter.design.components.appbar.AppTopBarStyle
import com.dertefter.design.components.avatar.Avatar
import com.dertefter.design.components.buttons.AppNavigationButton
import com.dertefter.design.components.loading.AppLoadingIndicator
import com.dertefter.design.components.post.PrettyDate
import com.dertefter.design.components.post.PrettyDateType
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.appBarFaded
import com.dertefter.design.theme.bottomNavHeight
import com.dertefter.design.theme.isFold
import com.dertefter.design.theme.spacing
import com.jamal_aliev.paginator.compose.cursor.paginated
import com.jamal_aliev.paginator.compose.cursor.rememberPaginated
import com.jamal_aliev.paginator.core.extension.isErrorState
import com.jamal_aliev.paginator.core.extension.isProgressState
import com.jamal_aliev.paginator.core.page.PaginatorUiState
import com.jamal_aliev.paginator.cursor.MutableCursorPaginator
import com.jamal_aliev.paginator.cursor.bookmark.CursorBookmark
import com.jamal_aliev.paginator.cursor.dsl.mutableCursorPaginator
import com.jamal_aliev.paginator.cursor.load.CursorLoadResult
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ChatScreen(
    chatState: ChatDto? = null,
    paginatorUiState: PaginatorUiState<MessageDto>,
    paginator: MutableCursorPaginator<String, MessageDto>,
    meUserId: String?,
    attachedFiles: List<AttachedFile> = emptyList(),
    scrollToMessageId: String? = null,
    messageNotFound: Unit? = null,
    replyingToMessage: MessageDto? = null,
    onEvent: (Event) -> Unit,
) {

    val context = LocalContext.current

    LaunchedEffect(messageNotFound) {
        if (messageNotFound != null) {
            Toast.makeText(context, "Сообщение не найдено", Toast.LENGTH_SHORT).show()
            onEvent(Event.OnClearMessageNotFound)
        }
    }

    val textFieldState = rememberTextFieldState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onEvent(Event.OnAttachFiles(uris, context))
        }
    }

    val hazeState = rememberHazeState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()


    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val unreadCount = chatState?.unreadCount ?: 0
    val showScrollToBottom by remember(listState, chatState) {
        derivedStateOf {
            val count = chatState?.unreadCount ?: 0
            listState.canScrollBackward || count > 0
        }
    }

    val appBarCustomOverlapFraction = 1f

    Scaffold(modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {

        val floatingAppBar = MaterialTheme.appBarFaded ?: MaterialTheme.isFold

        AppTopBar(
            customOverlapFraction = appBarCustomOverlapFraction,
            scrollBehavior = scrollBehavior,
            hazeState = hazeState,
            appTopBarStyle = AppTopBarStyle.SMALL,
            title = {
                chatState?.let { chat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .clickable(
                                onClick = {
                                    chat.otherUserId?.let { otherUserId ->
                                        onEvent(
                                            Event.OnOpenUser(
                                                otherUserId
                                            )
                                        )
                                    }

                                }


                            )
                            .then(
                                if (floatingAppBar) {
                                    Modifier.hazeBlur(
                                            HazeInput.Sources(hazeState),
                                            style = HazeMaterials.thin(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                                            )
                                        ).padding(MaterialTheme.spacing.small)
                                } else {
                                    Modifier
                                }
                            )

                    ) {
                        chat.avatar?.let { avatar ->
                            Avatar(
                                data = avatar, containerSize = 38.dp
                            )
                        }

                        chat.title?.let { title ->
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 200.dp)
                                    .padding(horizontal = MaterialTheme.spacing.medium)
                            )
                        }
                    }


                }
            },
            navigationIcon = {
                AppNavigationButton(
                    hazeState = if (floatingAppBar) hazeState else null, onClick = {
                        onEvent(Event.OnNavigateBack)
                    })
            })
    },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showScrollToBottom,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Box {
                    AppNavigationButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(0)
                            }
                        },
                        icon = Icons.ArrowDownward,
                        hazeState = hazeState,
                        modifier = Modifier.size(50.dp)
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
        ChatBottomBar(
            hazeState = hazeState,
            attachedFiles = attachedFiles,
            textFieldState = textFieldState,
            context = context,
            filePickerLauncher = filePickerLauncher,
            replyingToMessage = replyingToMessage,
            meUserId = meUserId,
            onEvent = { event ->
                if (event is Event.OnSendMessage) {
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
                onEvent(event)
            }
        )
    }) { contentPadding ->
        TiledAsyncImage(
            model = "https://xn--d1ah4a.com/cdn/public/assets/chat-background.svg",
            modifier = Modifier
                .hazeSource(hazeState)
                .fillMaxSize()
        )


        AnimatedContentState(
            chatState = chatState,
            hazeState = hazeState,
            uiState = paginatorUiState,
            contentPadding = contentPadding,
            paginator = paginator,
            meUserId = meUserId,
            listState = listState,
            scrollToMessageId = scrollToMessageId,
            onEvent = onEvent,
        )
    }
}

@Composable
private fun AnimatedContentState(
    chatState: ChatDto?,
    hazeState: HazeState,
    uiState: PaginatorUiState<MessageDto>,
    contentPadding: PaddingValues,
    paginator: MutableCursorPaginator<String, MessageDto>,
    meUserId: String?,
    listState: LazyListState,
    scrollToMessageId: String?,
    onEvent: (Event) -> Unit
) {
    val paged = paginator.rememberPaginated(state = listState)

    when (uiState) {
        PaginatorUiState.Idle -> {
        }

        is PaginatorUiState.Empty -> {
            Box(
                Modifier
                    .padding(contentPadding)
                    .fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Text("No messages yet")
            }
        }

        else -> {
            val items = when (uiState) {
                is PaginatorUiState.Loading -> uiState.state.data
                is PaginatorUiState.Error -> uiState.state.data
                is PaginatorUiState.Content -> uiState.items
            }

            val chatListItems = remember(items) {
                buildChatListItems(items)
            }

            var initialScrollDone by remember(chatState?.chatId) { mutableStateOf(false) }

            LaunchedEffect(chatListItems, chatState?.myReadMessageId, chatState?.unreadCount) {
                if (!initialScrollDone && chatListItems.isNotEmpty()) {
                    val unreadCount = chatState?.unreadCount ?: 0
                    if (unreadCount > 0) {
                        val lastReadId = chatState?.myReadMessageId
                        if (!lastReadId.isNullOrEmpty()) {
                            val targetIndex = chatListItems.indexOfFirst {
                                it is ChatListItem.MessageItem && it.message.messageId == lastReadId
                            }
                            if (targetIndex != -1) {
                                initialScrollDone = true
                                listState.scrollToItem(targetIndex)
                            }
                        }
                    } else {
                        initialScrollDone = true
                    }
                }
            }

            LaunchedEffect(scrollToMessageId, chatListItems) {
                val targetId = scrollToMessageId ?: return@LaunchedEffect
                val targetIndex = chatListItems.indexOfFirst {
                    it is ChatListItem.MessageItem && it.message.messageId == targetId
                }
                if (targetIndex != -1) {
                    initialScrollDone = true
                    listState.animateScrollToItem(targetIndex)
                    onEvent(Event.OnClearScrollToMessage)
                }
            }

            var lastSentReadId by remember(chatState?.chatId) { mutableStateOf<String?>(null) }

            LaunchedEffect(chatState?.chatId, chatListItems, chatState?.unreadCount, chatState?.myReadMessageId) {
                while (isActive) {
                    delay(180L.milliseconds)
                    val unreadCount = chatState?.unreadCount ?: 0
                    if (unreadCount == 0) continue

                    val visibleItems = listState.layoutInfo.visibleItemsInfo
                    if (visibleItems.isNotEmpty()) {
                        val minVisibleIndex = visibleItems.minOf { it.index }
                        val lastVisibleItem = chatListItems.getOrNull(minVisibleIndex)
                        if (lastVisibleItem is ChatListItem.MessageItem) {
                            val visibleMsgId = lastVisibleItem.message.messageId
                            val currentReadId = chatState?.myReadMessageId

                            if (visibleMsgId == currentReadId || visibleMsgId == lastSentReadId) {
                                continue
                            }

                            val readIndex = if (currentReadId.isNullOrEmpty()) -1 else {
                                chatListItems.indexOfFirst {
                                    it is ChatListItem.MessageItem && it.message.messageId == currentReadId
                                }
                            }
                            if (readIndex == -1 || minVisibleIndex < readIndex) {
                                lastSentReadId = visibleMsgId
                                onEvent(Event.OnMarkRead(visibleMsgId))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .hazeSource(hazeState)
                        .fillMaxSize(),
                    contentPadding = contentPadding + PaddingValues(bottom = MaterialTheme.bottomNavHeight + MaterialTheme.spacing.medium),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                    reverseLayout = true
                ) {
                    paginated(paged) {
                        itemsIndexed(
                            chatListItems, key = { _, item ->
                                when (item) {
                                    is ChatListItem.MessageItem -> item.message.messageId
                                    is ChatListItem.DateHeaderItem -> item.id
                                }
                            }) { index, item ->
                            when (item) {
                                is ChatListItem.MessageItem -> {
                                    val otherReadId = chatState?.otherReadMessageId
                                    val readIndex = if (otherReadId.isNullOrEmpty()) -1 else {
                                        chatListItems.indexOfFirst {
                                            it is ChatListItem.MessageItem && it.message.messageId == otherReadId
                                        }
                                    }
                                    val isMessageRead = if (otherReadId.isNullOrEmpty()) {
                                        false
                                    } else if (readIndex != -1) {
                                        index >= readIndex
                                    } else {
                                        item.message.messageId <= otherReadId
                                    }

                                    MessageBubble(
                                        message = item.message,
                                        meUserId = meUserId,
                                        isRead = isMessageRead,
                                        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.defaultScreenPadding),
                                        onAttachmentClick = { attachments, position ->
                                            onEvent(
                                                Event.OnOpenAttachmentsViewer(
                                                    attachments, position
                                                )
                                            )
                                        },
                                        onReplyClick = { messageId ->
                                            onEvent(Event.OnReplyClick(messageId))
                                        },
                                        onSlide = {
                                            onEvent(Event.OnSelectReplyMessage(item.message))
                                        }
                                    )
                                }

                                is ChatListItem.DateHeaderItem -> {
                                    ChatDateHeader(dateTime = item.dateTime)
                                }
                            }
                        }

                        appendIndicator {
                            MessageAppendIndicator(uiState)
                        }
                    }
                }

                val currentDateTime by remember(chatListItems, listState) {
                    derivedStateOf {
                        getCurrentViewedDate(listState, chatListItems)
                    }
                }

                if (currentDateTime != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(contentPadding)
                    ) {
                        ChatDateHeader(
                            dateTime = currentDateTime, hazeState = hazeState
                        )
                    }
                }
            }
        }
    }
}

sealed interface ChatListItem {
    data class MessageItem(val message: MessageDto) : ChatListItem
    data class DateHeaderItem(val id: String, val dateTime: LocalDateTime) : ChatListItem
}

private fun buildChatListItems(messages: List<MessageDto>): List<ChatListItem> {
    if (messages.isEmpty()) return emptyList()
    val result = mutableListOf<ChatListItem>()

    for (i in messages.indices) {
        val msg = messages[i]
        result.add(ChatListItem.MessageItem(msg))

        val instant = DateParser.parseToInstant(msg.createdAt)
        val msgDateTime = instant?.atZone(ZoneId.systemDefault())?.toLocalDateTime()
        val msgDate = msgDateTime?.toLocalDate()

        val nextMsg = messages.getOrNull(i + 1)
        val nextInstant =
            nextMsg?.let { DateParser.parseToInstant(it.createdAt) }
        val nextMsgDate = nextInstant?.atZone(ZoneId.systemDefault())?.toLocalDate()

        if (msgDate != null && msgDate != nextMsgDate) {
            result.add(
                ChatListItem.DateHeaderItem(
                    id = "date_${msgDate}_$i", dateTime = msgDateTime
                )
            )
        }
    }
    return result
}

private fun getCurrentViewedDate(
    listState: LazyListState, chatListItems: List<ChatListItem>
): LocalDateTime? {
    if (chatListItems.isEmpty()) return null
    val visibleItems = listState.layoutInfo.visibleItemsInfo
    if (visibleItems.isEmpty()) {
        return chatListItems.firstOrNull()?.getDateTime()
    }
    val topItemInfo = visibleItems.maxByOrNull { it.index }
    val topIndex = topItemInfo?.index ?: listState.firstVisibleItemIndex

    for (i in topIndex downTo 0) {
        val item = chatListItems.getOrNull(i)
        val dt = item?.getDateTime()
        if (dt != null) {
            return dt
        }
    }
    return chatListItems.firstOrNull()?.getDateTime()
}

private fun ChatListItem.getDateTime(): LocalDateTime? {
    return when (this) {
        is ChatListItem.DateHeaderItem -> dateTime
        is ChatListItem.MessageItem -> {
            DateParser.parseToInstant(message.createdAt)
                ?.atZone(ZoneId.systemDefault())?.toLocalDateTime()
        }
    }
}

@Composable
fun ChatDateHeader(
    modifier: Modifier = Modifier,
    dateTime: LocalDateTime?,
    hazeState: HazeState? = null,
) {
    if (dateTime == null) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacing.small),
        contentAlignment = Alignment.Center
    ) {
        PrettyDate(
            type = PrettyDateType.FOR_CHAT,
            createdDate = dateTime,
            modifier = Modifier
                .clip(CircleShape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeBlur(
                            HazeInput.Sources(hazeState), style = HazeMaterials.regular(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    }
                )

                .padding(
                    horizontal = MaterialTheme.spacing.medium,
                    vertical = MaterialTheme.spacing.small
                ),
            textStyle = MaterialTheme.typography.labelLargeEmphasized
        )
    }
}

@Preview(showBackground = false)
@Composable
fun ChatScreenPreview() {
    AppTheme {
        val sampleMessages = listOf(
            MessageDto(
                messageId = "1",
                senderId = "user1",
                text = "Hello! How are you doing today?",
                createdAt = "2023-10-27T10:00:00Z"
            ), MessageDto(
                messageId = "2",
                senderId = "me",
                text = "Hi! I'm doing great, working on Jetpack Compose previews and UI design.",
                createdAt = "2023-10-27T10:01:00Z"
            ), MessageDto(
                messageId = "3",
                senderId = "user1",
                text = "That sounds awesome! How is it going so far?",
                createdAt = "2023-10-27T10:02:00Z"
            ), MessageDto(
                messageId = "4",
                senderId = "me",
                text = "Everything looks super clean and pixel-perfect!",
                createdAt = "2023-10-27T10:03:00Z"
            ), MessageDto(
                messageId = "5",
                senderId = "user1",
                text = "Awesome! Let me know if you need any help with anything else.",
                createdAt = "2023-10-27T10:04:00Z"
            ), MessageDto(
                messageId = "6",
                senderId = "me",
                text = "Will do, thanks!",
                createdAt = "2023-10-27T10:05:00Z"
            )
        )

        val samplePaginator = remember {
            mutableCursorPaginator {
                load {
                    CursorLoadResult(
                        data = sampleMessages, bookmark = CursorBookmark(null, "initial", null)
                    )
                }
            }
        }
        val sampleUiState = PaginatorUiState.Content(
            prependState = null, items = sampleMessages, appendState = null
        )

        val sampleChat = ChatDto(
            chatId = "chat1", title = "Sample Chat", avatar = "❤️"
        )

        ChatScreen(
            chatState = sampleChat,
            paginatorUiState = sampleUiState,
            paginator = samplePaginator,
            meUserId = "me",
            onEvent = {})
    }
}


@Preview(showBackground = false)
@Composable
fun ChatScreenPreview2() {
    AppTheme {
        val sampleMessages = listOf(
            MessageDto(
                messageId = "1",
                senderId = "user1",
                text = "Hello! How are you doing today?",
                createdAt = "2023-10-27T10:00:00Z"
            ), MessageDto(
                messageId = "2",
                senderId = "me",
                text = "Hi! I'm doing great, working on Jetpack Compose previews and UI design.",
                createdAt = "2023-10-27T10:01:00Z"
            ), MessageDto(
                messageId = "3",
                senderId = "user1",
                text = "That sounds awesome! How is it going so far?",
                createdAt = "2023-10-27T10:02:00Z"
            ), MessageDto(
                messageId = "4",
                senderId = "me",
                text = "Everything looks super clean and pixel-perfect!",
                createdAt = "2023-10-27T10:03:00Z"
            ), MessageDto(
                messageId = "5",
                senderId = "user1",
                text = "Awesome! Let me know if you need any help with anything else.",
                createdAt = "2023-10-27T10:04:00Z"
            ), MessageDto(
                messageId = "6",
                senderId = "me",
                text = "Will do, thanks!",
                createdAt = "2023-10-27T10:05:00Z"
            )
        )

        val samplePaginator = remember {
            mutableCursorPaginator {
                load {
                    CursorLoadResult(
                        data = sampleMessages, bookmark = CursorBookmark(null, "initial", null)
                    )
                }
            }
        }
        val sampleUiState = PaginatorUiState.Idle

        val sampleChat = ChatDto(
            chatId = "chat1", title = "Sample Chat", avatar = "❤️"
        )

        ChatScreen(
            chatState = sampleChat,
            paginatorUiState = sampleUiState,
            paginator = samplePaginator,
            meUserId = "me",
            onEvent = {})
    }
}

@Composable
private fun MessageAppendIndicator(state: PaginatorUiState<MessageDto>) {
    Box(
        Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is PaginatorUiState.Loading -> AppLoadingIndicator()
            is PaginatorUiState.Error -> Text("Ошибка загрузки сообщений")
            is PaginatorUiState.Content -> {
                state.appendState?.let { appendState ->
                    if (appendState.isProgressState()) {
                        AppLoadingIndicator()
                    } else if (appendState.isErrorState()) {
                        Text("Ошибка загрузки сообщений")
                    }
                }
            }

            else -> {}
        }
    }
}
