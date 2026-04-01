package ca.uwaterloo.data

import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.ExpenseRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseExpenseRepository : ExpenseRepository {

    private val client = SupabaseClient.client

    override suspend fun getExpenses(): List<Expense> = withContext(Dispatchers.Default) {
        client.from("expenses")
            .select()
            .decodeList<Expense>()
    }

    override suspend fun saveExpense(expense: Expense) {
        withContext(Dispatchers.Default) {
            client.from("expenses").upsert(expense)
        }
    }

    override suspend fun deleteExpense(expense: Expense) {
        withContext(Dispatchers.Default) {
            client.from("expenses").delete {
                filter {
                    eq("id", expense.id)
                }
            }
        }
    }
}