package com.dertefter.data.datasource.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dertefter.data.datasource.local.room.converters.RoomConverters
import com.dertefter.data.datasource.local.room.dao.AuthSessionDao
import com.dertefter.data.datasource.local.room.dao.CommentDao
import com.dertefter.data.datasource.local.room.dao.MessageDao
import com.dertefter.data.datasource.local.room.dao.NotificationDao
import com.dertefter.data.datasource.local.room.dao.PageDao
import com.dertefter.data.datasource.local.room.dao.PostDao
import com.dertefter.data.datasource.local.room.dao.PostDraftDao
import com.dertefter.data.datasource.local.room.dao.SearchDao
import com.dertefter.data.datasource.local.room.dao.UserDao
import com.dertefter.data.datasource.local.room.entity.AuthSessionEntity
import com.dertefter.data.datasource.local.room.entity.CommentEntity
import com.dertefter.data.datasource.local.room.entity.MessageEntity
import com.dertefter.data.datasource.local.room.entity.NotificationEntity
import com.dertefter.data.datasource.local.room.entity.PageCommentEntity
import com.dertefter.data.datasource.local.room.entity.PageEntity
import com.dertefter.data.datasource.local.room.entity.PageMessageEntity
import com.dertefter.data.datasource.local.room.entity.PageNotificationEntity
import com.dertefter.data.datasource.local.room.entity.PagePostEntity
import com.dertefter.data.datasource.local.room.entity.PageUserEntity
import com.dertefter.data.datasource.local.room.entity.PostDraftEntity
import com.dertefter.data.datasource.local.room.entity.PostEntity
import com.dertefter.data.datasource.local.room.entity.SearchHashtagEntity
import com.dertefter.data.datasource.local.room.entity.TopClanEntity
import com.dertefter.data.datasource.local.room.entity.UserEntity

@Database(
    entities = [
        PageEntity::class,
        UserEntity::class,
        PostEntity::class,
        PagePostEntity::class,
        CommentEntity::class,
        PageCommentEntity::class,
        PageUserEntity::class,
        SearchHashtagEntity::class,
        NotificationEntity::class,
        PageNotificationEntity::class,
        TopClanEntity::class,
        AuthSessionEntity::class,
        PostDraftEntity::class,
        MessageEntity::class,
        PageMessageEntity::class,
    ],
    version = 74,
    exportSchema = false
)


@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pageDao(): PageDao
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun searchDao(): SearchDao
    abstract fun notificationDao(): NotificationDao
    abstract fun authSessionDao(): AuthSessionDao
    abstract fun postDraftDao(): PostDraftDao
    abstract fun messageDao(): MessageDao
}
