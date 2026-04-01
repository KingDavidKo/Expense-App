package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.BudgetPeriodOption
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// UI state
data class CreateBudgetUiState(
    val name: String = "",
    val limit: String = "",
    val selectedPeriod: BudgetPeriodOption? = null,
    val selectedCategories: List<BudgetCategoryOption> = emptyList(),
    val availableCategories: List<BudgetCategoryOption> = emptyList(),
    val availablePeriods: List<BudgetPeriodOption> = emptyList(),
    val isSaving: Boolean = false,
    val nameError: String? = null,
    val isFormValid: Boolean = false,
)

class CreateBudgetViewModel(private val model:Model) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateBudgetUiState())
    val uiState: StateFlow<CreateBudgetUiState> = _uiState.asStateFlow()

    init {
        val categories = model.getCategoryOptions()
        val periods = model.getPeriodOptions()

        _uiState.value = CreateBudgetUiState(
            availableCategories = categories,
            availablePeriods = periods,
            selectedPeriod = periods.find { it.id == "monthly" } ?: periods.firstOrNull()
        )
    }

    fun updateName(name: String) {
        val isTaken =  model.isBudgetNameTaken(name)
        val errorMessage = "This budget name is already taken"
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = if (isTaken) errorMessage else null
        )
        validateForm()
    }

    fun updateLimit(limit: String) {
        // only allow valid numeric input
        if (limit.isEmpty() || limit.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.value = _uiState.value.copy(limit = limit)
            validateForm()
        }
    }

    fun selectPeriod(period: BudgetPeriodOption) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period)
        validateForm()
    }

    fun toggleCategory(category: BudgetCategoryOption) {
        val current = _uiState.value.selectedCategories
        val updated = if (current.any { it.id == category.id }) {
            current.filterNot { it.id == category.id }
        } else {
            current + category
        }
        _uiState.value = _uiState.value.copy(selectedCategories = updated)
        validateForm()
    }

    fun resetState() {
        _uiState.value = CreateBudgetUiState(
            availableCategories = model.getCategoryOptions(),
            availablePeriods = model.getPeriodOptions(),
            selectedPeriod = model.getPeriodOptions().find { it.id == "monthly" }
        )
    }

    private fun validateForm() {
        val state = _uiState.value
        val isValid = state.name.isNotBlank() &&
                state.nameError == null &&
                state.limit.isNotBlank() &&
                state.limit.toDoubleOrNull() != null &&
                state.limit.toDoubleOrNull()!! > 0 &&
                state.selectedPeriod != null &&
                state.selectedCategories.isNotEmpty()

        _uiState.value = _uiState.value.copy(isFormValid = isValid)
    }

    fun saveBudget(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!_uiState.value.isFormValid) return

        _uiState.value = state.copy(isSaving = true)

        //  in a real app, this would save to a database
        model.addBudget(
            name = state.name,
            limit = state.limit.toDoubleOrNull() ?: 0.0,
            period = state.selectedPeriod?.label ?: "Monthly",
            categoryId = state.selectedCategories.joinToString(",") { it.id }
        )
        // for now, we just simulate success
        resetState()
        onSuccess()

        _uiState.value = _uiState.value.copy(isSaving = false)
    }
}
