package ca.uwaterloo.data

import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.domain.TaxRepository

class MockTaxRepository : TaxRepository {
    private val taxLines = mutableListOf(
        TaxLine("8521", "Business"),
        TaxLine("8810", "Home Office"),
        TaxLine("33099", "Medical"),
        TaxLine("34900", "Charitable"),
        TaxLine("9270", "Office"),
        TaxLine("0000", "Personal")
    )

    override suspend fun getTaxLines(): List<TaxLine> = taxLines

    override suspend fun saveTaxLines(lines: List<TaxLine>) {
        taxLines.clear()
        taxLines.addAll(lines)
    }
}