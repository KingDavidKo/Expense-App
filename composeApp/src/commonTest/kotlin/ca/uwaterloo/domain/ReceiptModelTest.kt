package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReceiptModelTest {
    private val testScope = CoroutineScope(Dispatchers.Unconfined)

    @Test
    fun scannedReceiptIsNullBeforeLoadTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository(), scope = testScope)
        assertNull(model.scannedReceipt)
    }

    @Test
    fun scannedReceiptIsLoadedAfterLoadCallTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository(), scope = testScope)
        model.loadScannedReceipt()
        assertNotNull(model.scannedReceipt)
    }

    @Test
    fun scannedReceiptHasCorrectMerchantTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository(), scope = testScope)
        model.loadScannedReceipt()
        assertEquals("Canadian Tire", model.scannedReceipt?.merchant)
    }

    @Test
    fun scannedReceiptHasCorrectAmountTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository(), scope = testScope)
        model.loadScannedReceipt()
        assertEquals(157.89, model.scannedReceipt?.amount)
    }

    @Test
    fun observerNotificationTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository(), scope = testScope)
        var wasNotified = false
        model.addObserver { wasNotified = true }
        model.loadScannedReceipt()
        assertTrue(wasNotified)
    }
}
