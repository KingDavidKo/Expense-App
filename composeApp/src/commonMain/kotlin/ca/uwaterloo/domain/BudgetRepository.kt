package ca.uwaterloo.domain

interface BudgetRepository {
    // used suspend fun instead of budget fun 
    suspend fun getBudgets(): List<Budget>
    suspend fun saveBudget(budget: Budget)
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudget(budget: Budget)
    fun getAvailablePeriods(): List<BudgetPeriodOption>
    fun getAvailableCategories(): List<BudgetCategoryOption>
} // functions for extracting current budget and setting budget plans
