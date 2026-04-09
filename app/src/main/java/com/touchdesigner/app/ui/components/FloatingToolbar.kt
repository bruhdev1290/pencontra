package com.touchdesigner.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Floating toolbar with primary actions.
 * Positioned at the top of the screen for easy thumb access on tablets.
 */
@Composable
fun FloatingToolbar(
    onAddRectangle: () -> Unit,
    onAddEllipse: () -> Unit,
    onAddText: () -> Unit,
    onAddImage: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleGrid: () -> Unit,
    onResetViewport: () -> Unit,
    onShowMenu: () -> Unit = {},
    canUndo: Boolean,
    canRedo: Boolean,
    isGridVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Add rectangle button
            ToolbarButton(
                icon = Icons.Default.Add,
                label = "Rect",
                onClick = onAddRectangle,
                highlighted = true
            )
            
            // Add ellipse button
            ToolbarButton(
                icon = Icons.Default.RadioButtonUnchecked,
                label = "Ellipse",
                onClick = onAddEllipse
            )
            
            // Add text button
            ToolbarButton(
                icon = Icons.Default.TextFields,
                label = "Text",
                onClick = onAddText
            )
            
            // Add image button
            ToolbarButton(
                icon = Icons.Default.Image,
                label = "Image",
                onClick = onAddImage
            )
            
            ToolbarDivider()
            
            // Undo/Redo
            ToolbarButton(
                icon = Icons.Default.ArrowBack,
                label = "Undo",
                onClick = onUndo,
                enabled = canUndo
            )
            
            ToolbarButton(
                icon = Icons.Default.ArrowForward,
                label = "Redo",
                onClick = onRedo,
                enabled = canRedo
            )
            
            ToolbarDivider()
            
            // Grid toggle
            ToolbarButton(
                icon = Icons.Default.GridOn,
                label = "Grid",
                onClick = onToggleGrid,
                highlighted = isGridVisible
            )
            
            // Reset view
            ToolbarButton(
                icon = Icons.Default.ZoomOutMap,
                label = "Reset",
                onClick = onResetViewport
            )
            
            ToolbarDivider()
            
            // Menu button
            ToolbarButton(
                icon = Icons.Default.MoreVert,
                label = "Menu",
                onClick = onShowMenu
            )
        }
    }
}

/**
 * Context toolbar that appears when an object is selected
 */
@Composable
fun SelectionToolbar(
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onBringToFront: () -> Unit,
    onSendToBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .shadow(8.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Show Edit button for text objects
            if (onEdit != null) {
                ToolbarButton(
                    icon = Icons.Default.Edit,
                    label = "Edit",
                    onClick = onEdit
                )
            }
            
            ToolbarButton(
                icon = Icons.Default.ContentCopy,
                label = "Duplicate",
                onClick = onDuplicate
            )
            
            ToolbarButton(
                icon = Icons.Default.Layers,
                label = "Front",
                onClick = onBringToFront
            )
            
            ToolbarButton(
                icon = Icons.Default.Refresh,
                label = "Back",
                onClick = onSendToBack
            )
            
            ToolbarDivider()
            
            ToolbarButton(
                icon = Icons.Default.Delete,
                label = "Delete",
                onClick = onDelete,
                highlighted = true
            )
        }
    }
}

@Composable
private fun ToolbarButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    highlighted: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = when {
                        highlighted && enabled -> MaterialTheme.colorScheme.primary
                        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    highlighted && enabled -> MaterialTheme.colorScheme.onPrimary
                    !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            }
        )
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    )
}
