package ca.uwaterloo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Budget(
    val id: String,
    val name: String,
    @SerialName("limit_amount") val limit: Double,
    val spent: Double,
    val period: String,
    @SerialName("category_id") val categoryId: String
)
