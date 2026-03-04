package ca.uwaterloo.domain

data class Category(
    val id: String,                 // e.g., "business"
    val name: String,               // e.g., "Business Expense"
    val expenseCategory: String,    // matches Expense.category, e.g., "Business"
    val isTaxDeductible: Boolean,
    val taxTip: String? = null
)