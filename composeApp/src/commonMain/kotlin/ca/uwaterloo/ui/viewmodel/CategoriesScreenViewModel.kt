package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

class CategoriesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    // Temporary mock data
    private fun loadMockData() {
        val categories = listOf(
            Category("business", "Business Expense", 200.99, 3, 59, true),
            Category("personal", "Personal", 135.95, 2, 40, false),
            Category("medical", "Medical", 0.0, 0, 0, true),
            Category("charitable", "Charitable Donation", 0.0, 0, 0, true),
        )

        val recent = mapOf(
            "business" to listOf(
                RecentExpense("Staples", 89.99, "2026-01-23"),
                RecentExpense("Shell", 65.00, "2026-01-22"),
                RecentExpense("Amazon.ca", 45.99, "2026-01-20")
            ),
            "personal" to listOf(
                RecentExpense("Tim Hortons", 12.50, "2026-01-24"),
                RecentExpense("Loblaws", 123.45, "2026-01-21")
            )
        )

        _uiState.value = CategoriesUiState(
            categories = categories,
            recentByCategory = recent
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