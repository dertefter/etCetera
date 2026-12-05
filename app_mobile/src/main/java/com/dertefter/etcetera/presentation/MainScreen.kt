package com.dertefter.etcetera.presentation

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.dertefter.attachment_viewer.AttachmentViewerRoute
import com.dertefter.comments.CommentsRoute
import com.dertefter.data.common.AppError
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.LocalBottomNavHeight
import com.dertefter.design.theme.isFold
import com.dertefter.etcetera.R
import com.dertefter.etcetera.navigation.getAppEntryProvider
import com.dertefter.navigation.NavigationAction
import com.dertefter.navigation.Navigator
import com.dertefter.navigation.Routes
import com.dertefter.new_post.EditPostRoute
import com.dertefter.new_post.EditCommentRoute
import com.dertefter.new_post.NewCommentReplyRoute
import com.dertefter.new_post.NewCommentRoute
import com.dertefter.new_post.NewPostRoute
import com.dertefter.new_post.RepostRoute
import com.dertefter.pin_changer.PinChangerRoute
import com.dertefter.report.ReportRoute
import com.dertefter.switch_account.SwitchAccountRoute
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

enum class MainTab(
    @StringRes val label: Int,
    val icon: @Composable () -> ImageVector,
    val selectedIcon: @Composable () -> ImageVector
) {
    Feed(R.string.app_main_tab_feed, { Icons.Home }, { Icons.HomeFilled }),
    EventViewer(R.string.app_main_tab_web, { Icons.EventAvailable }, { Icons.EventAvailable }),
    Chats(R.string.app_main_tab_chats, { Icons.Comment }, { Icons.CommentFilled }),
    Notifications(R.string.app_main_tab_notifications, { Icons.Notifications }, { Icons.NotificationsFilled }),
    Profile(R.string.app_main_tab_profile, { Icons.User }, { Icons.UserFilled })
}

