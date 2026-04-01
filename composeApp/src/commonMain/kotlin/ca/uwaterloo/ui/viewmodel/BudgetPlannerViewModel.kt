package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.Budget
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BudgetPlannerUiState(
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val overallPercentage: Double = 0.0,
    val budgets: List<Budget> = emptyList(),
    val availableCategories: List<BudgetCategoryOption> = emptyList(),
    val ytdTotalExpenses: Double = 0.0,
    val ytdBusinessExpenses: Double = 0.0,
    val ytdTaxSavings: Double = 0.0,
    val ytdAvgPerMonth: Double = 0.0
)

class BudgetPlannerViewModel(private val model: Model) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetPlannerUiState())
    val uiState: StateFlow<BudgetPlannerUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadBudget()
        model.loadExpenses()
    }

    private fun updateUiState() {
        val totalLimit = model.getTotalBudgetLimit()
        val totalSpent = model.getTotalBudgetSpent()
        val percentage = if (totalLimit > 0) (totalSpent / totalLimit) * 100 else 0.0

        _uiState.value = BudgetPlannerUiState(
            totalBudget = totalLimit,
            totalSpent = totalSpent,
            overallPercentage = percentage,
            budgets = model.getBudgetsWithActualSpent(),
            availableCategories = model.getCategoryOptions(),
            ytdTotalExpenses = model.getTotalExpenses(),
            ytdBusinessExpenses = model.getBusinessExpenses(),
            ytdTaxSavings = 0.0, // TODO: implement when tax calculation is available
            ytdAvgPerMonth = model.getTotalExpenses() / 12
        )
    }

    fun deleteBudget(budget: Budget) {
        model.deleteBudget(budget)
    }

    fun updateBudget(budget: Budget) {
        model.updateBudget(budget)
    }
}
