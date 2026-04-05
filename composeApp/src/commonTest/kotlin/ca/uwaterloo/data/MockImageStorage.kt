package ca.uwaterloo.data

class MockImageStorage : ImageStorage {
    var savedImages = mutableListOf<Pair<ByteArray, String>>()

    override suspend fun saveReceiptImage(bytes: ByteArray, expenseId: String): String {
        savedImages.add(bytes to expenseId)
        return "/mock/images/$expenseId.jpg"
    }

    override fun getReceiptImagePath(expenseId: String): String? {
        return if (savedImages.any { it.second == expenseId }) "/mock/images/$expenseId.jpg" else null
    }
}
