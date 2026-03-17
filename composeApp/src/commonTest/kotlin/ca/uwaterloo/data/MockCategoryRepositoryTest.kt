package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertTrue

class MockCategoryRepositoryTest {
    @Test
    fun mockCategoriesNotEmptyTest() {
        val repo = MockCategoryRepository()
        val data = repo.getCategories()
        assertTrue(data.isNotEmpty())
    }
}
