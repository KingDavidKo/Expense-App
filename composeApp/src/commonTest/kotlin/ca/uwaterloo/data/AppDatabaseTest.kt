package ca.uwaterloo.data

import kotlin.test.Test
import kotlin.test.assertNotNull

class AppDatabaseTest {
    @Test
    fun testDatabaseInitialization() {
        val builder = getDatabaseBuilder()
        val db = getRoomDatabase(builder)

        assertNotNull(db)

        assertNotNull(db.expenseDao())
        assertNotNull(db.taxDao())
        assertNotNull(db.budgetDao())
        assertNotNull(db.categoryDao())

        db.close()
    }
}