package com.spatialcontacts.ui.components

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import com.spatialcontacts.data.model.Link
import com.spatialcontacts.ui.theme.currentColors
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LinkView(
    link: Link,
    sourcePos: Offset,
    targetPos: Offset,
    isHighlighted: Boolean,
    isDeleting: Boolean,
    progress: Float = 1f,
    onLongPress: () -> Unit
) {
    val colors = currentColors()
    val alpha by animateFloatAsState(
        targetValue = if (isDeleting) 0f else progress,
        animationSpec = spring(dampingRatio = 1f, stiffness = 300)
    )
    val dashPhase by animateFloatAsState(
        targetValue = if (isHighlighted) (System.currentTimeMillis() / 16f) % 20f else 0f,
        animationSpec = spring(dampingRatio = 1f, stiffness = 100)
    )
    val width by animateFloatAsState(
        targetValue = if (isHighlighted) 3f else 1.5f,
        animationSpec = spring(dampingRatio = 0.8, stiffness = 200)
    )

    if (alpha < 0.01f) return

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectTapGestures(
                    onLongPress = { onLongPress() }
                )
            }
    ) {
        val dx = targetPos.x - sourcePos.x
        val dy = targetPos.y - sourcePos.y
        val distance = hypot(dx, dy)
        val angle = atan2(dy, dx)

        // Curved bezier path for organic feel
        val controlOffset = distance * 0.15f
        val ctrlX = (sourcePos.x + targetPos.x) / 2 + cos(angle + PI / 2) * controlOffset
        val ctrlY = (sourcePos.y + targetPos.y) / 2 + sin(angle + PI / 2) * controlOffset

        val path = Path().apply {
            moveTo(sourcePos.x, sourcePos.y)
            quadraticBezierTo(ctrlX, ctrlY, targetPos.x, targetPos.y)
        }

        val strokeWidth = width.dp.toPx()
        val linkColor = if (isHighlighted) colors.linkFocusedColor else colors.linkColor

        drawPath(
            path = path,
            color = linkColor.copy(alpha = alpha),
            style = Stroke(
                width = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                pathEffect = if (isHighlighted) PathEffect.createDashPathEffect(floatArrayOf(8f, 4f), dashPhase) else null
            )
        )

        // Arrow/direction indicator at midpoint (subtle)
        if (isHighlighted && alpha > 0.5f) {
            val midX = (sourcePos.x + targetPos.x) / 2
            val midY = (sourcePos.y + targetPos.y) / 2
            val arrowSize = 6f.dp.toPx()
            drawTriangle(
                centerX = midX,
                centerY = midY,
                angle = angle,
                size = arrowSize,
                color = linkColor.copy(alpha = alpha * 0.6f)
            )
        }
    }
}

private fun androidx.compose.ui.draw.DrawScope.drawTriangle(
    centerX: Float,
    centerY: Float,
    angle: Float,
    size: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(centerX + cos(angle) * size, centerY + sin(angle) * size)
        lineTo(centerX + cos(angle + 2.5f) * size * 0.7f, centerY + sin(angle + 2.5f) * size * 0.7f)
        lineTo(centerX + cos(angle - 2.5f) * size * 0.7f, centerY + sin(angle - 2.5f) * size * 0.7f)
        close()
    }
    drawPath(path, color, style = Fill)
}