package ca.uwaterloo.domain

interface ExpenseRepository {
    suspend fun getExpenses(): List<Expense>
    suspend fun saveExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)

}
