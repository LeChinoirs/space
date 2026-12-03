package com.spatialcontacts.ui.components

import androidx.compose.animation.animateDpAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.blur.BlurRadius
import androidx.compose.ui.graphics.blur.BlurType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.detectDragGestures
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.px
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Shapes
import com.spatialcontacts.ui.theme.Typography
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun ContactInfoSheet(
    contact: Contact,
    onEditClick: () -> Unit,
    onCallClick: (() -> Unit)? = null,
    onEmailClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = currentColors()
    val scrollState = rememberScrollState()
    val sheetHeight by animateDpAsState(
        targetValue = 420.dp,
        animationSpec = spring(dampingRatio = 0.9, stiffness = 200)
    )

    // Drag handle for dismiss
    var dragOffset by remember { mutableStateOf(0f) }
    val dragEnabled = remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight + dragOffset.dp)
            .background(colors.surface)
            .clip(Shapes.sheet)
            .graphicsLayer {
                translationY = dragOffset
            }
            .pointerInput(Unit) {
                if (dragEnabled.value) {
                    detectDragGestures(
                        onDragStart = { },
                        onDrag = { change, dragAmount ->
                            if (dragAmount.y > 0) {
                                dragOffset += dragAmount.y
                                change.consume()
                            }
                        },
                        onDragEnd = {
                            if (dragOffset > 100f) {
                                onDismiss()
                            } else {
                                dragOffset = 0f
                            }
                        }
                    )
                }
            }
    ) {
        // Background blur
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            androidx.compose.runtime.SideEffect { }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(bottom = 24.dp)
        ) {
            // Drag indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(top = 8.dp),
                contentAlignment = Alignment.CenterHorizontal
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp, 4.dp)
                        .background(colors.tertiaryText.copy(alpha = 0.4f), shape = Shapes.full)
                )
            }

            // Avatar + Name
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 16.dp, 24.dp, 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    contact.photoUri?.let { uri ->
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(uri).build(),
                            contentDescription = "Contact photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(88.dp).clip(Shapes.full),
                            placeholder = { painterResource(R.drawable.ic_person_placeholder).let { p ->
                                Box(modifier = Modifier.size(88.dp).background(colors.nodeFill)) { Icon(p, null) }
                            }},
                            error = { painterResource(R.drawable.ic_person_placeholder).let { p ->
                                Box(modifier = Modifier.size(88.dp).background(colors.nodeFill)) { Icon(p, null) }
                            }}
                        )
                    } ?: Box(
                        modifier = Modifier.size(88.dp).background(colors.nodeFill).clip(Shapes.full),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.name.split(" ").map { it.first().uppercase() }.take(2).joinToString(""),
                            fontSize = 32.sp,
                            fontWeight = Typography.titleLarge.fontWeight,
                            color = colors.secondaryText.copy(alpha = 0.6f)
                        )
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = contact.name,
                    style = Typography.headlineSmall,
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )

                if (contact.role != null || contact.company != null) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            if (contact.role != null) {
                                append(contact.role!!, style = androidx.compose.ui.text.SpanStyle(color = colors.secondaryText, fontSize = 15.sp))
                            }
                            if (contact.company != null) {
                                if (contact.role != null) append(" • ")
                                append(contact.company!!, style = androidx.compose.ui.text.SpanStyle(color = colors.tertiaryText, fontSize = 15.sp))
                            }
                        }
                    )
                }
            }

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.surfaceBorder)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            )

            // Contact actions
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                if (contact.phone != null && contact.phone!.isNotBlank()) {
                    ContactActionRow(
                        icon = painterResource(R.drawable.ic_phone),
                        label = "Call",
                        value = contact.phone!!,
                        onClick = onCallClick,
                        colors = colors
                    )
                }
                if (contact.email != null && contact.email!.isNotBlank()) {
                    ContactActionRow(
                        icon = painterResource(R.drawable.ic_email),
                        label = "Email",
                        value = contact.email!!,
                        onClick = onEmailClick,
                        colors = colors
                    )
                }
            }

            // Notes
            if (contact.notes != null && contact.notes!.isNotBlank()) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .background(colors.nodeFill, shape = Shapes.medium)
                        .padding(16.dp)
                ) {
                    Column(
                        crossAxisSize = androidx.compose.ui.layout.LayoutWidth.Fill
                    ) {
                        Text("Notes", style = Typography.labelMedium, color = colors.secondaryText)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(contact.notes!!, style = Typography.bodyMedium, color = colors.primaryText)
                    }
                }
            }

            // Edit button
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, bottom = 16.dp)
            ) {
                GlassCard(onClick = onEditClick) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(painterResource(R.drawable.ic_edit), contentDescription = null, tint = colors.accent)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Contact", style = Typography.labelLarge, color = colors.accent)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactActionRow(
    icon: androidx.compose.ui.graphics.painter.Painter,
    label: String,
    value: String,
    onClick: (() -> Unit)?,
    colors: com.spatialcontacts.ui.theme.ColorTokens
) {
    val clickable = onClick != null
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .fillMaxWidth(),
        onClick = onClick
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(22.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(label, style = Typography.labelSmall, color = colors.tertiaryText)
                Text(value, style = Typography.bodyMedium, color = colors.primaryText, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp).weight(1f))
            if (clickable) {
                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = colors.tertiaryText)
            }
        }
    }
}