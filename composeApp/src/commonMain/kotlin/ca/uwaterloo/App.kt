package ca.uwaterloo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ca.uwaterloo.data.GeminiReceiptScanningService
import ca.uwaterloo.data.SupabaseBudgetRepository
import ca.uwaterloo.data.SupabaseCategoryRepository
import ca.uwaterloo.data.SupabaseExpenseRepository
import ca.uwaterloo.data.SupabaseTaxRepository
import ca.uwaterloo.domain.Model

@Composable
fun App() {
    val model = remember {
        val expenseRepo = SupabaseExpenseRepository()
        val taxRepo = SupabaseTaxRepository()
        val budgetRepo = SupabaseBudgetRepository()
        val categoryRepo = SupabaseCategoryRepository()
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
