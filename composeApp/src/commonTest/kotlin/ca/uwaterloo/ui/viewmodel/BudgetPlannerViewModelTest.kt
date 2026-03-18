package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertTrue

class BudgetPlannerViewModelTest {
    @Test
    fun initialStateHasBudgets() {
        val viewModel = BudgetPlannerViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        assertTrue(viewModel.uiState.value.budgets.isNotEmpty())
    }
}
