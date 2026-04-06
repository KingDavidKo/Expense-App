package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ResetStep {
    EMAIL,
    VERIFY,
    NEW_PASSWORD
}

data class ResetPasswordUiState(
    val email: String = "",
    val otpCode: String = "",
    val newPassword: String = "",
    val step: ResetStep = ResetStep.EMAIL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSuccess: Boolean = false
)

class ResetPasswordViewModel(
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun updateEmail(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun updateOtpCode(value: String) {
        _uiState.update { it.copy(otpCode = value, errorMessage = null) }
    }

    fun updateNewPassword(value: String) {
        _uiState.update { it.copy(newPassword = value, errorMessage = null) }
    }

    fun resetToInitialStep() {
        _uiState.update {
            it.copy(
                step = ResetStep.EMAIL,
                isSuccess = false,
                errorMessage = null,
                otpCode = "",
                newPassword = ""
            )
        }
    }

    fun sendResetCode() {
        val state = _uiState.value
        if (state.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email is required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val success = model.resetPassword(state.email)
                if (success) {
                    _uiState.update { it.copy(isLoading = false, step = ResetStep.VERIFY) }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Could not send code") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Reset failed") }
            }
        }
    }

    fun verifyCode() {
        val state = _uiState.value
        if (state.otpCode.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter the verification code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val success = model.verifyResetCode(state.email, state.otpCode)
                if (success) {
                    _uiState.update { it.copy(isLoading = false, step = ResetStep.NEW_PASSWORD) }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Invalid or expired code") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Verification failed") }
            }
        }
    }

    fun updatePassword() {
        val state = _uiState.value
        if (state.newPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val success = model.updateUserPassword(state.newPassword)
                if (success) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Could not update password") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Update failed") }
            }
        }
    }
}