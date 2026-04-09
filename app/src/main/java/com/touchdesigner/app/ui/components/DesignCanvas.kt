package com.touchdesigner.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.touchdesigner.app.domain.AlignmentGuide
import com.touchdesigner.app.domain.DesignObject
import com.touchdesigner.app.domain.GridSettings
import com.touchdesigner.app.domain.GuideType
import com.touchdesigner.app.domain.ObjectType
import com.touchdesigner.app.domain.ResizeAnchor
import com.touchdesigner.app.domain.SmartGuidesCalculator
import com.touchdesigner.app.ui.theme.CanvasBackground
import com.touchdesigner.app.ui.theme.CanvasGridLine
import com.touchdesigner.app.ui.theme.SelectionHandle
import com.touchdesigner.app.ui.theme.SelectionHighlight
import com.touchdesigner.app.ui.theme.SmartGuideColor


/**
 * The main design canvas composable.
 * 
 * Handles:
 * - Infinite canvas with zoom and pan
 * - Object rendering
 * - Touch gestures (tap, drag, pinch)
 * - Selection and resize handles
 */
@Composable
fun DesignCanvas(
    objects: List<DesignObject>,
    selectedObjectId: String?,
    viewport: com.touchdesigner.app.domain.CanvasViewport,
    gridSettings: GridSettings,
    onSelectObject: (String?) -> Unit,
    onPanCanvas: (Float, Float) -> Unit,
    onZoomCanvas: (Float, Float, Float) -> Unit,
    onMoveObject: (Float, Float) -> Unit,
    onResizeObject: (Float, Float, ResizeAnchor) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val handleSizePx = with(density) { 24.dp.toPx() }
    val handleTouchAreaPx = with(density) { 48.dp.toPx() }
    
    var isDraggingObject by remember { mutableStateOf(false) }
    var isResizing by remember { mutableStateOf(false) }
    var activeResizeAnchor by remember { mutableStateOf<ResizeAnchor?>(null) }
    var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
    var resizeStartObject by remember { mutableStateOf<DesignObject?>(null) }
    var activeGuides by remember { mutableStateOf<List<AlignmentGuide>>(emptyList()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBackground)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(viewport, selectedObjectId) {
                    // Handle transform gestures (pinch to zoom, two-finger pan)
                    detectTransformGestures(
                        onGesture = { centroid, pan, zoom, _ ->
                            if (!isDraggingObject && !isResizing) {
                                // Pan with two fingers
                                if (pan != Offset.Zero) {
                                    onPanCanvas(pan.x, pan.y)
                                }
                                // Pinch to zoom
                                if (zoom != 1f) {
                                    onZoomCanvas(zoom, centroid.x, centroid.y)
                                }
                            }
                        }
                    )
                }
                .pointerInput(objects, selectedObjectId, viewport) {
                    // Handle single-finger drag for object movement and canvas pan
                    detectDragGestures(
                        onDragStart = { offset ->
                            val (canvasX, canvasY) = viewport.screenToCanvas(
                                offset.x, offset.y
                            )
                            
                            // Check if clicking on a resize handle first
                            val selected = objects.find { it.id == selectedObjectId }
                            if (selected != null) {
                                val anchor = getResizeHandleAt(
                                    canvasX, canvasY, selected, handleTouchAreaPx / viewport.scale
                                )
                                if (anchor != null) {
                                    isResizing = true
                                    activeResizeAnchor = anchor
                                    resizeStartObject = selected
                                    dragStartOffset = Offset(canvasX, canvasY)
                                    return@detectDragGestures
                                }
                            }
                            
                            // Check if clicking on an object
                            val clickedObject = objects
                                .sortedByDescending { it.zIndex }
                                .find { it.containsPoint(canvasX, canvasY) }
                            
                            if (clickedObject != null) {
                                isDraggingObject = true
                                onSelectObject(clickedObject.id)
                                dragStartOffset = Offset(canvasX, canvasY)
                            } else {
                                // Clicked on empty canvas - deselect
                                onSelectObject(null)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            
                            if (isResizing && activeResizeAnchor != null && resizeStartObject != null) {
                                val (canvasX, canvasY) = viewport.screenToCanvas(
                                    change.position.x, change.position.y
                                )
                                val anchor = activeResizeAnchor!!
                                val startObj = resizeStartObject!!
                                
                                val newWidth = when (anchor) {
                                    ResizeAnchor.TOP_LEFT, ResizeAnchor.BOTTOM_LEFT ->
                                        startObj.right - canvasX
                                    ResizeAnchor.TOP_RIGHT, ResizeAnchor.BOTTOM_RIGHT ->
                                        canvasX - startObj.left
                                }
                                
                                val newHeight = when (anchor) {
                                    ResizeAnchor.TOP_LEFT, ResizeAnchor.TOP_RIGHT ->
                                        startObj.bottom - canvasY
                                    ResizeAnchor.BOTTOM_LEFT, ResizeAnchor.BOTTOM_RIGHT ->
                                        canvasY - startObj.top
                                }
                                
                                onResizeObject(newWidth, newHeight, anchor)
                            } else if (isDraggingObject && selectedObjectId != null) {
                                val deltaX = dragAmount.x / viewport.scale
                                val deltaY = dragAmount.y / viewport.scale
                                
                                // Calculate guides for the dragged object
                                val draggedObject = objects.find { it.id == selectedObjectId }
                                if (draggedObject != null) {
                                    // Calculate new position for guide detection
                                    val newX = draggedObject.x + deltaX
                                    val newY = draggedObject.y + deltaY
                                    val previewObject = draggedObject.copy(x = newX, y = newY)
                                    
                                    val otherObjects = objects.filter { it.id != selectedObjectId }
                                    val guides = SmartGuidesCalculator.calculateGuides(
                                        previewObject,
                                        otherObjects,
                                        0f, 0f  // Canvas center
                                    )
                                    activeGuides = guides
                                    
                                    // Apply snap adjustment
                                    val (snapX, snapY) = SmartGuidesCalculator.calculateSnapAdjustment(
                                        guides, previewObject
                                    )
                                    
                                    onMoveObject(deltaX + snapX, deltaY + snapY)
                                } else {
                                    onMoveObject(deltaX, deltaY)
                                }
                            } else {
                                // Pan canvas with one finger when not dragging an object
                                onPanCanvas(dragAmount.x, dragAmount.y)
                            }
                        },
                        onDragEnd = {
                            isDraggingObject = false
                            isResizing = false
                            activeResizeAnchor = null
                            resizeStartObject = null
                            activeGuides = emptyList()
                        },
                        onDragCancel = {
                            isDraggingObject = false
                            isResizing = false
                            activeResizeAnchor = null
                            resizeStartObject = null
                            activeGuides = emptyList()
                        }
                    )
                }
                .pointerInput(objects, viewport) {
                    // Handle tap for selection
                    detectTapGestures { offset ->
                        val (canvasX, canvasY) = viewport.screenToCanvas(offset.x, offset.y)
                        
                        // Check if clicked on an object
                        val clickedObject = objects
                            .sortedByDescending { it.zIndex }
                            .find { it.containsPoint(canvasX, canvasY) }
                        
                        onSelectObject(clickedObject?.id)
                    }
                }
        ) {
            // Apply viewport transformation
            withTransform({
                translate(viewport.offsetX, viewport.offsetY)
                scale(viewport.scale, viewport.scale, Offset.Zero)
            }) {
                // Draw grid
                if (gridSettings.showGrid) {
                    drawGrid(gridSettings.size, size)
                }
                
                // Draw all objects sorted by z-index
                objects.sortedBy { it.zIndex }.forEach { obj ->
                    drawDesignObject(obj)
                }
                
                // Draw selection highlight and handles
                selectedObjectId?.let { id ->
                    objects.find { it.id == id }?.let { selected ->
                        drawSelectionHighlight(selected)
                        drawResizeHandles(selected, handleSizePx)
                    }
                }
                
                // Draw smart guides
                if (activeGuides.isNotEmpty()) {
                    drawSmartGuides(activeGuides, size)
                }
            }
        }
    }
}

