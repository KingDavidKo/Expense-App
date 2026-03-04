package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MockReceiptRepositoryTest {
    @Test
    fun scannedReceiptIsNotNullTest() {
        val repo = MockReceiptRepository()
        val receipt = repo.getScannedReceipt()
        assertTrue(receipt.items.isNotEmpty())
    }

    @Test
    fun scannedReceiptHasCorrectMerchantTest() {
        val repo = MockReceiptRepository()
        val receipt = repo.getScannedReceipt()
        assertEquals("Canadian Tire", receipt.merchant)
    }
}
