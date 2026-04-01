package ca.uwaterloo.domain

import ca.uwaterloo.createTestModel
import ca.uwaterloo.ui.viewmodel.CategoriesViewModel
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CategoriesViewModelTest {
    private val testScope = CoroutineScope(Dispatchers.Unconfined)

    @Test
    fun initialState_isPopulatedFromModelExpenses() {
        val model = createTestModel(
            taxRepository = MockTaxRepository(),
            expenseRepository = MockExpenseRepository(),
            receiptRepository = MockReceiptRepository(),
            scope = testScope
        )

        val vm = CategoriesViewModel(model)

        val state = vm.uiState.value
        assertTrue(state.categories.isNotEmpty(), "Expected categories to be populated from Model")
    }

    @Test
    fun businessAndPersonalTotals_matchMockExpenseRepository() {
        val model = createTestModel(
            taxRepository = MockTaxRepository(),
            expenseRepository = MockExpenseRepository(),
            receiptRepository = MockReceiptRepository(),
            scope = testScope
        )
        val vm = CategoriesViewModel(model)

        val state = vm.uiState.value

        val business = state.categories.firstOrNull { it.id == "business" }
        val personal = state.categories.firstOrNull { it.id == "personal" }

        assertNotNull(business)
        assertNotNull(personal)

        // Expected from MockExpenseRepository:
        // Business = 89.99 + 65.00 + 45.99 = 200.98
        // Personal = 12.50 + 123.45 = 135.95
        assertEquals(200.98, round2(business.total))
        assertEquals(135.95, round2(personal.total))

        assertEquals(3, business.count)
        assertEquals(2, personal.count)
    }

    @Test
    fun recentByCategory_containsExpectedMerchants() {
        val model = createTestModel(
            taxRepository = MockTaxRepository(),
            expenseRepository = MockExpenseRepository(),
            receiptRepository = MockReceiptRepository(),
            scope = testScope
        )
        val vm = CategoriesViewModel(model)

        val state = vm.uiState.value
        val businessRecent = state.recentByCategory["business"].orEmpty()
        val personalRecent = state.recentByCategory["personal"].orEmpty()

        val businessMerchants = businessRecent.map { it.merchant }.toSet()
        val personalMerchants = personalRecent.map { it.merchant }.toSet()

        assertTrue("Staples" in businessMerchants)
        assertTrue("Shell" in businessMerchants)
        assertTrue("Amazon.ca" in businessMerchants)

        assertTrue("Tim Hortons" in personalMerchants)
        assertTrue("Steam" in personalMerchants)
    }

    private fun round2(x: Double): Double {
        return kotlin.math.round(x * 100.0) / 100.0
    }
}
