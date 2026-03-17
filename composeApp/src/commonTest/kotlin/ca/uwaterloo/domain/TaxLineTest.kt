package ca.uwaterloo.domain

import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.Test


class TaxLineTest {
    @Test
    fun instantiationTest() {
        val taxLine = TaxLine(
            lineNumber = "8521",
            title = "Advertising",
            amount = 1250.50,
            receiptCount = 5
        )

        assertEquals("8521", taxLine.lineNumber)
        assertEquals("Advertising", taxLine.title)
        assertEquals(1250.50, taxLine.amount, 0.0)
        assertEquals(5, taxLine.receiptCount)
    }

    @Test
    fun equalityTest() {
        val line1 = TaxLine("123", "Supplies", 50.0, 1)
        val line2 = TaxLine("123", "Supplies", 50.0, 1)
        val line3 = TaxLine("456", "Travel", 100.0, 2)

        // Data classes should be equal if their properties are equal
        assertEquals(line1, line2)
        assertNotEquals(line1, line3)
    }
}
