package ca.uwaterloo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.uwaterloo.domain.TaxLine
// cra tax lines
@Entity(tableName = "tax_lines")
data class TaxLineEntity(
    @PrimaryKey val lineNumber: String,
    val title: String
)

fun TaxLineEntity.toDomain() = TaxLine(
    lineNumber,
    title,
    amount = 0.0,
    receiptCount = 0
)

fun TaxLine.toEntity() = TaxLineEntity(
    lineNumber,
    title
)
