package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.createTestModel
import ca.uwaterloo.data.MockImageStorage
import ca.uwaterloo.domain.ReceiptItem
import ca.uwaterloo.domain.ScannedReceipt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UploadReceiptViewModelTest {

    private fun createViewModel() = UploadReceiptViewModel(
        model = ca.uwaterloo.createTestModel(),
        imageStorage = MockImageStorage()
    )

    @Test
    fun initialStateIsUploadInitial() {
        val viewModel = createViewModel()
        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
    }

    @Test
    fun initialStateHasNullScannedData() {
        val viewModel = createViewModel()
        assertNull(viewModel.uiState.value.scannedData)
    }

    @Test
    fun initialStateHasNoErrorMessage() {
        val viewModel = createViewModel()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun initialStateHasTaxCategories() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.taxCategories.isNotEmpty())
    }

    @Test
    fun initialStateHasBudgetCategories() {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.budgetCategories.isNotEmpty())
        assertEquals("None", viewModel.uiState.value.budgetCategories.first())
    }

    @Test
    fun updateScannedDataUpdatesState() {
        val viewModel = createViewModel()
        val receipt = ScannedReceipt(
            merchant = "Test Store",
            amount = 99.99,
            date = "2026-01-01",
            taxCategory = "business",
            creditCard = "**** 1234",
            items = listOf(ReceiptItem("Widget", 99.99))
        )
        viewModel.updateScannedData(receipt)
        assertEquals("Test Store", viewModel.uiState.value.scannedData?.merchant)
        assertEquals(99.99, viewModel.uiState.value.scannedData?.amount)
    }

    @Test
    fun rescanClearsAllState() {
        val viewModel = createViewModel()
        val receipt = ScannedReceipt(
            merchant = "Test",
            amount = 10.0,
            date = "2026-01-01",
            taxCategory = "personal",
            creditCard = "**** 0000",
            items = emptyList()
        )
        viewModel.updateScannedData(receipt)

        viewModel.rescan()

        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
        assertNull(viewModel.uiState.value.scannedData)
        assertNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.capturedImagePath)
    }

    @Test
    fun saveExpenseResetsToInitialState() {
        val viewModel = createViewModel()
        val receipt = ScannedReceipt(
            merchant = "Save Test",
            amount = 50.0,
            date = "2026-01-01",
            taxCategory = "business",
            creditCard = "**** 9999",
            items = listOf(ReceiptItem("Item", 50.0))
        )
        viewModel.updateScannedData(receipt)

        viewModel.saveExpense()

        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
        assertNull(viewModel.uiState.value.scannedData)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun startScanningWithNoImageDoesNothing() {
        val viewModel = createViewModel()
        viewModel.startScanning()
        // should remain in Initial state
        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
    }
}
