package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.Expense

// stores expense transaction
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val taxCategoryId: String,
    val craTaxLineNumber: String = "",
    val date: String,
    val merchant: String,
    val amount: Double,
    val budgetCategory: String,
    val description: String,
    val receiptImagePath: String? = null
)

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    date = date,
    merchant = merchant,
    amount = amount,
    taxCategory = taxCategoryId,
    craTaxLineNumber = craTaxLineNumber,
    budgetCategory = budgetCategory,
    description = description,
    receiptImagePath = receiptImagePath
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    taxCategoryId = taxCategory,
    craTaxLineNumber = craTaxLineNumber,
    date = date,
    merchant = merchant,
    amount = amount,
    budgetCategory = budgetCategory,
    description = description,
    receiptImagePath = receiptImagePath
)
