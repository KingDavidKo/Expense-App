package ca.uwaterloo.data

import java.io.File

actual fun createImageStorage(): ImageStorage = JvmImageStorage()

class JvmImageStorage : ImageStorage {
    private val receiptsDir: File
        get() {
            val appDir = File(System.getProperty("user.home"), ".expense-tracker")
            val dir = File(appDir, "receipts")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }

    override suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String {
        val file = File(receiptsDir, "$expenseId.jpg")
        file.writeBytes(bytes)
        return file.absolutePath
    }

    override fun getReceiptImagePath(expenseId: String): String? {
        val file = File(receiptsDir, "$expenseId.jpg")
        return if (file.exists()) file.absolutePath else null
    }
}
