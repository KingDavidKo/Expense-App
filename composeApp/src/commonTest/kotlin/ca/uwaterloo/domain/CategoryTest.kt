package ca.uwaterloo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryTest {
    @Test
    fun instantiationTest() {
        val category = Category(
            id = "business",
            name = "Business Expense",
            expenseCategory = "Business",
            isTaxDeductible = true,
            taxTip = "Claim 100%"
        )

        assertEquals("business", category.id)
        assertEquals("Business Expense", category.name)
        assertEquals("Business", category.expenseCategory)
        assertEquals(true, category.isTaxDeductible)
        assertEquals("Claim 100%", category.taxTip)
    }

    @Test
    fun equalityTest() {
        val first = Category("medical", "Medical", "Medical", true, "Deductible")
        val second = Category("medical", "Medical", "Medical", true, "Deductible")

        assertEquals(first, second)
    }
}
