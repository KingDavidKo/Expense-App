package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.math.round
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DashboardModelTest {
    private val testScope = CoroutineScope(Dispatchers.Unconfined)

    @Test
    fun totalExpensesCalculationTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), scope = testScope)
        model.loadExpenses()

        assertEquals(336.93, round(model.getTotalExpenses() * 100) / 100)
    }

    @Test
    fun businessExpensesCalculationTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), scope = testScope)
        model.loadExpenses()

        assertEquals(200.98, round(model.getBusinessExpenses() * 100) / 100)
    }

    @Test
    fun personalExpensesCalculationTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), scope = testScope)
        model.loadExpenses()

        assertEquals(135.95, round(model.getPersonalExpenses() * 100) / 100)
    }

    @Test
    fun observerNotificationTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), scope = testScope)

        var wasNotified = false
        model.addObserver { wasNotified = true }
        model.loadExpenses()

        assertTrue(wasNotified)
    }

    @Test
    fun expensesLoadedAfterLoadCallTest() {
        val model = createTestModel(expenseRepository = MockExpenseRepository(), scope = testScope)
        model.loadExpenses()

        assertTrue(model.expenses.isNotEmpty())
    }
}
