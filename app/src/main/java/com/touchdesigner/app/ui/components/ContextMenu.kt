package com.touchdesigner.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Context menu shown on long press of an object or canvas.
 * Provides quick access to common operations.
 */
@Composable
fun ContextMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onBringToFront: () -> Unit,
    onSendToBack: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    hasSelection: Boolean,
    canPaste: Boolean
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.5f)
    ) {
        if (hasSelection) {
            ContextMenuItem(
                text = "Edit",
                icon = Icons.Default.Edit,
                onClick = {
                    onEdit()
                    onDismiss()
                }
            )
            
            ContextMenuItem(
                text = "Duplicate",
                icon = Icons.Default.ContentCopy,
                onClick = {
                    onDuplicate()
                    onDismiss()
                }
            )
            
            ContextMenuItem(
                text = "Copy",
                icon = Icons.Default.ContentCopy,
                onClick = {
                    onCopy()
                    onDismiss()
                }
            )
            
            DropdownMenuItem(
                text = { Text("Arrange") },
                onClick = { },
                leadingIcon = {
                    Icon(Icons.Default.Layers, contentDescription = null)
                },
                trailingIcon = {
                    Column {
                        TextButton(onClick = {
                            onBringToFront()
                            onDismiss()
                        }) {
                            Text("To Front")
                        }
                        TextButton(onClick = {
                            onSendToBack()
                            onDismiss()
                        }) {
                            Text("To Back")
                        }
                    }
                }
            )
            
            ContextMenuItem(
                text = "Delete",
                icon = Icons.Default.Delete,
                onClick = {
                    onDelete()
                    onDismiss()
                }
            )
        } else {
            // Canvas context menu when nothing is selected
            if (canPaste) {
                ContextMenuItem(
                    text = "Paste",
                    icon = Icons.AutoMirrored.Filled.Redo,
                    onClick = {
                        onPaste()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        leadingIcon = {
            Icon(icon, contentDescription = text)
        }
    )
}

/**
 * Confirmation dialog for destructive actions
 */
@Composable
fun DeleteConfirmationDialog(
    objectName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Object") },
        text = { Text("Are you sure you want to delete \"$objectName\"?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Floating action menu for quick object creation
 */
@Composable
fun FloatingActionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onAddRectangle: () -> Unit,
    onAddEllipse: () -> Unit = {},
    onAddCircle: () -> Unit = {},
    onAddText: () -> Unit = {},
    onAddImage: () -> Unit = {}
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(8.dp)
    ) {
        DropdownMenuItem(
            text = { Text("Rectangle") },
            onClick = {
                onAddRectangle()
                onDismiss()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
        
        DropdownMenuItem(
            text = { Text("Ellipse") },
            onClick = {
                onAddEllipse()
                onDismiss()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
        
        DropdownMenuItem(
            text = { Text("Image") },
            onClick = {
                onAddImage()
                onDismiss()
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
    }
}
