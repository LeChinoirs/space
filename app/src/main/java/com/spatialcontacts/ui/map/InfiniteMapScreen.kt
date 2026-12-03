package com.spatialcontacts.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import com.spatialcontacts.ui.components.GlassCard
import com.spatialcontacts.ui.components.LinkModeIndicator
import com.spatialcontacts.ui.map.gesture.MapGestureLayer
import com.spatialcontacts.ui.map.gesture.MapInteractionState
import com.spatialcontacts.ui.map.gesture.MapInteractionStateHolder
import com.spatialcontacts.ui.map.gesture.rememberMapInteractionState
import com.spatialcontacts.ui.map.physics.ForceSimulation
import com.spatialcontacts.ui.map.renderer.MapRenderer
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes
import com.spatialcontacts.ui.theme.Typography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun InfiniteMapScreen(
    contacts: List<Contact>,
    links: List<Link>,
    onNodeClick: (Contact) -> Unit,
    onNodeLongPress: (Contact) -> Unit,
    onLinkToggle: (Contact, Contact) -> Unit,
    onLinkDelete: (Link) -> Unit,
    onNodeMove: (Contact, Offset) -> Unit,
    onAddContact: () -> Unit,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val colors = currentColors()
    val interactionState = rememberMapInteractionState()
    val simulation = remember { ForceSimulation() }
    val matrix = remember { Matrix() }
    val viewportRect = remember { mutableStateOf(Rect.Zero) }
    val showLinkIndicator by remember { mutableStateOf(false) }
    val kineticEnergy by remember { mutableStateOf(0f) }

    // Initialize simulation
    LaunchedEffect(contacts, links) {
        simulation.setNodes(contacts)
        simulation.setLinks(links)
        simulation.start(scope)
    }

    // Collect simulation updates
    LaunchedEffect(simulation) {
        scope.launch {
            simulation.updates.collect { snapshot ->
                kineticEnergy = snapshot.kineticEnergy
                // Update contact positions in database would happen here via callback
            }
        }
    }

    // Update viewport rect for culling
    LaunchedEffect(Unit) {
        // Viewport rect will be updated by the Box onSizeChanged
    }

    val isLinkMode = interactionState.state.linkModeSourceId != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .onSizeChanged { size ->
                viewportRect.value = Rect(Offset.Zero, size.toSize())
            }
    ) {
        // Map renderer + gesture layer
        MapGestureLayer(
            modifier = Modifier.fillMaxSize(),
            contacts = contacts,
            links = links,
            simulation = simulation,
            interactionState = interactionState,
            onNodeClick = onNodeClick,
            onNodeLongPress = onNodeLongPress,
            onLinkToggle = onLinkToggle,
            onLinkDelete = onLinkDelete,
            onNodeMove = onNodeMove,
            onBackgroundLongPress = { _ -> },
            scope = scope
        )

        MapRenderer(
            modifier = Modifier.fillMaxSize(),
            contacts = contacts,
            links = links,
            interactionState = interactionState.state,
            matrix = matrix,
            viewportRect = viewportRect.value,
            onNodeClick = onNodeClick,
            onNodeLongPress = onNodeLongPress,
            onLinkDelete = onLinkDelete,
            onNodeDragStart = { contact -> interactionState.update { it.copy(draggingNodeId = contact.id) } },
            onNodeDragEnd = { contact, pos -> 
                interactionState.update { it.copy(draggingNodeId = null) }
            },
            onNodeDrag = { contact, delta -> }
        )

        // Link mode indicator
        if (isLinkMode) {
            val sourceContact = contacts.find { it.id == interactionState.state.linkModeSourceId }
            sourceContact?.let {
                LinkModeIndicator(
                    sourceContact = it,
                    onCancel = { interactionState.update { it.copy(linkModeSourceId = null) } },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }

        // Top info bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                modifier = Modifier.padding(horizontal = 16.dp).wrapContentSize()
            ) {
                Text(
                    text = "${contacts.size} contacts · ${links.size} connections",
                    style = Typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        }

        // FAB - Add contact
        FloatingActionButton(
            onClick = onAddContact,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = colors.accent,
            contentColor = colors.background,
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(8.dp, 8.dp, 8.dp, 8.dp),
            shape = Shapes.full
        ) {
            Icon(
                painterResource(R.drawable.ic_add),
                contentDescription = "Add contact",
                modifier = Modifier.size(24.dp)
            )
        }

        // Zoom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp, 0.dp, 0.dp, 24.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(onClick = { zoomIn(matrix) }) {
                Icon(painterResource(R.drawable.ic_zoom_in), null, tint = colors.primaryText, modifier = Modifier.padding(12.dp).size(24.dp))
            }
            GlassCard(onClick = { zoomOut(matrix) }) {
                Icon(painterResource(R.drawable.ic_zoom_out), null, tint = colors.primaryText, modifier = Modifier.padding(12.dp).size(24.dp))
            }
            GlassCard(onClick = { resetView(matrix) }) {
                Icon(painterResource(R.drawable.ic_center_focus_weak), null, tint = colors.primaryText, modifier = Modifier.padding(12.dp).size(24.dp))
            }
        }

        // Settled indicator
        if (kineticEnergy < 1f && contacts.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard {
                    Text("Settled", style = Typography.labelSmall, color = colors.tertiaryText)
                        .padding(8.dp, 4.dp)
                }
            }
        }
    }
}

// Zoom helpers
fun zoomIn(matrix: Matrix) {
    matrix.postScale(1.2f, 1.2f)
}

fun zoomOut(matrix: Matrix) {
    matrix.postScale(0.833f, 0.833f)
}

fun resetView(matrix: Matrix) {
    matrix.reset()
}