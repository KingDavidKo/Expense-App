package ca.uwaterloo.utils

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.*

actual object ZipUtils {
    @OptIn(ExperimentalForeignApi::class)
    actual fun zipFiles(filePaths: List<String>, zipFilePath: String) {
        val fileManager = NSFileManager.defaultManager
        val destinationUrl = NSURL.fileURLWithPath(zipFilePath)

        val timestamp = NSDate().timeIntervalSince1970.toLong()
        val tempZipDir = fileManager.temporaryDirectory
            .URLByAppendingPathComponent("zip_stage_$timestamp")!!

        fileManager.createDirectoryAtURL(tempZipDir, true, null, null)

        try {
            filePaths.forEach { path ->
                val srcUrl = NSURL.fileURLWithPath(path)
                val fileName = srcUrl.lastPathComponent ?: "file_${NSDate().timeIntervalSince1970}"
                val destUrl = tempZipDir.URLByAppendingPathComponent(fileName)!!

                fileManager.copyItemAtURL(srcUrl, destUrl, null)
            }

            NSFileCoordinator().coordinateReadingItemAtURL(
                url = tempZipDir,
                options = NSFileCoordinatorReadingForUploading,
                error = null,
                byAccessor = { zippedUrl: NSURL? ->
                    if (zippedUrl != null) {
                        NSFileManager.defaultManager.moveItemAtURL(zippedUrl, destinationUrl, null)
                    }
                }
            )
        } catch (e: Exception) {
            println("iOS Zip Process Failed: ${e.message}")
        } finally {
            fileManager.removeItemAtURL(tempZipDir, null)
        }
    }
}