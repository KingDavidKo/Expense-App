package ca.uwaterloo.domain

interface TaxRepository {
    suspend fun getTaxLines(): List<TaxLine>
    suspend fun saveTaxLines(lines: List<TaxLine>)
}
