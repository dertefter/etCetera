package com.dertefter.data.datasource.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.room.Room
import androidx.room.withTransaction
import com.dertefter.data.datasource.local.room.AppDatabase
import com.dertefter.data.datasource.local.room.entity.CommentEntity
import com.dertefter.data.datasource.local.room.entity.PageEntity
import com.dertefter.data.datasource.local.room.entity.PageType
import com.dertefter.data.datasource.local.room.entity.asEntity
import com.dertefter.data.datasource.local.room.entity.asExternalModel
import com.dertefter.data.datasource.local.room.entity.asFollowerExternalModel
import com.dertefter.data.datasource.local.room.entity.asMeExternalModel
import com.dertefter.data.datasource.local.room.entity.asPrivacyDto
import com.dertefter.data.di.AuthDataStore
import com.dertefter.data.di.SettingsDataStore
import com.dertefter.data.dto.auth.AuthSessionDto
import com.dertefter.data.dto.comments.CommentDto
import com.dertefter.data.dto.draft.DraftDto
import com.dertefter.data.dto.event.CurrentEvent
import com.dertefter.data.dto.feed.Pin
import com.dertefter.data.dto.feed.PostDto
import com.dertefter.data.dto.feed.asAuthorDto
import com.dertefter.data.dto.followers.FollowerUserDto
import com.dertefter.data.dto.me.Me
import com.dertefter.data.dto.me.Privacy
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.notifications.NotificationDto
import com.dertefter.data.dto.search.SearchHashtagDto
import com.dertefter.data.dto.search.TopClanDto
import com.dertefter.data.dto.user.UserDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
@SingleIn(AppScope::class)
@Inject
class LocalDataSourceImpl(
    @AuthDataStore private val authDataStore: DataStore<Preferences>,
    @SettingsDataStore private val settingsDataStore: DataStore<Preferences>,
    private val context: Context
) : LocalDataSource {

    private val currentLoginKey = stringPreferencesKey("current_login")
    private val notificationCountKey = intPreferencesKey("notification_count")
    private val loginHistoryKey = stringSetPreferencesKey("login_history")
    private val skipOnBoardingKey = booleanPreferencesKey("skip_on_boarding")
    private val emojiAvatarHarmonizationColorKey = stringPreferencesKey("emoji_avatar_harmonization_color")
    private val animatedEmojiKey = booleanPreferencesKey("animated_emoji")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val postContainedKey = booleanPreferencesKey("post_contained")
    private val postShowUsernameKey = booleanPreferencesKey("post_show_username")
    private val postSwapDateAndUsernameKey = booleanPreferencesKey("post_swap_date_and_username")
    private val navFloatingKey = booleanPreferencesKey("nav_floating")
    private val navLabeledKey = booleanPreferencesKey("nav_labeled")
    private val navBlurredKey = booleanPreferencesKey("nav_blurred")
    private val appBarBlurredKey = booleanPreferencesKey("app_bar_blurred")
    private val appBarFadedKey = booleanPreferencesKey("app_bar_faded")
    private val currentEventKey = stringPreferencesKey("current_event")
    private val pinsKey = stringPreferencesKey("pins")
    private val json = Json { ignoreUnknownKeys = true }
    private val dbCache = mutableMapOf<String?, AppDatabase>()

    private fun getDatabase(login: String?): AppDatabase {
        return dbCache.getOrPut(login) {
            val dbName = if (login == null) "etcetera-database-guest" else "etcetera-database-$login"
            Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }

    private suspend fun db() = getDatabase(currentLogin.first())

    override val currentLogin: Flow<String?> = authDataStore.data.map { preferences ->
        preferences[currentLoginKey]
    }

    override suspend fun switchToLogin(login: String?) {
        authDataStore.edit { preferences ->
            if (login == null) {
                preferences.remove(currentLoginKey)
            } else {
                preferences[currentLoginKey] = login
                val currentHistory = preferences[loginHistoryKey] ?: emptySet()
                preferences[loginHistoryKey] = currentHistory + login
            }
        }
    }

    override val loginHistory: Flow<List<String>> = authDataStore.data.map { preferences ->
        preferences[loginHistoryKey]?.toList() ?: emptyList()
    }

    override suspend fun removeLoginFromHistory(login: String) {
        authDataStore.edit { preferences ->
            val currentHistory = preferences[loginHistoryKey] ?: emptySet()
            preferences[loginHistoryKey] = currentHistory - login
        }
    }

    override val authSessions: Flow<List<AuthSessionDto>?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).authSessionDao().getAuthSessions()
    }.map { list -> list.map { it.asExternalModel() } }

    override suspend fun saveAuthSessions(sessions: List<AuthSessionDto>) {
        val dao = db().authSessionDao()
        dao.clearAuthSessions()
        dao.insertAuthSessions(sessions.map { it.asEntity() })
    }

    override suspend fun deleteAuthSession(id: String) {
        db().authSessionDao().deleteAuthSession(id)
    }

    override val me: Flow<Me?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).userDao().getMe()
    }.map { it?.asMeExternalModel() }

    override suspend fun saveMe(me: Me) {
        db().userDao().insertUser(me.asEntity())
    }

    override val privacy: Flow<Privacy?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).userDao().getMe()
    }.map { it?.asPrivacyDto() }

    override suspend fun savePrivacy(privacy: Privacy) {
        val database = db()
        database.userDao().getMeSync()?.let { me ->
            database.userDao().insertUser(
                me.copy(
                    isPrivate = privacy.isPrivate,
                    wallAccess = privacy.wallAccess,
                    likesVisibility = privacy.likesVisibility,
                    messageAccess = privacy.messageAccess,
                    showLastSeen = privacy.showLastSeen
                )
            )
        }
    }

    override val pins: Flow<List<Pin>?> = authDataStore.data.map { preferences ->
        preferences[pinsKey]?.let {
            try {
                json.decodeFromString<List<Pin>>(it)
            } catch (_: Exception) {
                null
            }
        }
    }

    override suspend fun savePins(pins: List<Pin>?) {
        authDataStore.edit { preferences ->
            if (pins == null) {
                preferences.remove(pinsKey)
            } else {
                preferences[pinsKey] = json.encodeToString(pins)
            }
        }
    }

    override val notificationCount: Flow<Int?> = authDataStore.data.map { preferences ->
        preferences[notificationCountKey]
    }

    override suspend fun saveNotificationCount(count: Int) {
        authDataStore.edit { preferences ->
            preferences[notificationCountKey] = count
        }
    }

    override fun getUserById(userId: String): Flow<UserDto?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).userDao().getUser(userId)
    }.map { it?.asExternalModel() }

    override fun getUserByUsername(username: String): Flow<UserDto?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).userDao().getUserByUsername(username)
    }.map { it?.asExternalModel() }

    override suspend fun saveUser(userDto: UserDto) {
        val database = db()
        val existingUser = database.userDao().getUserById(userDto.id)
        val isMe = existingUser?.isMe ?: false
        database.userDao().insertUser(userDto.asEntity().copy(isMe = isMe))
    }

    override suspend fun upsertPage(page: PageEntity) {
        db().pageDao().upsert(page)
    }

    override suspend fun getPage(type: PageType, tab: String, self: String): PageEntity? {
        return db().pageDao().getPage(type, tab, self)
    }

    override suspend fun getAllPages(type: PageType, tab: String): List<PageEntity> {
        return db().pageDao().getAllPages(type, tab)
    }

    override suspend fun getAllPages(type: PageType): List<PageEntity> {
        return db().pageDao().getAllPages(type)
    }

    override suspend fun deletePage(type: PageType, tab: String, self: String) {
        db().pageDao().deletePage(type, tab, self)
    }

    override suspend fun deleteAllPages(type: PageType, tab: String) {
        db().pageDao().deleteAll(type, tab)
    }

    override suspend fun savePosts(type: PageType, tab: String, self: String, posts: List<PostDto>) {
        val database = db()
        val authors = posts.map { it.author } +
            posts.mapNotNull { it.originalPost?.author?.asAuthorDto() }
        database.withTransaction {
            database.postDao().savePageWithPosts(type, tab, self, posts.map { it.asEntity() })
            database.userDao().upsertUsersFromAuthors(authors)
        }
    }

    override suspend fun getPostsForPage(type: PageType, tab: String, self: String): List<PostDto> {
        return db().postDao().getPostsForPage(type, tab, self).map { it.asExternalModel() }
    }

    override suspend fun getAllPosts(): List<PostDto> {
        return db().postDao().getAllPosts().map { it.asExternalModel() }
    }

    override suspend fun savePost(post: PostDto) {
        db().postDao().upsertPosts(listOf(post.asEntity()))
    }

    override suspend fun deletePost(postId: String) {
        db().postDao().deletePost(postId)
    }

    override fun getPost(postId: String): Flow<PostDto?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).postDao().getPost(postId)
    }.map { it?.asExternalModel() }

    override suspend fun saveComments(type: PageType, tab: String, self: String, comments: List<CommentDto>) {
        val database = db()
        val flatComments = mutableListOf<CommentEntity>()
        fun flatten(list: List<CommentDto>, parentId: String?) {
            list.forEach { dto ->
                flatComments.add(dto.asEntity(parentId))
                dto.replies?.let { flatten(it, dto.id) }
            }
        }
        flatten(comments, null)
        database.commentDao().savePageWithComments(type, tab, self, flatComments.filter { it.parentId == null })
        database.commentDao().upsertComments(flatComments.filter { it.parentId != null })
    }

    override suspend fun getCommentsForPage(type: PageType, tab: String, self: String): List<CommentDto> {
        val database = db()
        val topLevel = database.commentDao().getCommentsForPage(type, tab, self)
        suspend fun fillReplies(entity: CommentEntity): CommentDto {
            val replies = database.commentDao().getRepliesForComment(entity.id).map { fillReplies(it) }
            return entity.asExternalModel(replies.ifEmpty { null })
        }
        return topLevel.map { fillReplies(it) }
    }

    override suspend fun getAllComments(): List<CommentDto> {
        return db().commentDao().getAllComments().map { it.asExternalModel() }
    }

    override suspend fun saveComment(comment: CommentDto) {
        val database = db()
        val flatComments = mutableListOf<CommentEntity>()
        fun flatten(dto: CommentDto, parentId: String?) {
            flatComments.add(dto.asEntity(parentId))
            dto.replies?.forEach { flatten(it, dto.id) }
        }
        val existing = database.commentDao().getCommentById(comment.id)
        flatten(comment, existing?.parentId)
        database.commentDao().upsertComments(flatComments)
    }

    override suspend fun deleteComment(commentId: String) {
        db().commentDao().deleteComment(commentId)
    }

    override fun getComment(commentId: String): Flow<CommentDto?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).commentDao().observeComment(commentId)
    }.map { it?.asExternalModel() }

    override suspend fun saveUsers(type: PageType, tab: String, self: String, users: List<FollowerUserDto>) {
        db().userDao().savePageWithUsers(type, tab, self, users.map { it.asEntity() })
    }

    override suspend fun getUsersForPage(type: PageType, tab: String, self: String): List<FollowerUserDto> {
        return db().userDao().getUsersForPage(type, tab, self).map { it.asFollowerExternalModel() }
    }

    override suspend fun saveNotifications(type: PageType, tab: String, self: String, notifications: List<NotificationDto>) {
        db().notificationDao().savePageWithNotifications(type, tab, self, notifications.map { it.asEntity() })
    }

    override suspend fun getNotificationsForPage(type: PageType, tab: String, self: String): List<NotificationDto> {
        return db().notificationDao().getNotificationsForPage(type, tab, self).map { it.asExternalModel() }
    }

    override fun getTrendingHashtags(): Flow<List<SearchHashtagDto>?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).searchDao().getTrendingHashtags()
    }.map { it.map { hashtag -> hashtag.asExternalModel() } }

    override suspend fun saveTrendingHashtags(hashtags: List<SearchHashtagDto>) {
        db().searchDao().updateTrendingHashtags(hashtags.map { it.asEntity() })
    }

    override fun getTopClans(): Flow<List<TopClanDto>?> = currentLogin.flatMapLatest { login ->
        getDatabase(login).searchDao().getTopClans()
    }.map { it.map { clan -> clan.asExternalModel() } }

    override suspend fun saveTopClans(clans: List<TopClanDto>) {
        db().searchDao().updateTopClans(clans.map { it.asEntity() })
    }

    override val emojiAvatarHarmonizationColor: Flow<String?> = settingsDataStore.data.map { preferences ->
        preferences[emojiAvatarHarmonizationColorKey]
    }

    override suspend fun updateEmojiAvatarHarmonizationColor(color: String?) {
        settingsDataStore.edit { preferences ->
            if (color == null) {
                preferences.remove(emojiAvatarHarmonizationColorKey)
            } else {
                preferences[emojiAvatarHarmonizationColorKey] = color
            }
        }
    }

    override val animatedEmoji: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[animatedEmojiKey] ?: true
    }

    override suspend fun updateAnimatedEmoji(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[animatedEmojiKey] = value
        }
    }

    override val skipOnBoarding: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[skipOnBoardingKey] ?: false
    }

    override suspend fun updateSkipOnBoarding(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[skipOnBoardingKey] = value
        }
    }

    override val darkTheme: Flow<Boolean?> = settingsDataStore.data.map { preferences ->
        preferences[darkThemeKey]
    }

    override suspend fun updateDarkTheme(darkTheme: Boolean?) {
        settingsDataStore.edit { preferences ->
            if (darkTheme == null) {
                preferences.remove(darkThemeKey)
            } else {
                preferences[darkThemeKey] = darkTheme
            }
        }
    }

    override val postContained: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[postContainedKey] ?: true
    }

    override suspend fun updatePostContained(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[postContainedKey] = value
        }
    }

    override val postShowUsername: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[postShowUsernameKey] ?: true
    }

    override suspend fun updatePostShowUsername(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[postShowUsernameKey] = value
        }
    }

    override val postSwapDateAndUsername: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[postSwapDateAndUsernameKey] ?: false
    }

    override suspend fun updatePostSwapDateAndUsername(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[postSwapDateAndUsernameKey] = value
        }
    }

    override val navFloating: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[navFloatingKey] ?: true
    }

    override suspend fun updateNavFloating(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[navFloatingKey] = value
        }
    }

    override val navLabeled: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[navLabeledKey] ?: false
    }

    override suspend fun updateNavLabeled(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[navLabeledKey] = value
        }
    }

    override val navBlurred: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[navBlurredKey] ?: true
    }

    override suspend fun updateNavBlurred(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[navBlurredKey] = value
        }
    }

    override val appBarBlurred: Flow<Boolean> = settingsDataStore.data.map { preferences ->
        preferences[appBarBlurredKey] ?: true
    }

    override suspend fun updateAppBarBlurred(value: Boolean) {
        settingsDataStore.edit { preferences ->
            preferences[appBarBlurredKey] = value
        }
    }

    override val appBarFaded: Flow<Boolean?> = settingsDataStore.data.map { preferences ->
        preferences[appBarFadedKey]
    }

    override suspend fun updateAppBarFaded(value: Boolean?) {
        settingsDataStore.edit { preferences ->
            if (value == null) {
                preferences.remove(appBarFadedKey)
            } else {
                preferences[appBarFadedKey] = value
            }
        }
    }

    override val currentEvent: Flow<CurrentEvent?> = settingsDataStore.data.map { preferences ->
        preferences[currentEventKey]?.let {
            try {
                json.decodeFromString<CurrentEvent>(it)
            } catch (_: Exception) {
                null
            }
        }
    }

    override suspend fun saveCurrentEvent(currentEvent: CurrentEvent?) {
        settingsDataStore.edit { preferences ->
            if (currentEvent == null) {
                preferences.remove(currentEventKey)
            } else {
                preferences[currentEventKey] = json.encodeToString(currentEvent)
            }
        }
    }

    override suspend fun saveDraft(key: String, draftDto: DraftDto) {
        db().postDraftDao().savePostDraft(draftDto.asEntity(key))
    }

    override fun getDraft(key: String): Flow<DraftDto> = currentLogin.flatMapLatest { login ->
        getDatabase(login).postDraftDao().getPostDraft(key)
    }.map { entity ->
        entity?.asExternalModel() ?: DraftDto()
    }

    override suspend fun saveMessages(type: PageType, tab: String, self: String, messages: List<MessageDto>, chatId: String) {
        val database = db()
        val entities = messages.map { it.asEntity(chatId) }
        database.messageDao().savePageWithMessages(type, tab, self, entities)
    }

    override suspend fun getMessagesForPage(type: PageType, tab: String, self: String): List<MessageDto> {
        val database = db()
        return database.messageDao().getMessagesForPage(type, tab, self).map { it.asExternalModel() }
    }

    override suspend fun saveMessage(message: MessageDto, chatId: String) {
        val database = db()
        database.messageDao().upsertMessages(listOf(message.asEntity(chatId)))
    }

    override suspend fun deleteMessage(messageId: String) {
        db().messageDao().deleteMessage(messageId)
    }
}
