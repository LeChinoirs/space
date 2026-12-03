package com.spatialcontacts.ui.map.renderer

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas as GraphicsCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import com.spatialcontacts.ui.components.LinkView
import com.spatialcontacts.ui.components.NodeView
import com.spatialcontacts.ui.map.gesture.MapInteractionState
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes

@Composable
fun MapRenderer(
    modifier: Modifier,
    contacts: List<Contact>,
    links: List<Link>,
    interactionState: MapInteractionState,
    matrix: Matrix,
    viewportRect: Rect,
    onNodeClick: (Contact) -> Unit,
    onNodeLongPress: (Contact) -> Unit,
    onLinkDelete: (Link) -> Unit,
    onNodeDragStart: (Contact) -> Unit,
    onNodeDragEnd: (Contact, Offset) -> Unit,
    onNodeDrag: (Contact, Offset) -> Unit
) {
    val colors = currentColors()

    Canvas(modifier = modifier) {
        // Draw background grid
        drawGrid(colors, viewportRect, matrix)

        // Draw links (behind nodes)
        for (link in links) {
            val source = contacts.find { it.id == link.sourceId }
            val target = contacts.find { it.id == link.targetId }
            if (source != null && target != null) {
                val sourceScreen = worldToScreen(Offset(source.positionX.toFloat(), source.positionY.toFloat()), matrix)
                val targetScreen = worldToScreen(Offset(target.positionX.toFloat(), target.positionY.toFloat()), matrix)
                
                // Only draw if potentially visible
                if (isLineVisible(sourceScreen, targetScreen, viewportRect)) {
                    val isHighlighted = interactionState.linkModeSourceId == link.sourceId && 
                                       interactionState.hoveredNodeId == link.targetId ||
                                       interactionState.linkModeSourceId == link.targetId && 
                                       interactionState.hoveredNodeId == link.sourceId
                    
                    LinkView(
                        link = link,
                        sourcePos = sourceScreen,
                        targetPos = targetScreen,
                        isHighlighted = isHighlighted,
                        isDeleting = false
                    ) {
                        onLinkDelete(link)
                    }
                }
            }
        }

        // Draw nodes
        for (contact in contacts) {
            val worldPos = Offset(contact.positionX.toFloat(), contact.positionY.toFloat())
            val screenPos = worldToScreen(worldPos, matrix)
            
            // Only draw if potentially visible (with margin)
            if (isPointVisible(screenPos, viewportRect, 100f)) {
                val isFocused = interactionState.focusedNodeId == contact.id
                val isDragging = interactionState.draggingNodeId == contact.id
                val isLinkMode = interactionState.linkModeSourceId == contact.id
                val isLinkTarget = interactionState.hoveredNodeId == contact.id && interactionState.linkModeSourceId != null
                
                NodeView(
                    contact = contact,
                    isFocused = isFocused || isLinkMode,
                    isDragging = isDragging,
                    isLinkMode = isLinkMode,
                    linkTargetHovered = isLinkTarget,
                    onClick = { onNodeClick(contact) },
                    onLongPress = { onNodeLongPress(contact) },
                    onDragStart = { onNodeDragStart(contact) },
                    onDragEnd = { pos => onNodeDragEnd(contact, pos) },
                    onDrag = { delta => onNodeDrag(contact, delta) }
                )
            }
        }

        // Link creation preview line
        if (interactionState.linkModeSourceId != null && interactionState.dragStartPosition != null) {
            val source = contacts.find { it.id == interactionState.linkModeSourceId }
            if (source != null) {
                val sourceScreen = worldToScreen(Offset(source.positionX.toFloat(), source.positionY.toFloat()), matrix)
                val currentScreen = worldToScreen(interactionState.dragStartPosition!!, matrix)
                
                drawPath(
                    Path().apply {
                        moveTo(sourceScreen.x, sourceScreen.y)
                        lineTo(currentScreen.x, currentScreen.y)
                    },
                    color = colors.accentMuted,
                    style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.createDashPathEffect(floatArrayOf(8f, 6f), 0f))
                )
            }
        }
    }
}

