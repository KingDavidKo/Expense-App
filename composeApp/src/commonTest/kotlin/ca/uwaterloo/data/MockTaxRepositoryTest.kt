package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockTaxRepositoryTest {
    @Test
    fun mockDataIsNotEmptyTest()  {
        runBlocking {
            val repo = MockTaxRepository()
            val data = repo.getTaxLines()
            assertTrue(data.isNotEmpty())
        }
    }
}
