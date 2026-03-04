package ca.uwaterloo.domain

data class ReceiptItem(
    val name: String,
    val price: Double
)

data class ScannedReceipt(
    val merchant: String,
    val amount: Double,
    val date: String,
    val category: String,
    val creditCard: String,
    val items: List<ReceiptItem>
)
