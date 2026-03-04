package ca.uwaterloo.data

import ca.uwaterloo.domain.Category
import ca.uwaterloo.domain.CategoryRepository

class MockCategoryRepository : CategoryRepository {
    override fun getCategories(): List<Category> = listOf(
        Category(
            id = "business",
            name = "Business Expense",
            expenseCategory = "Business",
            isTaxDeductible = true,
            taxTip = "Keep all business expense receipts for 7 years"
        ),
        Category(
            id = "personal",
            name = "Personal",
            expenseCategory = "Personal",
            isTaxDeductible = false,
            taxTip = null
        ),
        Category(
            id = "medical",
            name = "Medical",
            expenseCategory = "Medical",
            isTaxDeductible = true,
            taxTip = "Medical expenses over 3% of income are deductible"
        ),
        Category(
            id = "charitable",
            name = "Charitable Donation",
            expenseCategory = "Charitable",
            isTaxDeductible = true,
            taxTip = "Charitable donations get tax credits"
        )
    )
}