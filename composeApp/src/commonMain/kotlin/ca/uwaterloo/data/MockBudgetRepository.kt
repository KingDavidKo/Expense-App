package ca.uwaterloo.data

import ca.uwaterloo.domain.Budget
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.BudgetPeriodOption
import ca.uwaterloo.domain.BudgetRepository

class MockBudgetRepository : BudgetRepository {
    private val budgets = mutableListOf(
        Budget("business", "Business Expenses", 500.0, 200.99, "Monthly", "business"),
        Budget("personal", "Personal Spending", 300.0, 135.95, "Monthly", "personal"),
        Budget("dining", "Dining Out", 150.0, 12.50, "Monthly", "dining"),
        Budget("fuel", "Fuel & Transport", 200.0, 65.00, "Monthly", "fuel")
    )

    override suspend fun getBudgets(): List<Budget> = budgets

    override suspend fun saveBudget(budget: Budget) {
        budgets.add(budget)
    }

    override suspend fun updateBudget(budget: Budget) {
        val index = budgets.indexOfFirst { it.id == budget.id } // gotta check first before updating
        if (index >= 0) {
            budgets[index] = budget
        }
    }

    override suspend fun deleteBudget(budget: Budget) {
        budgets.removeAll { it.id == budget.id }
    }

    override fun getAvailableCategories(): List<BudgetCategoryOption> = listOf(
        BudgetCategoryOption("business", "Business Expenses", "blue", "briefcase"),
        BudgetCategoryOption("personal", "Personal Spending", "orange", "wallet"),
        BudgetCategoryOption("dining", "Dining Out", "green", "restaurant"),
        BudgetCategoryOption("fuel", "Fuel & Transport", "purple", "car"),
        BudgetCategoryOption("groceries", "Groceries", "teal", "cart"),
        BudgetCategoryOption("entertainment", "Entertainment", "pink", "movie"),
        BudgetCategoryOption("utilities", "Utilities", "gray", "bolt"),
        BudgetCategoryOption("healthcare", "Healthcare", "red", "medical")
    )

    override fun getAvailablePeriods(): List<BudgetPeriodOption> = listOf(
        BudgetPeriodOption("weekly", "Weekly"),
        BudgetPeriodOption("monthly", "Monthly"),
        BudgetPeriodOption("yearly", "Yearly")
    )
}
