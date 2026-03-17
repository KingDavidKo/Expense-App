package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.data.ImageStorage
import ca.uwaterloo.data.createImageStorage
import ca.uwaterloo.domain.Model
import ca.uwaterloo.domain.ScannedReceipt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

// Upload screen states
enum class UploadState {
    Initial,
    Scanning,
    Scanned
}

// UI State for Upload Receipt
data class UploadReceiptUiState(
    val uploadState: UploadState = UploadState.Initial,
    val scannedData: ScannedReceipt? = null,
    val taxCategories: List<String> = emptyList(),
    val budgetCategories: List<String> = emptyList(),
    val capturedImagePath: String? = null
)

class UploadReceiptViewModel(
    private val model: Model = Model(),
    private val imageStorage: ImageStorage = createImageStorage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadReceiptUiState())
    val uiState: StateFlow<UploadReceiptUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateCategories() }
        model.loadBudget()
        updateCategories()
    }

    private fun updateCategories() {
        _uiState.value = _uiState.value.copy(
            taxCategories = model.getTaxCategories(),
            budgetCategories = model.getBudgetCategories()
        )
    }

    fun startScanning() {
        _uiState.value = _uiState.value.copy(uploadState = UploadState.Scanning)

        // Simulate AI processing delay
        viewModelScope.launch {
            delay(2000)
            model.loadScannedReceipt()
            val scanned = model.scannedReceipt?.copy(imagePath = _uiState.value.capturedImagePath)
            _uiState.value = _uiState.value.copy(
                uploadState = UploadState.Scanned,
                scannedData = scanned
            )
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onImageCaptured(imageBytes: ByteArray) {
        viewModelScope.launch {
            if (imageBytes.isNotEmpty()) {
                val tempId = Uuid.random().toString()
                val path = imageStorage.saveReceiptImage(imageBytes, tempId)
                _uiState.value = _uiState.value.copy(capturedImagePath = path)
            }
            startScanning()
        }
    }

    fun updateScannedData(updatedData: ScannedReceipt) {
        _uiState.value = _uiState.value.copy(scannedData = updatedData)
    }

    fun rescan() {
        _uiState.value = _uiState.value.copy(
            uploadState = UploadState.Initial,
            scannedData = null,
            capturedImagePath = null
        )
    }

    fun saveExpense() {
        _uiState.value.scannedData?.let { model.addExpense(it) }
        _uiState.value = _uiState.value.copy(
            uploadState = UploadState.Initial,
            scannedData = null,
            capturedImagePath = null
        )
    }
}
