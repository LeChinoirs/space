package com.spatialcontacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.blur.BlurRadius
import androidx.compose.ui.graphics.blur.BlurType
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.graphics.drawscope.stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = Shapes.card,
    elevation: Int = 0,
    content: @Composable () -> Unit
) {
    val colors = currentColors()
    val blurRadius = if (elevation > 0) 20.dp else 12.dp

    Box(
        modifier = modifier
            .background(colors.surface)
            .clip(shape)
    ) {
        // Background blur layer (API 31+)
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            androidx.compose.runtime.SideEffect {
                // The actual blur is applied via Modifier.backgroundBlur below
            }
        }
        content()
    }
        .background(
            color = colors.surface,
            shape = shape
        )
        .graphicsLayer {
            // Blur is handled by Modifier.backgroundBlur on the content
        }
        .backgroundBlur(blurRadius)
        .clip(shape)
        .overlayBorder(colors.surfaceBorder, shape, 1.dp)
        .overlayHighlight(colors.surfaceHighlight, shape)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = currentColors()
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = { /* handled by parent */ }
            ),
        shape = Shapes.card
    ) {
        content()
    }
}

fun Modifier.backgroundBlur(radius: androidx.compose.ui.unit.Dp): Modifier {
    return if (android.os.Build.VERSION.SDK_INT >= 31) {
        this.then(
            androidx.compose.ui.graphics.RenderEffectModifier(
                RenderEffect.createBlurEffect(
                    radiusX = radius.toPx(),
                    radiusY = radius.toPx(),
                    tileMode = android.graphics.Shader.TileMode.CLAMP
                )
            )
        )
    } else {
        // Fallback: semi-transparent surface without blur
        this.graphicsLayer { alpha = 0.95f }
    }
}

fun Modifier.overlayBorder(
    color: Color,
    shape: androidx.compose.ui.graphics.Shape,
    width: androidx.compose.ui.unit.Dp
): Modifier = this.then(
    object : androidx.compose.ui.draw.DrawModifier {
        override fun androidx.compose.ui.draw.DrawScope.draw() {
            drawRoundRect(
                color = color,
                size = size,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = width.toPx()),
                shape = shape
            )
        }
    }
)

fun Modifier.overlayHighlight(
    color: Color,
    shape: androidx.compose.ui.graphics.Shape
): Modifier = this.then(
    object : androidx.compose.ui.draw.DrawModifier {
        override fun androidx.compose.ui.draw.DrawScope.draw() {
            // Top highlight line for glass effect
            val path = androidx.compose.ui.graphics.Path().apply {
                addRoundRect(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = 2.dp.toPx()
                    ),
                    shape = shape,
                )
            }
            drawPath(
                path = path,
                color = color,
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
        }
    }
)