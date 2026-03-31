package ca.uwaterloo.domain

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
        val model = Model(MockTaxRepository(), scope = testScope)
        model.loadTaxLines()

        val total = model.getTotalDeductible()
        assertEquals(6700.00, total)
    }

    @Test
    fun totalReceiptCountTest() {
        val model = Model(MockTaxRepository(), scope = testScope)
        model.loadTaxLines()

        assertEquals(34, model.getTotalReceiptCount())
    }

    @Test
    fun observerNotificationTest() {
        val model = Model(MockTaxRepository(), scope = testScope)

        var wasNotified = false

        model.addObserver { wasNotified = true }
        model.loadTaxLines()
        assertTrue { wasNotified }
    }

    @Test
    fun outputCSVTest() {
        val model = Model(MockTaxRepository(), scope = testScope)
        val lines = model.getTaxLinesForRange("2026-01-01", "2026-12-31")
        val csv = model.generateTaxTable(lines)

        assertTrue(csv.contains("Line Number"))
        assertTrue(csv.contains("8521"))
        assertTrue(csv.contains("200.98"))
    }

    @Test
    fun addBudgetAndNotificationTest() {
        val model = Model(MockTaxRepository(), scope = testScope)
        model.loadBudget()

        val initialCount = model.budgets.size
        var wasNotified = false
        model.addObserver { wasNotified = true }

        model.addBudget("Software", 200.0, "Monthly", "work")

        assertEquals(initialCount + 1, model.budgets.size)
        assertTrue(wasNotified)
    }
}
