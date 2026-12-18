package com.dertefter.data.datasource.remote

import com.dertefter.data.dto.auth.AuthSessionsResponseDto
import com.dertefter.data.dto.banner.BannerDrawingDto
import com.dertefter.data.dto.auth.SignInRequest
import com.dertefter.data.dto.auth.SignInResponse
import com.dertefter.data.dto.comments.CommentDto
import com.dertefter.data.dto.comments.CommentsResponseDto
import com.dertefter.data.dto.comments.EditCommentRequestDto
import com.dertefter.data.dto.comments.EditCommentResponseDto
import com.dertefter.data.dto.comments.NewCommentRequestDto
import com.dertefter.data.dto.comments.RepliesResponseDto
import com.dertefter.data.dto.event.CurrentEvent
import com.dertefter.data.dto.feed.FeedResponseDto
import com.dertefter.data.dto.feed.PostDto
import com.dertefter.data.dto.feed.PostResponseDto
import com.dertefter.data.dto.feed.like.LikeResponseDto
import com.dertefter.data.dto.feed.stats.PostStatsRequest
import com.dertefter.data.dto.feed.stats.PostStatsResponse
import com.dertefter.data.dto.followers.FollowersResponseDto
import com.dertefter.data.dto.me.Me
import com.dertefter.data.dto.me.PinsResponseDto
import com.dertefter.data.dto.me.Privacy
import com.dertefter.data.dto.me.SavePinRequestDto
import com.dertefter.data.dto.me.UpdateMeRequestDto
import com.dertefter.data.dto.me.UpdateMeResponse
import com.dertefter.data.dto.me.UpdatePrivacyRequestDto
import com.dertefter.data.dto.new_post.EditPostRequestDto
import com.dertefter.data.dto.new_post.EditPostResponseDto
import com.dertefter.data.dto.new_post.NewPostRequestDto
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.ChatsResponseDto
import com.dertefter.data.dto.messenger.FileLinksRequestDto
import com.dertefter.data.dto.messenger.FileLinksResponseDto
import com.dertefter.data.dto.messenger.MarkReadRequestDto
import com.dertefter.data.dto.messenger.MarkReadResponseDto
import com.dertefter.data.dto.messenger.MediaUploadFinalizeRequestDto
import com.dertefter.data.dto.messenger.MediaUploadFinalizeResponseDto
import com.dertefter.data.dto.messenger.MediaUploadInitRequestDto
import com.dertefter.data.dto.messenger.MediaUploadInitResponseDto
import com.dertefter.data.dto.messenger.MessagesResponseDto
import com.dertefter.data.dto.messenger.SendMessageRequestDto
import com.dertefter.data.dto.messenger.SendMessageResponseDto
import com.dertefter.data.dto.notifications.NotificationCountDto
import com.dertefter.data.dto.notifications.NotificationsResponseDto
import com.dertefter.data.dto.poll.PollVoteResponseDto
import com.dertefter.data.dto.poll.VotePollRequestDto
import com.dertefter.data.dto.reports.ReportRequestDto
import com.dertefter.data.dto.reports.ReportResponseDto
import com.dertefter.data.dto.search.SearchResponseDto
import com.dertefter.data.dto.search.TopClansResponseDto
import com.dertefter.data.dto.upload.AttachmentUploadResponseDto
import com.dertefter.data.dto.user.BlockResponseDto
import com.dertefter.data.dto.user.FollowResponseDto
import com.dertefter.data.dto.user.UserDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/v1/auth/sign-in")
    suspend fun signIn(
        @Body signInRequest: SignInRequest
    ): Response<SignInResponse>

    @POST("api/v1/auth/refresh")
    suspend fun refreshToken(@retrofit2.http.Tag login: String? = null): Response<Map<String, String>>

    @GET("api/v1/auth/sessions")
    suspend fun sessions(): Response<AuthSessionsResponseDto>

    @DELETE("api/v1/auth/sessions/{sessionId}")
    suspend fun deleteSession(
        @Path("sessionId") sessionId: String
    ): Response<Unit>

    @DELETE("api/v1/auth/sessions")
    suspend fun deleteAllSessions(): Response<Unit>

    @GET("api/v1/portal")
    suspend fun portal(): Response<CurrentEvent>

    @GET("api/users/me")
    suspend fun me(): Response<Me>

    @GET("api/posts/{postId}")
    suspend fun post(
        @Path("postId") postId: String,
    ): Response<PostResponseDto>

    @GET("api/notifications")
    suspend fun notifications(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int?,
    ): Response<NotificationsResponseDto>

    @GET("api/notifications/count")
    suspend fun notificationCount(): Response<NotificationCountDto>

    @POST("api/notifications/read-all")
    suspend fun readAllNotifications(): Response<Unit>


    @GET("api/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("userLimit") userLimit: Int = 10,
        @Query("hashtagLimit") hashtagLimit: Int = 5,
    ): Response<SearchResponseDto>

    @GET("api/users/{userId}")
    suspend fun user(
        @Path("userId") userId: String,
    ): Response<UserDto>

    @POST("api/posts")
    suspend fun newPost(
        @Body postRequest: NewPostRequestDto
    ): Response<PostDto>

    @PUT("api/posts/{postId}")
    suspend fun editPost(
        @Path("postId") postId: String,
        @Body postRequest: EditPostRequestDto
    ): Response<EditPostResponseDto>

    @POST("api/posts/{postId}/repost")
    suspend fun repost(
        @Path("postId") postId: String,
        @Body postRequest: NewPostRequestDto
    ): Response<PostDto>

    @POST("api/posts/{postId}/comments")
    suspend fun newComment(
        @Path("postId") postId: String,
        @Body postRequest: NewCommentRequestDto
    ): Response<CommentDto>

    @PATCH("api/comments/{commentId}")
    suspend fun editComment(
        @Path("commentId") commentId: String,
        @Body request: EditCommentRequestDto
    ): Response<EditCommentResponseDto>

    @DELETE("api/comments/{commentId}")
    suspend fun deleteComment(
        @Path("commentId") commentId: String
    ): Response<Unit>

    @DELETE("api/posts/{postId}")
    suspend fun deletePost(
        @Path("postId") postId: String
    ): Response<Unit>

    @DELETE("api/posts/{postId}/pin")
    suspend fun unpinPost(
        @Path("postId") postId: String
    ): Response<Unit>

    @POST("api/posts/{postId}/pin")
    suspend fun pinPost(
        @Path("postId") postId: String
    ): Response<Unit>

    @POST("api/comments/{commentId}/replies")
    suspend fun newCommentReply(
        @Path("commentId") commentId: String,
        @Body postRequest: NewCommentRequestDto
    ): Response<CommentDto>

    @GET("api/posts")
    suspend fun posts(
        @Query("limit") limit: Int = 20,
        @Query("tab") tab: String,
        @Query("cursor") cursor: String?
    ): Response<FeedResponseDto>

    @GET("api/hashtags/{hashtagId}/posts")
    suspend fun postsForHashtag(
        @Path("hashtagId") hashtagId: String,
        @Query("limit") limit: Int = 20,
        @Query("cursor") cursor: String?
    ): Response<FeedResponseDto>


    @GET("api/hashtags/trending")
    suspend fun trendingHashtags(
        @Query("limit") limit: Int = 10
    ): Response<SearchResponseDto>

    @GET("api/users/stats/top-clans")
    suspend fun topClans(): Response<TopClansResponseDto>

    @GET("api/posts/user/{userId}")
    suspend fun posts(
        @Path("userId") userId: String,
        @Query("limit") limit: Int = 20,
        @Query("pinnedPostId") pinnedPostId: String?,
        @Query("sort") sort: String = "new",
        @Query("cursor") cursor: String?
    ): Response<FeedResponseDto>

    @GET("api/posts/user/{userId}/liked")
    suspend fun likedPosts(
        @Path("userId") userId: String,
        @Query("limit") limit: Int = 20,
        @Query("cursor") cursor: String?
    ): Response<FeedResponseDto>

    @Multipart
    @POST("api/files/upload")
    suspend fun upload(
        @Part file: MultipartBody.Part
    ): Response<AttachmentUploadResponseDto>

    @POST("api/files/banner-drawing")
    suspend fun uploadBannerDrawing(
        @Body body: BannerDrawingDto
    ): Response<AttachmentUploadResponseDto>

    @GET("api/posts/{id}/comments")
    suspend fun comments(
        @Path("id") postId: String,
        @Query("limit") limit: Int = 100,
        @Query("sort") sort: String = "popular",
        @Query("cursor") cursor: String?
    ): Response<CommentsResponseDto>

    @GET("api/comments/{id}/replies")
    suspend fun replies(
        @Path("id") commentId: String,
        @Query("limit") limit: Int = 100,
        @Query("page") page: String?
    ): Response<RepliesResponseDto>

    @GET("api/users/{id}/followers")
    suspend fun followers(
        @Path("id") userId: String,
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int?
    ): Response<FollowersResponseDto>

    @GET("api/users/{id}/following")
    suspend fun following(
        @Path("id") userId: String,
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int?
    ): Response<FollowersResponseDto>


    @POST("api/posts/{id}/like")
    suspend fun likePost(
        @Path("id") postId: String
    ): Response<LikeResponseDto>

    @DELETE("api/posts/{id}/like")
    suspend fun unlikePost(
        @Path("id") postId: String
    ): Response<LikeResponseDto>

    @POST("api/comments/{id}/like")
    suspend fun likeComment(
        @Path("id") commentId: String
    ): Response<LikeResponseDto>

    @DELETE("api/comments/{id}/like")
    suspend fun unlikeComment(
        @Path("id") commentId: String
    ): Response<LikeResponseDto>

    @POST("api/posts/stats")
    suspend fun stats(
        @Body postStatsRequest: PostStatsRequest
    ): Response<PostStatsResponse>

    @POST("api/posts/{postId}/poll/vote")
    suspend fun vote(
        @Path("postId") postId: String,
        @Body votePollRequestDto: VotePollRequestDto
    ): Response<PollVoteResponseDto>

    @POST("api/users/{userId}/follow")
    suspend fun follow(
        @Path("userId") userId: String
    ): Response<FollowResponseDto>

    @DELETE("api/users/{userId}/follow")
    suspend fun unfollow(
        @Path("userId") userId: String
    ): Response<FollowResponseDto>

    @POST("api/users/{userId}/block")
    suspend fun block(
        @Path("userId") userId: String
    ): Response<BlockResponseDto>

    @DELETE("api/users/{userId}/block")
    suspend fun unblock(
        @Path("userId") userId: String
    ): Response<BlockResponseDto>

    @PUT("api/users/me")
    suspend fun updateMe(
        @Body body: UpdateMeRequestDto
    ): Response<UpdateMeResponse>

    @GET("api/users/me/privacy")
    suspend fun privacy(): Response<Privacy>

    @PUT("api/users/me/privacy")
    suspend fun updatePrivacy(
        @Body body: UpdatePrivacyRequestDto
    ): Response<Privacy>

    @POST("api/reports")
    suspend fun createReport(
        @Body body: ReportRequestDto
    ): Response<ReportResponseDto>

    @GET("api/users/me/pins")
    suspend fun pins(): Response<PinsResponseDto>

    @DELETE("api/users/me/pin")
    suspend fun deletePin(): Response<Unit>

    @PUT("api/users/me/pin")
    suspend fun savePin(
        @Body body: SavePinRequestDto
    ): Response<Unit>

    @GET("api/v1/messenger/chats")
    suspend fun messengerChats(
        @Query("limit") limit: Int = 100,
        @Query("before") before: String? = null,
        @Query("manual_unread") manualUnread: Int = 1
    ): Response<ChatsResponseDto>

    @GET("api/v1/messenger/chats/{chatId}")
    suspend fun getMessengerChat(
        @Path("chatId") chatId: String
    ): Response<ChatDto>

    @GET("api/v1/messenger/chats/{chatId}/messages")
    suspend fun messengerMessages(
        @Path("chatId") chatId: String,
        @Query("limit") limit: Int = 50,
        @Query("before") before: String? = null
    ): Response<MessagesResponseDto>

    @POST("api/v1/messenger/chats/{chatId}/file-links")
    suspend fun getFileLinks(
        @Path("chatId") chatId: String,
        @Body body: FileLinksRequestDto
    ): Response<FileLinksResponseDto>

    @POST("api/v1/messenger/chats/{chatId}/messages")
    suspend fun sendMessage(
        @Path("chatId") chatId: String,
        @Body body: SendMessageRequestDto
    ): Response<SendMessageResponseDto>

    @POST("api/v1/messenger/chats/{chatId}/read")
    suspend fun markChatRead(
        @Path("chatId") chatId: String,
        @Body body: MarkReadRequestDto
    ): Response<MarkReadResponseDto>

    @POST("api/v1/messenger/media/upload/init")
    suspend fun initMediaUpload(
        @Body body: MediaUploadInitRequestDto
    ): Response<MediaUploadInitResponseDto>

    @PUT("api/v1/messenger/media/upload/{uploadId}/part/{partIndex}")
    suspend fun uploadMediaPart(
        @Path("uploadId") uploadId: String,
        @Path("partIndex") partIndex: Int,
        @Body body: RequestBody
    ): Response<Unit>

    @POST("api/v1/messenger/media/upload/{uploadId}/finalize")
    suspend fun finalizeMediaUpload(
        @Path("uploadId") uploadId: String,
        @Body body: MediaUploadFinalizeRequestDto
    ): Response<MediaUploadFinalizeResponseDto>

}