package ca.uwaterloo.domain

data class TaxLine(
    val lineNumber: String,
    val title: String,
    val amount: Double,
    val receiptCount: Int
)
