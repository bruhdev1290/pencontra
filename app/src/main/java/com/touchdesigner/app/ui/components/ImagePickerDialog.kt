package com.touchdesigner.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Dialog for adding an image by URL.
 * In a production app, this would use the image picker from gallery.
 */
@Composable
fun ImagePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (imageUrl: String) -> Unit
) {
    var imageUrl by remember { mutableStateOf("") }
    
    val sampleImages = listOf(
        "https://picsum.photos/400/400",
        "https://picsum.photos/300/400",
        "https://picsum.photos/400/300",
        "https://picsum.photos/200/200"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Image") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Enter image URL or select a sample:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Sample Images:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Sample image buttons
                sampleImages.forEachIndexed { index, url ->
                    TextButton(
                        onClick = { 
                            imageUrl = url
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sample Image ${index + 1}")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (imageUrl.isNotBlank()) {
                        onConfirm(imageUrl)
                    }
                    onDismiss()
                },
                enabled = imageUrl.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
