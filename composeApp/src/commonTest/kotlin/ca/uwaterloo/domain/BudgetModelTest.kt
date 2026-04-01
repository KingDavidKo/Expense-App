package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockBudgetRepository
import ca.uwaterloo.data.MockExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BudgetModelTest {

    private fun createModel() = createTestModel(
        budgetRepository = MockBudgetRepository(),
        expenseRepository = MockExpenseRepository(),
        scope = CoroutineScope(Dispatchers.Unconfined)
    )

    @Test
    fun loadBudgetsFromMockTest() {
        val model = createModel()
        model.loadBudget()

        assertEquals(4, model.budgets.size)
        assertTrue(model.budgets.any { it.name == "Business Expenses" })
        assertTrue(model.budgets.any { it.name == "Personal Spending" })
        assertTrue(model.budgets.any { it.name == "Dining Out" })
        assertTrue(model.budgets.any { it.name == "Fuel & Transport" })
    }

    @Test
    fun addBudgetTest() {
        val model = createModel()
        model.loadBudget()

        val before = model.budgets.size
        model.addBudget("Groceries", 400.0, "Monthly", "groceries")

        assertEquals(before + 1, model.budgets.size)
        assertTrue(model.budgets.any { it.name == "Groceries" })
    }

    @Test
    fun deleteBudgetTest() {
        val model = createModel()
        model.loadBudget()

        val toDelete = model.budgets.first()
        model.deleteBudget(toDelete)

        assertTrue(model.budgets.none { it.id == toDelete.id })
    }

    @Test
    fun updateBudgetTest() {
        val model = createModel()
        model.loadBudget()

        val original = model.budgets.first { it.id == "business" }
        val updated = original.copy(limit = 999.0)
        model.updateBudget(updated)

        assertEquals(999.0, model.budgets.first { it.id == "business" }.limit)
    }

    @Test
    fun totalBudgetLimitTest() {
        val model = createModel()
        model.loadBudget()

        // 500 + 300 + 150 + 200 = 1150
        assertEquals(1150.0, model.getTotalBudgetLimit())
    }

    @Test
    fun isBudgetNameTakenTest() {
        val model = createModel()
        model.loadBudget()

        assertTrue(model.isBudgetNameTaken("Business Expenses"))
        assertTrue(model.isBudgetNameTaken("business expenses")) // case-insensitive
        assertFalse(model.isBudgetNameTaken("Nonexistent"))
    }

    @Test
    fun budgetsWithActualSpentTest() {
        val model = createModel()
        model.loadBudget()
        model.loadExpenses()

        val budgets = model.getBudgetsWithActualSpent()
        // MockExpenseRepository: "Business Expenses" has Staples(89.99) + Amazon.ca(45.99) = 135.98
        val business = budgets.first { it.name == "Business Expenses" }
        assertEquals(135.98, kotlin.math.round(business.spent * 100) / 100)
    }

    @Test
    fun getAvailableCategoriesTest() {
        val model = createModel()

        val categories = model.getCategoryOptions()
        assertTrue(categories.any { it.id == "business" })
        assertTrue(categories.size >= 4)
    }

    @Test
    fun getAvailablePeriodsTest() {
        val model = createModel()

        val periods = model.getPeriodOptions()
        assertEquals(3, periods.size)
    }

    @Test
    fun addBudgetNotifiesObserverTest() {
        val model = createModel()
        model.loadBudget()

        var wasNotified = false
        model.addObserver { wasNotified = true }
        model.addBudget("Test", 100.0, "Weekly", "personal")

        assertTrue(wasNotified)
    }
}
