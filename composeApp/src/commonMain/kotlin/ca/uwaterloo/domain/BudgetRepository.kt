package ca.uwaterloo.domain

interface BudgetRepository {
    fun getBudgets(): List<Budget>
    fun saveBudget(budget: Budget)
    fun getAvailablePeriods(): List<BudgetPeriodOption>
    fun getAvailableCategories(): List<BudgetCategoryOption>
} // functions for extracting current budget and setting budget plans
