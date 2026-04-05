package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateBudgetViewModelTest {

    private fun createViewModel() = CreateBudgetViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateHasAvailableCategories() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.availableCategories.isNotEmpty())
    }

    @Test
    fun initialStateHasThreePeriods() {
        val viewModel = createViewModel()
        assertEquals(3, viewModel.uiState.value.availablePeriods.size)
    }

    @Test
    fun initialStateDefaultsToMonthlyPeriod() {
        val viewModel = createViewModel()
        assertEquals("monthly", viewModel.uiState.value.selectedPeriod?.id)
    }

    @Test
    fun updateNameSetsNameInState() {
        val viewModel = createViewModel()
        viewModel.updateName("Groceries")
        assertEquals("Groceries", viewModel.uiState.value.name)
    }

    @Test
    fun duplicateNameSetsError() {
        val viewModel = createViewModel()
        viewModel.updateName("Business Expenses")
        assertNotNull(viewModel.uiState.value.nameError)
    }

    @Test
    fun duplicateNameCheckIsCaseInsensitive() {
        val viewModel = createViewModel()
        viewModel.updateName("business expenses")
        assertNotNull(viewModel.uiState.value.nameError)
    }

    @Test
    fun uniqueNameHasNoError() {
        val viewModel = createViewModel()
        viewModel.updateName("Groceries")
        assertNull(viewModel.uiState.value.nameError)
    }

    @Test
    fun updateLimitAcceptsValidNumericInput() {
        val viewModel = createViewModel()
        viewModel.updateLimit("500.50")
        assertEquals("500.50", viewModel.uiState.value.limit)
    }

    @Test
    fun updateLimitRejectsThreeDecimalPlaces() {
        val viewModel = createViewModel()
        viewModel.updateLimit("100")
        viewModel.updateLimit("100.999")
        assertEquals("100", viewModel.uiState.value.limit)
    }

    @Test
    fun updateLimitAcceptsEmptyString() {
        val viewModel = createViewModel()
        viewModel.updateLimit("100")
        viewModel.updateLimit("")
        assertEquals("", viewModel.uiState.value.limit)
    }

    @Test
    fun selectPeriodUpdatesState() {
        val viewModel = createViewModel()
        val weekly = viewModel.uiState.value.availablePeriods.first { it.id == "weekly" }
        viewModel.selectPeriod(weekly)
        assertEquals("weekly", viewModel.uiState.value.selectedPeriod?.id)
    }

    @Test
    fun selectCategoryUpdatesState() {
        val viewModel = createViewModel()
        val category = viewModel.uiState.value.availableCategories.first()
        viewModel.selectCategory(category)
        assertEquals(category, viewModel.uiState.value.selectedCategory)
    }

    @Test
    fun formIsInvalidWithEmptyName() {
        val viewModel = createViewModel()
        viewModel.updateLimit("500")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun formIsInvalidWithEmptyLimit() {
        val viewModel = createViewModel()
        viewModel.updateName("Test Budget")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun formIsInvalidWithNoCategory() {
        val viewModel = createViewModel()
        viewModel.updateName("Test Budget")
        viewModel.updateLimit("500")
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun formIsInvalidWithDuplicateName() {
        val viewModel = createViewModel()
        viewModel.updateName("Business Expenses")
        viewModel.updateLimit("500")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun formIsValidWithAllFieldsFilled() {
        val viewModel = createViewModel()
        viewModel.updateName("New Budget")
        viewModel.updateLimit("500")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())
        assertTrue(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun formIsInvalidWithZeroLimit() {
        val viewModel = createViewModel()
        viewModel.updateName("Test Budget")
        viewModel.updateLimit("0")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())
        assertFalse(viewModel.uiState.value.isFormValid)
    }

    @Test
    fun saveBudgetCallsOnSuccessAndResetsState() {
        val viewModel = createViewModel()
        viewModel.updateName("New Budget")
        viewModel.updateLimit("200")
        viewModel.selectCategory(viewModel.uiState.value.availableCategories.first())

        var successCalled = false
        viewModel.saveBudget { successCalled = true }

        assertTrue(successCalled)
        assertEquals("", viewModel.uiState.value.name)
        assertEquals("", viewModel.uiState.value.limit)
    }

    @Test
    fun saveBudgetDoesNothingWhenFormInvalid() {
        val viewModel = createViewModel()
        var successCalled = false
        viewModel.saveBudget { successCalled = true }
        assertFalse(successCalled)
    }

    @Test
    fun resetStateClearsAllFields() {
        val viewModel = createViewModel()
        viewModel.updateName("Test")
        viewModel.updateLimit("100")
        viewModel.resetState()
        assertEquals("", viewModel.uiState.value.name)
        assertEquals("", viewModel.uiState.value.limit)
        assertNull(viewModel.uiState.value.selectedCategory)
    }
}
