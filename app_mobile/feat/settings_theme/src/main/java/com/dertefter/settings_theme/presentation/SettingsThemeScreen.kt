package com.dertefter.settings_theme.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.design.components.appbar.AppTopBar
import com.dertefter.design.components.avatar.Avatar
import com.dertefter.design.components.buttons.AppNavigationButton
import com.dertefter.design.components.lists.SegmentedColumn
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.bottomNavHeight
import com.dertefter.design.theme.isBlurSupported
import com.dertefter.design.theme.spacing
import com.dertefter.settings_theme.R
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun SettingsThemeScreen(
    uiState: UiState,
    onEvent: (Event) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val hazeState = rememberHazeState()

    val isBlurSupported = MaterialTheme.isBlurSupported

    // Набор эмодзи для превью аватаров
    val previewEmojiList = listOf("💙", "🦎", "🎁", "⚙️", "🥲", "🍃", "👽", "🦐")

    Scaffold(
        topBar = {

            AppTopBar(
                hazeState = hazeState,
                title = {
                    Text(text = stringResource(R.string.settings_theme_title))
                },
                navigationIcon = {
                    AppNavigationButton(
                        icon = Icons.ArrowBack,
                        onClick = { onEvent(Event.OnNavigateBack) },
                        contentDescription = stringResource(com.dertefter.design.R.string.design_back_content_desc)
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        }) { contentPadding ->

        LazyColumn(
            modifier = Modifier
                .hazeSource(hazeState)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            contentPadding = contentPadding
                    + PaddingValues(bottom = MaterialTheme.bottomNavHeight)
                    + PaddingValues(vertical = MaterialTheme.spacing.medium)
                    + PaddingValues(horizontal = MaterialTheme.spacing.defaultScreenPadding)
        ) {

            item{
                SegmentedColumn(
                    title = stringResource(R.string.settings_theme_color_scheme)
                ){
                    item{
                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ){
                            ToggleButton(
                                checked = uiState.darkTheme == false,
                                onCheckedChange = {
                                    onEvent(Event.OnUpdateDarkTheme(false))
                                },
                                modifier = Modifier.weight(1f)
                            ){
                                Text(stringResource(R.string.settings_theme_day))
                            }
                            ToggleButton(
                                checked = uiState.darkTheme == true,
                                onCheckedChange = {
                                    onEvent(Event.OnUpdateDarkTheme(true))
                                },
                                modifier = Modifier.weight(1f)
                            ){
                                Text(stringResource(R.string.settings_theme_night))
                            }
                            ToggleButton(
                                checked = uiState.darkTheme == null,
                                onCheckedChange = {
                                    onEvent(Event.OnUpdateDarkTheme(null))
                                },
                                modifier = Modifier.weight(1f)
                            ){
                                Text(stringResource(R.string.settings_theme_auto))
                            }
                        }
                    }
                }
            }


            item {
                SegmentedColumn(
                    title = stringResource(R.string.settings_theme_emoji_avatar)
                ) {

                    item(
                        itemInnerPadding = PaddingValues()
                    ) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(
                                    all = MaterialTheme.spacing.large
                                ),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
                        ) {
                            previewEmojiList.forEach {
                                Avatar(
                                    data = it,
                                    containerSize = 68.dp
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_theme_emoji_animated),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.animatedEmoji,
                                onCheckedChange = { onEvent(Event.OnUpdateAnimatedEmoji(it)) }
                            )
                        }
                    }

                }
            }

            item(key = "post_settings") {
                SegmentedColumn(
                    title = stringResource(R.string.settings_theme_posts_appearance),
                    modifier = Modifier
                        .animateItem()
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ){
                            Text(
                                stringResource(R.string.settings_theme_post_containers),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.postContained,
                                onCheckedChange = { onEvent(Event.OnUpdatePostContained(it)) }
                            )
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ){
                            Text(
                                stringResource(R.string.settings_theme_post_show_username),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.postShowUsername,
                                onCheckedChange = { onEvent(Event.OnUpdatePostShowUsername(it)) }
                            )
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ){
                            Text(
                                stringResource(R.string.settings_theme_post_swap_date_username),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.postSwapDateAndUsername,
                                onCheckedChange = { onEvent(Event.OnUpdatePostSwapDateAndUsername(it)) }
                            )
                        }
                    }
                }
            }

            item {
                SegmentedColumn(
                    title = stringResource(R.string.settings_theme_nav_bar_style)
                ){
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ){
                            Text(
                                text = stringResource(R.string.settings_theme_nav_floating),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.navFloating,
                                onCheckedChange = { onEvent(Event.OnUpdateNavFloating(it)) }
                            )
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ){
                            Text(
                                text = stringResource(R.string.settings_theme_nav_labeled),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.navLabeled,
                                onCheckedChange = { onEvent(Event.OnUpdateNavLabeled(it)) }
                            )
                        }
                    }

                    if (isBlurSupported){
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                            ){
                                Text(
                                    text = stringResource(R.string.settings_theme_nav_blurred),
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = uiState.navBlurred,
                                    onCheckedChange = { onEvent(Event.OnUpdateNavBlurred(it)) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SegmentedColumn(
                    title = stringResource(R.string.settings_theme_app_bar_style)
                ) {

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_theme_app_bar_background),
                                modifier = Modifier.weight(1f)
                            )

                            var menuExpanded by remember { mutableStateOf(false) }

                            Box {
                                Text(
                                    text = when (uiState.appBarFaded) {
                                        true -> stringResource(R.string.settings_theme_app_bar_background_fade)
                                        false -> stringResource(R.string.settings_theme_app_bar_background_solid)
                                        null -> stringResource(R.string.settings_theme_app_bar_background_auto)
                                    },
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .padding(vertical = MaterialTheme.spacing.small)
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .clickable { menuExpanded = true }
                                        .padding(
                                            vertical = MaterialTheme.spacing.medium,
                                            horizontal = MaterialTheme.spacing.large
                                        )
                                )

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    shape = MaterialTheme.shapes.largeIncreased,
                                ) {
                                    val options = listOf(
                                        null to stringResource(R.string.settings_theme_app_bar_background_auto),
                                        true to stringResource(R.string.settings_theme_app_bar_background_fade),
                                        false to stringResource(R.string.settings_theme_app_bar_background_solid)
                                    )
                                    options.forEach { [value, label] ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                onEvent(Event.OnUpdateAppBarFaded(value))
                                                menuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isBlurSupported){
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_theme_app_bar_blurred),
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = uiState.appBarBlurred,
                                    onCheckedChange = { onEvent(Event.OnUpdateAppBarBlurred(it)) }
                                )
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
private fun SettingsThemeScreenPreview() {
    AppTheme {
        SettingsThemeScreen(
            uiState = UiState(
                animatedEmoji = true,
                darkTheme = false,
                postContained = true,
                postShowUsername = true,
                postSwapDateAndUsername = true,
                navFloating = true,
                navLabeled = true,
                navBlurred = true,
                appBarBlurred = true,
                appBarFaded = null
            ),
            onEvent = {}
        )
    }
}
