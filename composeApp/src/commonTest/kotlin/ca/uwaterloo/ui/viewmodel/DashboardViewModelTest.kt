package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertTrue

class DashboardViewModelTest {
    @Test
    fun initialStateHasExpenses() {
        val viewModel = DashboardViewModel(ca.uwaterloo.createTestModel())
        assertTrue(viewModel.uiState.value.expenses.isNotEmpty())
    }
}
