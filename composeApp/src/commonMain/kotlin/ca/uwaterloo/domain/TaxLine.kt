package ca.uwaterloo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class TaxLine(
    @SerialName("line_number") val lineNumber: String,
    val title: String,
    val amount: Double = 0.0,
    @SerialName("receipt_count") val receiptCount: Int = 0
)
