package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.round

// Represents a single expense category
data class Category(
    val id: String,
    val name: String,
    val total: Double,
    val count: Int,
    val percentage: Int,
    val taxDeductible: Boolean
)

// Represents a recent expense item shown when a category expands
data class RecentExpense(
    val merchant: String,
    val amount: Double,
    val date: String
)

// UI for CategoriesScreen
data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val recentByCategory: Map<String, List<RecentExpense>> = emptyMap(),
    val expandedCategoryId: String? = null
)

class CategoriesViewModel(
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadCategories()
        model.loadExpenses()
    }

    private fun updateUiState() {
        val expenses = model.expenses
        val categoryDefs = model.categories

        val totalSpentAll = expenses.sumOf { it.amount }
        fun pct(amount: Double): Int {
            if (totalSpentAll <= 0.0) return 0
            return round((amount / totalSpentAll) * 100).toInt()
        }

        val categories = categoryDefs.map { def ->
            val defExpenses = expenses.filter { it.taxCategory == def.expenseCategory }

            val total = defExpenses.sumOf { it.amount }
            val count = defExpenses.size

            Category(
                id = def.id,
                name = def.name,
                total = total,
                count = count,
                percentage = pct(total),
                taxDeductible = def.isTaxDeductible
            )
        }

        val recentByCategory = categoryDefs.associate { def ->
            val defExpenses = expenses
                .filter { it.taxCategory == def.expenseCategory }
                .sortedByDescending { it.date }
                .take(3)
                .map { RecentExpense(it.merchant, it.amount, it.date) }

            def.id to defExpenses
        }

        _uiState.value = _uiState.value.copy(
            categories = categories,
            recentByCategory = recentByCategory
        )
    }

    // Toggles expanded state of a category row
    fun toggleCategory(categoryId: String) {
        val current = _uiState.value.expandedCategoryId
        _uiState.value = _uiState.value.copy(
            expandedCategoryId = if (current == categoryId) null else categoryId
        )
    }
}