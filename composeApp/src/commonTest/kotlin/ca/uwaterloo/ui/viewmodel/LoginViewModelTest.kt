package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals

class LoginViewModelTest {
    @Test
    fun updateFieldsAndClearResetsState() {
        val viewModel = LoginViewModel(ca.uwaterloo.createTestModel())
        viewModel.updateUsername("user@example.com")
        viewModel.updatePassword("password123") // test credentials
        assertEquals("user@example.com", viewModel.uiState.value.username)
        assertEquals("password123", viewModel.uiState.value.password)
        viewModel.clear()
        assertEquals("", viewModel.uiState.value.username)
        assertEquals("", viewModel.uiState.value.password)
        assertEquals(null, viewModel.uiState.value.errorMessage)
        assertEquals(null, viewModel.uiState.value.successMessage)
    }
}
