package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Tax Line Data Class
data class TaxLine(
    val lineNumber: String,
    val title: String,
    val amount: String,
    val receiptCount: Int
)

// UI State for Export Data
data class ExportDataUiState(
    val taxLines: List<TaxLine> = emptyList(),
    val totalDeductible: String = "$0.00",
    val totalReceipts: Int = 0,
    val startDate: String = "01/01/2025",
    val endDate: String = "12/31/2025"
)

class ExportDataViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExportDataUiState())
    val uiState: StateFlow<ExportDataUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        // Hard-coded test data
        val mockTaxLines = listOf(
            TaxLine("8521", "Motor vehicle expenses", "$2450.00", 12),
            TaxLine("8810", "Business-use-of-home", "$1800.00", 6),
            TaxLine("33099", "Medical expenses", "$750.00", 5),
            TaxLine("34900", "Donations", "$500.00", 3),
            TaxLine("9270", "Office expenses", "$1200.00", 8)
        )

        val totalReceipts = mockTaxLines.sumOf { it.receiptCount }

        _uiState.value = ExportDataUiState(
            taxLines = mockTaxLines,
            totalDeductible = "$6700.00",
            totalReceipts = totalReceipts,
            startDate = "01/01/2025",
            endDate = "12/31/2025"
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
    }

    fun exportPdf() {
        // TODO: Implement PDF export
    }
}
