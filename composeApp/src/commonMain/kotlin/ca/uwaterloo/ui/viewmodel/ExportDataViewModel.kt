package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.domain.Model
import ca.uwaterloo.domain.TaxLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ca.uwaterloo.getPDFGenerator
import ca.uwaterloo.getSafeDownloadFolder
import ca.uwaterloo.shareFile
import ca.uwaterloo.showToast
import ca.uwaterloo.utils.formatCurrency
import kotlinx.coroutines.launch

// UI State for Export Data
data class ExportDataUiState(
    val taxLines: List<TaxLine> = emptyList(),
    val totalDeductible: String = "$0.00",
    val totalReceipts: Int = 0,
    val startDate: String = "2025-01-01",
    val endDate: String = "2025-12-31"
)

class ExportDataViewModel (
    private val model: Model = Model()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportDataUiState())
    val uiState: StateFlow<ExportDataUiState> = _uiState.asStateFlow()

    init {
        model.addObserver { updateUiState() }
        model.loadTaxLines()
    }
    private fun updateUiState() {
        val state = _uiState.value

        val filteredLines = model.getTaxLinesForRange(state.startDate, state.endDate)

        val totalSum = filteredLines.sumOf { it.amount }
        val totalReceipts = filteredLines.sumOf { it.receiptCount }

        _uiState.value = _uiState.value.copy(
            taxLines = filteredLines,
            totalDeductible = "$${formatCurrency(totalSum)}",
            totalReceipts = totalReceipts
        )
    }

    fun updateDateRange(startDate: String, endDate: String) {
        _uiState.value = _uiState.value.copy(
            startDate = startDate,
            endDate = endDate
        )
        updateUiState()
    }

    fun exportCsv() {
        val state = uiState.value
        val folder = getSafeDownloadFolder()

        if (folder.isNotEmpty()) {
            val fullPath = "$folder/Tax_Export_${state.startDate}.csv"
            try {
                model.generateCSV(fullPath, state.taxLines)
                shareFile(fullPath)
                showToast("CSV Saved to Downloads")
            } catch (e: Exception) {
                e.printStackTrace()
                showToast("Error saving CSV")
            }
        }
    }

    fun exportPdf() {
        val state = uiState.value
        val pdfGenerator = getPDFGenerator()
        pdfGenerator.generateAndSave(
            fileName = "Tax_Summary_${state.startDate}_to_${state.endDate}.pdf",
            lines = state.taxLines,
            total = state.totalDeductible,
            startDate = state.startDate,
            endDate = state.endDate
        )
    }
    fun exportImages() {
        val state = uiState.value
        val folder = getSafeDownloadFolder()
        if (folder.isEmpty()) return

        val fullPath = "$folder/Receipts_${state.startDate}.zip"

        viewModelScope.launch {
            try {
                showToast("Downloading images and creating ZIP...")

                model.generateReceiptsZip(fullPath, state.startDate, state.endDate)

                shareFile(fullPath)
                showToast("ZIP exported successfully")
            } catch (e: Exception) {
                e.printStackTrace()
                showToast(e.message ?: "Export failed")
            }
        }
    }
}
