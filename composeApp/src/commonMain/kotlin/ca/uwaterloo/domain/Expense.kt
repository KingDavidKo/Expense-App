package ca.uwaterloo.domain

data class Expense(
    val id: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    val category: String,
    val description: String
)
