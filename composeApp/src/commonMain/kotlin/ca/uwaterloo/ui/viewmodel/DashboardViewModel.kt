package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// UI State for Dashboard
data class DashboardUiState(
    val expenses: List<Expense> = emptyList(),
    val totalExpenses: Double = 0.0,
    val businessExpenses: Double = 0.0,
    val personalExpenses: Double = 0.0,
    val shouldLogout: Boolean = false
)

class DashboardViewModel(
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadExpenses()
    }

    private fun updateUiState() {
        _uiState.value = _uiState.value.copy(
            expenses = model.expenses,
            totalExpenses = model.getTotalExpenses(),
            businessExpenses = model.getBusinessExpenses(),
            personalExpenses = model.getPersonalExpenses()
        )
    }

    fun logout() {
        _uiState.value = _uiState.value.copy(shouldLogout = true)
    } // logout features
    fun onLogoutHandled() {
        _uiState.value = _uiState.value.copy(shouldLogout = false)
    }
}
