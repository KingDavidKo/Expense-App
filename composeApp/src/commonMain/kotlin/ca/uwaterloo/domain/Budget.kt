package ca.uwaterloo.domain

data class Budget(
    val id: String,
    val name: String,
    val limit: Double,
    val spent: Double,
    val period: String,
    val categoryId: String
)
