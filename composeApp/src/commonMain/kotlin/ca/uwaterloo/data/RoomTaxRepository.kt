package ca.uwaterloo.data

import ca.uwaterloo.data.dao.TaxLineDao
import ca.uwaterloo.data.entity.TaxLineEntity
import ca.uwaterloo.data.entity.toDomain
import ca.uwaterloo.data.entity.toEntity
import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.domain.TaxRepository

class RoomTaxRepository(private val taxDao: TaxLineDao) : TaxRepository {
    override suspend fun getTaxLines(): List<TaxLine> {
        return taxDao.getAllTaxLines().map { it.toDomain() }
    }

    override suspend fun saveTaxLines(lines: List<TaxLine>) {
        taxDao.deleteAllTaxLines()
        taxDao.insertTaxLines(lines.map { it.toEntity() })
    }
}