/**
 * Determines which resize handle (if any) is at the given canvas coordinates
 */
private fun getResizeHandleAt(
    x: Float,
    y: Float,
    obj: DesignObject,
    hitTestSize: Float
): ResizeAnchor? {
    val halfHit = hitTestSize / 2
    
    // Top-left
    if (x >= obj.left - halfHit && x <= obj.left + halfHit &&
        y >= obj.top - halfHit && y <= obj.top + halfHit) {
        return ResizeAnchor.TOP_LEFT
    }
    // Top-right
    if (x >= obj.right - halfHit && x <= obj.right + halfHit &&
        y >= obj.top - halfHit && y <= obj.top + halfHit) {
        return ResizeAnchor.TOP_RIGHT
    }
    // Bottom-left
    if (x >= obj.left - halfHit && x <= obj.left + halfHit &&
        y >= obj.bottom - halfHit && y <= obj.bottom + halfHit) {
        return ResizeAnchor.BOTTOM_LEFT
    }
    // Bottom-right
    if (x >= obj.right - halfHit && x <= obj.right + halfHit &&
        y >= obj.bottom - halfHit && y <= obj.bottom + halfHit) {
        return ResizeAnchor.BOTTOM_RIGHT
    }
    
    return null
}

private fun DrawScope.drawGrid(gridSize: Float, canvasSize: Size) {
    // Calculate visible grid range based on canvas size
    val startX = 0f
    val startY = 0f
    val endX = canvasSize.width * 2
    val endY = canvasSize.height * 2
    
    // Draw vertical lines
    var x = startX
    while (x <= endX) {
        drawLine(
            color = CanvasGridLine,
            start = Offset(x, startY),
            end = Offset(x, endY),
            strokeWidth = 1f
        )
        x += gridSize
    }
    
    // Draw horizontal lines
    var y = startY
    while (y <= endY) {
        drawLine(
            color = CanvasGridLine,
            start = Offset(startX, y),
            end = Offset(endX, y),
            strokeWidth = 1f
        )
        y += gridSize
    }
}

