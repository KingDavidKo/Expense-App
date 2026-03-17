package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue

class MockBudgetRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest() {
        val repo = MockBudgetRepository()
        val data = repo.getBudgets()
        assertTrue(data.isNotEmpty())
    }
}
