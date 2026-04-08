package com.touchdesigner.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.touchdesigner.app.ui.screens.CanvasScreen
import com.touchdesigner.app.ui.theme.TouchDesignerTheme

/**
 * Main entry point for the TouchDesigner application.
 * 
 * This is a touch-first UI design tool optimized for tablets, featuring:
 * - Infinite canvas with zoom and pan
 * - Touch gesture support (drag, pinch, tap)
 * - Object selection and manipulation
 * - Property inspector for editing
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display for immersive experience
        enableEdgeToEdge()
        
        setContent {
            TouchDesignerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CanvasScreen()
                }
            }
        }
    }
}
