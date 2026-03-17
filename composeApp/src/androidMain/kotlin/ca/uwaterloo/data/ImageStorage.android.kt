package ca.uwaterloo.data

import java.io.File

actual fun createImageStorage(): ImageStorage = AndroidImageStorage()

class AndroidImageStorage : ImageStorage {
    override suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String {
        val receiptsDir = File(appContext.filesDir, "receipts")
        if (!receiptsDir.exists()) receiptsDir.mkdirs()
        val file = File(receiptsDir, "$expenseId.jpg")
        file.writeBytes(bytes)
        return file.absolutePath
    }

    override fun getReceiptImagePath(expenseId: String): String? {
        val file = File(appContext.filesDir, "receipts/$expenseId.jpg")
        return if (file.exists()) file.absolutePath else null
    }
}
