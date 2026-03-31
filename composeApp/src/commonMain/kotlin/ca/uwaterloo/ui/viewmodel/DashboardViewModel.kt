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

    private data class IndexedExpense(
        val expense: Expense,
        val index: Int
    )

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadExpenses()
    }

    private fun updateUiState() {
        val sortedExpenses = model.expenses
            .mapIndexed { index, expense -> IndexedExpense(expense, index) }
            .sortedWith(
                compareByDescending<IndexedExpense> {
                    parseDateToSortKey(it.expense.date) ?: Int.MIN_VALUE
                }.thenByDescending { it.index }
            )
            .map { it.expense }

        _uiState.value = _uiState.value.copy(
            expenses = sortedExpenses,
            totalExpenses = model.getTotalExpenses(),
            businessExpenses = model.getBusinessExpenses(),
            personalExpenses = model.getPersonalExpenses()
        )
    }

    private fun parseDateToSortKey(raw: String): Int? {
        val value = raw.trim()
        if (value.isBlank()) return null

        val dash = value.split("-")
        if (dash.size == 3) {
            val year = dash[0].toIntOrNull() ?: return null
            val month = dash[1].toIntOrNull() ?: return null
            val day = dash[2].toIntOrNull() ?: return null
            return toSortKey(year, month, day)
        }

        val slash = value.split("/")
        if (slash.size == 3) {
            val first = slash[0].toIntOrNull() ?: return null
            val second = slash[1].toIntOrNull() ?: return null
            val third = slash[2].toIntOrNull() ?: return null

            return if (slash[0].length == 4) {
                toSortKey(first, second, third)
            } else {
                toSortKey(third, first, second)
            }
        }

        return null
    }

    private fun toSortKey(year: Int, month: Int, day: Int): Int? {
        if (month !in 1..12 || day !in 1..31) return null
        return (year * 10_000) + (month * 100) + day
    }

    fun logout() {
        _uiState.value = _uiState.value.copy(shouldLogout = true)
    }

    fun onLogoutHandled() {
        _uiState.value = _uiState.value.copy(shouldLogout = false)
    }
}
