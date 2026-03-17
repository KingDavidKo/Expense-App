package ca.uwaterloo.domain

import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockTaxRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReceiptModelTest {
    @Test
    fun scannedReceiptIsNullBeforeLoadTest() {
        val model = Model(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository())
        assertNull(model.scannedReceipt)
    }

    @Test
    fun scannedReceiptIsLoadedAfterLoadCallTest() {
        val model = Model(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository())
        model.loadScannedReceipt()
        assertNotNull(model.scannedReceipt)
    }

    @Test
    fun scannedReceiptHasCorrectMerchantTest() {
        val model = Model(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository())
        model.loadScannedReceipt()
        assertEquals("Canadian Tire", model.scannedReceipt?.merchant)
    }

    @Test
    fun scannedReceiptHasCorrectAmountTest() {
        val model = Model(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository())
        model.loadScannedReceipt()
        assertEquals(157.89, model.scannedReceipt?.amount)
    }

    @Test
    fun observerNotificationTest() {
        val model = Model(expenseRepository = MockExpenseRepository(), receiptRepository = MockReceiptRepository())
        var wasNotified = false
        model.addObserver { wasNotified = true }
        model.loadScannedReceipt()
        assertTrue(wasNotified)
    }
}
