package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockBudgetRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest() {
        runBlocking {
            val repo = MockBudgetRepository()
            val data = repo.getBudgets()
            assertTrue(data.isNotEmpty())
        }
    }
}
