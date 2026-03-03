package ca.uwaterloo.domain

interface TaxRepository {
    fun getTaxLines(): List<TaxLine>
}
