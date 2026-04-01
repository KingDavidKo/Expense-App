package ca.uwaterloo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Category(
    val id: String,                 // e.g., "business"
    val name: String,               // e.g., "Business Expense"
    @SerialName("expense_category") val expenseCategory: String,    // matches Expense.taxCategory, e.g., "Business"
    @SerialName("is_tax_deductible") val isTaxDeductible: Boolean,
    @SerialName("tax_tip") val taxTip: String? = null,
    @SerialName("user_id") val userId: String? = null
)
