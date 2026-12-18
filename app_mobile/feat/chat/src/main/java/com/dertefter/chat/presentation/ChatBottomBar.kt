package com.dertefter.chat.presentation

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.MessageReplyToDto
import com.dertefter.design.components.buttons.AppNavigationButton
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.navBlurred
import com.dertefter.design.theme.navFloating
import com.dertefter.design.theme.rounding
import com.dertefter.design.theme.spacing
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun ChatBottomBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState,
    attachedFiles: List<AttachedFile>,
    textFieldState: TextFieldState,
    context: Context,
    filePickerLauncher: ActivityResultLauncher<String>,
    replyingToMessage: MessageDto? = null,
    meUserId: String? = null,
    onEvent: (Event) -> Unit
) {




    val bottomBarBottomInternalPadding by animateDpAsState(
        if (!MaterialTheme.navFloating) WindowInsets.safeContent.asPaddingValues()
            .calculateBottomPadding() else 0.dp
    )

    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(replyingToMessage) {
        if (replyingToMessage != null) {
            focusRequester.requestFocus()
        }
    }



    val reasonsToExpand =
        isFocused
                || textFieldState.text.isNotEmpty()
                || attachedFiles.isNotEmpty()
                || replyingToMessage != null

    val shrinkedBottomBar = (!reasonsToExpand && MaterialTheme.navFloating)

    if (!LocalInspectionMode.current) {
        BackHandler(enabled = isFocused) {
            focusManager.clearFocus()
        }
    }

    val containerColor by animateColorAsState(
        if (shrinkedBottomBar) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    )

    val contentColor by animateColorAsState(
        if (shrinkedBottomBar) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        }
    )


    val bottomBarRadius by animateDpAsState(
        if (MaterialTheme.navFloating) {
            if (shrinkedBottomBar) {
                MaterialTheme.rounding.extraLarge * 2
            } else{
                MaterialTheme.rounding.largeIncreased
            }
        } else {
            0.dp
        }

    )


    val bottomBarBottomPadding by animateDpAsState(
        if (MaterialTheme.navFloating) {
            if (shrinkedBottomBar) {
                MaterialTheme.spacing.extraLarge * 2
            } else {
                MaterialTheme.spacing.medium
            } + WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
        } else {
            0.dp
        }
    )

    val bottomBarHorizontalPadding by animateDpAsState(
        if (MaterialTheme.navFloating) {
            if (shrinkedBottomBar) {
                MaterialTheme.spacing.extraLarge * 2
            } else {
                MaterialTheme.spacing.medium
            }
        } else {
            0.dp
        }
    )

    val bottomBarInnerPadding by animateDpAsState(
        if (MaterialTheme.navFloating) {
            if (shrinkedBottomBar) {
                MaterialTheme.spacing.medium
            } else {
                0.dp
            }

        } else {
            0.dp
        }
    )

    val textFieldContainerBlurAlpha by animateFloatAsState(
        if (shrinkedBottomBar) {
            1f
        } else {
          0f
        }
    )

    val textFieldContainerRadius by animateDpAsState(
        if (shrinkedBottomBar) {
            MaterialTheme.rounding.extraExtraLarge
        } else {
            MaterialTheme.rounding.small
        }
    )

    val textFieldHorizontalPadding by animateDpAsState(
        if (shrinkedBottomBar) {
            MaterialTheme.rounding.medium
        } else {
            0.dp
        }
    )

    val iconsSize by animateDpAsState(
        if (shrinkedBottomBar) {
            32.dp
        } else 27.dp
    )

    val iconsContainerHeight by animateDpAsState(
        if (shrinkedBottomBar) {
            58.dp
        } else 48.dp
    )

    val iconsBottomPadding by animateDpAsState(
        if (MaterialTheme.navFloating) {
            if (shrinkedBottomBar) {
               0.dp
            } else {
                MaterialTheme.spacing.small
            }

        } else {
            MaterialTheme.spacing.small
        }
    )


    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background.copy(alpha = 0f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(bottom = bottomBarBottomPadding)
                .padding(horizontal = bottomBarHorizontalPadding)
                .shadow(
                    elevation = bottomBarHorizontalPadding,
                    shape = RoundedCornerShape(bottomBarRadius),
                )
                .clip(RoundedCornerShape(bottomBarRadius))
                .then(
                    if (MaterialTheme.navBlurred) {
                        Modifier.hazeBlur(
                            input = HazeInput.Backdrop(hazeState),
                            style = HazeMaterials.thick(
                                containerColor = containerColor
                            ),
                        )
                    } else Modifier.background(containerColor)
                )
                .padding(bottom = bottomBarBottomInternalPadding)
                .fillMaxWidth()
        ) {
            if (attachedFiles.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(attachedFiles, key = { it.uri }) { attached ->
                        AttachedFileItem(
                            attached = attached,
                            onRemove = { onEvent(Event.OnRemoveAttachment(attached.uri)) })
                    }
                }
            }

            if (replyingToMessage != null) {
                val replyToDto = remember(replyingToMessage) {
                    MessageReplyToDto(
                        messageId = replyingToMessage.messageId,
                        senderId = replyingToMessage.senderId,
                        text = replyingToMessage.text,
                        attachments = replyingToMessage.attachments
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MessageReplyCard(
                        replyTo = replyToDto,
                        meUserId = meUserId,
                        style = MessageReplyCardStyle.TRANSPARENT,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onEvent(Event.OnCancelReply) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Close,
                            contentDescription = "Отменить ответ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .padding(bottomBarInnerPadding)
                    .fillMaxWidth()
            ) {
                AppNavigationButton(
                    modifier = Modifier.padding(
                        bottom = iconsBottomPadding
                    ),
                    icon = Icons.AttachFile,
                    contentDescription = "Прикрепить файл",
                    containerColor = Color.Transparent,
                    contentColor = contentColor,
                    onClick = {
                        filePickerLauncher.launch("*/*")
                    },
                    iconSize = iconsSize,
                    containerHeight = iconsContainerHeight,
                    contentPadding = PaddingValues(),
                )
                TextField(
                    readOnly = LocalInspectionMode.current,
                    modifier = Modifier
                        .clip(RoundedCornerShape(textFieldContainerRadius))
                        .hazeBlur(
                            input = HazeInput.Backdrop(hazeState),
                            style = HazeMaterials.thick(
                                containerColor = MaterialTheme.colorScheme.background
                            ).then {
                                alpha(textFieldContainerBlurAlpha)
                            },
                        )
                        .heightIn(max = 200.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused },
                    state = textFieldState,
                    contentPadding = PaddingValues(
                        horizontal = textFieldHorizontalPadding,
                        vertical = MaterialTheme.spacing.extraLarge
                    ),
                    placeholder = { Text("Сообщение...") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    )
                )

                val canSend = textFieldState.text.isNotEmpty() || attachedFiles.isNotEmpty()

                AnimatedVisibility(
                    visible = canSend
                ) {
                    AppNavigationButton(
                        modifier = Modifier.padding(
                            bottom = iconsBottomPadding
                        ),
                        icon = Icons.SendFilled,
                        contentDescription = "Отправить",
                        containerColor = Color.Transparent,
                        enabled = canSend,
                        iconSize = iconsSize,
                        containerHeight = iconsContainerHeight,
                        contentPadding = PaddingValues(),
                        contentColor = contentColor,
                        onClick = {
                            if (canSend) {
                                val text = textFieldState.text.toString()
                                onEvent(Event.OnSendMessage(text = text, context = context))
                                textFieldState.clearText()
                            }
                        }
                    )
                }


            }
        }
    }
}

