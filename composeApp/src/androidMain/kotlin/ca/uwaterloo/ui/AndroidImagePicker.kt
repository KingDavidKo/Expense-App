package ca.uwaterloo.ui

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import ca.uwaterloo.data.appContext
import java.io.File

@Composable
actual fun rememberImagePickerLauncher(
    onImageCaptured: (ImagePickerResult) -> Unit
): ImagePickerControls {
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraLaunch by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let { uri ->
                val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    onImageCaptured(ImagePickerResult(bytes = bytes))
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bytes = appContext.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() }
            if (bytes != null) {
                onImageCaptured(ImagePickerResult(bytes = bytes))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingCameraLaunch) {
            pendingCameraLaunch = false
            val photoFile = File(appContext.cacheDir, "receipt_photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                photoFile
            )
            cameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    return remember(cameraLauncher, permissionLauncher, galleryLauncher) {
        object : ImagePickerControls {
            override fun launchCamera() {
                pendingCameraLaunch = true
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }

            override fun launchGallery() {
                galleryLauncher.launch("image/*")
            }
        }
    }
}
