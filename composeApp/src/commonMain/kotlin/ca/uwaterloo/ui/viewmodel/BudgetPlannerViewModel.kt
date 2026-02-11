package ca.uwaterloo.ui.viewmodel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// budget data class
data class Budget(
    val id: String,
    val name: String,
    val limit: Double,
    val spent: Double,
    val period: String,
    val color: String
)

// ui state for budget planner
data class BudgetPlannerUiState(
    val budgets: List<Budget> = emptyList(),
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val overallPercentage: Double = 0.0,
    val ytdTotalExpenses: Double = 0.0,
    val ytdBusinessExpenses: Double = 0.0,
    val ytdTaxSavings: Double = 0.0,
    val ytdAvgPerMonth: Double = 0.0
)

class BudgetPlannerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetPlannerUiState())
    val uiState: StateFlow<BudgetPlannerUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        // Hard-coded test data
        val mockBudgets = listOf(
            Budget("business", "Business Expenses", 500.0, 200.99, "Monthly", "blue"),
            Budget("personal", "Personal Spending", 300.0, 135.95, "Monthly", "orange"),
            Budget("dining", "Dining Out", 150.0, 12.50, "Monthly", "green"),
            Budget("fuel", "Fuel & Transport", 200.0, 65.00, "Monthly", "purple")
        )

        val total = mockBudgets.sumOf { it.limit }
        val spent = mockBudgets.sumOf { it.spent }
        val percentage = (spent / total) * 100

        _uiState.value = BudgetPlannerUiState(
            budgets = mockBudgets,
            totalBudget = total,
            totalSpent = spent,
            overallPercentage = percentage,
            ytdTotalExpenses = 336.94,
            ytdBusinessExpenses = 200.99,
            ytdTaxSavings = 50.25,
            ytdAvgPerMonth = 336.94
        )
    }
}