package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// budget category option for selection
data class BudgetCategoryOption(
    val id: String,
    val name: String,
    val color: String,
    val icon: String
)

// budget period option
data class BudgetPeriodOption(
    val id: String,
    val label: String
)

// UI state
data class CreateBudgetUiState(
    val name: String = "",
    val limit: String = "",
    val selectedPeriod: BudgetPeriodOption? = null,
    val selectedCategory: BudgetCategoryOption? = null,
    val availableCategories: List<BudgetCategoryOption> = emptyList(),
    val availablePeriods: List<BudgetPeriodOption> = emptyList(),
    val isFormValid: Boolean = false,
    val isSaving: Boolean = false
)

class CreateBudgetViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CreateBudgetUiState())
    val uiState: StateFlow<CreateBudgetUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        val mockCategories = listOf(
            BudgetCategoryOption("business", "Business Expenses", "blue", "briefcase"),
            BudgetCategoryOption("personal", "Personal Spending", "orange", "wallet"),
            BudgetCategoryOption("dining", "Dining Out", "green", "restaurant"),
            BudgetCategoryOption("fuel", "Fuel & Transport", "purple", "car"),
            BudgetCategoryOption("groceries", "Groceries", "teal", "cart"),
            BudgetCategoryOption("entertainment", "Entertainment", "pink", "movie"),
            BudgetCategoryOption("utilities", "Utilities", "gray", "bolt"),
            BudgetCategoryOption("healthcare", "Healthcare", "red", "medical")
        )

        val mockPeriods = listOf(
            BudgetPeriodOption("weekly", "Weekly"),
            BudgetPeriodOption("monthly", "Monthly"),
            BudgetPeriodOption("yearly", "Yearly")
        )

        _uiState.value = CreateBudgetUiState(
            availableCategories = mockCategories,
            availablePeriods = mockPeriods,
            selectedPeriod = mockPeriods[1]
        )
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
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

    fun selectCategory(category: BudgetCategoryOption) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        validateForm()
    }

    private fun validateForm() {
        val state = _uiState.value
        val isValid = state.name.isNotBlank() &&
                state.limit.isNotBlank() &&
                state.limit.toDoubleOrNull() != null &&
                state.limit.toDoubleOrNull()!! > 0 &&
                state.selectedPeriod != null &&
                state.selectedCategory != null

        _uiState.value = _uiState.value.copy(isFormValid = isValid)
    }

    fun saveBudget(onSuccess: () -> Unit) {
        if (!_uiState.value.isFormValid) return

        _uiState.value = _uiState.value.copy(isSaving = true)

        //  in a real app, this would save to a datbase

        // for now, we just simulate success
        onSuccess()

        _uiState.value = _uiState.value.copy(isSaving = false)
    }
}
