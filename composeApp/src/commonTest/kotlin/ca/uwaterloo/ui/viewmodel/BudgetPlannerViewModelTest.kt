package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.assertDoubleEquals
import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BudgetPlannerViewModelTest {

    private fun createViewModel() = BudgetPlannerViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateHasBudgets() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.budgets.isNotEmpty())
    }

    @Test
    fun totalBudgetLimitMatchesMockData() {
        val viewModel = createViewModel()
        // 500 + 300 + 150 + 200 = 1150
        assertEquals(1150.0, viewModel.uiState.value.totalBudget)
    }

    @Test
    fun businessBudgetHasActualSpentCalculated() {
        val viewModel = createViewModel()
        val business = viewModel.uiState.value.budgets.first { it.name == "Business Expenses" }
        // Staples(89.99) + Amazon.ca(45.99) = 135.98
        assertDoubleEquals(135.98, business.spent)
    }

    @Test
    fun diningBudgetHasActualSpentCalculated() {
        val viewModel = createViewModel()
        val dining = viewModel.uiState.value.budgets.first { it.name == "Dining Out" }
        assertEquals(12.5, dining.spent)
    }

    @Test
    fun overallPercentageIsNonZero() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.overallPercentage > 0.0)
    }

    @Test
    fun overallPercentageMatchesSpentOverBudget() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        if (state.totalBudget > 0) {
            val expected = (state.totalSpent / state.totalBudget) * 100
            assertDoubleEquals(expected, state.overallPercentage)
        }
    }

    @Test
    fun ytdTotalExpensesMatchesAllExpenses() {
        val viewModel = createViewModel()
        // 12.50 + 89.99 + 65.00 + 123.45 + 45.99 = 336.93
        assertDoubleEquals(336.93, viewModel.uiState.value.ytdTotalExpenses)
    }

    @Test
    fun ytdBusinessExpensesMatchesFilteredExpenses() {
        val viewModel = createViewModel()
        // Staples(89.99) + Shell(65.00) + Amazon.ca(45.99) = 200.98
        assertDoubleEquals(200.98, viewModel.uiState.value.ytdBusinessExpenses)
    }

    @Test
    fun ytdAvgPerMonthIsTotalDividedBy12() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertDoubleEquals(state.ytdTotalExpenses / 12, state.ytdAvgPerMonth)
    }

    @Test
    fun availableCategoriesArePopulated() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.availableCategories.isNotEmpty())
        assertTrue(viewModel.uiState.value.availableCategories.any { it.id == "business" })
    }

    @Test
    fun deleteBudgetRemovesFromList() {
        val viewModel = createViewModel()
        val before = viewModel.uiState.value.budgets.size
        viewModel.deleteBudget(viewModel.uiState.value.budgets.first())
        assertEquals(before - 1, viewModel.uiState.value.budgets.size)
    }

    @Test
    fun updateBudgetModifiesLimit() {
        val viewModel = createViewModel()
        val original = viewModel.uiState.value.budgets.first { it.name == "Business Expenses" }
        viewModel.updateBudget(original.copy(limit = 9999.0))
        val result = viewModel.uiState.value.budgets.first { it.id == original.id }
        assertEquals(9999.0, result.limit)
    }
}
