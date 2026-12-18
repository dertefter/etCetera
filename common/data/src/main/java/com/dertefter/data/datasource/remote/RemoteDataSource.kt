package com.dertefter.data.datasource.remote

import com.dertefter.data.dto.auth.AuthSessionsResponseDto
import com.dertefter.data.dto.banner.BannerDrawingDto
import com.dertefter.data.dto.auth.SignInRequest
import com.dertefter.data.dto.auth.SignInResponse
import com.dertefter.data.dto.comments.CommentDto
import com.dertefter.data.dto.comments.CommentsDataDto
import com.dertefter.data.dto.comments.EditCommentRequestDto
import com.dertefter.data.dto.comments.EditCommentResponseDto
import com.dertefter.data.dto.comments.NewCommentRequestDto
import com.dertefter.data.dto.comments.RepliesDataDto
import com.dertefter.data.dto.event.CurrentEvent
import com.dertefter.data.dto.feed.PollDto
import com.dertefter.data.dto.feed.PostDataDto
import com.dertefter.data.dto.feed.PostDto
import com.dertefter.data.dto.feed.like.LikeResponseDto
import com.dertefter.data.dto.me.Me
import com.dertefter.data.dto.me.PinsDataDto
import com.dertefter.data.dto.me.Privacy
import com.dertefter.data.dto.me.SavePinRequestDto
import com.dertefter.data.dto.feed.stats.PostStatsDto
import com.dertefter.data.dto.followers.FollowersResponseDataDto
import com.dertefter.data.dto.me.UpdateMeRequestDto
import com.dertefter.data.dto.me.UpdateMeResponse
import com.dertefter.data.dto.me.UpdatePrivacyRequestDto
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.ChatsResponseDto
import com.dertefter.data.dto.messenger.FileLinksResponseDto
import com.dertefter.data.dto.messenger.MediaUploadFinalizeRequestDto
import com.dertefter.data.dto.messenger.MediaUploadFinalizeResponseDto
import com.dertefter.data.dto.messenger.MediaUploadInitRequestDto
import com.dertefter.data.dto.messenger.MediaUploadInitResponseDto
import com.dertefter.data.dto.messenger.MessagesResponseDto
import com.dertefter.data.dto.messenger.SendMessageRequestDto
import com.dertefter.data.dto.messenger.SendMessageResponseDto
import com.dertefter.data.dto.new_post.EditPostRequestDto
import com.dertefter.data.dto.new_post.EditPostResponseDto
import com.dertefter.data.dto.new_post.NewPostRequestDto
import com.dertefter.data.dto.notifications.NotificationsResponseDto
import com.dertefter.data.dto.reports.ReportDataDto
import com.dertefter.data.dto.reports.ReportRequestDto
import com.dertefter.data.dto.search.SearchDataDto
import com.dertefter.data.dto.search.SearchHashtagDto
import com.dertefter.data.dto.search.TopClanDto
import com.dertefter.data.dto.upload.AttachmentUploadResponseDto
import com.dertefter.data.dto.user.BlockResponseDto
import com.dertefter.data.dto.user.FollowResponseDto
import com.dertefter.data.dto.user.UserDto
import java.io.File

interface RemoteDataSource {

    suspend fun signIn(signInRequest: SignInRequest): Result<SignInResponse>
    suspend fun refreshToken(): Result<Unit>
    suspend fun getAuthSessions(): Result<AuthSessionsResponseDto>
    suspend fun deleteAuthSession(sessionId: String): Result<Unit>
    suspend fun deleteAllAuthSessions(): Result<Unit>
    suspend fun getMe(): Result<Me>
    suspend fun getPortal(): Result<CurrentEvent>

    suspend fun unpinPost(postId: String): Result<Unit>

    suspend fun pinPost(postId: String): Result<Unit>

    suspend fun getUser(userId: String): Result<UserDto>

    suspend fun getPosts(tab: String, cursor: String?): Result<PostDataDto>
    suspend fun getPostsForHashtag(hashtagId: String, cursor: String?): Result<PostDataDto>

    suspend fun getPost(postId: String): Result<PostDto>

    suspend fun getPosts(userId: String, pinnedPostId: String?, sort: String, cursor: String?): Result<PostDataDto>

    suspend fun getLikedPosts(userId: String, cursor: String?): Result<PostDataDto>

