package ca.uwaterloo

import ca.uwaterloo.data.MockAuthRepository
import ca.uwaterloo.data.MockBudgetRepository
import ca.uwaterloo.data.MockCategoryRepository
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockReceiptScanningService
import ca.uwaterloo.data.MockTaxRepository
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.math.abs
import kotlin.test.assertTrue

fun createTestModel(
    taxRepository: ca.uwaterloo.domain.TaxRepository = MockTaxRepository(),
    budgetRepository: ca.uwaterloo.domain.BudgetRepository = MockBudgetRepository(),
    expenseRepository: ca.uwaterloo.domain.ExpenseRepository = MockExpenseRepository(),
    receiptRepository: ca.uwaterloo.domain.ReceiptRepository = MockReceiptRepository(),
    categoryRepository: ca.uwaterloo.domain.CategoryRepository = MockCategoryRepository(),
    authRepository: ca.uwaterloo.domain.AuthRepository = MockAuthRepository(),
    receiptScanningService: ca.uwaterloo.domain.ReceiptScanningService = MockReceiptScanningService(),
    scope: CoroutineScope = CoroutineScope(Dispatchers.Unconfined)
) = Model(
    taxRepository = taxRepository,
    budgetRepository = budgetRepository,
    expenseRepository = expenseRepository,
    receiptRepository = receiptRepository,
    categoryRepository = categoryRepository,
    authRepository = authRepository,
    receiptScanningService = receiptScanningService,
    scope = scope
)

fun assertDoubleEquals(expected: Double, actual: Double, tolerance: Double = 0.01) {
    assertTrue(
        abs(expected - actual) < tolerance,
        "Expected <$expected> but was <$actual> (tolerance: $tolerance)"
    )
}
