package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertTrue

class DashboardViewModelTest {
    @Test
    fun initialStateHasExpenses() {
        val viewModel = DashboardViewModel(Model())
        assertTrue(viewModel.uiState.value.expenses.isNotEmpty())
    }
}
