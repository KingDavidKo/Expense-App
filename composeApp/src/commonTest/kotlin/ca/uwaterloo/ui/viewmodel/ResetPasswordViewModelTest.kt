package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals

class ResetPasswordViewModelTest {
    @Test
    fun updateEmailUpdatesState() {
        val viewModel = ResetPasswordViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        viewModel.updateEmail("reset@example.com") // update email tests
        assertEquals("reset@example.com", viewModel.uiState.value.email)
    }

    @Test
    fun sendResetLinkWithBlankEmailSetsValidationError() {
        val viewModel = ResetPasswordViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        viewModel.sendResetLink()
        assertEquals("Email is required", viewModel.uiState.value.errorMessage)
    }
}
