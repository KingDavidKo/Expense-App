package ca.uwaterloo.domain

data class TaxLine(
    val lineNumber: String,
    val title: String,
    val amount: Double = 0.0,
    val receiptCount: Int = 0
)
