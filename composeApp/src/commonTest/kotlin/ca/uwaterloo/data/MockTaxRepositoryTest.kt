package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue

class MockTaxRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest() {
        val repo = MockTaxRepository()
        val data = repo.getTaxLines()
        assertTrue(data.isNotEmpty())
    }
}
