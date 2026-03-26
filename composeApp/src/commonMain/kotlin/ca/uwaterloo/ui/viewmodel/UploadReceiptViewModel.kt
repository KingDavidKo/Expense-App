package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.data.ImageStorage
import ca.uwaterloo.data.createImageStorage
import ca.uwaterloo.domain.Model
import ca.uwaterloo.domain.ScannedReceipt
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
    Scanned,
    Error
}

// UI State for Upload Receipt
data class UploadReceiptUiState(
    val uploadState: UploadState = UploadState.Initial,
    val scannedData: ScannedReceipt? = null,
    val errorMessage: String? = null,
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

    private var capturedImageBytes: ByteArray? = null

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
        val imageBytes = capturedImageBytes ?: return
        _uiState.value = _uiState.value.copy(
            uploadState = UploadState.Scanning,
            errorMessage = null
        )

        viewModelScope.launch {
            val result = model.scanReceipt(imageBytes)
            result.onSuccess { scanned ->
                _uiState.value = _uiState.value.copy(
                    uploadState = UploadState.Scanned,
                    scannedData = scanned.copy(imagePath = _uiState.value.capturedImagePath)
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    uploadState = UploadState.Error,
                    errorMessage = error.message ?: "Failed to scan receipt"
                )
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onImageCaptured(imageBytes: ByteArray) {
        viewModelScope.launch {
            if (imageBytes.isNotEmpty()) {
                capturedImageBytes = imageBytes
                val tempId = Uuid.random().toString()
                val path = imageStorage.saveReceiptImage(imageBytes, tempId)
                _uiState.value = _uiState.value.copy(capturedImagePath = path)
            }
            startScanning()
        }
    }

    fun retry() {
        startScanning()
    }

    fun updateScannedData(updatedData: ScannedReceipt) {
        _uiState.value = _uiState.value.copy(scannedData = updatedData)
    }

    fun rescan() {
        capturedImageBytes = null
        _uiState.value = _uiState.value.copy(
            uploadState = UploadState.Initial,
            scannedData = null,
            errorMessage = null,
            capturedImagePath = null
        )
    }

    fun saveExpense() {
        _uiState.value.scannedData?.let { model.addExpense(it) }
        _uiState.value = _uiState.value.copy(
            uploadState = UploadState.Initial,
            scannedData = null,
            errorMessage = null,
            capturedImagePath = null
        )
    }
}
