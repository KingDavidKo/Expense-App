package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertTrue

class ExportDataViewModelTest {
    @Test
    fun initialStateHasTaxLines() {
        val viewModel = ExportDataViewModel(Model())
        assertTrue(viewModel.uiState.value.taxLines.isNotEmpty())
    }
}
