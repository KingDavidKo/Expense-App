package ca.uwaterloo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.EncodeDefault

@Serializable
data class TaxLine(
    @SerialName("line_number") val lineNumber: String,
    val title: String,
    @EncodeDefault val amount: Double = 0.0, // Force this into the JSON
    @SerialName("receipt_count") @EncodeDefault val receiptCount: Int = 0, // Force this too
    @SerialName("user_id") val userId: String? = null
)
