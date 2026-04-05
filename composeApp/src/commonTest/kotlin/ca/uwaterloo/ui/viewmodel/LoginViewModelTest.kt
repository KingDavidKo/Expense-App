package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class LoginViewModelTest {

    private fun createViewModel() = LoginViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun updateFieldsAndClearResetsState() {
        val viewModel = createViewModel()
        viewModel.updateUsername("user@example.com")
        viewModel.updatePassword("password123")
        assertEquals("user@example.com", viewModel.uiState.value.username)
        assertEquals("password123", viewModel.uiState.value.password)

        viewModel.clear()
        assertEquals("", viewModel.uiState.value.username)
        assertEquals("", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.successMessage)
    }

    @Test
    fun initialStateIsEmpty() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertEquals("", state.username)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNull(state.successMessage)
    }

    @Test
    fun updateUsernameUpdatesState() {
        val viewModel = createViewModel()
        viewModel.updateUsername("hello@world.com")
        assertEquals("hello@world.com", viewModel.uiState.value.username)
    }

    @Test
    fun updatePasswordUpdatesState() {
        val viewModel = createViewModel()
        viewModel.updatePassword("secret")
        assertEquals("secret", viewModel.uiState.value.password)
    }

    @Test
    fun clearAfterErrorResetsErrorMessage() {
        val viewModel = createViewModel()
        viewModel.updateUsername("bad")
        viewModel.updatePassword("bad")
        viewModel.clear()
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("", viewModel.uiState.value.username)
    }

    @Test
    fun multipleUpdatesCumulateCorrectly() {
        val viewModel = createViewModel()
        viewModel.updateUsername("first")
        viewModel.updatePassword("pw1")
        viewModel.updateUsername("second")
        viewModel.updatePassword("pw2")
        assertEquals("second", viewModel.uiState.value.username)
        assertEquals("pw2", viewModel.uiState.value.password)
    }
}
