package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockBudgetRepository
import ca.uwaterloo.data.MockCategoryRepository
import ca.uwaterloo.data.MockExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoryModelTest {

    private fun createModel() = createTestModel(
        categoryRepository = MockCategoryRepository(),
        budgetRepository = MockBudgetRepository(),
        expenseRepository = MockExpenseRepository(),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loadCategoriesFromMockTest() {
        val model = createModel()
        model.loadCategories()

        assertEquals(4, model.categories.size)
        assertTrue(model.categories.any { it.id == "business" })
        assertTrue(model.categories.any { it.id == "personal" })
        assertTrue(model.categories.any { it.id == "medical" })
        assertTrue(model.categories.any { it.id == "charitable" })
    }

    @Test
    fun getTaxCategoriesTest() {
        val model = createModel()
        model.loadCategories()

        val ids = model.getTaxCategories()
        assertEquals(4, ids.size)
        // getTaxCategories() returns category IDs, not names
        assertTrue(ids.contains("business"))
        assertTrue(ids.contains("personal"))
    }

    @Test
    fun getBudgetCategoriesTest() {
        val model = createModel()
        model.loadBudget()

        val names = model.getBudgetCategories()
        assertEquals(5, names.size)
        assertTrue(names.first() == "None")
        assertTrue(names.contains("Business Expenses"))
        assertTrue(names.contains("Personal Spending"))
    }

    @Test
    fun categoryTaxDeductibleFieldTest() {
        val model = createModel()
        model.loadCategories()

        val business = model.categories.first { it.id == "business" }
        val personal = model.categories.first { it.id == "personal" }

        assertTrue(business.isTaxDeductible)
        assertEquals(false, personal.isTaxDeductible)
    }
}
