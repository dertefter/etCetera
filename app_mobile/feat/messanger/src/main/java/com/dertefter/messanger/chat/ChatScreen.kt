package com.dertefter.messanger.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.design.components.appbar.AppTopBar
import com.dertefter.design.components.appbar.AppTopBarStyle
import com.dertefter.design.components.avatar.Avatar
import com.dertefter.design.components.buttons.AppNavigationButton
import com.dertefter.design.components.post.PrettyDate
import com.dertefter.design.components.post.PrettyDateType
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.appBarFaded
import com.dertefter.design.theme.bottomNavHeight
import com.dertefter.design.theme.isFold
import com.dertefter.design.theme.navBlurred
import com.dertefter.design.theme.navFloating
import com.dertefter.design.theme.rounding
import com.dertefter.design.theme.spacing
import com.jamal_aliev.paginator.compose.cursor.paginated
import com.jamal_aliev.paginator.compose.cursor.rememberPaginated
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
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun ChatScreen(
    chatState: ChatDto? = null,
    paginatorUiState: PaginatorUiState<MessageDto>,
    paginator: MutableCursorPaginator<String, MessageDto>,
    meUserId: String?,
    attachedFiles: List<AttachedFile> = emptyList(),
    onEvent: (ChatEvent) -> Unit,
) {

    val context = LocalContext.current
    val textFieldState = rememberTextFieldState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onEvent(ChatEvent.OnAttachFiles(uris, context))
        }
    }

    val hazeState = rememberHazeState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()


    val listState = rememberSaveable(paginator, saver = LazyListState.Saver) { LazyListState() }

    val appBarCustomOverlapFraction by animateFloatAsState(
        if (listState.canScrollForward) 1f else 0f
    )

    val bottomBarRadius by animateDpAsState(
        if (MaterialTheme.navFloating) MaterialTheme.rounding.extraLarge else 0.dp
    )

    val bottomBarHorizontalPadding by animateDpAsState(
        if (MaterialTheme.navFloating) MaterialTheme.spacing.large else 0.dp
    )

    val bottomBarBottomPadding by animateDpAsState(
        if (MaterialTheme.navFloating) WindowInsets.navigationBars.asPaddingValues()
            .calculateBottomPadding() + MaterialTheme.spacing.medium else 0.dp
    )

    val bottomBarBottomInternalPadding by animateDpAsState(
        if (!MaterialTheme.navFloating) WindowInsets.navigationBars.asPaddingValues()
            .calculateBottomPadding() else 0.dp
    )


    Scaffold(modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection), topBar = {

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
                                            ChatEvent.OnOpenUser(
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
                        onEvent(ChatEvent.OnNavigateBack)
                    })
            })
    }, bottomBar = {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(bottom = bottomBarBottomPadding)
                    .padding(horizontal = bottomBarHorizontalPadding)
                    .shadow(
                        elevation = bottomBarHorizontalPadding,
                        shape = RoundedCornerShape(bottomBarRadius)
                    )
                    .clip(RoundedCornerShape(bottomBarRadius))
                    .then(
                        if (MaterialTheme.navBlurred) {
                            Modifier.hazeBlur(
                                input = HazeInput.Backdrop(hazeState),
                                style = HazeMaterials.thick(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                ),
                            )
                        } else Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
                    )
                    .padding(bottom = bottomBarBottomInternalPadding)
                    .fillMaxWidth()
            ) {
                if (attachedFiles.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(attachedFiles, key = { it.uri }) { attached ->
                            AttachedFileItem(
                                attached = attached,
                                onRemove = { onEvent(ChatEvent.OnRemoveAttachment(attached.uri)) })
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()
                ) {
                    AppNavigationButton(
                        icon = Icons.AttachFile,
                        contentDescription = "Прикрепить файл",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            filePickerLauncher.launch("*/*")
                        },
                        modifier = Modifier.padding(all = MaterialTheme.spacing.small)
                    )
                    TextField(
                        modifier = Modifier
                            .heightIn(max = 200.dp)
                            .align(Alignment.CenterVertically)
                            .weight(1f),
                        state = textFieldState,
                        contentPadding = PaddingValues(
                            horizontal = 0.dp, vertical = MaterialTheme.spacing.extraLarge
                        ),
                        placeholder = { Text("Сообщение...") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            errorContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        )
                    )

                    val canSend = textFieldState.text.isNotEmpty() || attachedFiles.isNotEmpty()
                    AppNavigationButton(
                        icon = Icons.SendFilled,
                        contentDescription = "Отправить",
                        containerColor = if (canSend) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (canSend) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            if (canSend) {
                                val text = textFieldState.text.toString()
                                onEvent(ChatEvent.OnSendMessage(text = text, context = context))
                                textFieldState.clearText()
                            }
                        },
                        modifier = Modifier.padding(all = MaterialTheme.spacing.small)
                    )
                }
            }
        }

    }) { contentPadding ->
        AnimatedContentState(
            hazeState = hazeState,
            uiState = paginatorUiState,
            contentPadding = contentPadding,
            paginator = paginator,
            meUserId = meUserId,
            listState = listState,
            onEvent = onEvent,
        )
    }
}

