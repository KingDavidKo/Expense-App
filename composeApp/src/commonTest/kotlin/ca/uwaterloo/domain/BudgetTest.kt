package ca.uwaterloo.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BudgetTest {
    @Test
    fun instantiationTest() {
        val budget = Budget(
            id = "1",
            name = "Food",
            limit = 500.0,
            spent = 200.0,
            period = "Monthly",
            categoryId = "personal"
        )
        val remaining = budget.limit - budget.spent
        assertEquals("1", budget.id)
        assertEquals("Food", budget.name)
        assertEquals(500.0, budget.limit)
        assertEquals(200.0, budget.spent)
        assertEquals(300.0, remaining)
        assertTrue(budget.spent < budget.limit)
    }

    @Test
    fun budgetEqualityTest() {
        val budget1 = Budget("1", "Food", 100.0, 10.0, "Weekly", "personal")
        val budget2 = Budget("1", "Food", 100.0, 10.0, "Weekly", "personal")
        assertEquals(budget1, budget2)
    }
}
