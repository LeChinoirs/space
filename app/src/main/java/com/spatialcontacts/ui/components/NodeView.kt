package com.spatialcontacts.ui.components

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.detectTapGestures
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NodeView(
    contact: Contact,
    isFocused: Boolean,
    isDragging: Boolean,
    isLinkMode: Boolean,
    linkTargetHovered: Boolean,
    radius: Float = 28f,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDrag: (Offset) -> Unit
) {
    val colors = currentColors()
    val scale by animateFloatAsState(
        targetValue = if (isFocused || isDragging) 1.15f else if (linkTargetHovered) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.8, stiffness = 200)
    )
    val ringScale by animateFloatAsState(
        targetValue = if (isFocused || isLinkMode) 1.3f else if (linkTargetHovered) 1.2f else 1f,
        animationSpec = spring(dampingRatio = 0.7, stiffness = 150)
    )
    val ringAlpha by animateFloatAsState(
        targetValue = if (isFocused || isLinkMode || linkTargetHovered) 1f else 0f,
        animationSpec = spring(dampingRatio = 1f, stiffness = 200)
    )

    val nodeSize = (radius * 2).dp
    val ringSize = (radius * 2 * ringScale).dp

    Box(
        modifier = Modifier
            .size(nodeSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongPress() },
                    onPress = { /* visual feedback */ },
                    onDrag = { change, dragAmount ->
                        if (change.pressed) {
                            onDragStart()
                            onDrag(dragAmount)
                        } else {
                            onDragEnd(change.position)
                        }
                    }
                )
            }
    ) {
        // Outer ring (focus/link mode indicator)
        if (ringAlpha > 0.01f) {
            Canvas(
                modifier = Modifier
                    .size(ringSize)
                    .graphicsLayer {
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
                    }
                    .alpha = ringAlpha
            ) {
                val strokeWidth = 2.5f.dp.toPx()
                val ringRadius = (radius * ringScale - strokeWidth / 2).dp.toPx()
                drawCircle(
                    color = colors.accent,
                    radius = ringRadius,
                    style = Stroke(width = strokeWidth)
                )
                // Pulse animation when in link mode
                if (isLinkMode) {
                    val pulseAlpha = (1f + sin(System.currentTimeMillis() / 200.0)) / 2 * 0.3f + 0.2f
                    drawCircle(
                        color = colors.accent.copy(alpha = pulseAlpha),
                        radius = ringRadius + 4.dp.toPx(),
                        style = Stroke(width = 1.5f.dp.toPx())
                    )
                }
            }
        }

        // Node circle
        Canvas(modifier = Modifier.size(nodeSize)) {
            val nodeRadius = radius.dp.toPx()
            val center = Offset(nodeRadius, nodeRadius)

            // Shadow/depth
            drawCircle(
                color = Color.Black.copy(alpha = 0.08f),
                radius = nodeRadius,
                center = center + Offset(0f, 1.5f.dp.toPx())
            )

            // Fill
            drawCircle(
                color = colors.nodeFill,
                radius = nodeRadius,
                center = center
            )

            // Border
            drawCircle(
                color = if (isFocused || isLinkMode) colors.nodeFocusedStroke else colors.nodeStroke,
                radius = nodeRadius,
                center = center,
                style = Stroke(width = 1.5f.dp.toPx())
            )

            // Initials or photo placeholder
            val initials = contact.name
                .split(" ")
                .map { it.firstOrNull()?.uppercase() ?: "" }
                .take(2)
                .joinToString("")
            
            drawText(
                text = initials,
                color = colors.secondaryText.copy(alpha = 0.6f),
                fontSize = (radius * 0.7f).sp,
                center = center,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
            )
        }

        // Drag handle (appears on press/hover)
        if (isDragging || isFocused) {
            DragHandle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = -4.dp, y = -4.dp)
            )
        }
    }
}

@Composable
fun DragHandle(
    modifier: Modifier = Modifier,
    size: Float = 16f
) {
    val colors = currentColors()
    Box(
        modifier = modifier
            .size(size.dp)
            .background(colors.accent, shape = Shapes.full)
            .padding(2.dp)
    ) {
        // Subtle grip dots
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val dotSize = 2f.dp.toPx()
            val spacing = 4f.dp.toPx()
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            for (i in -1..1) {
                drawCircle(
                    color = colors.background,
                    radius = dotSize,
                    center = Offset(centerX, centerY + i * spacing)
                )
            }
        }
    }
}