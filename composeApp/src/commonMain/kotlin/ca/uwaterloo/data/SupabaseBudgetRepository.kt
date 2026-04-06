package ca.uwaterloo.data

import ca.uwaterloo.domain.Budget
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.BudgetPeriodOption
import ca.uwaterloo.domain.BudgetRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// checking budget authentication
class SupabaseBudgetRepository : BudgetRepository {
    private val client = SupabaseClient.client

    override suspend fun getBudgets(): List<Budget> = withContext(Dispatchers.Default) {
        client.from("budgets")
            .select()
            .decodeList<Budget>()
    }

    override suspend fun saveBudget(budget: Budget) {
        withContext(Dispatchers.Default) {
            client.from("budgets").upsert(budget)
        } // fixed on Mar 5
    }

    override suspend fun updateBudget(budget: Budget) {
        withContext(Dispatchers.Default) {
            client.from("budgets").upsert(budget)
        }
    }

    override suspend fun deleteBudget(budget: Budget) {
        withContext(Dispatchers.Default) {
            client.from("budgets").delete {
                filter {
                    eq("id", budget.id)
                }
            }
        }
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
