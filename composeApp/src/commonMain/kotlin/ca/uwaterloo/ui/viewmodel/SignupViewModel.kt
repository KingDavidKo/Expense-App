package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SignupUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val accountCreated: Boolean = false
)

class SignupViewModel(
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState: StateFlow<SignupUiState> = _uiState.asStateFlow()

    fun updateName(value: String) {
        _uiState.value = _uiState.value.copy(name = value)
    }

    fun updateEmail(value: String) {
        _uiState.value = _uiState.value.copy(email = value)
    }

    fun updatePassword(value: String) {
        _uiState.value = _uiState.value.copy(password = value)
    }

    fun updateConfirmPassword(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value)
    }

    fun signUp(onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        when {
            state.name.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Full name is required", successMessage = null)
                return
            }
            state.email.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Email is required", successMessage = null)
                return
            }
            state.password.length < 6 -> {
                _uiState.value = state.copy(errorMessage = "Password must be at least 6 characters", successMessage = null)
                return
            }
            state.password != state.confirmPassword -> {
                _uiState.value = state.copy(errorMessage = "Passwords do not match", successMessage = null)
                return
            }
        }

        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )

                val success = model.signUp(
                    email = _uiState.value.email,
                    password = _uiState.value.password
                )
                if (success) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Account created successfully! Please sign in.",
                        accountCreated = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Could not create account"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Sign up failed"
                )
            }
        }
    }
}
