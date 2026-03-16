package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.Expense

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    val taxCategory: String,
    val budgetCategory: String,
    val description: String
)

fun ExpenseEntity.toDomain() = Expense(id, date, merchant, amount, taxCategory, budgetCategory, description)
fun Expense.toEntity() = ExpenseEntity(id, date, merchant, amount, taxCategory, budgetCategory, description)
