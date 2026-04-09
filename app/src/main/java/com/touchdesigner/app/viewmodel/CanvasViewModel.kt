package com.touchdesigner.app.viewmodel

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.touchdesigner.app.domain.ClipboardManager
import com.touchdesigner.app.domain.CanvasStateSnapshot
import com.touchdesigner.app.domain.CanvasViewport
import com.touchdesigner.app.domain.DesignObject
import com.touchdesigner.app.domain.GridSettings
import com.touchdesigner.app.domain.ResizeAnchor
import com.touchdesigner.app.domain.UndoRedoManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Immutable UI state for the canvas screen
 */
@Immutable
data class CanvasUiState(
    val objects: List<DesignObject> = emptyList(),
    val selectedObjectId: String? = null,
    val viewport: CanvasViewport = CanvasViewport(),
    val gridSettings: GridSettings = GridSettings(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val selectedObject: DesignObject? get() =
        objects.find { it.id == selectedObjectId }

    val canUndo: Boolean get() = false // Will be managed by ViewModel
    val canRedo: Boolean get() = false // Will be managed by ViewModel
}

/**
 * ViewModel for managing the design canvas state.
 * 
 * Architecture notes:
 * - Uses StateFlow for reactive state management
 * - Separates UI state (CanvasUiState) from domain models
 * - Handles all business logic and state mutations
 * - Supports undo/redo through UndoRedoManager
 */
class CanvasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CanvasUiState())
    val uiState: StateFlow<CanvasUiState> = _uiState.asStateFlow()

    // Undo/Redo manager for canvas state snapshots
    private val undoRedoManager = UndoRedoManager<CanvasStateSnapshot>(
        maxHistorySize = 50,
        initialState = CanvasStateSnapshot(
            objects = emptyList(),
            selectedObjectId = null,
            viewport = CanvasViewport()
        )
    )

    init {
        // Add some sample objects for demonstration
        addSampleObjects()
    }

    private fun addSampleObjects() {
        val sampleObjects = listOf(
            DesignObject.createRectangle(
                x = 100f, y = 100f, width = 200f, height = 150f,
                color = Color(0xFF2196F3)
            ),
            DesignObject.createRectangle(
                x = 400f, y = 200f, width = 180f, height = 180f,
                color = Color(0xFF4CAF50)
            ),
            DesignObject.createRectangle(
                x = 250f, y = 400f, width = 150f, height = 100f,
                color = Color(0xFFFF9800)
            ),
            DesignObject.createEllipse(
                x = 600f, y = 150f, width = 200f, height = 120f,
                color = Color(0xFFE91E63)
            ),
            DesignObject.createEllipse(
                x = 150f, y = 350f, width = 100f, height = 100f,
                color = Color(0xFF9C27B0)
            ),
            DesignObject.createText(
                x = 450f, y = 100f,
                text = "Hello TouchDesigner!",
                fontSize = 36f,
                color = Color(0xFF333333)
            )
        )
        
        val newState = CanvasUiState(objects = sampleObjects)
        _uiState.value = newState
        saveSnapshot(newState)
    }

    // ==================== Object Operations ====================

    /**
     * Creates a new rectangle at the center of the current viewport
     */
    fun createRectangle() {
        val currentState = _uiState.value
        val (screenX, screenY) = currentState.viewport.canvasToScreen(0f, 0f)
        val centerX = (screenX + 400f) / currentState.viewport.scale // Approximate center
        val centerY = (screenY + 300f) / currentState.viewport.scale

        val newObject = DesignObject.createRectangle(
            x = centerX - 75f,
            y = centerY - 75f,
            width = 150f,
            height = 150f,
            color = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f
            )
        )

        updateState { state ->
            state.copy(
                objects = state.objects + newObject,
                selectedObjectId = newObject.id
            )
        }
    }

    /**
     * Creates a new ellipse at the center of the current viewport
     */
    fun createEllipse() {
        val currentState = _uiState.value
        val (screenX, screenY) = currentState.viewport.canvasToScreen(0f, 0f)
        val centerX = (screenX + 400f) / currentState.viewport.scale
        val centerY = (screenY + 300f) / currentState.viewport.scale

        val newObject = DesignObject.createEllipse(
            x = centerX - 75f,
            y = centerY - 75f,
            width = 150f,
            height = 100f,
            color = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f
            )
        )

        updateState { state ->
            state.copy(
                objects = state.objects + newObject,
                selectedObjectId = newObject.id
            )
        }
    }

    /**
     * Creates a new text object at the center of the current viewport
     */
    fun createText() {
        val currentState = _uiState.value
        val (screenX, screenY) = currentState.viewport.canvasToScreen(0f, 0f)
        val centerX = (screenX + 400f) / currentState.viewport.scale
        val centerY = (screenY + 300f) / currentState.viewport.scale

        val newObject = DesignObject.createText(
            x = centerX - 100f,
            y = centerY - 25f,
            text = "Double tap to edit",
            fontSize = 32f,
            color = Color.Black
        )

        updateState { state ->
            state.copy(
                objects = state.objects + newObject,
                selectedObjectId = newObject.id
            )
        }
    }

    /**
     * Updates the text content and font size of the selected text object
     */
    fun updateSelectedText(text: String, fontSize: Float) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        val selected = _uiState.value.selectedObject ?: return
        
        // Recalculate width based on new text
        val newWidth = (text.length * fontSize * 0.6f).coerceAtLeast(100f)
        val newHeight = (fontSize * 1.5f).coerceAtLeast(50f)
        
        updateObject(selectedId) { obj ->
            obj.copy(
                textContent = text,
                fontSize = fontSize,
                width = newWidth,
                height = newHeight
            )
        }
    }

    /**
     * Creates a new image object at the center of the current viewport
     */
    fun createImage(imageUri: String) {
        val currentState = _uiState.value
        val (screenX, screenY) = currentState.viewport.canvasToScreen(0f, 0f)
        val centerX = (screenX + 400f) / currentState.viewport.scale
        val centerY = (screenY + 300f) / currentState.viewport.scale

        val newObject = DesignObject.createImage(
            x = centerX - 100f,
            y = centerY - 100f,
            width = 200f,
            height = 200f,
            imageUri = imageUri
        )

        updateState { state ->
            state.copy(
                objects = state.objects + newObject,
                selectedObjectId = newObject.id
            )
        }
    }

    /**
     * Deletes the currently selected object
     */
    fun deleteSelectedObject() {
        val selectedId = _uiState.value.selectedObjectId ?: return
        
        updateState { state ->
            state.copy(
                objects = state.objects.filter { it.id != selectedId },
                selectedObjectId = null
            )
        }
    }

    /**
     * Duplicates the currently selected object with a slight offset
     */
    fun duplicateSelectedObject() {
        val selected = _uiState.value.selectedObject ?: return
        
        val duplicated = ClipboardManager.duplicate(selected)

        updateState { state ->
            state.copy(
                objects = state.objects + duplicated,
                selectedObjectId = duplicated.id
            )
        }
    }

    /**
     * Copies the currently selected object to clipboard
     */
    fun copySelectedObject() {
        val selected = _uiState.value.selectedObject ?: return
        ClipboardManager.copy(selected)
    }

    /**
     * Pastes the object from clipboard
     */
    fun pasteObject() {
        val currentState = _uiState.value
        val pastedObject = ClipboardManager.paste(currentState.viewport) ?: return

        updateState { state ->
            state.copy(
                objects = state.objects + pastedObject,
                selectedObjectId = pastedObject.id
            )
        }
    }

    /**
     * Checks if clipboard has data available for pasting
     */
    val canPaste: Boolean get() = ClipboardManager.hasData()

    /**
     * Changes the z-index of the selected object
     */
    fun bringToFront() {
        val selectedId = _uiState.value.selectedObjectId ?: return
        val maxZ = _uiState.value.objects.maxOfOrNull { it.zIndex } ?: 0

        updateObject(selectedId) { obj ->
            obj.copy(zIndex = maxZ + 1)
        }
    }

    fun sendToBack() {
        val selectedId = _uiState.value.selectedObjectId ?: return
        val minZ = _uiState.value.objects.minOfOrNull { it.zIndex } ?: 0

        updateObject(selectedId) { obj ->
            obj.copy(zIndex = minZ - 1)
        }
    }

    // ==================== Selection ====================

    fun selectObject(objectId: String?) {
        _uiState.update { it.copy(selectedObjectId = objectId) }
    }

    fun deselectAll() {
        _uiState.update { it.copy(selectedObjectId = null) }
    }

    /**
     * Finds an object at the given canvas coordinates
     */
    fun findObjectAt(canvasX: Float, canvasY: Float): DesignObject? {
        // Search in reverse order (top to bottom in z-index)
        return _uiState.value.objects
            .sortedByDescending { it.zIndex }
            .find { it.containsPoint(canvasX, canvasY) }
    }

    // ==================== Object Transformation ====================

    /**
     * Moves the selected object by the given delta in canvas coordinates
     */
    fun moveSelectedObject(deltaX: Float, deltaY: Float) {
        val selected = _uiState.value.selectedObject ?: return
        
        updateObject(selected.id) { obj ->
            var newX = obj.x + deltaX
            var newY = obj.y + deltaY
            
            // Apply grid snapping if enabled
            val grid = _uiState.value.gridSettings
            if (grid.enabled) {
                newX = grid.snap(newX)
                newY = grid.snap(newY)
            }
            
            obj.copy(x = newX, y = newY)
        }
    }

    /**
     * Resizes the selected object from the given anchor point
     */
    fun resizeSelectedObject(
        newWidth: Float,
        newHeight: Float,
        anchor: ResizeAnchor
    ) {
        val selected = _uiState.value.selectedObject ?: return
        
        updateObject(selected.id) { obj ->
            obj.resized(newWidth, newHeight, anchor)
        }
    }

    /**
     * Updates the color of the selected object
     */
    fun updateSelectedObjectColor(color: Color) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        updateObject(selectedId) { it.copy(color = color) }
    }

    /**
     * Updates the rotation of the selected object
     */
    fun updateSelectedObjectRotation(rotation: Float) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        updateObject(selectedId) { it.copy(rotation = rotation) }
    }

    /**
     * Updates the corner radius of the selected object
     */
    fun updateSelectedObjectCornerRadius(cornerRadius: Float) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        updateObject(selectedId) { it.copy(cornerRadius = cornerRadius) }
    }

    /**
     * Updates the stroke width of the selected object
     */
    fun updateSelectedObjectStrokeWidth(strokeWidth: Float) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        updateObject(selectedId) { it.copy(strokeWidth = strokeWidth) }
    }

    /**
     * Updates the stroke color of the selected object
     */
    fun updateSelectedObjectStrokeColor(strokeColor: Color) {
        val selectedId = _uiState.value.selectedObjectId ?: return
        updateObject(selectedId) { it.copy(strokeColor = strokeColor) }
    }

    private fun updateObject(objectId: String, transform: (DesignObject) -> DesignObject) {
        _uiState.update { state ->
            state.copy(
                objects = state.objects.map { obj ->
                    if (obj.id == objectId) transform(obj) else obj
                }
            )
        }
    }

    // ==================== Viewport Operations ====================

    fun panCanvas(deltaX: Float, deltaY: Float) {
        _uiState.update { state ->
            state.copy(
                viewport = state.viewport.pannedBy(deltaX, deltaY)
            )
        }
    }

    fun zoomCanvas(factor: Float, focalScreenX: Float, focalScreenY: Float) {
        _uiState.update { state ->
            state.copy(
                viewport = state.viewport.zoomedBy(factor, focalScreenX, focalScreenY)
            )
        }
    }

    fun resetViewport() {
        _uiState.update { state ->
            state.copy(viewport = CanvasViewport())
        }
    }

    // ==================== Grid Settings ====================

    fun toggleGrid() {
        _uiState.update { state ->
            state.copy(
                gridSettings = state.gridSettings.copy(showGrid = !state.gridSettings.showGrid)
            )
        }
    }

    fun toggleSnapToGrid() {
        _uiState.update { state ->
            state.copy(
                gridSettings = state.gridSettings.copy(enabled = !state.gridSettings.enabled)
            )
        }
    }

    // ==================== Undo/Redo ====================

    fun undo() {
        undoRedoManager.undo()?.let { snapshot ->
            restoreSnapshot(snapshot)
        }
    }

    fun redo() {
        undoRedoManager.redo()?.let { snapshot ->
            restoreSnapshot(snapshot)
        }
    }

    private fun saveSnapshot(uiState: CanvasUiState) {
        val snapshot = CanvasStateSnapshot(
            objects = uiState.objects,
            selectedObjectId = uiState.selectedObjectId,
            viewport = uiState.viewport
        )
        undoRedoManager.pushState(snapshot)
    }

    private fun restoreSnapshot(snapshot: CanvasStateSnapshot) {
        _uiState.update { state ->
            state.copy(
                objects = snapshot.objects,
                selectedObjectId = snapshot.selectedObjectId,
                viewport = snapshot.viewport
            )
        }
    }

    /**
     * Helper to update state and save snapshot for undo
     */
    private fun updateState(transform: (CanvasUiState) -> CanvasUiState) {
        _uiState.update { currentState ->
            val newState = transform(currentState)
            // Save snapshot after transformation
            viewModelScope.launch {
                saveSnapshot(newState)
            }
            newState
        }
    }

    // ==================== Batch Operations ====================

    fun clearCanvas() {
        updateState { state ->
            state.copy(
                objects = emptyList(),
                selectedObjectId = null
            )
        }
    }

    /**
     * Returns the current undo/redo state for UI indicators
     */
    val canUndo: Boolean get() = undoRedoManager.canUndo
    val canRedo: Boolean get() = undoRedoManager.canRedo
}
