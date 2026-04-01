package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModelTest {
    private val testScope = CoroutineScope(Dispatchers.Unconfined)

    @Test
    fun totalDeductibleCalculationTest () {
        val model = createTestModel(taxRepository = MockTaxRepository(), scope = testScope)
        model.loadTaxLines()

        val total = model.getTotalDeductible()
        // After init, syncTaxLinesWithExpenses aggregates from mock expenses:
        // Business(8521)=65.00, Office(9270)=89.99+45.99=135.98 → total = 200.98
        assertEquals(200.98, kotlin.math.round(total * 100) / 100)
    }

    @Test
    fun totalReceiptCountTest() {
        val model = createTestModel(taxRepository = MockTaxRepository(), scope = testScope)
        model.loadTaxLines()

        // After init, syncTaxLinesWithExpenses counts 5 mock expenses across tax lines
        assertEquals(5, model.getTotalReceiptCount())
    }

    @Test
    fun observerNotificationTest() {
        val model = createTestModel(taxRepository = MockTaxRepository(), scope = testScope)

        var wasNotified = false

        model.addObserver { wasNotified = true }
        model.loadTaxLines()
        assertTrue { wasNotified }
    }

    @Test
    fun outputCSVTest() {
        val model = createTestModel(taxRepository = MockTaxRepository(), scope = testScope)
        val lines = model.getTaxLinesForRange("2026-01-01", "2026-12-31")
        val csv = model.generateTaxTable(lines)

        assertTrue(csv.contains("Line Number"))
        assertTrue(csv.contains("8521"))
        assertTrue(csv.contains("200.98"))
    }

    @Test
    fun addBudgetAndNotificationTest() {
        val model = createTestModel(taxRepository = MockTaxRepository(), scope = testScope)
        model.loadBudget()

        val initialCount = model.budgets.size
        var wasNotified = false
        model.addObserver { wasNotified = true }

        model.addBudget("Software", 200.0, "Monthly", "work")

        assertEquals(initialCount + 1, model.budgets.size)
        assertTrue(wasNotified)
    }
}
