package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Expense Data Class
data class Expense(
    val id: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    val category: String,
    val description: String
)

// UI State for Dashboard
data class DashboardUiState(
    val expenses: List<Expense> = emptyList(),
    val totalExpenses: Double = 0.0,
    val businessExpenses: Double = 0.0,
    val personalExpenses: Double = 0.0
)

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        // Hard-coded test data
        val mockExpenses = listOf(
            Expense("1", "2026-01-24", "Tim Hortons", 12.50, "Personal", "Coffee & Donuts"),
            Expense("2", "2026-01-23", "Staples", 89.99, "Business", "Office Supplies"),
            Expense("3", "2026-01-22", "Shell", 65.00, "Business", "Fuel"),
            Expense("4", "2026-01-21", "Steam", 123.45, "Personal", "Game"),
            Expense("5", "2026-01-20", "Amazon.ca", 45.99, "Business", "Tech Equipment")
        )

        val total = mockExpenses.sumOf { it.amount }
        val business = mockExpenses.filter { it.category == "Business" }.sumOf { it.amount }
        val personal = mockExpenses.filter { it.category == "Personal" }.sumOf { it.amount }

        _uiState.value = DashboardUiState(
            expenses = mockExpenses,
            totalExpenses = total,
            businessExpenses = business,
            personalExpenses = personal
        )
    }
}
