package ca.uwaterloo.domain

import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaxLineModelTest {

    private fun createModel() = Model(
        taxRepository = MockTaxRepository(),
        expenseRepository = MockExpenseRepository(),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loadTaxLinesFromMockTest() {
        val model = createModel()
        model.loadTaxLines()

        assertEquals(6, model.taxLines.size)
        assertTrue(model.taxLines.any { it.lineNumber == "8521" && it.title == "Business" })
        assertTrue(model.taxLines.any { it.lineNumber == "33099" && it.title == "Medical" })
    }



    @Test
    fun generateCSVContainsAllLinesTest() {
        val model = createModel()
        model.loadTaxLines()
        model.loadExpenses()

        val lines = model.getTaxLinesForRange("2026-01-01", "2026-12-31")
        val csv = model.generateTaxTable(lines)

        assertTrue(csv.contains("Line Number, Title, Amount, Receipts"))
        assertTrue(csv.contains("8521, Business"))
        assertTrue(csv.contains("0000, Personal"))
    }

}
