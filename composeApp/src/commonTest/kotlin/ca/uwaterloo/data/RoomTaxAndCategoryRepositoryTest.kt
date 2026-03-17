package ca.uwaterloo.data

import ca.uwaterloo.data.dao.BaseDaoTest
import ca.uwaterloo.domain.Category
import ca.uwaterloo.domain.TaxLine
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class RoomTaxAndCategoryRepositoryTest : BaseDaoTest() {
    @Test
    fun testTaxRepository() {
        runBlocking {

            val repo = RoomTaxRepository(db.taxDao())
            val lines = listOf(
                TaxLine("1", "hello", 100.0, 1),
                TaxLine("2", "bye bye", 20.0, 1)
            )

            repo.saveTaxLines(lines)
            val result = repo.getTaxLines()
            assertEquals(2, result.size)
        }
    }

    @Test
    fun testCategoryRepository() {
        runBlocking {
            val repo = RoomCategoryRepository(db.categoryDao())
            val categories = listOf(
                Category("1", "Office", "business", true, "nice")
            )

            repo.saveCategories(categories)
            val result = repo.getCategories()
            assertEquals("Office", result[0].name)
        }
    }
}