package ca.uwaterloo.data

import ca.uwaterloo.utils.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.writeToFile

actual fun createImageStorage(): ImageStorage = IosImageStorage()

class IosImageStorage : ImageStorage {
    @OptIn(ExperimentalForeignApi::class)
    private val receiptsDir: String
        get() {
            val dir = "${NSHomeDirectory()}/Documents/receipts"
            val fileManager = NSFileManager.defaultManager
            if (!fileManager.fileExistsAtPath(dir)) {
                fileManager.createDirectoryAtPath(dir, withIntermediateDirectories = true, attributes = null, error = null)
            }
            return dir
        }

    override suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String {
        val filePath = "$receiptsDir/$expenseId.jpg"
        val nsData = bytes.toNSData()
        nsData.writeToFile(filePath, atomically = true)
        return filePath
    }

    override fun getReceiptImagePath(expenseId: String): String? {
        val filePath = "$receiptsDir/$expenseId.jpg"
        return if (NSFileManager.defaultManager.fileExistsAtPath(filePath)) filePath else null
    }
}
