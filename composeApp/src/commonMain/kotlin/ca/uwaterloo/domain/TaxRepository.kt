package ca.uwaterloo.domain

interface TaxRepository {
    suspend fun getTaxLines(): List<TaxLine>
}
