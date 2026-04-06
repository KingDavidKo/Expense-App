package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockImageStorage
import ca.uwaterloo.domain.Expense
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExpenseDetailViewModelTest {
// aggregation of tests for all expense files
    private fun createViewModel() = ExpenseDetailViewModel(
        model = ca.uwaterloo.createTestModel(),
        imageStorage = MockImageStorage()
    )

    private val sampleExpense = Expense(
        id = "test-1",
        date = "2026-01-15",
        merchant = "Test Store",
        amount = 42.00,
        taxCategory = "business",
        craTaxLineNumber = "8521",
        budgetCategory = "Business Expenses",
        description = "Test purchase"
    )

    @Test
    fun initialStateHasNoExpense() {
        val viewModel = createViewModel()
        assertNull(viewModel.uiState.value.expense)
    }

    @Test
    fun initialStateIsNotEditing() {
        val viewModel = createViewModel()
        assertFalse(viewModel.uiState.value.isEditing)
    }

    @Test
    fun selectExpenseSetsExpenseInState() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        assertEquals(sampleExpense, viewModel.uiState.value.expense)
    }

    @Test
    fun selectExpenseClearsEditingState() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        assertFalse(viewModel.uiState.value.isEditing)
        assertNull(viewModel.uiState.value.editingExpense)
    }

    @Test
    fun startEditingSetsIsEditingFlag() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()
        assertTrue(viewModel.uiState.value.isEditing)
    }

    @Test
    fun startEditingCopiesExpenseToEditingExpense() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()
        assertEquals(sampleExpense, viewModel.uiState.value.editingExpense)
    }

    @Test
    fun cancelEditingClearsEditingState() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()
        viewModel.cancelEditing()
        assertFalse(viewModel.uiState.value.isEditing)
        assertNull(viewModel.uiState.value.editingExpense)
    }

    @Test
    fun cancelEditingDoesNotModifyOriginalExpense() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()

        // make modification
        val modified = sampleExpense.copy(amount = 999.0)
        viewModel.updateEditingExpense(modified)

        viewModel.cancelEditing()
        // check unchanged
        assertEquals(42.00, viewModel.uiState.value.expense?.amount)
    }

    @Test
    fun updateEditingExpenseModifiesEditingCopy() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()

        val modified = sampleExpense.copy(merchant = "Updated Store", amount = 100.0)
        viewModel.updateEditingExpense(modified)

        assertEquals("Updated Store", viewModel.uiState.value.editingExpense?.merchant)
        assertEquals(100.0, viewModel.uiState.value.editingExpense?.amount)
    }

    @Test
    fun saveEditsUpdatesExpenseAndExitsEditMode() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)
        viewModel.startEditing()

        val edited = sampleExpense.copy(merchant = "Saved Store", amount = 75.0)
        viewModel.updateEditingExpense(edited)
        viewModel.saveEdits()

        // editing off
        assertFalse(viewModel.uiState.value.isEditing)
        assertNull(viewModel.uiState.value.editingExpense)

        assertEquals("Saved Store", viewModel.uiState.value.expense?.merchant)
        assertEquals(75.0, viewModel.uiState.value.expense?.amount)
    }

    @Test
    fun deleteExpenseCallsOnDeletedCallback() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)

        var deleteCalled = false
        viewModel.deleteExpense { deleteCalled = true }
        assertTrue(deleteCalled)
    }

    @Test
    fun deleteExpenseWithNoSelectedExpenseDoesNotCallCallback() {
        val viewModel = createViewModel()
        var deleteCalled = false
        viewModel.deleteExpense { deleteCalled = true }
        assertFalse(deleteCalled)
    }

    @Test
    fun taxCategoriesArePopulated() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.taxCategories.isNotEmpty())
    }

    @Test
    fun budgetCategoriesArePopulated() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.budgetCategories.isNotEmpty())
    }

    @Test
    fun selectingNewExpenseReplacesExisting() {
        val viewModel = createViewModel()
        viewModel.selectExpense(sampleExpense)

        val otherExpense = sampleExpense.copy(id = "test-2", merchant = "Other Store")
        viewModel.selectExpense(otherExpense)

        assertEquals("Other Store", viewModel.uiState.value.expense?.merchant)
    }
}
