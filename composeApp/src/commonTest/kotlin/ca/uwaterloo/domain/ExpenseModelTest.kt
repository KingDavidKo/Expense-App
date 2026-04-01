package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpenseModelTest {

    private fun createModel() = createTestModel(
        expenseRepository = MockExpenseRepository(),
        receiptRepository = MockReceiptRepository(),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loadExpensesFromMockTest() {
        val model = createModel()
        model.loadExpenses()

        assertEquals(5, model.expenses.size)
        assertTrue(model.expenses.any { it.merchant == "Tim Hortons" })
        assertTrue(model.expenses.any { it.merchant == "Staples" })
    }

    @Test
    fun addExpenseFromReceiptTest() {
        val model = createModel()
        model.loadExpenses()
        model.loadScannedReceipt()

        val before = model.expenses.size
        model.addExpense(model.scannedReceipt!!)

        assertEquals(before + 1, model.expenses.size)
        assertTrue(model.expenses.any { it.merchant == "Canadian Tire" })
    }

    @Test
    fun deleteExpenseTest() {
        val model = createModel()
        model.loadExpenses()

        val toDelete = model.expenses.first()
        model.deleteExpense(toDelete)

        assertTrue(model.expenses.none { it.id == toDelete.id })
    }

    @Test
    fun updateExpenseTest() {
        val model = createModel()
        model.loadExpenses()

        val original = model.expenses.first { it.id == "1" }
        val updated = original.copy(amount = 999.0)
        model.updateExpense(updated)

        // saveExpense adds a new entry (MockExpenseRepository appends), so check latest
        assertTrue(model.expenses.any { it.amount == 999.0 })
    }

    @Test
    fun deleteExpenseNotifiesObserverTest() {
        val model = createModel()
        model.loadExpenses()

        var wasNotified = false
        model.addObserver { wasNotified = true }
        model.deleteExpense(model.expenses.first())

        assertTrue(wasNotified)
    }
}
