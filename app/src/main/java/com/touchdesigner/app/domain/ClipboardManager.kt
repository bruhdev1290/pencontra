package com.touchdesigner.app.domain

import java.util.UUID

/**
 * Simple clipboard manager for copying and pasting design objects.
 * Stores a single copied object that can be pasted multiple times.
 */
object ClipboardManager {
    private var clipboardData: DesignObject? = null
    private var pasteCount: Int = 0
    
    /**
     * Copies an object to the clipboard
     */
    fun copy(obj: DesignObject) {
        clipboardData = obj
        pasteCount = 0
    }
    
    /**
     * Checks if there's something in the clipboard
     */
    fun hasData(): Boolean = clipboardData != null
    
    /**
     * Pastes the clipboard content with a smart offset.
     * Each paste creates a new object with an incremented offset.
     */
    fun paste(viewport: CanvasViewport? = null): DesignObject? {
        val source = clipboardData ?: return null
        
        pasteCount++
        
        // Calculate offset - each paste shifts further
        val offsetX = 20f * pasteCount
        val offsetY = 20f * pasteCount
        
        // If viewport is provided, paste at viewport center
        val (x, y) = if (viewport != null) {
            val (screenX, screenY) = viewport.canvasToScreen(0f, 0f)
            val centerX = (screenX + 400f) / viewport.scale
            val centerY = (screenY + 300f) / viewport.scale
            Pair(centerX - source.width / 2 + offsetX, centerY - source.height / 2 + offsetY)
        } else {
            // Paste at original position + offset
            Pair(source.x + offsetX, source.y + offsetY)
        }
        
        return source.copy(
            id = UUID.randomUUID().toString(),
            x = x,
            y = y,
            zIndex = source.zIndex + 1
        )
    }
    
    /**
     * Duplicates an object immediately (copy + paste in one action)
     */
    fun duplicate(obj: DesignObject): DesignObject {
        copy(obj)
        return paste() ?: obj.copy(
            id = UUID.randomUUID().toString(),
            x = obj.x + 20f,
            y = obj.y + 20f,
            zIndex = obj.zIndex + 1
        )
    }
    
    /**
     * Clears the clipboard
     */
    fun clear() {
        clipboardData = null
        pasteCount = 0
    }
}
