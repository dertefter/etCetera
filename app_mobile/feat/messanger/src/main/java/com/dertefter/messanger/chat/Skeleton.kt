package com.dertefter.messanger.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dertefter.design.components.loading.Shimmer
import com.dertefter.design.theme.AppTheme
import com.dertefter.design.theme.spacing

@Composable
fun MessagesSkeleton(
    modifier: Modifier = Modifier
) {
    Box(
        modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(unbounded = true),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            var previousAlignment = Alignment.Start

            for (i in 0..26) {
                val alignment = when {
                    i == 0 -> Alignment.Start
                    i % 4 == 0 -> previousAlignment
                    else -> if (previousAlignment == Alignment.Start) {
                        Alignment.End
                    } else {
                        Alignment.Start
                    }
                }

                previousAlignment = alignment

                val width = when (i % 5) {
                    0 -> 0.45f
                    1 -> 0.72f
                    2 -> 0.58f
                    3 -> 0.85f
                    else -> 1f
                }

                val height = if (width == 1f) 40.dp * 3 else 40.dp

                MessageShimmer(
                    speedOffset = i,
                    modifier = Modifier
                        .align(alignment)
                        .height(height)
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(width)
                )
            }
        }
    }
}

@Composable
private fun MessageShimmer(
    modifier: Modifier = Modifier,
    speedOffset: Int = 0,
) {
    Shimmer(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .height(40.dp),
        scale = 0.2f,
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        highlightColor = MaterialTheme.colorScheme.surfaceVariant,
        speed = 1f - 1f % speedOffset
    )
}

@Preview(showBackground = true)
@Composable
fun MessagesSkeletonPreview() {
    AppTheme {
        MessagesSkeleton()
    }
}