// Grid drawing
private fun DrawScope.drawGrid(colors: com.spatialcontacts.ui.theme.ColorTokens, viewportRect: Rect, matrix: Matrix) {
    val gridSize = 100f
    val majorGridSize = 500f
    
    // Calculate world bounds of viewport
    val inv = Matrix()
    matrix.invert(inv)
    val topLeft = inv.mapPoint(Offset(0f, 0f))
    val bottomRight = inv.mapPoint(Offset(size.width, size.height))
    
    val startX = (topLeft.x / gridSize).floorToInt() * gridSize
    val endX = (bottomRight.x / gridSize).ceilToInt() * gridSize
    val startY = (topLeft.y / gridSize).floorToInt() * gridSize
    val endY = (bottomRight.y / gridSize).ceilToInt() * gridSize
    
    val minorColor = colors.surfaceBorder.copy(alpha = 0.3f)
    val majorColor = colors.surfaceBorder.copy(alpha = 0.6f)
    
    // Minor grid lines
    var x = startX
    while (x <= endX) {
        val screenStart = worldToScreen(Offset(x, startY), matrix)
        val screenEnd = worldToScreen(Offset(x, endY), matrix)
        drawLine(minorColor, screenStart, screenEnd, strokeWidth = 0.5f.dp.toPx())
        x += gridSize.toInt()
    }
    
    var y = startY
    while (y <= endY) {
        val screenStart = worldToScreen(Offset(startX, y), matrix)
        val screenEnd = worldToScreen(Offset(endX, y), matrix)
        drawLine(minorColor, screenStart, screenEnd, strokeWidth = 0.5f.dp.toPx())
        y += gridSize.toInt()
    }
    
    // Major grid lines
    x = (topLeft.x / majorGridSize).floorToInt() * majorGridSize
    val endXMajor = (bottomRight.x / majorGridSize).ceilToInt() * majorGridSize
    y = (topLeft.y / majorGridSize).floorToInt() * majorGridSize
    val endYMajor = (bottomRight.y / majorGridSize).ceilToInt() * majorGridSize
    
    while (x <= endXMajor) {
        val screenStart = worldToScreen(Offset(x, startY), matrix)
        val screenEnd = worldToScreen(Offset(x, endY), matrix)
        drawLine(majorColor, screenStart, screenEnd, strokeWidth = 1f.dp.toPx())
        x += majorGridSize.toInt()
    }
    
    while (y <= endYMajor) {
        val screenStart = worldToScreen(Offset(startX, y), matrix)
        val screenEnd = worldToScreen(Offset(endX, y), matrix)
        drawLine(majorColor, screenStart, screenEnd, strokeWidth = 1f.dp.toPx())
        y += majorGridSize.toInt()
    }
    
    // Origin axes
    val originScreen = worldToScreen(Offset.Zero, matrix)
    if (isPointVisible(originScreen, viewportRect, 0f)) {
        drawLine(colors.accentMuted, Offset(0f, originScreen.y), Offset(size.width, originScreen.y), strokeWidth = 1.5f.dp.toPx())
        drawLine(colors.accentMuted, Offset(originScreen.x, 0f), Offset(originScreen.x, size.height), strokeWidth = 1.5f.dp.toPx())
    }
}

private fun worldToScreen(worldPos: Offset, matrix: Matrix): Offset {
    val result = floatArrayOf(worldPos.x, worldPos.y)
    matrix.mapPoints(result)
    return Offset(result[0], result[1])
}

private fun isPointVisible(screenPos: Offset, viewport: Rect, margin: Float): Boolean {
    return screenPos.x >= -margin && screenPos.x <= viewport.width + margin &&
           screenPos.y >= -margin && screenPos.y <= viewport.height + margin
}

private fun isLineVisible(p1: Offset, p2: Offset, viewport: Rect): Boolean {
    // Cohen-Sutherland line clipping - simplified
    val margin = 50f
    return (p1.x >= -margin && p1.x <= viewport.width + margin && p1.y >= -margin && p1.y <= viewport.height + margin) ||
           (p2.x >= -margin && p2.x <= viewport.width + margin && p2.y >= -margin && p2.y <= viewport.height + margin)
}