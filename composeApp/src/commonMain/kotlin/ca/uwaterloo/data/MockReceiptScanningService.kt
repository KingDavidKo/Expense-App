package ca.uwaterloo.data

import ca.uwaterloo.domain.ReceiptScanningService
import ca.uwaterloo.domain.ScannedReceipt
import ca.uwaterloo.domain.TaxLine
import kotlinx.coroutines.delay

class MockReceiptScanningService : ReceiptScanningService {
    private val mockRepo = MockReceiptRepository()

    override suspend fun scanReceipt(
        imageBytes: ByteArray,
        taxCategories: List<String>,
        taxLines: List<TaxLine>,
        budgetCategories: List<String>
    ): Result<ScannedReceipt> {
        delay(500)
        return Result.success(mockRepo.getScannedReceipt())
    }
}
