package com.spatialcontacts.ui.map.gesture

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerInputScope
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import com.spatialcontacts.ui.map.physics.ForceSimulation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// State for map interaction
data class MapInteractionState(
    val panOffset: Offset = Offset.Zero,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val focusedNodeId: java.util.UUID? = null,
    val linkModeSourceId: java.util.UUID? = null,
    val hoveredNodeId: java.util.UUID? = null,
    val draggingNodeId: java.util.UUID? = null,
    val dragStartPosition: Offset? = null,
    val isPanning: Boolean = false
) {
    fun copy(
        panOffset: Offset = this.panOffset,
        scale: Float = this.scale,
        rotation: Float = this.rotation,
        focusedNodeId: java.util.UUID? = this.focusedNodeId,
        linkModeSourceId: java.util.UUID? = this.linkModeSourceId,
        hoveredNodeId: java.util.UUID? = this.hoveredNodeId,
        draggingNodeId: java.util.UUID? = this.draggingNodeId,
        dragStartPosition: Offset? = this.dragStartPosition,
        isPanning: Boolean = this.isPanning
    ) = MapInteractionState(
        panOffset = panOffset,
        scale = scale,
        rotation = rotation,
        focusedNodeId = focusedNodeId,
        linkModeSourceId = linkModeSourceId,
        hoveredNodeId = hoveredNodeId,
        draggingNodeId = draggingNodeId,
        dragStartPosition = dragStartPosition,
        isPanning = isPanning
    )
}

@Composable
fun rememberMapInteractionState(): MapInteractionStateHolder {
    return remember { MapInteractionStateHolder() }
}

class MapInteractionStateHolder {
    var state by mutableStateOf(MapInteractionState())
        private set

    fun update(block: MapInteractionState.() -> MapInteractionState) {
        state = block(state)
    }
}

@Composable
fun MapGestureLayer(
    modifier: Modifier,
    contacts: List<Contact>,
    links: List<Link>,
    simulation: ForceSimulation,
    interactionState: MapInteractionStateHolder,
    onNodeClick: (Contact) -> Unit,
    onNodeLongPress: (Contact) -> Unit,
    onLinkToggle: (Contact, Contact) -> Unit,
    onLinkDelete: (Link) -> Unit,
    onNodeMove: (Contact, Offset) -> Unit,
    onBackgroundLongPress: (Offset) -> Unit,
    scope: CoroutineScope
) {
    val worldBounds = remember { simulation.bounds }
    val matrix = remember { Matrix() }
    
    // Update matrix from interaction state
    androidx.compose.runtime.SideEffect {
        matrix.reset()
        matrix.postScale(interactionState.state.scale, interactionState.state.scale)
        matrix.postRotate(interactionState.state.rotation)
        matrix.postTranslate(
            interactionState.state.panOffset.x,
            interactionState.state.panOffset.y
        )
    }

    modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            // Multi-touch transform gestures (pinch/rotate/pan)
            detectTransformGestures(
                onGesture = { centroid, pan, zoom, rotation ->
                    interactionState.update {
                        copy(
                            panOffset = panOffset + pan,
                            scale = (scale * zoom).coerceIn(0.1f, 5f),
                            rotation = rotation + rotation
                        )
                    }
                }
            )
        }
        .pointerInput(Unit) {
            // Single touch: node interaction, drag, link creation
            androidx.compose.foundation.gestures.detectDragGestures(
                onDragStart = { offset ->
                    // Check if we're over a node
                    val worldPos = screenToWorld(offset, matrix)
                    val hitNode = findNodeAt(worldPos, contacts, 32f)
                    
                    if (hitNode != null) {
                        if (interactionState.state.linkModeSourceId != null) {
                            // In link mode - check if different node
                            if (hitNode.id != interactionState.state.linkModeSourceId) {
                                // Hover target
                                interactionState.update { it.copy(hoveredNodeId = hitNode.id) }
                            }
                        } else {
                            // Start drag or potential link mode
                            interactionState.update {
                                it.copy(
                                    draggingNodeId = hitNode.id,
                                    dragStartPosition = worldPos,
                                    isPanning = false
                                )
                            }
                            simulation.setNodeFixed(hitNode.id, true)
                        }
                    } else {
                        // Pan start
                        interactionState.update { it.copy(isPanning = true) }
                    }
                },
                onDrag = { dragAmount ->
                    val state = interactionState.state
                    if (state.draggingNodeId != null) {
                        // Dragging a node
                        val startPos = state.dragStartPosition!!
                        val newWorldPos = screenToWorld(
                            Offset(startPos.x + dragAmount.x, startPos.y + dragAmount.y),
                            matrix
                        )
                        simulation.setNodePosition(state.draggingNodeId!!, newWorldPos.x, newWorldPos.y)
                        interactionState.update { it.copy(dragStartPosition = Offset(startPos.x + dragAmount.x, startPos.y + dragAmount.y)) }
                    } else if (state.linkModeSourceId != null && state.hoveredNodeId != null) {
                        // Link preview - already handled by hover
                    } else if (state.isPanning) {
                        // Pan
                        interactionState.update { it.copy(panOffset = it.panOffset + dragAmount) }
                    }
                },
                onDragEnd = {
                    val state = interactionState.state
                    if (state.draggingNodeId != null) {
                        // End node drag
                        val contact = contacts.find { it.id == state.draggingNodeId }
                        if (contact != null) {
                            val finalPos = simulation.getNodePosition(state.draggingNodeId!!)!!
                            onNodeMove(contact, Offset(finalPos.first, finalPos.second))
                        }
                        simulation.setNodeFixed(state.draggingNodeId!!, false)
                        interactionState.update {
                            it.copy(draggingNodeId = null, dragStartPosition = null)
                        }
                    } else if (state.linkModeSourceId != null && state.hoveredNodeId != null) {
                        // Complete link creation
                        val source = contacts.find { it.id == state.linkModeSourceId }
                        val target = contacts.find { it.id == state.hoveredNodeId }
                        if (source != null && target != null) {
                            onLinkToggle(source, target)
                        }
                        exitLinkMode()
                    } else if (state.linkModeSourceId != null) {
                        // Cancelled link mode - dragged to empty space
                        // Could move the source node instead
                        val contact = contacts.find { it.id == state.linkModeSourceId }
                        if (contact != null) {
                            val finalPos = simulation.getNodePosition(state.linkModeSourceId!!)!!
                            onNodeMove(contact, Offset(finalPos.first, finalPos.second))
                        }
                        exitLinkMode()
                    }
                    interactionState.update { it.copy(hoveredNodeId = null, isPanning = false) }
                }
            )
        }
        .pointerInput(Unit) {
            // Tap for node click
            androidx.compose.foundation.gestures.detectTapGestures(
                onTap = { offset ->
                    val worldPos = screenToWorld(offset, matrix)
                    val hitNode = findNodeAt(worldPos, contacts, 32f)
                    if (hitNode != null) {
                        onNodeClick(hitNode)
                    }
                },
                onLongPress = { offset ->
                    val worldPos = screenToWorld(offset, matrix)
                    val hitNode = findNodeAt(worldPos, contacts, 32f)
                    if (hitNode != null) {
                        if (interactionState.state.linkModeSourceId == null) {
                            // Enter link mode
                            enterLinkMode(hitNode)
                        }
                    } else {
                        onBackgroundLongPress(worldPos)
                    }
                },
                onDoubleTap = { offset ->
                    // Double tap to center on node
                    val worldPos = screenToWorld(offset, matrix)
                    val hitNode = findNodeAt(worldPos, contacts, 32f)
                    if (hitNode != null) {
                        centerOnNode(hitNode, matrix)
                    }
                }
            )
        }

    fun enterLinkMode(contact: Contact) {
        simulation.setNodeFixed(contact.id, true)
        interactionState.update {
            it.copy(
                linkModeSourceId = contact.id,
                focusedNodeId = contact.id,
                draggingNodeId = null
            )
        }
        // Haptic feedback
        scope.launch { Haptics.heavy() }
    }

    fun exitLinkMode() {
        val sourceId = interactionState.state.linkModeSourceId
        if (sourceId != null) {
            simulation.setNodeFixed(sourceId, false)
        }
        interactionState.update {
            it.copy(
                linkModeSourceId = null,
                hoveredNodeId = null,
                focusedNodeId = null
            )
        }
    }

    fun centerOnNode(contact: Contact, matrix: Matrix) {
        val pos = simulation.getNodePosition(contact.id) ?: return
        val centerX = -pos.first * interactionState.state.scale
        val centerY = -pos.second * interactionState.state.scale
        // Would need viewport size to center properly
    }
}