    suspend fun getComments(postId: String, cursor: String?, sort: String): Result<CommentsDataDto>

    suspend fun getReplies(commentId: String, page: String?): Result<RepliesDataDto>

    suspend fun getStats(ids: List<String>): Result<List<PostStatsDto>>

    suspend fun likePost(postId: String): Result<LikeResponseDto>

    suspend fun unlikePost(postId: String): Result<LikeResponseDto>

    suspend fun likeComment(commentId: String): Result<LikeResponseDto>

    suspend fun unlikeComment(commentId: String): Result<LikeResponseDto>

    suspend fun vote(postId: String, optionIds: List<String>): Result<PollDto>

    suspend fun newPost(newPostRequest: NewPostRequestDto): Result<PostDto>

    suspend fun editPost(postId: String, editPostRequest: EditPostRequestDto): Result<EditPostResponseDto>

    suspend fun repost(postId: String, newPostRequest: NewPostRequestDto): Result<PostDto>

    suspend fun newComment(postId: String, newCommentRequest: NewCommentRequestDto): Result<CommentDto>

    suspend fun editComment(commentId: String, editCommentRequest: EditCommentRequestDto): Result<EditCommentResponseDto>

    suspend fun deleteComment(commentId: String): Result<Unit>

    suspend fun deletePost(postId: String): Result<Unit>

    suspend fun newCommentReply(
        commentId: String,
        newCommentRequest: NewCommentRequestDto
    ): Result<CommentDto>

    suspend fun uploadMyFile(myFile: File): Result<AttachmentUploadResponseDto>

    suspend fun uploadBannerDrawing(drawing: BannerDrawingDto): Result<AttachmentUploadResponseDto>

    suspend fun follow(userId: String): Result<FollowResponseDto>

    suspend fun unfollow(userId: String): Result<FollowResponseDto>

    suspend fun block(userId: String): Result<BlockResponseDto>

    suspend fun unblock(userId: String): Result<BlockResponseDto>

    suspend fun updateMe(updateMeRequestDto: UpdateMeRequestDto): Result<UpdateMeResponse>

    suspend fun getFollowers(userId: String, page: Int?): Result<FollowersResponseDataDto>

    suspend fun getFollowing(userId: String, page: Int?): Result<FollowersResponseDataDto>

    suspend fun getNotifications(offset: Int?): Result<NotificationsResponseDto>

    suspend fun getNotificationCount(): Result<Int>

    suspend fun readAllNotifications(): Result<Unit>

    suspend fun getTrendingHashtags(): Result<List<SearchHashtagDto>>

    suspend fun getTopClans(): Result<List<TopClanDto>>

    suspend fun getSearchResults(q: String): Result<SearchDataDto>

    suspend fun getPrivacy(): Result<Privacy>

    suspend fun updatePrivacy(updatePrivacyRequestDto: UpdatePrivacyRequestDto): Result<Privacy>

    suspend fun getPins(): Result<PinsDataDto>

    suspend fun savePin(savePinRequestDto: SavePinRequestDto): Result<Unit>

    suspend fun deletePin(): Result<Unit>

    suspend fun createReport(reportRequestDto: ReportRequestDto): Result<ReportDataDto>

    suspend fun getMessengerChats(limit: Int = 100, before: String? = null): Result<ChatsResponseDto>

    suspend fun getMessengerChat(chatId: String): Result<ChatDto>

    suspend fun getMessengerMessages(chatId: String, limit: Int = 50, before: String? = null): Result<MessagesResponseDto>

    suspend fun getFileLinks(chatId: String, fileIds: List<String>): Result<FileLinksResponseDto>

    suspend fun sendMessage(chatId: String, sendMessageRequestDto: SendMessageRequestDto): Result<SendMessageResponseDto>

    suspend fun markChatRead(chatId: String, lastReadMessageId: String): Result<com.dertefter.data.dto.messenger.MarkReadResponseDto>

    suspend fun initMediaUpload(request: MediaUploadInitRequestDto): Result<MediaUploadInitResponseDto>

    suspend fun uploadMediaPart(uploadId: String, partIndex: Int, bytes: ByteArray): Result<Unit>

    suspend fun finalizeMediaUpload(uploadId: String, request: MediaUploadFinalizeRequestDto): Result<MediaUploadFinalizeResponseDto>

}
