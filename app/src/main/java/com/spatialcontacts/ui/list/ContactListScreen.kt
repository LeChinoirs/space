package com.spatialcontacts.ui.list

import androidx.compose.animation.animateDpAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.ui.components.ContactInfoSheet
import com.spatialcontacts.ui.components.EditContactSheet
import com.spatialcontacts.ui.components.GlassCard
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes
import com.spatialcontacts.ui.theme.Typography
import kotlinx.coroutines.CoroutineScope

@Composable
fun ContactListScreen(
    contacts: List<Contact>,
    onContactClick: (Contact) -> Unit,
    onContactLongPress: (Contact) -> Unit,
    onEditContact: (Contact) -> Unit,
    onDeleteContact: (Contact) -> Unit,
    onAddContact: () -> Unit,
    onMapCenterRequest: (Contact) -> Unit,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val colors = currentColors()
    var selectedContact by remember { mutableStateOf<Contact?>(null) }
    var editingContact by remember { mutableStateOf<Contact?>(null) }
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 16.dp, bottom = 100.dp)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Contacts", style = Typography.headlineMedium, color = colors.primaryText)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${contacts.size} ${if (contacts.size == 1) "contact" else "contacts"}",
                        style = Typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            }

            // Contact list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp, 0.dp, 0.dp, 16.dp)
            ) {
                items(contacts) { contact ->
                    ContactListItem(
                        contact = contact,
                        onClick = { onContactClick(contact); onMapCenterRequest(contact) },
                        onLongClick = { onContactLongPress(contact) },
                        onEditClick = { onEditContact(contact) },
                        onDeleteClick = { onDeleteContact(contact) },
                        colors = colors
                    )
                }
            }

            // Empty state
            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.Icon(
                            painterResource(R.drawable.ic_person_add_alt_1),
                            contentDescription = null,
                            tint = colors.tertiaryText,
                            modifier = Modifier.size(64.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                        Text("No contacts yet", style = Typography.titleMedium, color = colors.secondaryText)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text("Tap the + button to add your first contact", style = Typography.bodyMedium, color = colors.tertiaryText)
                    }
                }
            }
        }

        // FAB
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
            Icon(painterResource(R.drawable.ic_add), contentDescription = "Add contact", modifier = Modifier.size(24.dp))
        }

        // Contact info sheet
        selectedContact?.let { contact ->
            ContactInfoSheet(
                contact = contact,
                onEditClick = { selectedContact = null; editingContact = contact },
                onCallClick = { /* TODO: launch dialer */ },
                onEmailClick = { /* TODO: launch email */ },
                onDismiss = { selectedContact = null }
            )
        }

        // Edit contact sheet
        editingContact?.let { contact ->
            EditContactSheet(
                initialContact = contact,
                onSave = { updated ->
                    editingContact = null
                    // Handled by repository
                },
                onDismiss = { editingContact = null },
                onDelete = { editingContact = null; onDeleteContact(contact) }
            )
        }
    }
}

@Composable
fun ContactListItem(
    contact: Contact,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    colors: com.spatialcontacts.ui.theme.ColorTokens
) {
    var pressed by remember { mutableStateOf(false) }
    val pressScale by animateDpAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.8, stiffness = 300)
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onPress = { pressed = true },
                onRelease = { pressed = false }
            )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                contact.photoUri?.let { uri ->
                    coil.compose.AsyncImage(
                        model = coil.request.ImageRequest.Builder(LocalContext.current).data(uri).build(),
                        contentDescription = "Contact photo",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(48.dp).clip(Shapes.full),
                        placeholder = { painterResource(R.drawable.ic_person_placeholder).let { p ->
                            Box(modifier = Modifier.size(48.dp).background(colors.nodeFill)) {
                                androidx.compose.material3.Icon(p, null, tint = colors.secondaryText.copy(alpha = 0.5f))
                            }
                        }},
                        error = { painterResource(R.drawable.ic_person_placeholder).let { p ->
                            Box(modifier = Modifier.size(48.dp).background(colors.nodeFill)) {
                                androidx.compose.material3.Icon(p, null, tint = colors.secondaryText.copy(alpha = 0.5f))
                            }
                        }}
                    )
                } ?: Box(
                    modifier = Modifier.size(48.dp).background(colors.nodeFill).clip(Shapes.full),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contact.name.split(" ").map { it.first().uppercase() }.take(2).joinToString(""),
                        fontSize = 18.sp,
                        fontWeight = Typography.titleMedium.fontWeight,
                        color = colors.secondaryText.copy(alpha = 0.6f)
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = Typography.titleMedium,
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                if (contact.role != null || contact.company != null) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildAnnotatedString {
                            if (contact.role != null) {
                                append(contact.role!!, style = androidx.compose.ui.text.SpanStyle(color = colors.secondaryText, fontSize = 13.sp))
                            }
                            if (contact.company != null) {
                                if (contact.role != null) append(" • ")
                                append(contact.company!!, style = androidx.compose.ui.text.SpanStyle(color = colors.tertiaryText, fontSize = 13.sp))
                            }
                        }
                    )
                }
                if (contact.phone != null && contact.phone!.isNotBlank()) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(2.dp))
                    Text(contact.phone!!, style = Typography.bodySmall, color = colors.tertiaryText, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                }
            }

            // Chevron + actions hint
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = colors.tertiaryText
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                // Swipe actions would go here in a more complete implementation
            }
        }
    }
}