package ca.uwaterloo.data.dao

import ca.uwaterloo.data.AppDatabase
import ca.uwaterloo.data.getDatabaseBuilder
import ca.uwaterloo.data.getRoomDatabase
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

abstract class BaseDaoTest {
    protected lateinit var db: AppDatabase

    @BeforeTest
    fun setup() {
        val builder = getDatabaseBuilder()
        db = getRoomDatabase(builder)
        runBlocking {
            db.budgetDao().deleteAll()
            db.expenseDao().deleteAll()
            db.taxDao().deleteAll()
            db.categoryDao().deleteAll()
        }
    }

    @AfterTest
    fun teardown() {
        db.close()
    }
}