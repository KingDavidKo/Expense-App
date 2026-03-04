package ca.uwaterloo.ui.viewmodel
import ca.uwaterloo.domain.Model
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// For UI
data class Budget(
    val id: String,
    val name: String,
    val limit: Double,
    val spent: Double,
    val period: String
)

data class BudgetPlannerUiState(
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val overallPercentage: Double = 0.0,
    val budgets: List<Budget> = emptyList(),
    val ytdTotalExpenses: Double = 0.0,
    val ytdBusinessExpenses: Double = 0.0,
    val ytdTaxSavings: Double = 0.0,
    val ytdAvgPerMonth: Double = 0.0
)

class BudgetPlannerViewModel(private val model: Model): ViewModel() {
    private val _uiState = MutableStateFlow(BudgetPlannerUiState())
    val uiState: StateFlow<BudgetPlannerUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadBudget()
    }

    private fun updateUiState() {
        // Hard-coded test data
        val budgets = model.budgets

        val totalLimit = model.getTotalBudgetLimit()
        val totalSpent = model.getTotalBudgetSpent()
        var percentage: Double = 0.0
        if (totalLimit > 0) {
            percentage = (totalSpent / totalLimit) * 100
        }

        _uiState.value = BudgetPlannerUiState(
            totalBudget = totalLimit,
            totalSpent = totalSpent,
            overallPercentage = percentage,
            budgets = budgets.map {
                    budget ->
                Budget(
                    id = budget.id,
                    name = budget.name,
                    limit = budget.limit,
                    spent = budget.spent,
                    period = budget.period
                )
            },
            ytdTotalExpenses = model.getTotalDeductible(),
            ytdBusinessExpenses = model.getTotalDeductible() * 0.7,
            ytdTaxSavings = model.getTotalDeductible() * 0.25,
            ytdAvgPerMonth = model.getTotalDeductible() / 12
        )

    }
}