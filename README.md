# TouchDesigner

A touch-first UI design tool for Android tablets, built with Jetpack Compose. Inspired by Figma and Penpot, but designed from the ground up for touch interaction.

## 🎯 Features

### Core
- **Infinite Canvas** - Zoom and pan with smooth touch gestures
- **Touch Gestures**:
  - Single finger drag → Move selected object
  - Two-finger drag → Pan canvas
  - Pinch → Zoom canvas
  - Tap → Select object
- **Object System**:
  - Rectangle shapes (extensible to ellipses, text, images)
  - Properties: position, size, rotation, color, z-index
- **Selection System**:
  - Visual bounding box highlight
  - Large touch-friendly resize handles (4 corners)
- **Property Editing**:
  - Drag to move objects
  - Resize via corner handles
  - Rotation slider
  - Color picker with presets

### UI Components
- **Floating Toolbar** - Quick access to add, undo/redo, grid toggle
- **Selection Toolbar** - Contextual actions when object selected
- **Property Inspector** - Bottom sheet for detailed editing
- **Compact Property Bar** - Persistent bottom bar for quick edits

### Extras
- ✅ Grid with snap-to-grid support
- ✅ Undo/Redo system with state snapshots
- ✅ Z-index management (bring to front/send to back)
- ✅ Duplicate objects
- ✅ Delete with confirmation

## 🏗️ Architecture

```
├── domain/           # Business logic and models
│   ├── DesignObject.kt      # Core design object model
│   └── UndoRedoManager.kt   # Generic undo/redo implementation
├── viewmodel/        # State management
│   └── CanvasViewModel.kt   # Main canvas ViewModel
├── ui/
│   ├── components/   # Reusable UI components
│   │   ├── DesignCanvas.kt      # Main canvas with gestures
│   │   ├── FloatingToolbar.kt   # Top toolbar
│   │   ├── PropertyInspector.kt # Bottom sheet editor
│   │   └── ContextMenu.kt       # Context menus
│   ├── screens/      # Screen-level composables
│   │   └── CanvasScreen.kt      # Main screen assembly
│   └── theme/        # Material3 theming
└── MainActivity.kt   # Entry point
```

### Design Principles
- **MVVM Architecture**: Clear separation between UI and business logic
- **Immutable State**: All state changes produce new state objects
- **Reactive UI**: StateFlow for reactive state management
- **Touch-First**: All interactions designed for finger input
- **Extensible**: Easy to add new object types and tools

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or later
- Android SDK 34
- Min SDK: 26 (Android 8.0)

### Build & Run
```bash
# Clone and build
./gradlew assembleDebug

# Or open in Android Studio and run
```

### Project Structure
```
app/src/main/java/com/touchdesigner/app/
├── MainActivity.kt              # App entry point
├── TouchDesignerApplication.kt  # Application class
├── domain/
│   ├── DesignObject.kt          # Immutable design object
│   ├── ObjectType.kt            # Object type enum
│   ├── CanvasViewport.kt        # Viewport transformation
│   ├── GridSettings.kt          # Grid configuration
│   ├── ResizeAnchor.kt          # Resize handle positions
│   └── UndoRedoManager.kt       # Undo/redo logic
├── viewmodel/
│   └── CanvasViewModel.kt       # Canvas state management
└── ui/
    ├── components/
    │   ├── DesignCanvas.kt      # Custom canvas composable
    │   ├── FloatingToolbar.kt   # Main toolbar
    │   ├── SelectionToolbar.kt  # Selection actions
    │   ├── PropertyInspector.kt # Property editor
    │   └── ContextMenu.kt       # Right-click/long-press menu
    ├── screens/
    │   └── CanvasScreen.kt      # Main screen
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## 🎨 Usage

### Gestures
| Gesture | Action |
|---------|--------|
| Tap on object | Select object |
| Tap on empty canvas | Deselect all |
| Drag with 1 finger | Move selected object |
| Drag with 2 fingers | Pan canvas |
| Pinch | Zoom canvas |
| Drag resize handle | Resize object |

### Creating Objects
1. Tap the **+** button in the top toolbar
2. A new rectangle appears at the viewport center

### Editing Objects
1. Tap an object to select it
2. Use the bottom property bar for quick color changes
3. Tap the selection toolbar for duplicate/delete/z-index
4. Open the property inspector (bottom sheet) for detailed editing

## 🔧 Extending the App

### Adding New Object Types

1. Add to `ObjectType` enum:
```kotlin
enum class ObjectType {
    RECTANGLE,
    ELLIPSE,  // Add new type
    TEXT,
    IMAGE
}
```

2. Extend `DesignObject` with type-specific properties:
```kotlin
data class DesignObject(
    // ... existing properties
    val text: String? = null,      // For TEXT type
    val imageUri: String? = null   // For IMAGE type
)
```

3. Add drawing logic in `DesignCanvas.kt`:
```kotlin
private fun DrawScope.drawDesignObject(obj: DesignObject) {
    when (obj.type) {
        ObjectType.RECTANGLE -> drawRect(...)
        ObjectType.ELLIPSE -> drawOval(...)
        // Add new drawing code
    }
}
```

### Adding New Tools

1. Add tool action to `CanvasViewModel`
2. Add UI button to `FloatingToolbar` or create new toolbar
3. Update state in `CanvasUiState` if needed

## 📱 Performance Considerations

- Canvas uses `withTransform` for efficient viewport transformations
- Objects are drawn in z-index order for correct layering
- Large touch targets (48dp) for all interactive elements
- State snapshots limited to 50 for memory efficiency
- Immutable state prevents unnecessary recompositions

## 🧪 Testing

The project is structured for testability:
- Domain logic is pure and easily unit testable
- ViewModel can be tested with turbine for StateFlow
- UI components are preview-friendly

## 📄 License

```
Copyright 2024 TouchDesigner

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## 🙏 Acknowledgments

- Inspired by [Figma](https://figma.com) and [Penpot](https://penpot.app)
- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- Material 3 design system
