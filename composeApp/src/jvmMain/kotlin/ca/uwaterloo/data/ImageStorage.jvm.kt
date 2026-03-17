package ca.uwaterloo.data

actual fun createImageStorage(): ImageStorage = NoOpImageStorage()

class NoOpImageStorage : ImageStorage {
    override suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String = ""
    override fun getReceiptImagePath(expenseId: String): String? = null
}
