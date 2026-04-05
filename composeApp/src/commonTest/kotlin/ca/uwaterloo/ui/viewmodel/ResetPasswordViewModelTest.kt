package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ResetPasswordViewModelTest {

    private fun createViewModel() = ResetPasswordViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateIsEmpty() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertEquals("", state.email)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNull(state.successMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun updateEmailUpdatesState() {
        val viewModel = createViewModel()
        viewModel.updateEmail("reset@example.com")
        assertEquals("reset@example.com", viewModel.uiState.value.email)
    }

    @Test
    fun sendResetLinkWithBlankEmailSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.sendResetLink()
        assertEquals("Email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun sendResetLinkWithWhitespaceOnlyEmailSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.updateEmail("   ")
        viewModel.sendResetLink()
        assertEquals("Email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun multipleEmailUpdatesKeepsLatestValue() {
        val viewModel = createViewModel()
        viewModel.updateEmail("first@example.com")
        viewModel.updateEmail("second@example.com")
        assertEquals("second@example.com", viewModel.uiState.value.email)
    }
}
