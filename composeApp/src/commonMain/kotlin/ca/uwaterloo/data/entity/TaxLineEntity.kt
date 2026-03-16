package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.TaxLine

@Entity(tableName = "tax_lines")
data class TaxLineEntity(
    @PrimaryKey val lineNumber: String,
    val title: String,
    val amount: Double,
    val receiptCount: Int
)

fun TaxLineEntity.toDomain() = TaxLine(
    lineNumber,
    title,
    amount,
    receiptCount
)

fun TaxLine.toEntity() = TaxLineEntity(
    lineNumber,
    title,
    amount,
    receiptCount
)
