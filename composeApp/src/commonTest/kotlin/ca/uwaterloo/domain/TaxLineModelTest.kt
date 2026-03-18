package ca.uwaterloo.domain

import ca.uwaterloo.data.MockTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaxLineModelTest {

    private fun createModel() = Model(
        taxRepository = MockTaxRepository(),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loadTaxLinesFromMockTest() {
        val model = createModel()
        model.loadTaxLines()

        assertEquals(5, model.taxLines.size)
        assertTrue(model.taxLines.any { it.lineNumber == "8521" })
        assertTrue(model.taxLines.any { it.lineNumber == "33099" })
    }

    @Test
    fun totalDeductibleTest() {
        val model = createModel()
        model.loadTaxLines()

        // 2450 + 1800 + 750 + 500 + 1200 = 6700
        assertEquals(6700.0, model.getTotalDeductible())
    }

    @Test
    fun totalReceiptCountTest() {
        val model = createModel()
        model.loadTaxLines()

        // 12 + 6 + 5 + 3 + 8 = 34
        assertEquals(34, model.getTotalReceiptCount())
    }

    @Test
    fun generateCSVContainsAllLinesTest() {
        val model = createModel()
        model.loadTaxLines()
        val csv = model.generateCSVData()

        assertTrue(csv.contains("Line Number"))
        assertTrue(csv.contains("8521"))
        assertTrue(csv.contains("Motor vehicle expenses"))
        assertTrue(csv.contains("33099"))
        assertTrue(csv.contains("Medical expenses"))
    }

    @Test
    fun generatePDFContainsAllLinesTest() {
        val model = createModel()
        model.loadTaxLines()
        val pdf = model.generatePDFData()

        assertTrue(pdf.contains("8810"))
        assertTrue(pdf.contains("Business-use-of-home"))
    }
}
