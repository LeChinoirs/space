package com.spatialcontacts.ui.components

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.ui.theme.currentColors
import com.spatialcontacts.ui.theme.Typography

@Composable
fun LinkModeIndicator(
    sourceContact: Contact,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = currentColors()
    val pulse by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.5, stiffness = 50)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .wrapContentHeight()
    ) {
        // Floating pill at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(colors.accentSubtle, shape = com.spatialcontacts.ui.theme.Shapes.full)
                .padding(12.dp, 16.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pulsing dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer { scaleX = pulse; scaleY = pulse }
                            .background(colors.accent, shape = com.spatialcontacts.ui.theme.Shapes.full)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Link mode: ",
                        style = Typography.labelMedium,
                        color = colors.accent
                    )
                    Text(
                        sourceContact.name,
                        style = Typography.labelMedium.copy(fontWeight = Typography.labelMedium.fontWeight),
                        color = colors.accent,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                }
                Text(
                    "Tap another node to connect · Drag to empty space to move · Back to cancel",
                    style = Typography.bodySmall,
                    color = colors.secondaryText,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                IconButton(onClick = onCancel) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.Default.Close,
                        contentDescription = "Cancel link mode",
                        tint = colors.accent,
                        modifier = Modifier.size(24.dp).padding(4.dp)
                    )
                }
            }
        }
    }
}