private fun DrawScope.drawDesignObject(obj: DesignObject) {
    withTransform({
        translate(obj.centerX, obj.centerY)
        rotate(obj.rotation)
        translate(-obj.width / 2, -obj.height / 2)
    }) {
        when (obj.type) {
            ObjectType.RECTANGLE -> {
                if (obj.cornerRadius > 0) {
                    // Draw rounded rectangle fill
                    drawRoundRect(
                        color = obj.color,
                        topLeft = Offset.Zero,
                        size = Size(obj.width, obj.height),
                        cornerRadius = CornerRadius(obj.cornerRadius, obj.cornerRadius)
                    )
                    
                    // Draw stroke if width > 0
                    if (obj.strokeWidth > 0) {
                        drawRoundRect(
                            color = obj.strokeColor,
                            topLeft = Offset.Zero,
                            size = Size(obj.width, obj.height),
                            cornerRadius = CornerRadius(obj.cornerRadius, obj.cornerRadius),
                            style = Stroke(width = obj.strokeWidth)
                        )
                    } else {
                        // Draw subtle default border
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.3f),
                            topLeft = Offset.Zero,
                            size = Size(obj.width, obj.height),
                            cornerRadius = CornerRadius(obj.cornerRadius, obj.cornerRadius),
                            style = Stroke(width = 1f)
                        )
                    }
                } else {
                    // Draw regular rectangle fill
                    drawRect(
                        color = obj.color,
                        topLeft = Offset.Zero,
                        size = Size(obj.width, obj.height)
                    )
                    
                    // Draw stroke if width > 0
                    if (obj.strokeWidth > 0) {
                        drawRect(
                            color = obj.strokeColor,
                            topLeft = Offset.Zero,
                            size = Size(obj.width, obj.height),
                            style = Stroke(width = obj.strokeWidth)
                        )
                    } else {
                        // Draw subtle default border
                        drawRect(
                            color = Color.Black.copy(alpha = 0.3f),
                            topLeft = Offset.Zero,
                            size = Size(obj.width, obj.height),
                            style = Stroke(width = 1f)
                        )
                    }
                }
            }
            ObjectType.ELLIPSE -> {
                // Draw ellipse fill
                drawOval(
                    color = obj.color,
                    topLeft = Offset.Zero,
                    size = Size(obj.width, obj.height)
                )
                
                // Draw stroke if width > 0
                if (obj.strokeWidth > 0) {
                    drawOval(
                        color = obj.strokeColor,
                        topLeft = Offset.Zero,
                        size = Size(obj.width, obj.height),
                        style = Stroke(width = obj.strokeWidth)
                    )
                } else {
                    // Draw subtle default border
                    drawOval(
                        color = Color.Black.copy(alpha = 0.3f),
                        topLeft = Offset.Zero,
                        size = Size(obj.width, obj.height),
                        style = Stroke(width = 1f)
                    )
                }
            }
            ObjectType.TEXT -> {
                // Draw text background (subtle)
                drawRect(
                    color = Color.Transparent,
                    topLeft = Offset.Zero,
                    size = Size(obj.width, obj.height)
                )
                
                // Draw text
                val textPaint = android.graphics.Paint().apply {
                    color = obj.color.toArgb()
                    textSize = obj.fontSize
                    isAntiAlias = true
                    textAlign = when (obj.textAlign) {
                        androidx.compose.ui.text.style.TextAlign.Left -> android.graphics.Paint.Align.LEFT
                        androidx.compose.ui.text.style.TextAlign.Center -> android.graphics.Paint.Align.CENTER
                        androidx.compose.ui.text.style.TextAlign.Right -> android.graphics.Paint.Align.RIGHT
                        else -> android.graphics.Paint.Align.LEFT
                    }
                }
                
                val xPos = when (obj.textAlign) {
                    androidx.compose.ui.text.style.TextAlign.Left -> 0f
                    androidx.compose.ui.text.style.TextAlign.Center -> obj.width / 2
                    androidx.compose.ui.text.style.TextAlign.Right -> obj.width
                    else -> 0f
                }
                
                drawContext.canvas.nativeCanvas.drawText(
                    obj.textContent,
                    xPos,
                    obj.fontSize, // Baseline position
                    textPaint
                )
            }
            ObjectType.IMAGE -> {
                // Draw placeholder for image
                drawRect(
                    color = Color(0xFFE0E0E0),
                    topLeft = Offset.Zero,
                    size = Size(obj.width, obj.height)
                )
                
                // Draw border
                drawRect(
                    color = Color(0xFF9E9E9E),
                    topLeft = Offset.Zero,
                    size = Size(obj.width, obj.height),
                    style = Stroke(width = 2f)
                )
                
                // Draw image icon/text
                val imageText = "📷 Image"
                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.DKGRAY
                    textSize = 24f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                
                drawContext.canvas.nativeCanvas.drawText(
                    imageText,
                    obj.width / 2,
                    obj.height / 2,
                    textPaint
                )
                
                // Draw scale mode
                val modeText = obj.imageScaleMode.name
                val modePaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 16f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                
                drawContext.canvas.nativeCanvas.drawText(
                    modeText,
                    obj.width / 2,
                    obj.height / 2 + 30f,
                    modePaint
                )
            }
            else -> {
                // Fallback to rectangle for unsupported types
                drawRect(
                    color = obj.color,
                    topLeft = Offset.Zero,
                    size = Size(obj.width, obj.height)
                )
            }
        }
    }
}

