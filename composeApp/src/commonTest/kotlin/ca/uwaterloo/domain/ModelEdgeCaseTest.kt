package ca.uwaterloo.domain

import ca.uwaterloo.assertDoubleEquals
import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockAuthRepository
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModelEdgeCaseTest {
// aggrgation of varous tests for various files under the model folder
    @Test
    fun getTotalDeductibleExcludesPersonalLine() {
        val model = createTestModel(
            taxRepository = MockTaxRepository(),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        model.loadTaxLines()
        model.loadExpenses()

        val deductible = model.getTotalDeductible()
        // "0000" line should be excluded from deductible total
        val personalLine = model.taxLines.find { it.lineNumber == "0000" }
        if (personalLine != null && personalLine.amount > 0) {
            val totalAll = model.taxLines.sumOf { it.amount }
            assertTrue(deductible < totalAll)
        }
    }

    @Test
    fun getTaxLinesForRangeWithNoMatchingExpensesReturnsEmpty() {
        val model = createTestModel(
            expenseRepository = MockExpenseRepository(),
            taxRepository = MockTaxRepository(),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        model.loadExpenses()
        model.loadTaxLines()

        val lines = model.getTaxLinesForRange("1990-01-01", "1990-12-31")
        assertTrue(lines.isEmpty())
    }

    @Test
    fun getTaxLinesForRangeGroupsByTaxCategory() {
        val model = createTestModel(
            expenseRepository = MockExpenseRepository(),
            taxRepository = MockTaxRepository(),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        model.loadExpenses()
        model.loadTaxLines()

        val lines = model.getTaxLinesForRange("2026-01-01", "2026-12-31")
        assertEquals(2, lines.size)
    }

    @Test
    fun getTaxLinesForRangeCalculatesAmountPerCategory() {
        val model = createTestModel(
            expenseRepository = MockExpenseRepository(),
            taxRepository = MockTaxRepository(),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        model.loadExpenses()
        model.loadTaxLines()

        val lines = model.getTaxLinesForRange("2026-01-01", "2026-12-31")
        val businessLine = lines.find { it.title == "Business" }
        // Staples(89.99) + Shell(65.00) + Amazon(45.99) = 200.98
        assertDoubleEquals(200.98, businessLine?.amount ?: 0.0)
    }

    @Test
    fun notLoggedInUserLoadsNoData() {
        val model = createTestModel(
            authRepository = MockAuthRepository(initiallyLoggedIn = false),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        assertTrue(model.expenses.isEmpty())
        assertTrue(model.budgets.isEmpty())
        assertTrue(model.categories.isEmpty())
    }

    @Test
    fun generateTaxTableProducesCorrectCSVFormat() {
        val lines = listOf(
            TaxLine("8521", "Business", 100.0, 2),
            TaxLine("0000", "Personal", 50.0, 1)
        )
        val model = createTestModel(scope = CoroutineScope(Dispatchers.Unconfined))
        val csv = model.generateTaxTable(lines)

        assertTrue(csv.startsWith("Line Number, Title, Amount, Receipts\n"))
        assertTrue(csv.contains("8521, Business, 100.0, 2"))
        assertTrue(csv.contains("0000, Personal, 50.0, 1"))
    }

    @Test
    fun getTaxCategoriesReturnsDefaultsWhenNoCategoriesLoaded() {
        val model = createTestModel(
            authRepository = MockAuthRepository(initiallyLoggedIn = false),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        val categories = model.getTaxCategories()
        assertTrue(categories.contains("business"))
        assertTrue(categories.contains("personal"))
    }

    @Test
    fun getBudgetCategoriesStartsWithNone() {
        val model = createTestModel(scope = CoroutineScope(Dispatchers.Unconfined))
        model.loadBudget()
        val categories = model.getBudgetCategories()
        assertEquals("None", categories.first())
    }

    @Test
    fun getCraTaxLinesForScanningReturnsAllSupportedLines() {
        val model = createTestModel(
            taxRepository = MockTaxRepository(),
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        model.loadTaxLines()
        val scanningLines = model.getCraTaxLinesForScanning()
        assertEquals(12, scanningLines.size)
        assertTrue(scanningLines.any { it.lineNumber == "8521" })
        assertTrue(scanningLines.any { it.lineNumber == "33099" })
        assertTrue(scanningLines.any { it.lineNumber == "0000" })
    }

    @Test
    fun multipleObserversAllNotified() {
        val model = createTestModel(scope = CoroutineScope(Dispatchers.Unconfined))
        var count = 0
        model.addObserver { count++ }
        model.addObserver { count++ }

        model.loadExpenses()
        assertEquals(2, count)
    }

    @Test
    fun getTotalBudgetSpentUsesExpenseBudgetCategory() {
        val model = createTestModel(scope = CoroutineScope(Dispatchers.Unconfined))
        model.loadBudget()
        model.loadExpenses()

        val totalSpent = model.getTotalBudgetSpent()
        assertTrue(totalSpent > 0.0)
    }

    @Test
    fun loadScannedReceiptSetsReceiptData() {
        val model = createTestModel(scope = CoroutineScope(Dispatchers.Unconfined))
        model.loadScannedReceipt()
        assertEquals("Canadian Tire", model.scannedReceipt?.merchant)
        assertEquals(157.89, model.scannedReceipt?.amount)
    }
}
