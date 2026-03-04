package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertTrue

class BudgetPlannerViewModelTest {
    @Test
    fun initialStateHasBudgets() {
        val viewModel = BudgetPlannerViewModel(Model())
        assertTrue(viewModel.uiState.value.budgets.isNotEmpty())
    }
}
