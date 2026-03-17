package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.Expense

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val taxCategoryId: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    val budgetCategory: String,
    val description: String
)

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    date = date,
    merchant = merchant,
    amount = amount,
    taxCategory = taxCategoryId,
    budgetCategory = budgetCategory,
    description = description
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    taxCategoryId = taxCategory,
    date = date,
    merchant = merchant,
    amount = amount,
    budgetCategory = budgetCategory,
    description = description
)
