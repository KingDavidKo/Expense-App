package ca.uwaterloo.data


import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

class MockRoomExpenseRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest() {
        val repo = MockExpenseRepository()
        runBlocking {
            val data = repo.getExpenses()
            assertTrue(data.isNotEmpty())
        }
    }
}
