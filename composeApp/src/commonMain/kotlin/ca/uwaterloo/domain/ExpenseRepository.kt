package ca.uwaterloo.domain

interface ExpenseRepository {
    fun getExpenses(): List<Expense>
    fun saveExpense(expense: Expense)
}