@Composable
private fun AnimatedContentState(
    hazeState: HazeState,
    uiState: PaginatorUiState<MessageDto>,
    contentPadding: PaddingValues,
    paginator: MutableCursorPaginator<String, MessageDto>,
    meUserId: String?,
    listState: LazyListState,
    onEvent: (ChatEvent) -> Unit
) {
    val paged = paginator.rememberPaginated(state = listState)

    when (uiState) {
        PaginatorUiState.Idle -> {
            MessagesSkeleton(
                modifier = Modifier
                    .padding(
                        horizontal = MaterialTheme.spacing.defaultScreenPadding
                    )
                    .padding(bottom = MaterialTheme.bottomNavHeight)
            )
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

            val firstMessageId = remember(items) { items.firstOrNull()?.messageId }
            LaunchedEffect(firstMessageId) {
                if (firstMessageId != null) {
                    listState.animateScrollToItem(0)
                }
            }

            val chatListItems = remember(items) {
                buildChatListItems(items)
            }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .hazeSource(hazeState)
                        .fillMaxSize(),
                    contentPadding = contentPadding + PaddingValues(bottom = MaterialTheme.bottomNavHeight),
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
                            }) { _, item ->
                            when (item) {
                                is ChatListItem.MessageItem -> {
                                    MessageBubble(
                                        message = item.message,
                                        meUserId = meUserId,
                                        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.defaultScreenPadding),
                                        onAttachmentClick = { attachments, position ->
                                            onEvent(
                                                ChatEvent.OnOpenAttachmentsViewer(
                                                    attachments, position
                                                )
                                            )
                                        })
                                }

                                is ChatListItem.DateHeaderItem -> {
                                    ChatDateHeader(dateTime = item.dateTime)
                                }
                            }
                        }
                    }
                }

                if (uiState is PaginatorUiState.Loading && items.isEmpty()) {
                    MessagesSkeleton(
                        modifier = Modifier
                            .padding(
                                horizontal = MaterialTheme.spacing.defaultScreenPadding
                            )
                            .padding(bottom = MaterialTheme.bottomNavHeight)
                    )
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

        val instant = com.dertefter.design.common.DateParser.parseToInstant(msg.createdAt)
        val msgDateTime = instant?.atZone(ZoneId.systemDefault())?.toLocalDateTime()
        val msgDate = msgDateTime?.toLocalDate()

        val nextMsg = messages.getOrNull(i + 1)
        val nextInstant =
            nextMsg?.let { com.dertefter.design.common.DateParser.parseToInstant(it.createdAt) }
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
            com.dertefter.design.common.DateParser.parseToInstant(message.createdAt)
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

@Preview(showBackground = true)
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


@Preview(showBackground = true)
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
private fun AttachedFileItem(
    attached: AttachedFile, onRemove: () -> Unit
) {
    if (attached.isImage) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = attached.uri,
                contentDescription = attached.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(20.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(onClick = onRemove), contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Close,
                    contentDescription = "Удалить",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.height(64.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Docs,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(
                    modifier = Modifier.widthIn(max = 120.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = attached.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sizeKb = if (attached.size > 0) "${attached.size / 1024} KB" else ""
                    if (sizeKb.isNotEmpty()) {
                        Text(
                            text = sizeKb,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Close,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
