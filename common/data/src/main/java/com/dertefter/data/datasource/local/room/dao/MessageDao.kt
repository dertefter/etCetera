package com.dertefter.data.datasource.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.dertefter.data.datasource.local.room.entity.MessageEntity
import com.dertefter.data.datasource.local.room.entity.PageMessageEntity
import com.dertefter.data.datasource.local.room.entity.PageType
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(messages: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPageMessages(pageMessages: List<PageMessageEntity>)

    @Query("""
        SELECT messages.* FROM messages
        INNER JOIN page_messages ON messages.messageId = page_messages.messageId
        WHERE page_messages.type = :type AND page_messages.tab = :tab AND page_messages.self = :self
        ORDER BY page_messages.orderIndex ASC
    """)
    suspend fun getMessagesForPage(type: PageType, tab: String, self: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE messageId = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE messageId = :messageId")
    fun observeMessage(messageId: String): Flow<MessageEntity?>

    @Query("SELECT * FROM messages WHERE chatId = :chatId")
    suspend fun getAllMessagesForChat(chatId: String): List<MessageEntity>

    @Query("DELETE FROM page_messages WHERE type = :type AND tab = :tab AND self = :self")
    suspend fun deletePageMessages(type: PageType, tab: String, self: String)

    @Query("DELETE FROM messages WHERE messageId = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Transaction
    suspend fun savePageWithMessages(
        type: PageType,
        tab: String,
        self: String,
        messages: List<MessageEntity>
    ) {
        upsertMessages(messages)
        deletePageMessages(type, tab, self)
        insertPageMessages(messages.mapIndexed { index, message ->
            PageMessageEntity(type, tab, self, message.messageId, index)
        })
    }
}
