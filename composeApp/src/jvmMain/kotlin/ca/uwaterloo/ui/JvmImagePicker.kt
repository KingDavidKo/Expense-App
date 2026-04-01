package ca.uwaterloo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberImagePickerLauncher(
    onImageCaptured: (ImagePickerResult) -> Unit
): ImagePickerControls {
    return remember {
        object : ImagePickerControls {
            override fun launchCamera() {
                // Desktop has no camera; fall back to file picker
                launchGallery()
            }

            override fun launchGallery() {
                val frame = Frame()
                val dialog = FileDialog(frame, "Select Receipt Image", FileDialog.LOAD).apply {
                    setFilenameFilter { _, name ->
                        val lower = name.lowercase()
                        lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                            lower.endsWith(".png") || lower.endsWith(".bmp")
                    }
                    isVisible = true
                }
                if (dialog.file != null) {
                    val file = File(dialog.directory, dialog.file)
                    val bytes = file.readBytes()
                    onImageCaptured(ImagePickerResult(bytes = bytes, filePath = file.absolutePath))
                }
                frame.dispose()
            }
        }
    }
}
