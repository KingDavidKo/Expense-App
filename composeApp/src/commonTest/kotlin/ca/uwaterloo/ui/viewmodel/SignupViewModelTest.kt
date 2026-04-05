package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SignupViewModelTest {

    private fun createViewModel() = SignupViewModel(ca.uwaterloo.createTestModel())

    @Test
    fun initialStateIsEmpty() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertEquals("", state.name)
        assertEquals("", state.email)
        assertEquals("", state.password)
        assertEquals("", state.confirmPassword)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.accountCreated)
    }

    @Test
    fun updateFunctionsMutateUiState() {
        val viewModel = createViewModel()
        viewModel.updateName("Jane Doe")
        viewModel.updateEmail("jane@example.com")
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("password123")
        assertEquals("Jane Doe", viewModel.uiState.value.name)
        assertEquals("jane@example.com", viewModel.uiState.value.email)
        assertEquals("password123", viewModel.uiState.value.password)
        assertEquals("password123", viewModel.uiState.value.confirmPassword)
    }

    @Test
    fun signUpWithBlankNameSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.signUp()
        assertEquals("Full name is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun signUpWithBlankEmailSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.updateName("Jane Doe")
        viewModel.signUp()
        assertEquals("Email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun signUpWithShortPasswordSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.updateName("Jane Doe")
        viewModel.updateEmail("jane@example.com")
        viewModel.updatePassword("12345") // less than 6 chars
        viewModel.updateConfirmPassword("12345")
        viewModel.signUp()
        assertEquals("Password must be at least 6 characters", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun signUpWithMismatchedPasswordsSetsValidationError() {
        val viewModel = createViewModel()
        viewModel.updateName("Jane Doe")
        viewModel.updateEmail("jane@example.com")
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("different456")
        viewModel.signUp()
        assertEquals("Passwords do not match", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun validationErrorsAreShownInPriorityOrder() {
        val viewModel = createViewModel()
        viewModel.signUp()
        assertEquals("Full name is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun sixCharacterPasswordPassesLengthValidation() {
        val viewModel = createViewModel()
        viewModel.updateName("Jane")
        viewModel.updateEmail("jane@example.com")
        viewModel.updatePassword("123456") // exactly 6 chars
        viewModel.updateConfirmPassword("123456")

        viewModel.signUp()

        val error = viewModel.uiState.value.errorMessage
        assertTrue(error != "Password must be at least 6 characters",
            "Expected no password length error but got: $error"
        )
    }
}
