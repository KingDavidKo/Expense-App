package ca.uwaterloo.data

import ca.uwaterloo.domain.Category
import ca.uwaterloo.domain.CategoryRepository

class MockCategoryRepository : CategoryRepository {
    private val categories = mutableListOf(
        Category("business", "Business Expense", "Business", true, "Keep receipts"),
        Category("personal", "Personal", "Personal", false, null),
        Category("medical", "Medical", "Medical", true, "Deductible over 3%"),
        Category("charitable", "Charitable Donation", "Charitable", true, "Credits apply")
    )
    override suspend fun getCategories(): List<Category> = categories

    override suspend fun saveCategories(newCategories: List<Category>) {
        categories.clear()
        categories.addAll(newCategories)
    }
}
