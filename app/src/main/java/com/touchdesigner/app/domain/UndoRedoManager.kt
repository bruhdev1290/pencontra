package com.touchdesigner.app.domain

/**
 * Generic undo/redo manager for immutable state snapshots.
 * Uses a list-based approach with a pointer to current state.
 */
class UndoRedoManager<T>(
    private val maxHistorySize: Int = 50,
    initialState: T
) {
    private val history = mutableListOf<T>(initialState)
    private var currentIndex = 0

    /**
     * Current state at the undo/redo pointer
     */
    val currentState: T get() = history[currentIndex]

    /**
     * Whether undo is available
     */
    val canUndo: Boolean get() = currentIndex > 0

    /**
     * Whether redo is available
     */
    val canRedo: Boolean get() = currentIndex < history.size - 1

    /**
     * Pushes a new state to the history.
     * If we're not at the end, future states are discarded.
     */
    fun pushState(state: T) {
        // Remove any future states if we're not at the end
        while (currentIndex < history.size - 1) {
            history.removeAt(history.size - 1)
        }

        // Add new state
        history.add(state)
        currentIndex++

        // Trim history if it exceeds max size
        if (history.size > maxHistorySize) {
            history.removeAt(0)
            currentIndex--
        }
    }

    /**
     * Moves the pointer back and returns the previous state
     */
    fun undo(): T? {
        if (!canUndo) return null
        currentIndex--
        return history[currentIndex]
    }

    /**
     * Moves the pointer forward and returns the next state
     */
    fun redo(): T? {
        if (!canRedo) return null
        currentIndex++
        return history[currentIndex]
    }

    /**
     * Clears the history and sets a new initial state
     */
    fun reset(state: T) {
        history.clear()
        history.add(state)
        currentIndex = 0
    }
}

/**
 * Represents a state snapshot for the design canvas
 */
data class CanvasStateSnapshot(
    val objects: List<DesignObject>,
    val selectedObjectId: String?,
    val viewport: CanvasViewport
)
