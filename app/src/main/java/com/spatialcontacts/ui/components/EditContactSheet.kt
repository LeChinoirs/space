package com.spatialcontacts.ui.components

import androidx.compose.animation.animateDpAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.detectDragGestures
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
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
fun EditContactSheet(
    initialContact: Contact,
    onSave: (Contact) -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = currentColors()
    var name by remember { mutableStateOf(initialContact.name) }
    var role by remember { mutableStateOf(initialContact.role ?? "") }
    var company by remember { mutableStateOf(initialContact.company ?? "") }
    var phone by remember { mutableStateOf(initialContact.phone ?? "") }
    var email by remember { mutableStateOf(initialContact.email ?? "") }
    var notes by remember { mutableStateOf(initialContact.notes ?? "") }
    var photoUri by remember { mutableStateOf(initialContact.photoUri) }
    val scrollState = rememberScrollState()
    val sheetHeight by animateDpAsState(
        targetValue = 580.dp,
        animationSpec = spring(dampingRatio = 0.9, stiffness = 200)
    )

    var dragOffset by remember { mutableStateOf(0f) }
    val dragEnabled = remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight + dragOffset.dp)
            .background(colors.surface)
            .clip(Shapes.sheet)
            .graphicsLayer { translationY = dragOffset }
            .pointerInput(Unit) {
                if (dragEnabled.value) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            if (dragAmount.y > 0) {
                                dragOffset += dragAmount.y
                                change.consume()
                            }
                        },
                        onDragEnd = {
                            if (dragOffset > 100f) onDismiss() else dragOffset = 0f
                        }
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // Drag indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(top = 8.dp),
                contentAlignment = Alignment.CenterHorizontal
            ) {
                Box(modifier = Modifier.size(36.dp, 4.dp)
                    .background(colors.tertiaryText.copy(alpha = 0.4f), shape = Shapes.full))
            }

            // Photo picker
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 16.dp, 24.dp, 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    photoUri?.let { uri ->
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(uri).build(),
                            contentDescription = "Contact photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(88.dp).clip(Shapes.full),
                            placeholder = { Box(modifier = Modifier.size(88.dp).background(colors.nodeFill)) {
                                Icon(painterResource(R.drawable.ic_camera), contentDescription = null, tint = colors.tertiaryText)
                            }},
                            error = { Box(modifier = Modifier.size(88.dp).background(colors.nodeFill)) {
                                Icon(painterResource(R.drawable.ic_camera), contentDescription = null, tint = colors.tertiaryText)
                            }}
                        )
                    } ?: Box(
                        modifier = Modifier.size(88.dp).background(colors.nodeFill).clip(Shapes.full),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.ic_camera), contentDescription = null, tint = colors.tertiaryText)
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text("Tap to change photo", style = Typography.labelSmall, color = colors.tertiaryText)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            // Form fields
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                GlassTextField(
                    label = "Name *",
                    value = name,
                    onValueChange = { name = it },
                    isRequired = true,
                    colors = colors
                )
                GlassTextField(
                    label = "Role",
                    value = role,
                    onValueChange = { role = it },
                    colors = colors
                )
                GlassTextField(
                    label = "Company",
                    value = company,
                    onValueChange = { company = it },
                    colors = colors
                )
                GlassTextField(
                    label = "Phone",
                    value = phone,
                    onValueChange = { phone = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = colors
                )
                GlassTextField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = colors
                )
                GlassTextField(
                    label = "Notes",
                    value = notes,
                    onValueChange = { notes = it },
                    maxLines = 3,
                    colors = colors
                )
            }

            // Action buttons
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                // Save button
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(initialContact.copyWithUpdates(
                                name = name,
                                role = role.ifBlank() { null },
                                company = company.ifBlank() { null },
                                phone = phone.ifBlank() { null },
                                email = email.ifBlank() { null },
                                notes = notes.ifBlank() { null },
                                photoUri = photoUri
                            ))
                        }
                    }
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Contact", style = Typography.labelLarge, color = colors.accent)
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                // Delete button
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDelete
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(painterResource(R.drawable.ic_trash), contentDescription = null, tint = colors.destructive, modifier = Modifier.size(20.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Contact", style = Typography.labelLarge, color = colors.destructive)
                    }
                }
            }
        }
    }
}

@Composable
fun GlassTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isRequired: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLines: Int = 1,
    colors: com.spatialcontacts.ui.theme.ColorTokens
) {
    var text by remember { mutableStateOf(value) }
    androidx.compose.runtime.LaunchedEffect(value) { text = value }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(colors.nodeFill, shape = Shapes.medium)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = label + if (isRequired) " *" else "",
                style = Typography.labelSmall,
                color = colors.secondaryText
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; onValueChange(it) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = keyboardOptions,
                maxLines = maxLines,
                singleLine = maxLines == 1,
                visualTransformation = VisualTransformation.None,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    containerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    textColor = colors.primaryText,
                    cursorColor = colors.accent,
                    focusedLabelColor = colors.accent,
                    unfocusedLabelColor = Color.Transparent,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.surfaceBorder,
                    disabledBorderColor = colors.surfaceBorder.copy(alpha = 0.5f),
                    errorContainerColor = colors.destructiveSurface,
                    errorTextColor = colors.destructive,
                ),
                shape = Shapes.small,
                label = { Text("", style = Typography.bodyMedium, color = colors.tertiaryText) },
                placeholder = { Text("Enter $label", style = Typography.bodyMedium, color = colors.tertiaryText.copy(alpha = 0.5f)) }
            )
        }
    }
}

private fun String.ifBlank(fallback: () -> String?): String? = if (isBlank()) fallback() else this