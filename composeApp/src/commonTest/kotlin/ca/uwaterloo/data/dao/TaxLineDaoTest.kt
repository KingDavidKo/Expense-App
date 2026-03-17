package ca.uwaterloo.data.dao

import ca.uwaterloo.data.entity.TaxLineEntity
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class TaxLineDaoTest : BaseDaoTest() {

    @Test
    fun testInsertTaxLines() {
        runBlocking {
            val lines = listOf(
                TaxLineEntity(lineNumber = "21000", title = "Investments", amount = 1269.50, receiptCount = 5),
                TaxLineEntity(lineNumber = "22000", title = "Medical", amount = 42.0, receiptCount = 1)
            )
            db.taxDao().insertTaxLines(lines)

            val result = db.taxDao().getAllTaxLines()
            assertEquals(2, result.size)
            assertEquals("21000", result[0].lineNumber)
            assertEquals(1269.50, result[0].amount)
        }
    }
}