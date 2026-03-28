package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.Model
import ca.uwaterloo.domain.TaxLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.round

// UI State for Export Data
data class ExportDataUiState(
    val taxLines: List<TaxLine> = emptyList(),
    val totalDeductible: String = "$0.00",
    val totalReceipts: Int = 0,
    val startDate: String = "01/01/2025",
    val endDate: String = "12/31/2025"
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
        // Load in data from Model
        _uiState.value = _uiState.value.copy(
            taxLines = model.taxLines,
            totalDeductible = "$${formatAmount(model.getTotalDeductible())}",
            totalReceipts = model.getTotalReceiptCount()
        )
    }

    fun updateDateRange(startDate: String, endDate: String) {
        _uiState.value = _uiState.value.copy(
            startDate = startDate,
            endDate = endDate
        )
    }

    fun exportCsv() {
        // TODO: Implement CSV export
        val csvContent = model.generateCSVData()
        println("CSV Button Pressed")
    }

    fun exportPdf() {
        // TODO: Implement PDF export
        val pdfContent = model.generatePDFData()
        println("PDF Button Pressed")
    }

    private fun formatAmount(amount: Double): String {
        val rounded = round(amount * 100) / 100
        val intPart = rounded.toLong()
        val decPart = ((rounded - intPart) * 100).toInt()
        return "$intPart.${decPart.toString().padStart(2, '0')}"
    }
}
