package ca.uwaterloo.domain

interface ReceiptScanningService {
    suspend fun scanReceipt(
        imageBytes: ByteArray,
        taxCategories: List<String>,
        budgetCategories: List<String>
    ): Result<ScannedReceipt>
}
