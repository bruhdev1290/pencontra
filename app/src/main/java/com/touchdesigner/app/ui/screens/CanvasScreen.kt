package com.touchdesigner.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.touchdesigner.app.ui.components.CompactPropertyBar
import com.touchdesigner.app.ui.components.ContextMenu
import com.touchdesigner.app.ui.components.DeleteConfirmationDialog
import com.touchdesigner.app.ui.components.DesignCanvas
import com.touchdesigner.app.ui.components.FloatingActionMenu
import com.touchdesigner.app.ui.components.FloatingToolbar
import com.touchdesigner.app.ui.components.ImagePickerDialog
import com.touchdesigner.app.ui.components.PropertyInspector
import com.touchdesigner.app.ui.components.SelectionToolbar
import com.touchdesigner.app.ui.components.TextEditDialog
import com.touchdesigner.app.viewmodel.CanvasViewModel

/**
 * Main canvas screen that composes all the UI components together.
 * 
 * Layout:
 * - Top: Floating toolbar with primary actions
 * - Center: Infinite design canvas
 * - Bottom: Property inspector / quick actions bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasScreen(
    viewModel: CanvasViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Bottom sheet state for property inspector
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )
    var showInspector by remember { mutableStateOf(false) }
    
    // Context menu state
    var showContextMenu by remember { mutableStateOf(false) }
    
    // FAB menu state
    var showFabMenu by remember { mutableStateOf(false) }
    
    // Delete confirmation state
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    
    // Text edit dialog state
    var showTextEditDialog by remember { mutableStateOf(false) }
    
    // Image picker dialog state
    var showImagePickerDialog by remember { mutableStateOf(false) }
    
    val selectedObject = uiState.selectedObject

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            // Main floating toolbar at top
            Column {
                FloatingToolbar(
                    onAddRectangle = { viewModel.createRectangle() },
                    onAddEllipse = { viewModel.createEllipse() },
                    onAddText = { viewModel.createText() },
                    onAddImage = { showImagePickerDialog = true },
                    onUndo = { viewModel.undo() },
                    onRedo = { viewModel.redo() },
                    onToggleGrid = { viewModel.toggleGrid() },
                    onResetViewport = { viewModel.resetViewport() },
                    onShowMenu = { showContextMenu = true },
                    canUndo = viewModel.canUndo,
                    canRedo = viewModel.canRedo,
                    isGridVisible = uiState.gridSettings.showGrid,
                    modifier = Modifier.padding(top = 8.dp)
                )
                
                // Selection toolbar (only visible when object selected)
                if (selectedObject != null) {
                    SelectionToolbar(
                        onDuplicate = { viewModel.duplicateSelectedObject() },
                        onDelete = { showDeleteConfirmation = true },
                        onBringToFront = { viewModel.bringToFront() },
                        onSendToBack = { viewModel.sendToBack() },
                        onEdit = if (selectedObject.type.name == "TEXT") {
                            { showTextEditDialog = true }
                        } else null,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        },
        bottomBar = {
            // Quick property bar at bottom
            CompactPropertyBar(
                selectedObject = selectedObject,
                onColorChange = { color ->
                    viewModel.updateSelectedObjectColor(color)
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main design canvas
            DesignCanvas(
                objects = uiState.objects,
                selectedObjectId = uiState.selectedObjectId,
                viewport = uiState.viewport,
                gridSettings = uiState.gridSettings,
                onSelectObject = { id ->
                    viewModel.selectObject(id)
                    if (id != null) {
                        showInspector = true
                    }
                },
                onPanCanvas = { dx, dy -> viewModel.panCanvas(dx, dy) },
                onZoomCanvas = { factor, fx, fy -> viewModel.zoomCanvas(factor, fx, fy) },
                onMoveObject = { dx, dy -> viewModel.moveSelectedObject(dx, dy) },
                onResizeObject = { w, h, anchor -> 
                    viewModel.resizeSelectedObject(w, h, anchor) 
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // FAB for quick actions
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = { showFabMenu = true },
                    modifier = Modifier
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options"
                    )
                }
                
                FloatingActionMenu(
                    expanded = showFabMenu,
                    onDismiss = { showFabMenu = false },
                    onAddRectangle = { viewModel.createRectangle() },
                    onAddEllipse = { viewModel.createEllipse() },
                    onAddText = { viewModel.createText() },
                    onAddImage = { showImagePickerDialog = true }
                )
            }
        }
    }
    
    // Property inspector bottom sheet
    if (showInspector) {
        PropertyInspector(
            selectedObject = selectedObject,
            onColorChange = { color ->
                viewModel.updateSelectedObjectColor(color)
            },
            onRotationChange = { rotation ->
                viewModel.updateSelectedObjectRotation(rotation)
            },
            onCornerRadiusChange = { cornerRadius ->
                viewModel.updateSelectedObjectCornerRadius(cornerRadius)
            },
            onStrokeWidthChange = { strokeWidth ->
                viewModel.updateSelectedObjectStrokeWidth(strokeWidth)
            },
            onStrokeColorChange = { strokeColor ->
                viewModel.updateSelectedObjectStrokeColor(strokeColor)
            },
            sheetState = sheetState,
            onDismiss = { showInspector = false }
        )
    }
    
    // Delete confirmation dialog
    if (showDeleteConfirmation && selectedObject != null) {
        DeleteConfirmationDialog(
            objectName = selectedObject.name,
            onConfirm = {
                viewModel.deleteSelectedObject()
                showDeleteConfirmation = false
            },
            onDismiss = { showDeleteConfirmation = false }
        )
    }
    
    // Text edit dialog
    if (showTextEditDialog && selectedObject != null && selectedObject.type.name == "TEXT") {
        TextEditDialog(
            textObject = selectedObject,
            onDismiss = { showTextEditDialog = false },
            onConfirm = { text, fontSize ->
                viewModel.updateSelectedText(text, fontSize)
            }
        )
    }
    
    // Context menu
    ContextMenu(
        expanded = showContextMenu,
        onDismiss = { showContextMenu = false },
        onEdit = { 
            if (selectedObject?.type?.name == "TEXT") {
                showTextEditDialog = true
            }
        },
        onDuplicate = { viewModel.duplicateSelectedObject() },
        onDelete = { showDeleteConfirmation = true },
        onBringToFront = { viewModel.bringToFront() },
        onSendToBack = { viewModel.sendToBack() },
        onCopy = { viewModel.copySelectedObject() },
        onPaste = { viewModel.pasteObject() },
        hasSelection = selectedObject != null,
        canPaste = viewModel.canPaste
    )
    
    // Image picker dialog
    if (showImagePickerDialog) {
        ImagePickerDialog(
            onDismiss = { showImagePickerDialog = false },
            onConfirm = { imageUrl ->
                viewModel.createImage(imageUrl)
            }
        )
    }
}
