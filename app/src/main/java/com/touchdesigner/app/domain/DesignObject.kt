package com.touchdesigner.app.domain

import androidx.compose.ui.graphics.Color
import java.util.UUID

/**
 * Represents a design object on the canvas.
 * All properties are immutable to ensure predictable state management.
 */
data class DesignObject(
    val id: String = UUID.randomUUID().toString(),
    val type: ObjectType = ObjectType.RECTANGLE,
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = 100f,
    val height: Float = 100f,
    val rotation: Float = 0f,
    val color: Color = Color.Blue,
    val name: String = "Object",
    val zIndex: Int = 0,
    val isVisible: Boolean = true,
    val opacity: Float = 1f
) {
    /**
     * Center point of the object in canvas coordinates
     */
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    /**
     * Bounds of the object
     */
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height

    /**
     * Creates a copy with updated position
     */
    fun movedBy(deltaX: Float, deltaY: Float): DesignObject =
        copy(x = x + deltaX, y = y + deltaY)

    /**
     * Creates a copy with updated size, keeping the center position
     */
    fun resized(newWidth: Float, newHeight: Float, anchor: ResizeAnchor): DesignObject {
        return when (anchor) {
            ResizeAnchor.TOP_LEFT -> copy(
                x = right - newWidth,
                y = bottom - newHeight,
                width = newWidth.coerceAtLeast(10f),
                height = newHeight.coerceAtLeast(10f)
            )
            ResizeAnchor.TOP_RIGHT -> copy(
                y = bottom - newHeight,
                width = newWidth.coerceAtLeast(10f),
                height = newHeight.coerceAtLeast(10f)
            )
            ResizeAnchor.BOTTOM_LEFT -> copy(
                x = right - newWidth,
                width = newWidth.coerceAtLeast(10f),
                height = newHeight.coerceAtLeast(10f)
            )
            ResizeAnchor.BOTTOM_RIGHT -> copy(
                width = newWidth.coerceAtLeast(10f),
                height = newHeight.coerceAtLeast(10f)
            )
        }
    }

    /**
     * Checks if a point (in canvas coordinates) is within this object
     */
    fun containsPoint(pointX: Float, pointY: Float): Boolean {
        return pointX >= x && pointX <= x + width &&
               pointY >= y && pointY <= y + height
    }

    companion object {
        /**
         * Creates a new rectangle at the specified position
         */
        fun createRectangle(
            x: Float = 0f,
            y: Float = 0f,
            width: Float = 150f,
            height: Float = 150f,
            color: Color = Color.Blue
        ): DesignObject = DesignObject(
            type = ObjectType.RECTANGLE,
            x = x,
            y = y,
            width = width,
            height = height,
            color = color,
            name = "Rectangle"
        )
    }
}

enum class ObjectType {
    RECTANGLE,
    ELLIPSE,
    TEXT,
    IMAGE
}

enum class ResizeAnchor {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

/**
 * Represents the viewport/canvas transformation state
 */
data class CanvasViewport(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
) {
    /**
     * Converts screen coordinates to canvas coordinates
     */
    fun screenToCanvas(screenX: Float, screenY: Float): Pair<Float, Float> {
        return Pair(
            (screenX - offsetX) / scale,
            (screenY - offsetY) / scale
        )
    }

    /**
     * Converts canvas coordinates to screen coordinates
     */
    fun canvasToScreen(canvasX: Float, canvasY: Float): Pair<Float, Float> {
        return Pair(
            canvasX * scale + offsetX,
            canvasY * scale + offsetY
        )
    }

    /**
     * Pans the viewport by the given delta in screen coordinates
     */
    fun pannedBy(deltaX: Float, deltaY: Float): CanvasViewport =
        copy(offsetX = offsetX + deltaX, offsetY = offsetY + deltaY)

    /**
     * Zooms the viewport around a focal point (in screen coordinates)
     */
    fun zoomedBy(factor: Float, focalScreenX: Float, focalScreenY: Float): CanvasViewport {
        val newScale = (scale * factor).coerceIn(MIN_SCALE, MAX_SCALE)
        val scaleFactor = newScale / scale

        // Adjust offset to zoom towards focal point
        val newOffsetX = focalScreenX - (focalScreenX - offsetX) * scaleFactor
        val newOffsetY = focalScreenY - (focalScreenY - offsetY) * scaleFactor

        return copy(scale = newScale, offsetX = newOffsetX, offsetY = newOffsetY)
    }

    companion object {
        const val MIN_SCALE = 0.1f
        const val MAX_SCALE = 5f
    }
}

/**
 * Represents a grid for snapping
 */
data class GridSettings(
    val enabled: Boolean = true,
    val size: Float = 20f,
    val showGrid: Boolean = true
) {
    /**
     * Snaps a value to the nearest grid point
     */
    fun snap(value: Float): Float {
        if (!enabled) return value
        return kotlin.math.round(value / size) * size
    }

    fun snapPoint(x: Float, y: Float): Pair<Float, Float> =
        Pair(snap(x), snap(y))
}
