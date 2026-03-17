package ca.uwaterloo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ca.uwaterloo.data.RoomBudgetRepository
import ca.uwaterloo.data.RoomExpenseRepository
import ca.uwaterloo.data.RoomTaxRepository
import ca.uwaterloo.data.getDatabaseBuilder
import ca.uwaterloo.data.getRoomDatabase
import ca.uwaterloo.domain.Model

@Composable
fun App() {
    val model = remember {
        val dbBuilder = getDatabaseBuilder()
        val database = getRoomDatabase(dbBuilder)
        val expenseDao = database.expenseDao()
        val expenseRepo = RoomExpenseRepository(expenseDao)
        val taxLineDao = database.taxDao()
        val taxRepo = RoomTaxRepository(taxLineDao)
        val budgetDao = database.budgetDao()
        val budgetRepo = RoomBudgetRepository(budgetDao)
        Model(
            expenseRepository = expenseRepo,
            taxRepository = taxRepo,
            budgetRepository = budgetRepo,
        )
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        model.loadExpenses()
        model.loadTaxLines()
        model.loadBudget()
        model.loadCategories()
        model.seedDatabase() // Guys add your prepopulated data here so it ain't lonely
    }
    MaterialTheme {
        // Call the navigator
        MainNavigation(model)
    }
}