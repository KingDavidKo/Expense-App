package ca.uwaterloo.data.dao

import ca.uwaterloo.data.entity.CategoryEntity
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryDaoTest : BaseDaoTest() {
    @Test
    fun testBulkInsertCategories() {
        runBlocking {
            val categories = listOf(
                CategoryEntity("1", "Business", "business", true, "Keep all receipts"),
                CategoryEntity("2", "Personal", "personal", false, null)
            )
            db.categoryDao().insertCategories(categories)

            val result = db.categoryDao().getAllCategories()
            assertEquals(2, result.size)
            assertEquals(true, result.find { it.id == "1" }?.isTaxDeductible)
        }
    }
}
