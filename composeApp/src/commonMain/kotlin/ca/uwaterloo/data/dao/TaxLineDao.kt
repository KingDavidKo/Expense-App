package ca.uwaterloo.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ca.uwaterloo.data.entity.TaxLineEntity

@Dao
interface TaxLineDao {
    @Query("SELECT * FROM tax_lines")
    suspend fun getAllTaxLines(): List<TaxLineEntity>

    @Query("DELETE FROM tax_lines")
    suspend fun deleteAllTaxLines()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaxLines(lines: List<TaxLineEntity>)
} // reads tax lines, but can also clear all rows, then insert a list
