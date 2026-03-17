package ca.uwaterloo.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import ca.uwaterloo.data.dao.BudgetDao
import ca.uwaterloo.data.dao.ExpenseDao
import ca.uwaterloo.data.dao.TaxLineDao
import ca.uwaterloo.data.entity.BudgetEntity
import ca.uwaterloo.data.dao.CategoryDao
import ca.uwaterloo.data.entity.CategoryEntity
import ca.uwaterloo.data.entity.ExpenseEntity
import ca.uwaterloo.data.entity.TaxLineEntity

@Database(
    entities = [ExpenseEntity::class, TaxLineEntity::class, BudgetEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun taxDao(): TaxLineDao
    abstract fun budgetDao(): BudgetDao
    abstract fun categoryDao(): CategoryDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
