package ca.uwaterloo

import ca.uwaterloo.domain.TaxLine

interface PDFGenerator {
    fun generateAndSave(
        fileName: String, lines: List<TaxLine>, total: String, startDate: String, endDate: String
    )
}

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
expect fun getPDFGenerator(): PDFGenerator
expect fun getSafeDownloadFolder(): String
expect fun showToast(message: String)
expect fun shareFile(filePath: String)
expect val hasCamera: Boolean
