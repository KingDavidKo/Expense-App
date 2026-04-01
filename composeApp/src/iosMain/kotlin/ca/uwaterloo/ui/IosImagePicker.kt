package ca.uwaterloo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ca.uwaterloo.utils.toByteArray
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberImagePickerLauncher(
    onImageCaptured: (ImagePickerResult) -> Unit
): ImagePickerControls {
    return remember {
        // Hold strong references to delegates to prevent GC
        var cameraDelegate: NSObject? = null
        var galleryDelegate: NSObject? = null

        object : ImagePickerControls {
            override fun launchCamera() {
                val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return

                if (!UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)) {
                    launchGallery()
                    return
                }

                val picker = UIImagePickerController()
                picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera

                val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                    override fun imagePickerController(
                        picker: UIImagePickerController,
                        didFinishPickingMediaWithInfo: Map<Any?, *>
                    ) {
                        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                        picker.dismissViewControllerAnimated(true, completion = null)
                        cameraDelegate = null
                        image?.let {
                            val jpegData = UIImageJPEGRepresentation(it, 0.8)
                            jpegData?.let { data ->
                                onImageCaptured(ImagePickerResult(bytes = data.toByteArray()))
                            }
                        }
                    }

                    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                        picker.dismissViewControllerAnimated(true, completion = null)
                        cameraDelegate = null
                    }
                }

                cameraDelegate = delegate
                picker.delegate = delegate
                rootViewController.presentViewController(picker, animated = true, completion = null)
            }

            override fun launchGallery() {
                val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return

                val picker = UIImagePickerController()
                picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary

                val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                    override fun imagePickerController(
                        picker: UIImagePickerController,
                        didFinishPickingMediaWithInfo: Map<Any?, *>
                    ) {
                        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                        picker.dismissViewControllerAnimated(true, completion = null)
                        galleryDelegate = null
                        image?.let {
                            val jpegData = UIImageJPEGRepresentation(it, 0.8)
                            jpegData?.let { data ->
                                onImageCaptured(ImagePickerResult(bytes = data.toByteArray()))
                            }
                        }
                    }

                    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                        picker.dismissViewControllerAnimated(true, completion = null)
                        galleryDelegate = null
                    }
                }

                galleryDelegate = delegate
                picker.delegate = delegate
                rootViewController.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}
