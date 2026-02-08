package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Receipt item data
data class ReceiptItem(
    val name: String,
    val price: Double
)

// Scanned receipt data
data class ScannedReceipt(
    val merchant: String,
    val amount: Double,
    val date: String,
    val category: String,
    val creditCard: String,
    val items: List<ReceiptItem>
)

// Upload screen states
enum class UploadState {
    Initial,
    Scanning,
    Scanned
}

// UI State for Upload Receipt
data class UploadReceiptUiState(
    val uploadState: UploadState = UploadState.Initial,
    val scannedData: ScannedReceipt? = null
)

class UploadReceiptViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UploadReceiptUiState())
    val uiState: StateFlow<UploadReceiptUiState> = _uiState.asStateFlow()

    // Hard-coded mock scanned receipt data
    private val mockScannedReceipt = ScannedReceipt(
        merchant = "Canadian Tire",
        amount = 157.89,
        date = "2026-01-26",
        category = "Business",
        creditCard = "**** 4532",
        items = listOf(
            ReceiptItem("Winter Tires", 139.99),
            ReceiptItem("Installation", 15.00),
            ReceiptItem("Tax", 2.90)
        )
    )

    fun startScanning() {
        _uiState.value = _uiState.value.copy(uploadState = UploadState.Scanning)

        // Simulate AI processing delay
        viewModelScope.launch {
            delay(2000)
            _uiState.value = _uiState.value.copy(
                uploadState = UploadState.Scanned,
                scannedData = mockScannedReceipt
            )
        }
    }

    fun updateScannedData(updatedData: ScannedReceipt) {
        _uiState.value = _uiState.value.copy(scannedData = updatedData)
    }

    fun rescan() {
        _uiState.value = UploadReceiptUiState()
    }

    fun saveExpense() {
        // In a real app, this would save to a repository
        // For now, just reset the state
        _uiState.value = UploadReceiptUiState()
    }
}
