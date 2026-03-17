package ca.uwaterloo.data

import ca.uwaterloo.data.dao.BudgetDao
import ca.uwaterloo.data.entity.toDomain
import ca.uwaterloo.data.entity.toEntity
import ca.uwaterloo.domain.Budget
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.BudgetPeriodOption
import ca.uwaterloo.domain.BudgetRepository

class RoomBudgetRepository(private val budgetDao: BudgetDao) : BudgetRepository {
    override suspend fun getBudgets(): List<Budget> {
        return budgetDao.getAllBudgets().map { it.toDomain() }
    }

    override suspend fun saveBudget(budget: Budget) {
        budgetDao.insertBudget(budget.toEntity())
    }

    override suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }
    override suspend fun deleteBudget(budget: Budget) {
        budgetDao.deleteBudget(budget.toEntity())
    }
// we create our budget based on the categories on category page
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
