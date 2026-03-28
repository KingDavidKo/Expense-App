package ca.uwaterloo.data

import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.domain.TaxRepository

class MockTaxRepository : TaxRepository {
    private val taxLines = mutableListOf(
        TaxLine("8521", "Motor vehicle expenses", 2450.00, 12),
        TaxLine("8810", "Business-use-of-home", 1800.00, 6),
        TaxLine("33099", "Medical expenses", 750.00, 5),
        TaxLine("34900", "Donations", 500.00, 3),
        TaxLine("9270", "Office expenses", 1200.00, 8)
    )

    override suspend fun getTaxLines(): List<TaxLine> = taxLines

    override suspend fun saveTaxLines(lines: List<TaxLine>) {
        taxLines.clear()
        taxLines.addAll(lines)
    }
}
