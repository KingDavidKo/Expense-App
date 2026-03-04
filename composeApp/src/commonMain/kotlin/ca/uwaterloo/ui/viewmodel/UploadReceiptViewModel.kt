package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.domain.Model
import ca.uwaterloo.domain.ScannedReceipt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

class UploadReceiptViewModel(
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadReceiptUiState())
    val uiState: StateFlow<UploadReceiptUiState> = _uiState.asStateFlow()

    fun startScanning() {
        _uiState.value = _uiState.value.copy(uploadState = UploadState.Scanning)

        // Simulate AI processing delay
        viewModelScope.launch {
            delay(2000)
            model.loadScannedReceipt()
            _uiState.value = _uiState.value.copy(
                uploadState = UploadState.Scanned,
                scannedData = model.scannedReceipt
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
