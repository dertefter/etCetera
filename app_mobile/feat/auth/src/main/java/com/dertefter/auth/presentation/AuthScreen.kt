package com.dertefter.auth.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.auth.R
import com.dertefter.design.components.appbar.AppTopBar
import com.dertefter.design.components.lists.SegmentedColumn
import com.dertefter.design.components.loading.AppLoadingIndicator
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.bottomNavHeight
import com.dertefter.design.theme.rounding
import com.dertefter.design.theme.spacing
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onEvent: (Event) -> Unit, uiState: UiState) {

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val uriHandler = LocalUriHandler.current

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val loginState = rememberTextFieldState(initialText = uiState.login)
    val passwordState = rememberTextFieldState(initialText = uiState.password)

    val hazeState = rememberHazeState()

    LaunchedEffect(loginState) {
        snapshotFlow { loginState.text.toString() }
            .collect { newLogin ->
                if (newLogin != uiState.login) {
                    onEvent(Event.OnLoginChanged(newLogin))
                }
            }
    }

    LaunchedEffect(uiState.login) {
        if (loginState.text.toString() != uiState.login) {
            loginState.setTextAndPlaceCursorAtEnd(uiState.login)
        }
    }

    LaunchedEffect(passwordState) {
        snapshotFlow { passwordState.text.toString() }
            .collect { newPassword ->
                if (newPassword != uiState.password) {
                    onEvent(Event.OnPasswordChanged(newPassword))
                }
            }
    }

    LaunchedEffect(uiState.password) {
        if (passwordState.text.toString() != uiState.password) {
            passwordState.setTextAndPlaceCursorAtEnd(uiState.password)
        }
    }

    if (uiState.isTurnstileVisible) {
        ModalBottomSheet(
            onDismissRequest = { onEvent(Event.OnDismissTurnstile) },
            sheetState = sheetState
        ) {
            TurnstileWebView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp),
                onTokenReceived = { token ->
                    onEvent(Event.OnTurnstileTokenReceived(token))
                }
            )
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                hazeState = hazeState,
                title = {
                    Text(stringResource(R.string.auth_login_title))
                },
                subtitle = {
                    Text(stringResource(R.string.auth_login_subtitle))
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    )
    { contentPadding ->
        Column(
            modifier = Modifier
                .hazeSource(hazeState)
                .fillMaxSize()
                .padding(contentPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(bottom = MaterialTheme.bottomNavHeight)
                .padding(horizontal = MaterialTheme.spacing.defaultScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier = Modifier
                    .padding(top = LocalWindowInfo.current.containerDpSize.height/6)
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
            )
            {

                OutlinedTextField(
                    state = loginState,
                    label = { Text(stringResource(R.string.auth_login_hint)) },
                    modifier = Modifier
                        .semantics {
                            contentType = ContentType.Username
                        }
                        .fillMaxWidth(),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    enabled = !uiState.isLoading,
                    isError = !uiState.isLoginValid,
                    supportingText = {
                        AnimatedVisibility(
                            visible = !uiState.isLoginValid
                        ) {
                            Text(text = stringResource(R.string.auth_invalid_email))
                        }
                    },
                    shape = MaterialTheme.shapes.large
                )

                OutlinedSecureTextField(
                    state = passwordState,
                    label = { Text(stringResource(R.string.auth_password_hint)) },
                    modifier = Modifier
                        .semantics {
                            contentType = ContentType.Password
                        }
                        .fillMaxWidth(),
                    textObfuscationMode = if (uiState.isPasswordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                    trailingIcon = {
                        IconButton(onClick = { onEvent(Event.OnTogglePasswordVisibility) }) {
                            Icon(
                                imageVector = if (uiState.isPasswordVisible) Icons.VisibilityOff else Icons.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    enabled = !uiState.isLoading,
                    shape = MaterialTheme.shapes.large
                )

                AnimatedVisibility(uiState.error != null) {
                    Column {
                        Text(
                            color = MaterialTheme.colorScheme.error,
                            text = stringResource(R.string.auth_error_login_failed),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            modifier = Modifier
                                .padding(
                                    horizontal = MaterialTheme.rounding.large,
                                    vertical = MaterialTheme.spacing.small
                                )
                                .fillMaxWidth()
                        )
                        uiState.error?.message?.let{ message ->
                            Text(
                                color = MaterialTheme.colorScheme.error,
                                text = message,
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                modifier = Modifier
                                    .padding(
                                        horizontal = MaterialTheme.rounding.large,
                                        vertical = MaterialTheme.spacing.small
                                    )
                                    .fillMaxWidth()
                            )
                        }
                    }

                }

                TextButton(
                    onClick = { uriHandler.openUri("https://итд.com/forgot-password") },
                    modifier = Modifier
                        .align(Alignment.End),
                ) {
                    Text(stringResource(R.string.auth_forgot_password))
                }

                Button(
                    onClick = { onEvent(Event.OnSubmit) },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = MaterialTheme.spacing.extraLarge)
                        .widthIn(max = 400.dp),
                    enabled = uiState.login.isNotBlank() && uiState.password.isNotBlank() && uiState.isLoginValid,
                    shape = CircleShape
                ) {
                    AnimatedContent(
                        targetState = uiState.isLoading,
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.spacing.medium),
                        label = ""
                    ) { isLoading ->
                        if (isLoading) {
                            AppLoadingIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.auth_login_button),
                                modifier = Modifier
                                    .align(Alignment.CenterVertically),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                }

            }

            AnimatedVisibility(
                visible = uiState.loginHistory.isNotEmpty()
            ) {
                SegmentedColumn(
                    title = stringResource(R.string.auth_saved_accounts),
                    modifier = Modifier
                        .padding(vertical = MaterialTheme.spacing.largeIncreased)
                        .fillMaxWidth(),
                    itemInnerPadding = PaddingValues(all = 0.dp)
                )
                {
                    items(
                        uiState.loginHistory,
                        onClick = {
                            onEvent(Event.OnSwitchAccount(it))
                        }
                    ) { login ->
                        val isCurrent = login == uiState.currentLogin

                        val containerColor by animateColorAsState(
                            if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f)
                            }
                        )

                        val contentColor by animateColorAsState(
                            if (isCurrent) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Row(
                            modifier = Modifier
                                .background(containerColor)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = login,
                                color = contentColor,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .padding(MaterialTheme.spacing.extraLarge)
                                    .weight(1f)
                                    .fillMaxWidth()
                            )

                            if (!isCurrent){
                                IconButton(
                                    onClick = {
                                        onEvent(Event.OnRemoveAccountFromHistory(login))
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Delete,
                                        contentDescription = stringResource(R.string.auth_remove_from_history),
                                    )
                                }
                            }
                        }
                    }
                }
            }



        }
    }


}


@Preview(showBackground = true)
@Composable
fun AuthScreenPreview2() {
    AppTheme(
        content = {
            AuthScreen(
                onEvent = {},
                uiState = UiState(isLoading = false,
                    login = "1",
                    password = "f",
                    loginHistory = listOf("user1@example.com", "user2@example.com"),
                    currentLogin = "user1@example.com"
                )
            )
        },
    )
}

