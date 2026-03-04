package ca.uwaterloo.domain
import ca.uwaterloo.ui.viewmodel.BudgetCategoryOption
import ca.uwaterloo.ui.viewmodel.BudgetPeriodOption

interface BudgetRepository {
    fun getBudgets(): List<Budget>
    fun saveBudget(budget: Budget)
    fun getAvailablePeriods() : List<BudgetPeriodOption>
    fun getAvailableCategories(): List<BudgetCategoryOption>
}