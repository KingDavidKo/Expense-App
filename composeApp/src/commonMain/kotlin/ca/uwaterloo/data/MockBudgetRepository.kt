package ca.uwaterloo.data
import ca.uwaterloo.domain.Budget
import ca.uwaterloo.ui.viewmodel.BudgetCategoryOption
import ca.uwaterloo.ui.viewmodel.BudgetPeriodOption
import ca.uwaterloo.domain.BudgetRepository

class MockBudgetRepository : BudgetRepository {
    private val budgets = mutableListOf(
        Budget("business", "Business Expenses", 500.0, 200.99, "Monthly", "blue"),
        Budget("personal", "Personal Spending", 300.0, 135.95, "Monthly", "orange"),
        Budget("dining", "Dining Out", 150.0, 12.50, "Monthly", "green"),
        Budget("fuel", "Fuel & Transport", 200.0, 65.00, "Monthly", "purple")
    )

    override fun getBudgets(): List<Budget> = budgets

    override fun saveBudget(budget: Budget) {
        budgets.add(budget)
    }

    override fun getAvailableCategories(): List<BudgetCategoryOption> =
        listOf(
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

