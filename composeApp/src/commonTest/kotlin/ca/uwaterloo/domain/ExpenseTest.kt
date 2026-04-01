package ca.uwaterloo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseTest {
    @Test
    fun instantiationTest() {
        val expense = Expense(
            id = "exp-1",
            date = "2026-03-31",
            merchant = "Staples",
            amount = 42.75,
            taxCategory = "business",
            craTaxLineNumber = "9270",
            budgetCategory = "Office Supplies",
            description = "Printer paper",
            receiptImagePath = "/tmp/receipt.jpg"
        )
        // assertions to test the various fields of an expense listed
        assertEquals("exp-1", expense.id)
        assertEquals("2026-03-31", expense.date)
        assertEquals("Staples", expense.merchant)
        assertEquals(42.75, expense.amount)
        assertEquals("business", expense.taxCategory)
        assertEquals("9270", expense.craTaxLineNumber)
        assertEquals("Office Supplies", expense.budgetCategory)
        assertEquals("Printer paper", expense.description)
        assertEquals("/tmp/receipt.jpg", expense.receiptImagePath)
    }

    @Test
    fun equalityTest() {
        val first = Expense("1", "2026-01-01", "A", 10.0, "business", "", "", "desc", null)
        val second = Expense("1", "2026-01-01", "A", 10.0, "business", "", "", "desc", null)
        assertEquals(first, second)
    }
}
