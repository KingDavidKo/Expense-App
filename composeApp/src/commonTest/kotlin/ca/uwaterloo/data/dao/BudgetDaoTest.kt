package ca.uwaterloo.data.dao

import ca.uwaterloo.data.entity.BudgetEntity
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class BudgetDaoTest : BaseDaoTest() {

    @Test
    fun testInsertAndGetBudget() {
        runBlocking {

            val budget = BudgetEntity(
                id = "1",
                name = "Groceries",
                limit = 500.0,
                spent = 50.0,
                period = "Monthly",
                categoryId = "personal"
            )
            db.budgetDao().insertBudget(budget)

            val all = db.budgetDao().getAllBudgets()
            assertEquals(1, all.size)
            assertEquals("Groceries", all[0].name)
            assertEquals(500.0, all[0].limit)
        }
    }

    @Test
    fun testUpdateBudget() {
        runBlocking {
            val budget = BudgetEntity("1", "Rent", 1200.0, 0.0, "Monthly", "personal")
            db.budgetDao().insertBudget(budget)

            val updated = budget.copy(spent = 1200.0)
            db.budgetDao().updateBudget(updated)

            val result = db.budgetDao().getAllBudgets()
            assertEquals(1200.0, result.first { it.id == "1" }.spent)
        }
    }
}