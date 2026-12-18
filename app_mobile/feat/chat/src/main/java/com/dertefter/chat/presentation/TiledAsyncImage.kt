package com.dertefter.chat.presentation

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.toBitmap

@Composable
fun TiledAsyncImage(
    model: Any?,
    modifier: Modifier = Modifier,
    tileModeX: TileMode = TileMode.Repeated,
    tileModeY: TileMode = TileMode.Repeated,
    tileSize: Dp = 200.dp,
    colors: List<Color>? = listOf(
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
    )
) {
    val density = LocalDensity.current

    val tileSizePx = remember(tileSize, density) {
        if (tileSize.isUnspecified) {
            null
        } else {
            with(density) { tileSize.toPx() }
        }
    }

    val tint = remember(colors, tileSizePx) {
        colors?.let {
            val gradientHeight = (tileSizePx ?: 600f) * 10f
            Brush.linearGradient(
                colors = it,
                start = Offset(0f, 0f),
                end = Offset(gradientHeight, gradientHeight),
                tileMode = TileMode.Repeated
            )
        }
    }

    val painter = rememberAsyncImagePainter(model = model)
    val state by painter.state.collectAsState()

    val imageBitmap = remember(state) {
        val successState = state as? AsyncImagePainter.State.Success
        val rawBitmap = successState?.result?.image?.toBitmap()
        if (rawBitmap != null) {
            val mutableBmp = rawBitmap.copy(Bitmap.Config.ARGB_8888, true)
            val width = mutableBmp.width
            val height = mutableBmp.height
            val pixels = IntArray(width * height)
            mutableBmp.getPixels(pixels, 0, width, 0, 0, width, height)
            for (i in pixels.indices) {
                val pixel = pixels[i]
                val red = (pixel shr 16) and 0xff
                val green = (pixel shr 8) and 0xff
                val blue = pixel and 0xff
                // Make white and near-white background pixels transparent
                if (red > 200 && green > 200 && blue > 200) {
                    pixels[i] = 0x00000000
                }
            }
            mutableBmp.setPixels(pixels, 0, width, 0, 0, width, height)
            mutableBmp.asImageBitmap()
        } else {
            null
        }
    }

    val brush = remember(imageBitmap, tileModeX, tileModeY, tileSizePx) {
        if (imageBitmap != null) {
            val shaderBrush = ShaderBrush(
                ImageShader(
                    image = imageBitmap,
                    tileModeX = tileModeX,
                    tileModeY = tileModeY
                )
            )
            val matrix = Matrix()
            if (tileSizePx != null && tileSizePx > 0f) {
                val scaleX = tileSizePx / imageBitmap.width.toFloat()
                val scaleY = tileSizePx / imageBitmap.height.toFloat()
                matrix.scale(scaleX, scaleY)
            }
            shaderBrush.transform = matrix
            shaderBrush
        } else {
            null
        }
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
    ) {
        brush?.let { imgBrush ->
            drawRect(brush = imgBrush)
            if (tint != null) {
                drawRect(brush = tint, blendMode = BlendMode.SrcIn)
            }
        }
    }
}
