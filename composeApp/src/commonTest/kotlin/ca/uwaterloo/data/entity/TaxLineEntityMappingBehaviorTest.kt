package ca.uwaterloo.data.entity

import ca.uwaterloo.domain.TaxLine
import kotlin.test.Test
import kotlin.test.assertEquals

class TaxLineEntityMappingBehaviorTest {
    @Test
    fun taxLineToEntityDropsAmountAndCountByDesign() {
        val domain = TaxLine(
            lineNumber = "9270",
            title = "Office expenses",
            amount = 123.45,
            receiptCount = 9
        )

        val mappedBack = domain.toEntity().toDomain()

        assertEquals("9270", mappedBack.lineNumber)
        assertEquals("Office expenses", mappedBack.title)
        assertEquals(0.0, mappedBack.amount)
        assertEquals(0, mappedBack.receiptCount)
    }
}
