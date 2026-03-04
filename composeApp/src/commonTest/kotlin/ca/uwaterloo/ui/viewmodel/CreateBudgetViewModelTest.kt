package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertTrue

class CreateBudgetViewModelTest {
    @Test
    fun initialStateHasAvailableCategories() {
        val viewModel = CreateBudgetViewModel(Model())
        assertTrue(viewModel.uiState.value.availableCategories.isNotEmpty())
    }
}
