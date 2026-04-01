package ca.uwaterloo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Expense(
    val id: String,
    val date: String,
    val merchant: String,
    val amount: Double,
    @SerialName("tax_category") val taxCategory: String,
    @SerialName("cra_tax_line_number") val craTaxLineNumber: String = "",
    @SerialName("budget_category") val budgetCategory: String = "",
    val description: String,
    @SerialName("receipt_image_path") val receiptImagePath: String? = null
)