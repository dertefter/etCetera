package com.dertefter.data.repository

import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MessageDto
import com.jamal_aliev.paginator.cursor.MutableCursorPaginator
import kotlinx.coroutines.flow.Flow

interface MessangerRepository {

    fun getChatsPaginator(): MutableCursorPaginator<String, ChatDto>

    fun getMessagesPaginatorForChat(chatId: String): MutableCursorPaginator<String, MessageDto>

    fun getChat(chatId: String): Flow<ChatDto?>

    suspend fun updateChat(chatId: String): Result<ChatDto>

}