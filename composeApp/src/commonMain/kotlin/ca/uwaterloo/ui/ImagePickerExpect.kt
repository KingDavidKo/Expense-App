package ca.uwaterloo.ui

import androidx.compose.runtime.Composable

data class ImagePickerResult(
    val bytes: ByteArray,
    val filePath: String? = null
)

@Composable
expect fun rememberImagePickerLauncher(
    onImageCaptured: (ImagePickerResult) -> Unit
): ImagePickerControls

interface ImagePickerControls {
    fun launchCamera()
    fun launchGallery()
}
