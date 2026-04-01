package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.data.ImageStorage
import ca.uwaterloo.data.SupabaseExpenseRepository
import ca.uwaterloo.data.createImageStorage
import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class ExpenseDetailUiState(
    val expense: Expense? = null,
    val isEditing: Boolean = false,
    val editingExpense: Expense? = null,
    val taxCategories: List<String> = emptyList(),
    val budgetCategories: List<String> = emptyList()
)

class ExpenseDetailViewModel(
    private val model: Model = Model(),
    private val imageStorage: ImageStorage = createImageStorage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseDetailUiState())
    val uiState: StateFlow<ExpenseDetailUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateCategories() }
        updateCategories()
    }

    private fun updateCategories() {
        _uiState.value = _uiState.value.copy(
            taxCategories = model.getTaxCategories(),
            budgetCategories = model.getBudgetCategories()
        )
    }

    fun selectExpense(expense: Expense) {
        _uiState.value = _uiState.value.copy(
            expense = expense,
            isEditing = false,
            editingExpense = null
        )
    }

    fun startEditing() {
        _uiState.value = _uiState.value.copy(
            isEditing = true,
            editingExpense = _uiState.value.expense?.copy()
        )
    }

    fun cancelEditing() {
        _uiState.value = _uiState.value.copy(
            isEditing = false,
            editingExpense = null
        )
    }

    fun updateEditingExpense(expense: Expense) {
        _uiState.value = _uiState.value.copy(editingExpense = expense)
    }

    fun saveEdits() {
        _uiState.value.editingExpense?.let { edited ->
            model.updateExpense(edited)
            _uiState.value = _uiState.value.copy(
                expense = edited,
                isEditing = false,
                editingExpense = null
            )
        }
    }

    fun deleteExpense(onDeleted: () -> Unit) {
        _uiState.value.expense?.let { expense ->
            model.deleteExpense(expense)
            onDeleted()
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onImageCaptured(imageBytes: ByteArray) {
        if (imageBytes.isEmpty()) return
        viewModelScope.launch {
            try {
                val imageId = Uuid.random().toString()

                // Save locally for immediate use
                val localPath = imageStorage.saveReceiptImage(imageBytes, imageId)

                // upload to Supabase
                val remoteUrl = model.uploadImage(imageId, imageBytes)

                val current = _uiState.value.editingExpense ?: _uiState.value.expense ?: return@launch

                _uiState.value = _uiState.value.copy(
                    editingExpense = current.copy(receiptImagePath = remoteUrl ?: localPath)
                )
            } catch (e: Exception) {
                println("Preview Upload Failed: ${e.message}")
            }
        }
    }
}
