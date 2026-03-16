package ca.uwaterloo.data

import ca.uwaterloo.data.dao.ExpenseDao
import ca.uwaterloo.data.entity.toDomain
import ca.uwaterloo.data.entity.toEntity
import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.ExpenseRepository

class RoomExpenseRepository(private val expenseDao: ExpenseDao) : ExpenseRepository {
    override suspend fun getExpenses(): List<Expense> {
        return expenseDao.getAllExpenses().map { it.toDomain() }
    }
    override suspend fun saveExpense(expense: Expense) {
        expenseDao.insertExpense(expense.toEntity())
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense.toEntity())
    }
}
