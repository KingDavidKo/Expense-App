package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.Category

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val expenseCategory: String,
    val isTaxDeductible: Boolean,
    val taxTip: String? = null
)

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    expenseCategory = expenseCategory,
    isTaxDeductible = isTaxDeductible,
    taxTip = taxTip
)

fun Category.toEntity() = CategoryEntity(
    id = id,
    name = name,
    expenseCategory = expenseCategory,
    isTaxDeductible = isTaxDeductible,
    taxTip = taxTip
)