// Helper functions
fun screenToWorld(screenPos: Offset, matrix: Matrix): Offset {
    val inv = Matrix()
    matrix.invert(inv)
    val result = androidx.compose.ui.geometry.Offset(0f, 0f)
    inv.mapPoints(floatArrayOf(screenPos.x, screenPos.y))
    return Offset(result.x, result.y)
}

fun findNodeAt(worldPos: Offset, contacts: List<Contact>, radius: Float): Contact? {
    var closest: Contact? = null
    var minDist = Float.MAX_VALUE
    val radiusSq = radius * radius
    
    for (contact in contacts) {
        val dx = contact.positionX.toFloat() - worldPos.x
        val dy = contact.positionY.toFloat() - worldPos.y
        val distSq = dx * dx + dy * dy
        if (distSq < radiusSq && distSq < minDist) {
            minDist = distSq
            closest = contact
        }
    }
    return closest
}

fun worldToScreen(worldPos: Offset, matrix: Matrix): Offset {
    val result = androidx.compose.ui.geometry.Offset(0f, 0f)
    matrix.mapPoints(floatArrayOf(worldPos.x, worldPos.y))
    return Offset(result.x, result.y)
}

// Haptics helper (will be defined in util)
object Haptics {
    suspend fun light() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val context = com.spatialcontacts.SpatialContactsApp.context
            val vibrator = context.getSystemService(android.os.Vibrator::class.java)
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(10, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) {}
    }
    suspend fun medium() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val context = com.spatialcontacts.SpatialContactsApp.context
            val vibrator = context.getSystemService(android.os.Vibrator::class.java)
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(20, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) {}
    }
    suspend fun heavy() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val context = com.spatialcontacts.SpatialContactsApp.context
            val vibrator = context.getSystemService(android.os.Vibrator::class.java)
            vibrator?.vibrate(android.os.VibrationEffect.createPredefined(android.os.VibrationEffect.EFFECT_HEAVY_CLICK))
        } catch (e: Exception) {}
    }
}