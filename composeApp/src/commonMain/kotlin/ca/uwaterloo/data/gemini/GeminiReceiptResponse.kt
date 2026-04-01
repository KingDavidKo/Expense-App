package ca.uwaterloo.data.gemini

import kotlinx.serialization.Serializable

@Serializable
data class GeminiReceiptResponse(
    val merchant: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val taxCategory: String = "",
    val craTaxLineNumber: String = "",
    val budgetCategory: String = "",
    val creditCard: String = "",
    val items: List<GeminiReceiptItem> = emptyList()
)

@Serializable
data class GeminiReceiptItem(
    val name: String = "",
    val price: Double = 0.0
)
