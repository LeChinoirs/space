package com.spatialcontacts.ui.shared

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState
import com.google.accompanist.pager.rememberPagerState
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.ui.list.ContactListScreen
import com.spatialcontacts.ui.map.InfiniteMapScreen
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes
import com.spatialcontacts.ui.theme.Typography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MainPagerScreen(
    viewModel: SharedViewModel,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val colors = currentColors()
    val contacts = viewModel.contacts.collectAsStateWithLifecycle()
    val links = viewModel.links.collectAsStateWithLifecycle()
    val selectedContact = viewModel.selectedContact.collectAsStateWithLifecycle()
    val editingContact = viewModel.editingContact.collectAsStateWithLifecycle()
    val mapCenterRequest = viewModel.mapCenterRequest.collectAsStateWithLifecycle()

    val pagerState = rememberPagerState(pageCount = 2)
    val currentPage by remember { mutableStateOf(0) }
    val pageIndicatorProgress by animateFloatAsState(
        targetValue = currentPage.toFloat(),
        animationSpec = spring(dampingRatio = 0.9, stiffness = 200)
    )

    // Handle map center requests
    LaunchedEffect(mapCenterRequest.value) {
        mapCenterRequest.value?.let { contact ->
            pagerState.animateScrollToPage(1) // Switch to map
            viewModel.clearMapCenterRequest()
            // TODO: Actually center map on contact
        }
    }

    // Page change tracking
    LaunchedEffect(pagerState.currentPage) {
        currentPage = pagerState.currentPage
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> ContactListScreen(
                    contacts = contacts.value,
                    onContactClick = { contact ->
                        viewModel.selectContact(contact)
                    },
                    onContactLongPress = { contact ->
                        // Could show context menu
                    },
                    onEditContact = { contact ->
                        viewModel.startEditing(contact)
                    },
                    onDeleteContact = { contact ->
                        scope.launch { viewModel.deleteContact(contact.id) }
                    },
                    onAddContact = { /* handled by FAB */ },
                    onMapCenterRequest = { contact ->
                        viewModel.requestMapCenter(contact)
                    },
                    scope = scope
                )
                1 -> InfiniteMapScreen(
                    contacts = contacts.value,
                    links = links.value,
                    onNodeClick = { contact ->
                        viewModel.selectContact(contact)
                    },
                    onNodeLongPress = { contact ->
                        // Enter link mode - handled by gesture layer
                    },
                    onLinkToggle = { source, target ->
                        scope.launch { viewModel.toggleLink(source.id, target.id) }
                    },
                    onLinkDelete = { link ->
                        scope.launch { viewModel.deleteLink(link.sourceId, link.targetId) }
                    },
                    onNodeMove = { contact, newPos ->
                        scope.launch {
                            viewModel.updateContact(contact.copyWithUpdatedPosition(newPos.x.toDouble(), newPos.y.toDouble()))
                        }
                    },
                    onAddContact = { /* handled by FAB */ },
                    scope = scope
                )
            }
        }

        // Page indicator
        if (contacts.value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 100.dp)
                    .align(Alignment.BottomCenter)
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Page 0 - List
                    PageIndicatorDot(
                        isActive = pageIndicatorProgress < 0.5f,
                        progress = 1f - pageIndicatorProgress.coerceIn(0f, 1f),
                        colors = colors,
                        onClick = { pagerState.animateScrollToPage(0) }
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    // Page 1 - Map
                    PageIndicatorDot(
                        isActive = pageIndicatorProgress >= 0.5f,
                        progress = pageIndicatorProgress.coerceIn(0f, 1f),
                        colors = colors,
                        onClick = { pagerState.animateScrollToPage(1) }
                    )
                }
            }
        }

        // Global FAB (shows on both pages)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .align(Alignment.BottomEnd)
        ) {
            androidx.compose.material3.FloatingActionButton(
                onClick = { 
                    // Open edit sheet for new contact
                    val newContact = Contact(name = "")
                    viewModel.startEditing(newContact)
                },
                containerColor = colors.accent,
                contentColor = colors.background,
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(8.dp, 8.dp, 8.dp, 8.dp),
                shape = Shapes.full
            ) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = "Add contact", modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun PageIndicatorDot(
    isActive: Boolean,
    progress: Float, // 0 to 1
    colors: com.spatialcontacts.ui.theme.ColorTokens,
    onClick: () -> Unit
) {
    val size by animateFloatAsState(
        targetValue = if (isActive) 12f else 8f,
        animationSpec = spring(dampingRatio = 0.8, stiffness = 300)
    )
    val color by animateColorAsState(
        targetValue = if (isActive) colors.accent else colors.tertiaryText,
        animationSpec = spring(dampingRatio = 0.8, stiffness = 300)
    )

    Box(
        modifier = Modifier
            .size(size.dp)
            .background(color, shape = com.spatialcontacts.ui.theme.Shapes.full)
            .combinedClickable(onClick = onClick, onLongClick = {})
    )
}

@Composable
fun animateColorAsState(
    targetValue: Color,
    animationSpec: androidx.compose.animation.AnimationSpec<Color> = androidx.compose.animation.tween(200)
): Color {
    val transition = androidx.compose.animation.core.updateTransition(targetValue, label = "")
    return transition.animateColor(label = "", animationSpec = animationSpec)
}