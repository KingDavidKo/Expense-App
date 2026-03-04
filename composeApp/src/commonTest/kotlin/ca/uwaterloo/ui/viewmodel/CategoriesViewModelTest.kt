package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertTrue

class CategoriesViewModelTest {
    @Test
    fun initialStateHasCategories() {
        val viewModel = CategoriesViewModel(Model())
        assertTrue(viewModel.uiState.value.categories.isNotEmpty())
    }
}