private fun DrawScope.drawSelectionHighlight(obj: DesignObject) {
    withTransform({
        translate(obj.centerX, obj.centerY)
        rotate(obj.rotation)
        translate(-obj.width / 2, -obj.height / 2)
    }) {
        // Draw selection border with rounded corners if applicable
        if (obj.type == ObjectType.RECTANGLE && obj.cornerRadius > 0) {
            drawRoundRect(
                color = SelectionHighlight,
                topLeft = Offset(-2f, -2f),
                size = Size(obj.width + 4f, obj.height + 4f),
                cornerRadius = CornerRadius(obj.cornerRadius + 2, obj.cornerRadius + 2),
                style = Stroke(width = 2f)
            )
        } else {
            drawRect(
                color = SelectionHighlight,
                topLeft = Offset(-2f, -2f),
                size = Size(obj.width + 4f, obj.height + 4f),
                style = Stroke(width = 2f)
            )
        }
    }
}

private fun DrawScope.drawResizeHandles(obj: DesignObject, handleSize: Float) {
    val halfHandle = handleSize / 2
    val handleOffset = 6f // Distance from object corner
    
    withTransform({
        translate(obj.centerX, obj.centerY)
        rotate(obj.rotation)
    }) {
        val halfW = obj.width / 2
        val halfH = obj.height / 2
        
        // Draw handles at corners
        val corners = listOf(
            Offset(-halfW - handleOffset, -halfH - handleOffset), // Top-left
            Offset(halfW + handleOffset - handleSize, -halfH - handleOffset), // Top-right
            Offset(-halfW - handleOffset, halfH + handleOffset - handleSize), // Bottom-left
            Offset(halfW + handleOffset - handleSize, halfH + handleOffset - handleSize) // Bottom-right
        )
        
        corners.forEach { corner ->
            drawRect(
                color = SelectionHandle,
                topLeft = corner,
                size = Size(handleSize, handleSize)
            )
            // Draw white border on handles for visibility
            drawRect(
                color = Color.White,
                topLeft = corner,
                size = Size(handleSize, handleSize),
                style = Stroke(width = 1f)
            )
        }
    }
}

private fun DrawScope.drawSmartGuides(guides: List<AlignmentGuide>, canvasSize: Size) {
    val guideColor = SmartGuideColor
    val guideWidth = 1f
    
    guides.forEach { guide ->
        when (guide.type) {
            GuideType.VERTICAL -> {
                // Draw vertical line
                drawLine(
                    color = guideColor,
                    start = Offset(guide.position, -canvasSize.height),
                    end = Offset(guide.position, canvasSize.height * 2),
                    strokeWidth = guideWidth
                )
            }
            GuideType.HORIZONTAL -> {
                // Draw horizontal line
                drawLine(
                    color = guideColor,
                    start = Offset(-canvasSize.width, guide.position),
                    end = Offset(canvasSize.width * 2, guide.position),
                    strokeWidth = guideWidth
                )
            }
        }
    }
}
