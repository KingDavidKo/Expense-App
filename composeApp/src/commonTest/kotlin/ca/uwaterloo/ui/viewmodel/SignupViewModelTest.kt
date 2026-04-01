package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals

class SignupViewModelTest {
    @Test
    fun updateFunctionsMutateUiState() {
        val viewModel = SignupViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        viewModel.updateName("Jane Doe")
        viewModel.updateEmail("jane@example.com")
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("password123") // confirmation pw test #2
        assertEquals("Jane Doe", viewModel.uiState.value.name)
        assertEquals("jane@example.com", viewModel.uiState.value.email)
        assertEquals("password123", viewModel.uiState.value.password)
        assertEquals("password123", viewModel.uiState.value.confirmPassword)
    }

    @Test
    fun signUpWithBlankNameSetsValidationError() {
        val viewModel = SignupViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        viewModel.signUp()
        assertEquals("Full name is required", viewModel.uiState.value.errorMessage)
    }
}
