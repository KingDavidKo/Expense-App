package ca.uwaterloo.domain

interface ExpenseRepository {
    fun getExpenses(): List<Expense>
}
