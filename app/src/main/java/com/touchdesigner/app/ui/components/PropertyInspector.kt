package com.touchdesigner.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.touchdesigner.app.domain.DesignObject

/**
 * Bottom sheet inspector for editing object properties.
 * Provides touch-friendly controls for position, size, rotation, and color.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyInspector(
    selectedObject: DesignObject?,
    onColorChange: (Color) -> Unit,
    onRotationChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit = {},
    onStrokeWidthChange: (Float) -> Unit = {},
    onStrokeColorChange: (Color) -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false,
        confirmValueChange = { true }
    ),
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier.fillMaxWidth(),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 16.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            if (selectedObject != null) {
                InspectorHeader(
                    title = selectedObject.name,
                    subtitle = "${selectedObject.type.name.lowercase().replaceFirstChar { it.uppercase() }} • ${selectedObject.id.take(8)}"
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Position section
                PropertySection(
                    icon = Icons.Default.TouchApp,
                    title = "Position",
                    content = {
                        PropertyValueRow(
                            "X" to "%.1f".format(selectedObject.x),
                            "Y" to "%.1f".format(selectedObject.y)
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                
                // Size section
                PropertySection(
                    icon = Icons.Default.Straighten,
                    title = "Size",
                    content = {
                        PropertyValueRow(
                            "W" to "%.1f".format(selectedObject.width),
                            "H" to "%.1f".format(selectedObject.height)
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                
                // Rotation section
                PropertySection(
                    icon = Icons.Default.Transform,
                    title = "Rotation",
                    content = {
                        var sliderRotation by remember(selectedObject.rotation) {
                            mutableFloatStateOf(selectedObject.rotation)
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${sliderRotation.toInt()}°",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.width(48.dp)
                            )
                            Slider(
                                value = sliderRotation,
                                onValueChange = { 
                                    sliderRotation = it
                                },
                                onValueChangeFinished = {
                                    onRotationChange(sliderRotation)
                                },
                                valueRange = -180f..180f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                )
                
                // Corner Radius section (only for rectangles)
                if (selectedObject.type.name == "RECTANGLE") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    PropertySection(
                        icon = Icons.Default.RoundedCorner,
                        title = "Corner Radius",
                        content = {
                            var sliderRadius by remember(selectedObject.cornerRadius) {
                                mutableFloatStateOf(selectedObject.cornerRadius)
                            }
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${sliderRadius.toInt()}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.width(48.dp)
                                )
                                Slider(
                                    value = sliderRadius,
                                    onValueChange = { 
                                        sliderRadius = it
                                    },
                                    onValueChangeFinished = {
                                        onCornerRadiusChange(sliderRadius)
                                    },
                                    valueRange = 0f..80f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                
                // Stroke section (only for shapes)
                if (selectedObject.type.name == "RECTANGLE" || selectedObject.type.name == "ELLIPSE") {
                    PropertySection(
                        icon = Icons.Default.BorderColor,
                        title = "Border",
                        content = {
                            // Stroke width slider
                            var sliderStrokeWidth by remember(selectedObject.strokeWidth) {
                                mutableFloatStateOf(selectedObject.strokeWidth)
                            }
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${sliderStrokeWidth.toInt()}px",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.width(48.dp)
                                )
                                Slider(
                                    value = sliderStrokeWidth,
                                    onValueChange = { 
                                        sliderStrokeWidth = it
                                    },
                                    onValueChangeFinished = {
                                        onStrokeWidthChange(sliderStrokeWidth)
                                    },
                                    valueRange = 0f..20f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Stroke color picker (compact)
                            Text(
                                text = "Border Color",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            StrokeColorPicker(
                                selectedColor = selectedObject.strokeColor,
                                onColorSelected = onStrokeColorChange
                            )
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Color section
                PropertySection(
                    icon = Icons.Default.ColorLens,
                    title = "Color",
                    content = {
                        ColorPicker(
                            selectedColor = selectedObject.color,
                            onColorSelected = onColorChange
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            } else {
                EmptyInspector()
            }
        }
    }
}

@Composable
private fun InspectorHeader(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun PropertySection(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun PropertyValueRow(
    vararg values: Pair<String, String>
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        values.forEach { (label, value) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun ColorPicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit
) {
    val presetColors = listOf(
        Color(0xFFF44336), // Red
        Color(0xFFE91E63), // Pink
        Color(0xFF9C27B0), // Purple
        Color(0xFF673AB7), // Deep Purple
        Color(0xFF3F51B5), // Indigo
        Color(0xFF2196F3), // Blue
        Color(0xFF03A9F4), // Light Blue
        Color(0xFF00BCD4), // Cyan
        Color(0xFF009688), // Teal
        Color(0xFF4CAF50), // Green
        Color(0xFF8BC34A), // Light Green
        Color(0xFFCDDC39), // Lime
        Color(0xFFFFEB3B), // Yellow
        Color(0xFFFFC107), // Amber
        Color(0xFFFF9800), // Orange
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF9E9E9E), // Grey
        Color(0xFF607D8B), // Blue Grey
        Color(0xFF000000), // Black
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(presetColors) { color ->
            ColorSwatch(
                color = color,
                isSelected = color == selectedColor,
                onClick = { onColorSelected(color) }
            )
        }
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
    ) {
        if (isSelected) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(color)
                        .align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun StrokeColorPicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit
) {
    val presetColors = listOf(
        Color(0xFF000000), // Black
        Color(0xFFFFFFFF), // White
        Color(0xFFF44336), // Red
        Color(0xFF2196F3), // Blue
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFF795548), // Brown
        Color(0xFF607D8B), // Blue Grey
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(presetColors) { color ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (color == Color.White) {
                            Modifier.background(
                                Color.White.copy(alpha = 0.9f)
                            )
                        } else Modifier
                    )
                    .clickable { onColorSelected(color) },
                contentAlignment = Alignment.Center
            ) {
                if (color == selectedColor) {
                    Surface(
                        shape = CircleShape,
                        color = if (color == Color.Black) Color.White else Color.Black,
                        modifier = Modifier.size(12.dp)
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun EmptyInspector() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp)
    ) {
        Icon(
            imageVector = Icons.Default.TouchApp,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No object selected",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap on an object to edit its properties",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}

/**
 * Compact inspector for persistent bottom bar display
 */
@Composable
fun CompactPropertyBar(
    selectedObject: DesignObject?,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shadowElevation = 8.dp
    ) {
        if (selectedObject != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Object info
                Column {
                    Text(
                        text = selectedObject.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (selectedObject.type.name == "RECTANGLE" && selectedObject.cornerRadius > 0) {
                            "%.0f × %.0f • R%.0f".format(selectedObject.width, selectedObject.height, selectedObject.cornerRadius)
                        } else {
                            "%.0f × %.0f".format(selectedObject.width, selectedObject.height)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                // Quick color picker (first few colors)
                val quickColors = listOf(
                    Color(0xFFF44336),
                    Color(0xFF2196F3),
                    Color(0xFF4CAF50),
                    Color(0xFFFF9800),
                    Color(0xFF9C27B0),
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { onColorChange(color) }
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tap an object to edit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
