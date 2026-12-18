package com.dertefter.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.graphics.scale
import com.dertefter.data.common.loadCursorResultWithLocalFallback
import com.dertefter.data.common.onFailureLog
import com.dertefter.data.datasource.local.LocalDataSource
import com.dertefter.data.datasource.local.room.entity.PageEntity
import com.dertefter.data.datasource.local.room.entity.PageType
import com.dertefter.data.datasource.remote.RemoteDataSource
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MediaThumbDto
import com.dertefter.data.dto.messenger.MediaUploadFinalizeRequestDto
import com.dertefter.data.dto.messenger.MediaUploadInitRequestDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.SendMessageRequestDto
import com.dertefter.data.dto.messenger.SendMessageResponseDto
import com.jamal_aliev.paginator.cursor.CursorPagingCore.Companion.UNLIMITED_CAPACITY
import com.jamal_aliev.paginator.cursor.MutableCursorPaginator
import com.jamal_aliev.paginator.cursor.bookmark.CursorBookmark
import com.jamal_aliev.paginator.cursor.cache.eviction.CursorMostRecentPagingCache
import com.jamal_aliev.paginator.cursor.dsl.mutableCursorPaginator
import com.jamal_aliev.paginator.cursor.extension.find
import com.jamal_aliev.paginator.cursor.extension.refreshAll
import com.jamal_aliev.paginator.cursor.extension.updateWhere
import com.jamal_aliev.paginator.cursor.load.CursorLoadResult
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.io.ByteArrayOutputStream
import java.io.File
import java.lang.ref.WeakReference
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@SingleIn(AppScope::class)
@Inject
class MessangerRepositoryImpl(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val crashlyticsRepository: CrashlyticsRepository,
    private val okHttpClient: OkHttpClient,
    private val json: Json,
) : MessangerRepository {

    private val chatsFlows = ConcurrentHashMap<String, MutableStateFlow<ChatDto?>>()
    private val activeChatsPaginators = CopyOnWriteArrayList<WeakReference<MutableCursorPaginator<String, ChatDto>>>()
    private val activeMessagesPaginators = CopyOnWriteArrayList<WeakReference<MutableCursorPaginator<String, MessageDto>>>()

    private val webSocketManager = MessengerWebSocketManager(
        okHttpClient = okHttpClient,
        localDataSource = localDataSource,
        json = json,
        onMessageReceived = { _, _ ->
            refreshActiveMessagePaginators()
        },
        onMessagesReadReceived = { chatId, userId, lastReadMessageId ->
            val existingChat = chatsFlows[chatId]?.value ?: findChatInPaginators(chatId)
            val isOtherUser = existingChat?.otherUserId == null || userId == existingChat.otherUserId
            val updatedChat = if (existingChat != null) {
                if (isOtherUser) {
                    existingChat.copy(otherReadMessageId = lastReadMessageId)
                } else {
                    existingChat.copy(myReadMessageId = lastReadMessageId)
                }
            } else {
                ChatDto(
                    chatId = chatId,
                    otherReadMessageId = lastReadMessageId
                )
            }
            updateChatInMem(updatedChat)
            refreshActiveMessagePaginators()
        },
        onPresenceReceived = { _, _ -> }
    ).also {
        it.connect()
    }

    private fun refreshActiveMessagePaginators() {
        activeMessagesPaginators.removeIf { it.get() == null }
        activeMessagesPaginators.forEach { ref ->
            ref.get()?.let { paginator ->
                CoroutineScope(Dispatchers.Main).launch {
                    paginator.refreshAll()
                }
            }
        }
    }

    override fun getChatsPaginator(): MutableCursorPaginator<String, ChatDto> {
        val cacheKey = "all_chats"
        return mutableCursorPaginator(capacity = UNLIMITED_CAPACITY) {
            cache = CursorMostRecentPagingCache(maxSize = 50)
            load { cursor ->
                val requestCursor = if (cursor?.self == "initial") null else cursor?.self
                val result = loadCursorResultWithLocalFallback(
                    localDataSource = localDataSource,
                    crashlyticsRepository = crashlyticsRepository,
                    type = PageType.CHAT,
                    tab = cacheKey,
                    cursor = cursor,
                    remote = {
                        val data = remoteDataSource.getMessengerChats(limit = 100, before = requestCursor)
                            .onFailureLog(crashlyticsRepository).getOrThrow()

                        data.chats.forEach { chat ->
                            updateChatInMem(chat)
                        }

                        CursorLoadResult(
                            data = data.chats,
                            bookmark = CursorBookmark(
                                prev = cursor?.prev,
                                self = cursor?.self ?: "initial",
                                next = data.nextBefore
                            )
                        )
                    },
                    local = { emptyList() }
                )

                localDataSource.upsertPage(
                    PageEntity(
                        type = PageType.CHAT,
                        tab = cacheKey,
                        self = result.bookmark.self,
                        prev = result.bookmark.prev,
                        next = result.bookmark.next,
                        isEmpty = result.data.isEmpty()
                    )
                )

                result
            }
            initialCursor = CursorBookmark(prev = null, self = "initial", next = null)
        }.also {
            activeChatsPaginators.add(WeakReference(it))
        }
    }

    override fun getMessagesPaginatorForChat(chatId: String): MutableCursorPaginator<String, MessageDto> {
        val cacheKey = chatId
        return mutableCursorPaginator(capacity = UNLIMITED_CAPACITY) {
            cache = CursorMostRecentPagingCache(maxSize = 50)
            load { cursor ->
                val requestCursor = if (cursor?.self == "initial") null else cursor?.self

                val result = loadCursorResultWithLocalFallback(
                    localDataSource = localDataSource,
                    crashlyticsRepository = crashlyticsRepository,
                    type = PageType.MESSAGE,
                    tab = cacheKey,
                    cursor = cursor,
                    remote = {
                        val data = remoteDataSource.getMessengerMessages(chatId = chatId, limit = 50, before = requestCursor)
                            .onFailureLog(crashlyticsRepository).getOrThrow()

                        data.myLastRead?.messageId?.let { lastReadId ->
                            val currentChat = chatsFlows[chatId]?.value
                                ?: findChatInPaginators(chatId)
                                ?: ChatDto(chatId = chatId, myReadMessageId = lastReadId)
                            if (currentChat.myReadMessageId != lastReadId) {
                                updateChatInMem(currentChat.copy(myReadMessageId = lastReadId))
                            } else {
                                updateChatInMem(currentChat)
                            }
                        }

                        val messagesList = data.messages

                        val fileIds = messagesList.flatMap { msg ->
                            msg.attachments.mapNotNull { it.fileId }
                        }.distinct()

                        val updatedMessages = if (fileIds.isNotEmpty()) {
                            val linksResult = remoteDataSource.getFileLinks(chatId, fileIds).getOrNull()
                            val linksMap = linksResult?.links?.associateBy { it.fileId } ?: emptyMap()

                            messagesList.map { msg ->
                                if (msg.attachments.isEmpty()) {
                                    msg
                                } else {
                                    val updatedAttachments = msg.attachments.map { att ->
                                        val linkInfo = att.fileId?.let { linksMap[it] }
                                        if (linkInfo != null) {
                                            att.copy(
                                                url = linkInfo.url ?: att.url,
                                                thumbUrl = linkInfo.thumbUrl ?: att.thumbUrl,
                                                expiresIn = linkInfo.expiresIn ?: att.expiresIn
                                            )
                                        } else {
                                            att
                                        }
                                    }
                                    msg.copy(attachments = updatedAttachments)
                                }
                            }
                        } else {
                            messagesList
                        }

                        val nextCursor = if (updatedMessages.isNotEmpty()) updatedMessages.lastOrNull()?.messageId else null
                        val prevCursor = if (updatedMessages.isNotEmpty()) updatedMessages.firstOrNull()?.messageId else null

                        localDataSource.saveMessages(PageType.MESSAGE, cacheKey, cursor?.self ?: "initial", updatedMessages, chatId)

                        CursorLoadResult(
                            data = updatedMessages,
                            bookmark = CursorBookmark(
                                prev = prevCursor,
                                self = cursor?.self ?: "initial",
                                next = nextCursor
                            )
                        )
                    },
                    local = { localDataSource.getMessagesForPage(PageType.MESSAGE, cacheKey, cursor?.self ?: "initial") }
                )

                localDataSource.upsertPage(
                    PageEntity(
                        type = PageType.MESSAGE,
                        tab = cacheKey,
                        self = result.bookmark.self,
                        prev = result.bookmark.prev,
                        next = result.bookmark.next,
                        isEmpty = result.data.isEmpty()
                    )
                )

                result
            }
            initialCursor = CursorBookmark(prev = null, self = "initial", next = null)
        }.also {
            activeMessagesPaginators.add(WeakReference(it))
        }
    }

    override fun getChat(chatId: String): Flow<ChatDto?> {
        val flow = chatsFlows.getOrPut(chatId) { MutableStateFlow(findChatInPaginators(chatId)) }
        if (flow.value == null) {
            findChatInPaginators(chatId)?.let { flow.value = it }
        }
        return flow
    }

    override suspend fun updateChat(chatId: String): Result<ChatDto> {
        return remoteDataSource.getMessengerChat(chatId)
            .onFailureLog(crashlyticsRepository)
            .onSuccess { updatedChat ->
                updateChatInMem(updatedChat)
            }
    }

    private fun findChatInPaginators(chatId: String): ChatDto? {
        activeChatsPaginators.removeIf { it.get() == null }
        for (ref in activeChatsPaginators) {
            val paginator = ref.get() ?: continue
            val chat = paginator.find { it.chatId == chatId }
            if (chat != null) return chat
        }
        return null
    }

    private fun updateChatInMem(chatDto: ChatDto) {
        val existing = chatsFlows[chatDto.chatId]?.value
        val merged = if (existing != null) {
            existing.copy(
                chatType = chatDto.chatType ?: existing.chatType,
                otherUserId = chatDto.otherUserId ?: existing.otherUserId,
                title = chatDto.title ?: existing.title,
                avatar = chatDto.avatar ?: existing.avatar,
                lastMessage = chatDto.lastMessage ?: existing.lastMessage,
                otherReadMessageId = chatDto.otherReadMessageId ?: existing.otherReadMessageId,
                myReadMessageId = chatDto.myReadMessageId ?: existing.myReadMessageId,
                unreadCount = chatDto.unreadCount
            )
        } else {
            chatDto
        }
        chatsFlows.getOrPut(chatDto.chatId) { MutableStateFlow(null) }.value = merged
        activeChatsPaginators.removeIf { it.get() == null }
        activeChatsPaginators.forEach { ref ->
            ref.get()?.updateWhere(
                predicate = { it.chatId == chatDto.chatId },
                transform = { merged }
            )
        }
    }

    override suspend fun sendMessage(
        chatId: String,
        text: String,
        replyToId: String?,
        attachments: List<String>
    ): Result<SendMessageResponseDto> {
        val clientMsgId = generateUUIDv7()
        val request = SendMessageRequestDto(
            clientMessageId = clientMsgId,
            text = text,
            replyToId = replyToId,
            attachments = attachments.ifEmpty { null }
        )
        return remoteDataSource.sendMessage(chatId, request)
            .onFailureLog(crashlyticsRepository)
    }

    private fun generateUUIDv7(): String {
        val millis = System.currentTimeMillis()
        val randomBytes = ByteArray(10)
        java.security.SecureRandom().nextBytes(randomBytes)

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

    override suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        onProgress: (Float) -> Unit
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            runCatching {
                val contentResolver = context.contentResolver
                var fileName = "file_${System.currentTimeMillis()}"
                val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"

                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            val name = cursor.getString(nameIndex)
                            if (!name.isNullOrBlank()) fileName = name
                        }
                    }
                }

                val tempFile = File.createTempFile("upload_", null, context.cacheDir)
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        tempFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: throw IllegalStateException("Cannot open input stream for uri $uri")

                    val size = tempFile.length()
                    val isImage = mimeType.startsWith("image/")

                    var width: Int? = null
                    var height: Int? = null
                    var thumbDto: MediaThumbDto? = null

                    if (isImage) {
                        try {
                            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            BitmapFactory.decodeFile(tempFile.absolutePath, boundsOpts)
                            if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                                width = boundsOpts.outWidth
                                height = boundsOpts.outHeight

                                val maxDim = 320
                                val sampleSize = calculateInSampleSize(boundsOpts, maxDim, maxDim)
                                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                                val bitmap = BitmapFactory.decodeFile(tempFile.absolutePath, decodeOpts)
                                if (bitmap != null) {
                                    val scale = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height)
                                    val thumbW = if (scale < 1f) (bitmap.width * scale).toInt() else bitmap.width
                                    val thumbH = if (scale < 1f) (bitmap.height * scale).toInt() else bitmap.height

                                    val scaledBitmap = if (scale < 1f) {
                                        bitmap.scale(thumbW, thumbH)
                                    } else {
                                        bitmap
                                    }

                                    val baos = ByteArrayOutputStream()
                                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                                    val thumbBytes = baos.toByteArray()
                                    val base64Thumb = Base64.encodeToString(thumbBytes, Base64.NO_WRAP)

                                    thumbDto = MediaThumbDto(
                                        bytes = base64Thumb,
                                        width = thumbW,
                                        height = thumbH
                                    )

                                    if (scaledBitmap != bitmap) {
                                        scaledBitmap.recycle()
                                    }
                                    bitmap.recycle()
                                }
                            }
                        } catch (_: Exception) {
                            // Ignore thumbnail failure and proceed
                        }
                    }

                    val partSize = 5L * 1024L * 1024L
                    val totalParts = maxOf(1, kotlin.math.ceil(size.toDouble() / partSize.toDouble()).toInt())

                    val initResponse = remoteDataSource.initMediaUpload(
                        MediaUploadInitRequestDto(mime = mimeType, size = size, totalParts = totalParts)
                    ).getOrThrow()

                    val uploadId = initResponse.uploadId

                    tempFile.inputStream().use { inputStream ->
                        val buffer = ByteArray(partSize.toInt())
                        for (partIndex in 0 until totalParts) {
                            val bytesRead = inputStream.read(buffer)
                            if (bytesRead > 0) {
                                val partBytes = if (bytesRead == buffer.size) buffer else buffer.copyOf(bytesRead)
                                remoteDataSource.uploadMediaPart(uploadId, partIndex, partBytes).getOrThrow()
                                val progress = (partIndex + 1).toFloat() / totalParts.toFloat()
                                onProgress(progress)
                            }
                        }
                    }

                    val finalizeResponse = remoteDataSource.finalizeMediaUpload(
                        uploadId = uploadId,
                        request = MediaUploadFinalizeRequestDto(
                            filename = fileName,
                            width = width,
                            height = height,
                            thumbhash = null,
                            thumb = thumbDto
                        )
                    ).getOrThrow()

                    finalizeResponse.fileId
                } finally {
                    tempFile.delete()
                }
            }.onFailureLog(crashlyticsRepository)
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.run { outHeight to outWidth }
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    override suspend fun saveMessage(chatId: String, message: MessageDto) {
        withContext(Dispatchers.IO) {
            localDataSource.saveMessage(message, chatId)
        }
    }

    override suspend fun markChatRead(chatId: String, lastReadMessageId: String): Result<com.dertefter.data.dto.messenger.MarkReadResponseDto> {
        val currentChat = chatsFlows[chatId]?.value ?: findChatInPaginators(chatId)
        if (currentChat != null && currentChat.unreadCount == 0 && currentChat.myReadMessageId == lastReadMessageId) {
            return Result.success(
                com.dertefter.data.dto.messenger.MarkReadResponseDto(
                    remainingUnread = 0,
                    lastReadMessage = lastReadMessageId
                )
            )
        }
        return remoteDataSource.markChatRead(chatId, lastReadMessageId)
            .onFailureLog(crashlyticsRepository)
            .onSuccess { response ->
                val chat = chatsFlows[chatId]?.value ?: findChatInPaginators(chatId)
                val updatedChat = chat?.copy(
                    myReadMessageId = response.lastReadMessage ?: lastReadMessageId,
                    unreadCount = response.remainingUnread
                ) ?: ChatDto(
                    chatId = chatId,
                    myReadMessageId = response.lastReadMessage ?: lastReadMessageId,
                    unreadCount = response.remainingUnread
                )
                updateChatInMem(updatedChat)
            }
    }
}
