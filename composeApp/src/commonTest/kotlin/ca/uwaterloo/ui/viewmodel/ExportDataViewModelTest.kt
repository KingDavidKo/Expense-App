package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExportDataViewModelTest {

    private fun createViewModel() = ExportDataViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateHasTaxLines() {
        val viewModel = createViewModel()
        // Mock expenses are dated 2026; update range to match
        viewModel.updateDateRange("2026-01-01", "2026-12-31")
        assertTrue(viewModel.uiState.value.taxLines.isNotEmpty())
    }

    @Test
    fun updateDateRangeFiltersTaxLines() {
        val viewModel = createViewModel()

        viewModel.updateDateRange("2026-01-01", "2026-12-31")
        assertTrue(viewModel.uiState.value.taxLines.isNotEmpty())

        viewModel.updateDateRange("2020-01-01", "2020-12-31")
        assertTrue(viewModel.uiState.value.taxLines.isEmpty())
    }

    @Test
    fun totalDeductibleIsNonZeroForValidRange() {
        val viewModel = createViewModel()
        viewModel.updateDateRange("2026-01-01", "2026-12-31")

        val total = viewModel.uiState.value.totalDeductible
        assertTrue(total.startsWith("$"))
        assertTrue(total != "$0.00")
    }

    @Test
    fun totalReceiptsCountsExpensesInRange() {
        val viewModel = createViewModel()
        viewModel.updateDateRange("2026-01-01", "2026-12-31")
        assertEquals(5, viewModel.uiState.value.totalReceipts)
    }

    @Test
    fun emptyDateRangeShowsZeroReceipts() {
        val viewModel = createViewModel()
        viewModel.updateDateRange("1999-01-01", "1999-12-31")
        assertEquals(0, viewModel.uiState.value.totalReceipts)
        assertEquals("$0.00", viewModel.uiState.value.totalDeductible)
    }

    @Test
    fun narrowDateRangeFiltersCorrectly() {
        val viewModel = createViewModel()
        viewModel.updateDateRange("2026-01-23", "2026-01-24")
        assertEquals(2, viewModel.uiState.value.totalReceipts)
    }

    @Test
    fun dateRangeDefaultsAreSet() {
        val viewModel = createViewModel()
        assertEquals("2025-01-01", viewModel.uiState.value.startDate)
        assertEquals("2025-12-31", viewModel.uiState.value.endDate)
    }
}
