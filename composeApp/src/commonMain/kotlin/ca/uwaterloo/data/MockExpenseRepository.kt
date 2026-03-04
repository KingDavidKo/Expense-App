package ca.uwaterloo.data

import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.ExpenseRepository

class MockExpenseRepository : ExpenseRepository {
    override fun getExpenses(): List<Expense> = listOf(
        Expense("1", "2026-01-24", "Tim Hortons", 12.50, "Personal", "Coffee & Donuts"),
        Expense("2", "2026-01-23", "Staples", 89.99, "Business", "Office Supplies"),
        Expense("3", "2026-01-22", "Shell", 65.00, "Business", "Fuel"),
        Expense("4", "2026-01-21", "Steam", 123.45, "Personal", "Game"),
        Expense("5", "2026-01-20", "Amazon.ca", 45.99, "Business", "Tech Equipment")
    )
}
