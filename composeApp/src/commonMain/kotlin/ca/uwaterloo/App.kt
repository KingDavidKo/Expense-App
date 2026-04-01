package ca.uwaterloo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ca.uwaterloo.data.GeminiReceiptScanningService
import ca.uwaterloo.data.RoomBudgetRepository
import ca.uwaterloo.data.RoomCategoryRepository
import ca.uwaterloo.data.RoomExpenseRepository
import ca.uwaterloo.data.SupabaseExpenseRepository
import ca.uwaterloo.data.RoomTaxRepository
import ca.uwaterloo.data.getDatabaseBuilder
import ca.uwaterloo.data.getRoomDatabase
import ca.uwaterloo.domain.Model

@Composable
fun App() {
    val model = remember {
        val dbBuilder = getDatabaseBuilder()
        val database = getRoomDatabase(dbBuilder)
//        val expenseDao = database.expenseDao()
//        val expenseRepo = RoomExpenseRepository(expenseDao)
        val expenseRepo = SupabaseExpenseRepository()
        val taxLineDao = database.taxDao()
        val taxRepo = RoomTaxRepository(taxLineDao)
        val budgetDao = database.budgetDao()
        val budgetRepo = RoomBudgetRepository(budgetDao)
        val categoryDao = database.categoryDao()
        val categoryRepo = RoomCategoryRepository(categoryDao)
        val receiptScanningService = GeminiReceiptScanningService()
        Model(
            expenseRepository = expenseRepo,
            taxRepository = taxRepo,
            budgetRepository = budgetRepo,
            categoryRepository = categoryRepo,
            receiptScanningService = receiptScanningService,
        )
    }

    MaterialTheme {
        // Call the navigator
        MainNavigation(model)
    }
}
