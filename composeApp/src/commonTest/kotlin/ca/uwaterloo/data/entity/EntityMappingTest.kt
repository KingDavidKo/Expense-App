package ca.uwaterloo.data.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class EntityMappingTest { // aggregated tests for all entity files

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
        val entity = ExpenseEntity("1", "1", "2024", "Store",  "misc", 25.0, "personal", "desc")
        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun testTaxLineMapping() {
        val entity = TaxLineEntity("101", "whatever")
        assertEquals(entity, entity.toDomain().toEntity())
    }
}