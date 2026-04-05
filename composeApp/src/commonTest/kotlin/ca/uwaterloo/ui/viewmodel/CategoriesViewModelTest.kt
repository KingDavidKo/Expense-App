package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.assertDoubleEquals
import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CategoriesViewModelTest {

    private fun createViewModel() = CategoriesViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateHasCategories() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.categories.isNotEmpty())
    }

    @Test
    fun categoriesMatchMockCategoryDefinitions() {
        val viewModel = createViewModel()
        val ids = viewModel.uiState.value.categories.map { it.id }
        assertTrue("business" in ids)
        assertTrue("personal" in ids)
        assertTrue("medical" in ids)
        assertTrue("charitable" in ids)
    }

    @Test
    fun categoryTotalsAreCalculatedFromExpenses() {
        val viewModel = createViewModel()
        val business = viewModel.uiState.value.categories.first { it.id == "business" }
        // mock expenses with taxCategory="business": Staples(89.99) + Shell(65.00) + Amazon(45.99) = 200.98
        assertDoubleEquals(200.98, business.total)
    }

    @Test
    fun categoryCountsMatchExpenseCount() {
        val viewModel = createViewModel()
        val business = viewModel.uiState.value.categories.first { it.id == "business" }
        assertEquals(3, business.count)
    }

    @Test
    fun personalCategoryHasCorrectExpenses() {
        val viewModel = createViewModel()
        val personal = viewModel.uiState.value.categories.first { it.id == "personal" }
        // Tim Hortons(12.50) + Steam(123.45) = 135.95
        assertDoubleEquals(135.95, personal.total)
        assertEquals(2, personal.count)
    }

    @Test
    fun percentagesAreCalculated() {
        val viewModel = createViewModel()
        val categories = viewModel.uiState.value.categories
        assertTrue(categories.any { it.percentage > 0 })
    }

    @Test
    fun taxDeductibleFlagIsSet() {
        val viewModel = createViewModel()
        val business = viewModel.uiState.value.categories.first { it.id == "business" }
        val personal = viewModel.uiState.value.categories.first { it.id == "personal" }
        assertTrue(business.taxDeductible)
        assertEquals(false, personal.taxDeductible)
    }

    @Test
    fun toggleCategoryExpandsAndCollapses() {
        val viewModel = createViewModel()

        assertNull(viewModel.uiState.value.expandedCategoryId)

        viewModel.toggleCategory("business")
        assertEquals("business", viewModel.uiState.value.expandedCategoryId)

        viewModel.toggleCategory("business")
        assertNull(viewModel.uiState.value.expandedCategoryId)
    }

    @Test
    fun toggleDifferentCategorySwitchesExpanded() {
        val viewModel = createViewModel()

        viewModel.toggleCategory("business")
        assertEquals("business", viewModel.uiState.value.expandedCategoryId)

        viewModel.toggleCategory("personal")
        assertEquals("personal", viewModel.uiState.value.expandedCategoryId)
    }

    @Test
    fun recentExpensesArePopulated() {
        val viewModel = createViewModel()
        val recentByCategory = viewModel.uiState.value.recentByCategory
        assertNotNull(recentByCategory["business"])
        assertTrue(recentByCategory["business"]!!.isNotEmpty())
    }

    @Test
    fun recentExpensesAreLimitedToThree() {
        val viewModel = createViewModel()
        val recentByCategory = viewModel.uiState.value.recentByCategory
        for ((_, expenses) in recentByCategory) {
            assertTrue(expenses.size <= 3)
        }
    }

    @Test
    fun categoryWithNoExpensesHasZeroTotal() {
        val viewModel = createViewModel()
        val medical = viewModel.uiState.value.categories.first { it.id == "medical" }
        assertEquals(0.0, medical.total)
        assertEquals(0, medical.count)
    }
}
