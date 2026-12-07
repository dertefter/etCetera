package com.dertefter.design.components.buttons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dertefter.design.R
import com.dertefter.design.icons.Icons
import com.dertefter.design.theme.AppTheme
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

@Composable
fun AppNavigationButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    icon: ImageVector = Icons.ArrowBack,
    contentDescription: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    hazeState: HazeState? = null,
    enabled: Boolean = true,
    containerHeight: Dp = 40.dp,
    iconSize: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(4.dp)
){

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val width by animateDpAsState(targetValue = if (isPressed) containerHeight*16/10 else containerHeight, label = "width")

    val containerColor by animateColorAsState(
        if (enabled) containerColor else IconButtonDefaults.filledIconButtonColors().disabledContainerColor
    )

    val contentColor by animateColorAsState(
        if (enabled) contentColor else IconButtonDefaults.filledIconButtonColors().disabledContentColor
    )

    val hazeStyle = HazeMaterials.ultraThin(
        containerColor = containerColor
    )

    Box(
        modifier = modifier
            .padding(contentPadding)
            .size(
                width = width,
                height = containerHeight
            )
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                onLongClick = onLongClick,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ){

        Box(
            modifier = Modifier
                .then(
                    if (hazeState != null) {
                        Modifier.hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = hazeStyle
                        )
                    } else {
                        Modifier
                            .background(containerColor)
                    }
                )
                .fillMaxSize()
        )

        Icon(
            imageVector = icon,
            tint = contentColor,
            contentDescription = contentDescription ?: stringResource(R.string.design_back_content_desc),
            modifier = Modifier
                .size(iconSize)
        )
    }
}

@Preview
@Composable
private fun AppNavigationButtonPreview() {
    AppTheme(
        content = {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                AppNavigationButton(onClick = {})
            }
        },
    )
}

@Preview
@Composable
private fun AppNavigationButtonDarkPreview() {
    AppTheme(
        darkTheme = true,
        content = {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                AppNavigationButton(
                    containerHeight = 100.dp,
                    onClick = {}
                )
            }
        },
    )
}
