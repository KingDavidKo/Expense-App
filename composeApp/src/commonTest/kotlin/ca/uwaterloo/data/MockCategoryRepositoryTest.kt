package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockCategoryRepositoryTest {
    @Test
    fun mockCategoriesNotEmptyTest() {
        runBlocking {
            val repo = MockCategoryRepository()
            val data = repo.getCategories()
            assertTrue(data.isNotEmpty())
        }
    }
}