@Composable
private fun AttachedFileItem(
    attached: AttachedFile, onRemove: () -> Unit
) {
    if (attached.isImage) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = attached.uri,
                contentDescription = attached.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(20.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(onClick = onRemove), contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Close,
                    contentDescription = "Удалить",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.height(64.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Docs,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(
                    modifier = Modifier.widthIn(max = 120.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = attached.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sizeKb = if (attached.size > 0) "${attached.size / 1024} KB" else ""
                    if (sizeKb.isNotEmpty()) {
                        Text(
                            text = sizeKb,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Close,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Chat Bottom Bar Preview",
    showBackground = true,
    widthDp = 400,
    heightDp = 600
)
@Composable
fun ChatBottomBarPreview() {
    AppTheme {
        val hazeState = rememberHazeState()
        val textFieldState = rememberTextFieldState()
        val context = LocalContext.current
        val filePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetMultipleContents()
        ) {}

        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
        ) {

            Icon(
                imageVector = Icons.Settings,
                contentDescription = null,
                tint = Color.Blue,
                modifier = Modifier
                    .hazeSource(hazeState)
                    .scale(2.5f)
                    .fillMaxSize()
            )

            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                ChatBottomBar(
                    hazeState = hazeState,
                    attachedFiles = emptyList(),
                    textFieldState = rememberTextFieldState("xxxxxxx xxxxxxx xxxxxxxx xxs"),
                    context = context,
                    filePickerLauncher = filePickerLauncher,
                    onEvent = {}
                )

                ChatBottomBar(
                    hazeState = hazeState,
                    attachedFiles = emptyList(),
                    textFieldState = textFieldState,
                    context = context,
                    filePickerLauncher = filePickerLauncher,
                    onEvent = {}
                )
            }


        }


    }
}