@Composable
fun getErrorMessage(e: AppError?): String? {
    return when (e) {
        null -> null
        is AppError.Network -> stringResource(R.string.app_error_network)
        is AppError.TurnstileVerificationFailed -> stringResource(R.string.app_error_turnstile)
        is AppError.ApiError -> e.message ?: stringResource(
            R.string.app_error_api_with_code,
            e.code ?: ""
        )

        is AppError.Unexpected -> e.message ?: stringResource(R.string.app_error_unexpected)

        // Authentication & Authorization
        is AppError.Unauthorized -> stringResource(R.string.app_error_unauthorized)
        is AppError.SessionNotFound -> stringResource(R.string.app_error_session_not_found)
        is AppError.SessionExpired -> stringResource(R.string.app_error_session_expired)
        is AppError.SessionRevoked -> stringResource(R.string.app_error_session_revoked)
        is AppError.RefreshTokenMissing -> stringResource(R.string.app_error_refresh_token_missing)
        is AppError.InvalidCredentials -> stringResource(R.string.app_error_invalid_credentials)
        is AppError.AccountBanned -> stringResource(R.string.app_error_account_banned)
        is AppError.AccountDeleted -> stringResource(R.string.app_error_account_deleted)
        is AppError.ProfileRequired -> stringResource(R.string.app_error_profile_required)
        is AppError.EmailDomainNotAllowed -> stringResource(R.string.app_error_email_domain_not_allowed)

        // Validation & Constraints
        is AppError.ValidationError -> e.message ?: stringResource(R.string.app_error_validation)
        is AppError.UsernameTaken -> stringResource(R.string.app_error_username_taken)
        is AppError.InvalidDisplayName -> stringResource(R.string.app_error_invalid_display_name)
        is AppError.SamePassword -> stringResource(R.string.app_error_same_password)
        is AppError.InvalidOldPassword -> stringResource(R.string.app_error_invalid_old_password)
        is AppError.InvalidPassword -> stringResource(R.string.app_error_invalid_password)
        is AppError.BannedWord -> stringResource(R.string.app_error_banned_word)

        // Resource Status
        is AppError.NotFound -> stringResource(R.string.app_error_not_found)
        is AppError.AlreadyDeleted -> stringResource(R.string.app_error_already_deleted)
        is AppError.Conflict -> e.message ?: stringResource(R.string.app_error_conflict)
        is AppError.UserBlocked -> stringResource(R.string.app_error_user_blocked)
        is AppError.NotPinned -> stringResource(R.string.app_error_not_pinned)

        // Permissions & Access
        is AppError.Forbidden -> stringResource(R.string.app_error_forbidden)
        is AppError.PinNotOwned -> stringResource(R.string.app_error_pin_not_owned)
        is AppError.RequiresVerification -> stringResource(R.string.app_error_requires_verification)
        is AppError.RequiresSubscription -> stringResource(R.string.app_error_requires_subscription)

        // Operations
        is AppError.RateLimit -> stringResource(R.string.app_error_rate_limit)
        is AppError.UploadError -> stringResource(R.string.app_error_upload)
        is AppError.ModerationError -> stringResource(R.string.app_error_moderation)
        is AppError.EditWindowExpired -> stringResource(R.string.app_error_edit_window_expired)
        is AppError.NotDeleted -> stringResource(R.string.app_error_not_deleted)
        is AppError.Internal -> stringResource(R.string.app_error_internal)
    }
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navigator: Navigator,
    uiState: MainUiState,
    themeState: ThemeState?,
    appNavHost: @Composable (
        entries: List<NavEntry<NavKey>>,
        onBack: () -> Unit,
        modifier: Modifier
    ) -> Unit
) {

    val hazeState = rememberHazeState()

    val onBoardingBackStack = rememberNavBackStack(Routes.OnBoarding)
    val authBackStack = rememberNavBackStack(Routes.Auth)
    val feedBackStack = rememberNavBackStack(Routes.Feed)
    val eventViewerBackStack = rememberNavBackStack(Routes.EventViewer)
    val chatsBackStack = rememberNavBackStack(Routes.ChatList(showBackButton = false))
    val notificationsBackStack = rememberNavBackStack(Routes.Notifications(showBackButton = false))
    val profileBackStack = rememberNavBackStack(
        if (uiState.meUserId != null) Routes.User(uiState.meUserId, showBackButton = false) else Routes.Auth
    )

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Feed) }

    val decorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
        rememberViewModelStoreNavEntryDecorator()
    )
    val appEntryProvider = getAppEntryProvider()

    val onBoardingEntries = rememberDecoratedNavEntries(onBoardingBackStack, decorators, appEntryProvider)
    val feedEntries = rememberDecoratedNavEntries(feedBackStack, decorators, appEntryProvider)
    val chatsEntries = rememberDecoratedNavEntries(chatsBackStack, decorators, appEntryProvider)
    val notificationsEntries = rememberDecoratedNavEntries(notificationsBackStack, decorators, appEntryProvider)
    val profileEntries = rememberDecoratedNavEntries(profileBackStack, decorators, appEntryProvider)
    val authEntries = rememberDecoratedNavEntries(authBackStack, decorators, appEntryProvider)
    val eventEntries = rememberDecoratedNavEntries(eventViewerBackStack, decorators, appEntryProvider)

    val isOnBoarding = themeState?.skipOnBoarding == false

    val activeEntries: List<NavEntry<NavKey>> = when {
        isOnBoarding -> onBoardingEntries
        uiState.currentLogin == null -> authEntries
        selectedTab == MainTab.Feed -> feedEntries
        selectedTab == MainTab.Chats -> chatsEntries
        selectedTab == MainTab.Notifications -> notificationsEntries
        selectedTab == MainTab.Profile -> profileEntries
        selectedTab == MainTab.EventViewer -> eventEntries
        else -> feedEntries
    }

    var lastSeenLogin by rememberSaveable { mutableStateOf<String?>(null) }
    var lastSeenMeUserId by rememberSaveable { mutableStateOf<String?>(null) }

    val activeBackStack = when {
        isOnBoarding -> onBoardingBackStack
        uiState.currentLogin == null -> authBackStack
        selectedTab == MainTab.Feed -> feedBackStack
        selectedTab == MainTab.Chats -> chatsBackStack
        selectedTab == MainTab.Notifications -> notificationsBackStack
        selectedTab == MainTab.Profile -> profileBackStack
        selectedTab == MainTab.EventViewer -> eventViewerBackStack
        else -> feedBackStack
    }

    LaunchedEffect(uiState.currentLogin) {
        if (uiState.currentLogin != lastSeenLogin) {
            feedBackStack.clear()
            feedBackStack.add(Routes.Feed)
            chatsBackStack.clear()
            chatsBackStack.add(Routes.ChatList(showBackButton = false))
            notificationsBackStack.clear()
            notificationsBackStack.add(Routes.Notifications(showBackButton = false))
            if (uiState.currentLogin == null) {
                authBackStack.clear()
                authBackStack.add(Routes.Auth)
                profileBackStack.clear()
                profileBackStack.add(Routes.Auth)
            }
            lastSeenLogin = uiState.currentLogin
        }
    }

    LaunchedEffect(uiState.meUserId) {
        if (uiState.meUserId != lastSeenMeUserId) {
            if (uiState.meUserId != null && uiState.currentLogin != null) {
                val lastRoute = profileBackStack.lastOrNull()
                if (lastRoute !is Routes.User || lastRoute.userId != uiState.meUserId) {
                    profileBackStack.clear()
                    profileBackStack.add(Routes.User(uiState.meUserId, showBackButton = false))
                }
            }
            lastSeenMeUserId = uiState.meUserId
        }
    }


    val bottomSheetBackStack = remember { mutableStateListOf<Routes>() }
    val bottomSheetRoute = bottomSheetBackStack.lastOrNull()
    val dialogBackStack = remember { mutableStateListOf<Routes>() }
    val dialogRoute = dialogBackStack.lastOrNull()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden
    )

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember { SnackbarHostState() }

    val errorMessage = getErrorMessage(uiState.currentError)

    val bottomSheetBlurStyle = HazeMaterials.thick( // I L0VE TH1CK G1RLSSSSSS!!!!11!!!
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )

    val dialogBgBlurStyle = HazeMaterials.regular(
        containerColor = Color.Black
    )

    val hideNav =
        activeBackStack.lastOrNull() is Routes.AttachmentsViewer
                || activeBackStack.lastOrNull() is Routes.Auth
                || activeBackStack.lastOrNull() is Routes.Chat
                || activeBackStack == onBoardingBackStack

    LaunchedEffect(errorMessage) {
        errorMessage?.let { errorMessage ->
            snackbarHostState
                .showSnackbar(
                    message = errorMessage,
                    duration = SnackbarDuration.Short
                )
        }
    }

    BackHandler(
        enabled = selectedTab != MainTab.Feed
    ) {
        scope.launch {
            selectedTab = MainTab.Feed
        }
    }

    LaunchedEffect(bottomSheetRoute) {
        if (bottomSheetRoute != null) {
            sheetState.partialExpand()
        } else {
            sheetState.hide()
        }
    }

    LaunchedEffect(sheetState.currentValue) {
        if (sheetState.currentValue == SheetValue.Hidden) {
            bottomSheetBackStack.clear()
        }
    }

    val isPortalVisible = uiState.currentEvent?.active == true

    val onNavItemClick: (MainTab) -> Unit = { tab ->
        if (tab != selectedTab) {
            selectedTab = tab
        } else {
            val targetBackStack = when (tab) {
                MainTab.Feed -> feedBackStack
                MainTab.EventViewer -> eventViewerBackStack
                MainTab.Chats -> chatsBackStack
                MainTab.Notifications -> notificationsBackStack
                MainTab.Profile -> profileBackStack
            }
            if (targetBackStack.size > 1) {
                val root = targetBackStack.first()
                targetBackStack.clear()
                targetBackStack.add(root)
            }
        }
    }

    if (MaterialTheme.isFold) {
        TabUI(
            hazeState = hazeState,
            hideNav = hideNav,
            entries = activeEntries,
            selectedTab = selectedTab,
            notificationCount = uiState.notificationCount,
            appNavHost = appNavHost,
            isPortalVisible = isPortalVisible,
            snackbarHostState = snackbarHostState,
            onBack = {
                if (activeBackStack.size > 1) {
                    activeBackStack.removeAt(activeBackStack.lastIndex)
                } else if (uiState.currentLogin != null && selectedTab != MainTab.Feed) {
                    selectedTab = MainTab.Feed
                }
            },
            onNavItemClick = onNavItemClick,
            onProfileDoubleTap = {
                navigator.openAsBottomSheet(
                    Routes.SwitchAccount
                )
            },
        )
    }
    else {
        PhoneUI(
            hazeState = hazeState,
            hideNav = hideNav,
            entries = activeEntries,
            selectedTab = selectedTab,
            notificationCount = uiState.notificationCount,
            isPortalVisible = isPortalVisible,
            appNavHost = appNavHost,
            snackbarHostState = snackbarHostState,
            onBack = {
                if (activeBackStack.size > 1) {
                    activeBackStack.removeAt(activeBackStack.lastIndex)
                } else if (uiState.currentLogin != null && selectedTab != MainTab.Feed) {
                    selectedTab = MainTab.Feed
                }
            },
            onProfileDoubleTap = {
                navigator.openAsBottomSheet(
                    Routes.SwitchAccount
                )
            },
            onNavItemClick = onNavItemClick
        )
    }

    if (bottomSheetRoute != null || sheetState.isVisible) {
        ModalBottomSheet(
            modifier = Modifier
                .statusBarsPadding()
                .imePadding(),
            contentWindowInsets = {
                WindowInsets(0,0,0,0)
            },
            onDismissRequest = {
                bottomSheetBackStack.clear()
            },
            sheetState = sheetState,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = bottomSheetBlurStyle
                        )
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    BottomSheetDefaults.DragHandle()
                }
               },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            BackHandler(
                enabled = bottomSheetBackStack.size > 1
            ) {
                bottomSheetBackStack.removeAt(bottomSheetBackStack.lastIndex)
            }
            CompositionLocalProvider(
                LocalBottomNavHeight provides WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            ) {
                Box(
                    modifier = Modifier
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = bottomSheetBlurStyle
                        )
                ) {
                    when (bottomSheetRoute) {
                        is Routes.PinChanger -> PinChangerRoute()
                        is Routes.Report -> ReportRoute(bottomSheetRoute.targetType, bottomSheetRoute.targetId)
                        is Routes.SwitchAccount -> SwitchAccountRoute()
                        is Routes.Comments -> CommentsRoute(bottomSheetRoute.postId)
                        is Routes.NewPost -> NewPostRoute(bottomSheetRoute.wallRecipientId)
                        is Routes.Repost -> RepostRoute(bottomSheetRoute.postIdForRepost, bottomSheetRoute.wallRecipientId)
                        is Routes.EditPost -> EditPostRoute(bottomSheetRoute.postId)
                        is Routes.NewComment -> NewCommentRoute(bottomSheetRoute.postId)
                        is Routes.NewCommentReply -> NewCommentReplyRoute(
                            bottomSheetRoute.postId,
                            bottomSheetRoute.commentId,
                            bottomSheetRoute.userId
                        )
                        is Routes.EditComment -> EditCommentRoute(
                            bottomSheetRoute.postId,
                            bottomSheetRoute.commentId
                        )

                        else -> {
                            Spacer(Modifier.height(1.dp))
                        }
                    }
                }
            }

        }
    }


    AnimatedVisibility(
        visible = dialogRoute != null,
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style = dialogBgBlurStyle
                )
                .fillMaxSize()
        ){

        }
    }

    if (dialogRoute != null) {

        Dialog(
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            ),
            onDismissRequest = {
                dialogBackStack.clear()
            },
        ) {

            CompositionLocalProvider(
                LocalBottomNavHeight provides WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            ) {
                Box {
                    when (dialogRoute) {
                        is Routes.AttachmentsViewer -> AttachmentViewerRoute(
                            dialogRoute.attachments,
                            dialogRoute.viewPosition
                        )
                        is Routes.PinChanger -> PinChangerRoute()
                        is Routes.Report -> ReportRoute(dialogRoute.targetType, dialogRoute.targetId)
                        is Routes.SwitchAccount -> SwitchAccountRoute()
                        is Routes.Comments -> CommentsRoute(dialogRoute.postId)
                        is Routes.NewPost -> NewPostRoute(dialogRoute.wallRecipientId)
                        is Routes.Repost -> RepostRoute(dialogRoute.postIdForRepost, dialogRoute.wallRecipientId)
                        is Routes.EditPost -> EditPostRoute(dialogRoute.postId)
                        is Routes.NewComment -> NewCommentRoute(dialogRoute.postId)
                        is Routes.NewCommentReply -> NewCommentReplyRoute(
                            dialogRoute.postId,
                            dialogRoute.commentId,
                            dialogRoute.userId
                        )
                        is Routes.EditComment -> EditCommentRoute(
                            dialogRoute.postId,
                            dialogRoute.commentId
                        )

                        else -> {
                            Spacer(Modifier.height(1.dp))
                        }
                    }
                }
            }
        }
    }

    val currentActiveBackStack by rememberUpdatedState(activeBackStack)
    LaunchedEffect(navigator) {
        navigator.navigationActions.collect { action ->
            val backStack = currentActiveBackStack
            when (action) {
                is NavigationAction.Navigate -> {
                    scope.launch { sheetState.hide() }
                    when (val route = action.route) {
                        is Routes.Feed -> {
                            selectedTab = MainTab.Feed
                            if (feedBackStack.size > 1) {
                                val root = feedBackStack.first()
                                feedBackStack.clear()
                                feedBackStack.add(root)
                            }
                        }
                        is Routes.ChatList -> {
                            selectedTab = MainTab.Chats
                            if (chatsBackStack.size > 1) {
                                val root = chatsBackStack.first()
                                chatsBackStack.clear()
                                chatsBackStack.add(root)
                            }
                        }
                        is Routes.Notifications -> {
                            selectedTab = MainTab.Notifications
                            if (notificationsBackStack.size > 1) {
                                val root = notificationsBackStack.first()
                                notificationsBackStack.clear()
                                notificationsBackStack.add(root)
                            }
                        }
                        is Routes.User -> {
                            if (route.userId.isEmpty() || route.userId == uiState.meUserId) {
                                selectedTab = MainTab.Profile
                                if (profileBackStack.size > 1) {
                                    val root = profileBackStack.first()
                                    profileBackStack.clear()
                                    profileBackStack.add(root)
                                }
                            } else {
                                backStack.add(route)
                            }
                        }
                        is Routes.EventViewer -> {
                            selectedTab = MainTab.EventViewer
                            if (eventViewerBackStack.size > 1) {
                                val root = eventViewerBackStack.first()
                                eventViewerBackStack.clear()
                                eventViewerBackStack.add(root)
                            }
                        }
                        else -> {
                            backStack.add(route)
                        }
                    }
                }

                is NavigationAction.NavigateAndClearBackStack -> {
                    val index = backStack.indexOfLast { it == action.popupTo }
                    if (index != -1) {
                        val removeIndex = if (action.inclusive) index else index + 1
                        while (backStack.size > removeIndex) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    }
                    backStack.add(action.route)
                }

                NavigationAction.NavigateUp -> {
                    if (dialogBackStack.isNotEmpty()) {
                        dialogBackStack.removeAt(dialogBackStack.lastIndex)
                    } else if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }

                is NavigationAction.OpenAsBottomSheet -> {
                    bottomSheetBackStack.add(action.route)
                }

                is NavigationAction.OpenAsDialog -> {
                    dialogBackStack.add(action.route)
                }

                is NavigationAction.HideBottomSheet -> {
                    scope.launch { sheetState.hide() }
                    bottomSheetBackStack.clear()
                }
            }
        }
    }
}
