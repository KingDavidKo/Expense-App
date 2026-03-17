package ca.uwaterloo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberImagePickerLauncher(
    onImageCaptured: (ImagePickerResult) -> Unit
): ImagePickerControls {
    return remember {
        object : ImagePickerControls {
            override fun launchCamera() {
                // On JVM, trigger mock scan by providing empty bytes
                onImageCaptured(ImagePickerResult(bytes = ByteArray(0)))
            }

            override fun launchGallery() {
                onImageCaptured(ImagePickerResult(bytes = ByteArray(0)))
            }
        }
    }
}
