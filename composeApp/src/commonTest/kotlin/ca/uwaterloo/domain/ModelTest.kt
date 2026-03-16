package ca.uwaterloo.domain

import ca.uwaterloo.data.MockTaxRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModelTest {
    @Test
    fun totalDeductibleCalculationTest () {
        val model = Model(MockTaxRepository())
        model.loadTaxLines()

        val total = model.getTotalDeductible()
        assertEquals(6700.00, total)
    }

    @Test
    fun totalReceiptCountTest() {
        val model = Model(MockTaxRepository())
        model.loadTaxLines()

        assertEquals(34, model.getTotalReceiptCount())
    }

    @Test
    fun observerNotificationTest() {
        val model = Model(MockTaxRepository())

        var wasNotified = false

        model.addObserver { wasNotified = true }
        model.loadTaxLines()
        assertTrue { wasNotified }
    }

    @Test
    fun outputCSVTest() {
        val model = Model(MockTaxRepository())
        model.loadTaxLines()
        val csv = model.generateCSVData()

        assertTrue(csv.contains("Line Number"))
        assertTrue(csv.contains("8521"))
    }

    @Test
    fun addBudgetAndNotificationTest() {
        val model = Model(MockTaxRepository())
        model.loadBudget()

        val initialCount = model.budgets.size
        var wasNotified = false
        model.addObserver { wasNotified = true }

        model.addBudget("Software", 200.0, "Monthly", "work")

        assertEquals(initialCount + 1, model.budgets.size)
        assertTrue(wasNotified)
    }
}
