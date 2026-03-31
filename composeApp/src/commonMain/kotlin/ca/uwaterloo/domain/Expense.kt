package ca.uwaterloo.domain

data class Expense(
    val id: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    val taxCategory: String,
    val craTaxLineNumber: String = "",
    val budgetCategory: String = "",
    val description: String,
    val receiptImagePath: String? = null
)
