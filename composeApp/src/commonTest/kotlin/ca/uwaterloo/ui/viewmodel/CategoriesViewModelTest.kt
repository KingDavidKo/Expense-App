package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertTrue

class CategoriesViewModelTest {
    @Test
    fun initialStateHasCategories() {
        val viewModel = CategoriesViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        assertTrue(viewModel.uiState.value.categories.isNotEmpty())
    }
}
