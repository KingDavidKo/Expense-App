package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.Budget

@Entity(tableName = "budgets") // stores budget record (see fields)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val limit: Double,
    val spent: Double,
    val period: String,
    val categoryId: String
)
fun BudgetEntity.toDomain() = Budget(id, name, limit, spent, period, categoryId)
fun Budget.toEntity() = BudgetEntity(id, name, limit, spent, period, categoryId)
