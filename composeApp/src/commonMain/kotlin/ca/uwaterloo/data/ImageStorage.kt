package ca.uwaterloo.data

interface ImageStorage {
    suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String
    fun getReceiptImagePath(expenseId: String): String?
}

expect fun createImageStorage(): ImageStorage
