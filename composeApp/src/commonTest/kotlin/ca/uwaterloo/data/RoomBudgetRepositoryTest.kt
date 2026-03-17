package ca.uwaterloo.data

import ca.uwaterloo.data.dao.BaseDaoTest
import ca.uwaterloo.domain.Budget
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RoomBudgetRepositoryTest : BaseDaoTest() {

    private lateinit var repository: RoomBudgetRepository

    @Test
    fun testSaveAndGetBudgets() {
        runBlocking {
            repository = RoomBudgetRepository(db.budgetDao())

            val budget = Budget(
                id = "1",
                name = "Travel",
                limit = 2000.0,
                spent = 0.0,
                period = "Yearly",
                categoryId = "personal"
            )

            repository.saveBudget(budget)
            val result = repository.getBudgets()

            assertEquals(1, result.size)
            assertEquals("Travel", result[0].name)
        }
    }

    @Test
    fun testGetAvailableOptions() {
        repository = RoomBudgetRepository(db.budgetDao())

        val categories = repository.getAvailableCategories()
        val periods = repository.getAvailablePeriods()

        assertTrue(categories.any { it.id == "business" })
        assertEquals(3, periods.size)
    }
}