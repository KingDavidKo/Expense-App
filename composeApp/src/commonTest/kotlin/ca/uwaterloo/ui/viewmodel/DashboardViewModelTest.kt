package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.assertDoubleEquals
import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DashboardViewModelTest {

    private fun createViewModel() = DashboardViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateHasExpenses() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.expenses.isNotEmpty())
    }

    @Test
    fun expensesAreSortedByDateDescending() {
        val viewModel = createViewModel()
        val expenses = viewModel.uiState.value.expenses
        assertEquals("2026-01-24", expenses.first().date)
        assertEquals("2026-01-20", expenses.last().date)
    }

    @Test
    fun totalExpensesMatchesSumOfAllExpenses() {
        val viewModel = createViewModel()
        // 12.50 + 89.99 + 65.00 + 123.45 + 45.99 = 336.93
        assertDoubleEquals(336.93, viewModel.uiState.value.totalExpenses)
    }

    @Test
    fun logoutSetsShouldLogoutFlag() {
        val viewModel = createViewModel()
        assertFalse(viewModel.uiState.value.shouldLogout)

        viewModel.logout()
        assertTrue(viewModel.uiState.value.shouldLogout)
    }

    @Test
    fun onLogoutHandledClearsShouldLogoutFlag() {
        val viewModel = createViewModel()
        viewModel.logout()
        assertTrue(viewModel.uiState.value.shouldLogout)

        viewModel.onLogoutHandled()
        assertFalse(viewModel.uiState.value.shouldLogout)
    }

    @Test
    fun allFiveMockExpensesArePresent() {
        val viewModel = createViewModel()
        val merchants = viewModel.uiState.value.expenses.map { it.merchant }
        assertTrue("Tim Hortons" in merchants)
        assertTrue("Staples" in merchants)
        assertTrue("Shell" in merchants)
        assertTrue("Steam" in merchants)
        assertTrue("Amazon.ca" in merchants)
    }
}
