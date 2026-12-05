package com.dertefter.data.datasource.local

import com.dertefter.data.datasource.local.room.entity.PageEntity
import com.dertefter.data.datasource.local.room.entity.PageType
import com.dertefter.data.dto.auth.AuthSessionDto
import com.dertefter.data.dto.comments.CommentDto
import com.dertefter.data.dto.draft.DraftDto
import com.dertefter.data.dto.event.CurrentEvent
import com.dertefter.data.dto.feed.Pin
import com.dertefter.data.dto.feed.PostDto
import com.dertefter.data.dto.followers.FollowerUserDto
import com.dertefter.data.dto.me.Me
import com.dertefter.data.dto.me.Privacy
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.notifications.NotificationDto
import com.dertefter.data.dto.search.SearchHashtagDto
import com.dertefter.data.dto.search.TopClanDto
import com.dertefter.data.dto.user.UserDto
import kotlinx.coroutines.flow.Flow

interface LocalDataSource {

    val currentLogin: Flow<String?>

    suspend fun switchToLogin(login: String?)

    val loginHistory: Flow<List<String>>

    suspend fun removeLoginFromHistory(login: String)

    val authSessions: Flow<List<AuthSessionDto>?>
    suspend fun saveAuthSessions(sessions: List<AuthSessionDto>)
    suspend fun deleteAuthSession(id: String)

    val me: Flow<Me?>

    suspend fun saveMe(me: Me)

    val privacy: Flow<Privacy?>

    suspend fun savePrivacy(privacy: Privacy)

    val pins: Flow<List<Pin>?>

    suspend fun savePins(pins: List<Pin>?)

    val notificationCount: Flow<Int?>

    suspend fun saveNotificationCount(count: Int)

    fun getUserById(userId: String): Flow<UserDto?>

    fun getUserByUsername(username: String): Flow<UserDto?>

    suspend fun saveUser(userDto: UserDto)

    suspend fun upsertPage(page: PageEntity)
    suspend fun getPage(type: PageType, tab: String, self: String): PageEntity?
    suspend fun getAllPages(type: PageType, tab: String): List<PageEntity>
    suspend fun getAllPages(type: PageType): List<PageEntity>
    suspend fun deletePage(type: PageType, tab: String, self: String)
    suspend fun deleteAllPages(type: PageType, tab: String)

    suspend fun savePosts(type: PageType, tab: String, self: String, posts: List<PostDto>)
    suspend fun getPostsForPage(type: PageType, tab: String, self: String): List<PostDto>

    suspend fun getAllPosts(): List<PostDto>
    suspend fun savePost(post: PostDto)
    suspend fun deletePost(postId: String)
    fun getPost(postId: String): Flow<PostDto?>

    suspend fun saveComments(type: PageType, tab: String, self: String, comments: List<CommentDto>)
    suspend fun getCommentsForPage(type: PageType, tab: String, self: String): List<CommentDto>
    suspend fun getAllComments(): List<CommentDto>
    suspend fun saveComment(comment: CommentDto)
    suspend fun deleteComment(commentId: String)
    fun getComment(commentId: String): Flow<CommentDto?>

    suspend fun saveUsers(type: PageType, tab: String, self: String, users: List<FollowerUserDto>)
    suspend fun getUsersForPage(type: PageType, tab: String, self: String): List<FollowerUserDto>

    suspend fun saveNotifications(type: PageType, tab: String, self: String, notifications: List<NotificationDto>)
    suspend fun getNotificationsForPage(type: PageType, tab: String, self: String): List<NotificationDto>

    fun getTrendingHashtags(): Flow<List<SearchHashtagDto>?>
    suspend fun saveTrendingHashtags(hashtags: List<SearchHashtagDto>)

    fun getTopClans(): Flow<List<TopClanDto>?>
    suspend fun saveTopClans(clans: List<TopClanDto>)

    val emojiAvatarHarmonizationColor: Flow<String?>
    suspend fun updateEmojiAvatarHarmonizationColor(color: String?)

    val animatedEmoji: Flow<Boolean>
    suspend fun updateAnimatedEmoji(value: Boolean)

    val skipOnBoarding: Flow<Boolean>
    suspend fun updateSkipOnBoarding(value: Boolean)

    val darkTheme: Flow<Boolean?>
    suspend fun updateDarkTheme(darkTheme: Boolean?)

    val postContained: Flow<Boolean>
    suspend fun updatePostContained(value: Boolean)

    val postShowUsername: Flow<Boolean>
    suspend fun updatePostShowUsername(value: Boolean)

    val postSwapDateAndUsername: Flow<Boolean>
    suspend fun updatePostSwapDateAndUsername(value: Boolean)

    val navFloating: Flow<Boolean>
    suspend fun updateNavFloating(value: Boolean)

    val navLabeled: Flow<Boolean>
    suspend fun updateNavLabeled(value: Boolean)

    val navBlurred: Flow<Boolean>
    suspend fun updateNavBlurred(value: Boolean)

    val appBarBlurred: Flow<Boolean>
    suspend fun updateAppBarBlurred(value: Boolean)

    val appBarFaded: Flow<Boolean?>
    suspend fun updateAppBarFaded(value: Boolean?)

    val currentEvent: Flow<CurrentEvent?>
    suspend fun saveCurrentEvent(currentEvent: CurrentEvent?)

    suspend fun saveDraft(key: String, draftDto: DraftDto)
    fun getDraft(key: String): Flow<DraftDto>

    suspend fun saveMessages(type: PageType, tab: String, self: String, messages: List<MessageDto>, chatId: String)
    suspend fun getMessagesForPage(type: PageType, tab: String, self: String): List<MessageDto>
    suspend fun saveMessage(message: MessageDto, chatId: String)
    suspend fun deleteMessage(messageId: String)
}
