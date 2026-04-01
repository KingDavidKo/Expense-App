package ca.uwaterloo.domain

interface ReceiptScanningService {
    suspend fun scanReceipt(
        imageBytes: ByteArray,
        taxCategories: List<String>,
        taxLines: List<TaxLine>,
        budgetCategories: List<String>
    ): Result<ScannedReceipt>
}
