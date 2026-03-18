package ca.uwaterloo.data.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class EntityMappingTest {

    @Test
    fun testBudgetMapping() {
        val entity = BudgetEntity("1", "Food", 500.0, 100.0, "Monthly", "personal")
        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun testCategoryMapping() {
        val entity = CategoryEntity("1", "Office", "business", true, "yummy!")
        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun testExpenseMapping() {
        val entity = ExpenseEntity("1", "1", "2024", "Store", 25.0, "misc", "desc", null)
        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun testTaxLineMapping() {
        val entity = TaxLineEntity("101", "whatever", 50.0, 1)
        assertEquals(entity, entity.toDomain().toEntity())
    }
}