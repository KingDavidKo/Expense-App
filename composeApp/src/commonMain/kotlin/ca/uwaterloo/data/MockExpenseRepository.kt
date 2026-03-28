package ca.uwaterloo.data

import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.ExpenseRepository

class MockExpenseRepository : ExpenseRepository {
    private val expenses = mutableListOf(
        Expense("1", "2026-01-24", "Tim Hortons", 12.50, "personal", "00000", "Dining Out", "Coffee & Donuts"),
        Expense("2", "2026-01-23", "Staples", 89.99, "business", "9270", "Business Expenses", "Office Supplies"),
        Expense("3", "2026-01-22", "Shell", 65.00, "business", "8521", "Fuel & Transport", "Fuel"),
        Expense("4", "2026-01-21", "Steam", 123.45, "personal", "00000", "Entertainment", "Game"),
        Expense("5", "2026-01-20", "Amazon.ca", 45.99, "business", "9270", "Business Expenses", "Tech Equipment")
    )

    override suspend fun getExpenses(): List<Expense> = expenses

    override suspend fun saveExpense(expense: Expense) {
        expenses.add(expense)
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenses.removeAll { it.id == expense.id }
    }
}
