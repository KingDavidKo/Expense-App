package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue

class MockExpenseRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest() {
        val repo = MockExpenseRepository()
        val data = repo.getExpenses()
        assertTrue(data.isNotEmpty())
    }
}
