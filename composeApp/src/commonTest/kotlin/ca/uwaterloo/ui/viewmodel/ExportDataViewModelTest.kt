package ca.uwaterloo.ui.viewmodel

import kotlin.test.Test
import kotlin.test.assertTrue

class ExportDataViewModelTest {
    @Test
    fun initialStateHasTaxLines() {
        val viewModel = ExportDataViewModel(ca.uwaterloo.createTestModel())
        // Mock expenses are dated 2026; update range to match
        viewModel.updateDateRange("2026-01-01", "2026-12-31")
        assertTrue(viewModel.uiState.value.taxLines.isNotEmpty())
    }
}
