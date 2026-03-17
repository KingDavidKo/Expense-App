package ca.uwaterloo.data.dao

import ca.uwaterloo.data.entity.ExpenseEntity
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseDaoTest : BaseDaoTest() {

    @Test
    fun testInsertAndReplaceExpense() {
        runBlocking {
            val expense = ExpenseEntity(
                id = "1",
                taxCategoryId = "1",
                date = "2024-03-17",
                merchant = "Waterloo Tech",
                amount = 150.0,
                budgetCategory = "Equipment",
                description = "New Keyboard"
            )
            db.expenseDao().insertExpense(expense)

            val modifiedExpense = expense.copy(amount = 140.0)
            db.expenseDao().insertExpense(modifiedExpense)

            val result = db.expenseDao().getAllExpenses()
            assertEquals(1, result.size)
            assertEquals(140.0, result[0].amount)
        }
    }
}