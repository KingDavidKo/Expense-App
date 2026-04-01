package ca.uwaterloo

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.Paragraph
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.utils.formatCurrency
import java.io.FileOutputStream
import java.io.File
class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

class JvmPDFGenerator : PDFGenerator {
    override fun generateAndSave(
        fileName: String,
        lines: List<TaxLine>,
        total: String,
        startDate: String,
        endDate: String
    ) {
        val folder = getSafeDownloadFolder()
        val file = File(folder, fileName)
        val document = Document()

        try {
            PdfWriter.getInstance(document, FileOutputStream(file))
            document.open()

            val titleFont = Font(Font.HELVETICA, 18f, Font.BOLD)
            val title = Paragraph("Tax Summary Report", titleFont)
            title.alignment = Element.ALIGN_CENTER
            document.add(title)

            val subFont = Font(Font.HELVETICA, 12f, Font.ITALIC)
            val sub = Paragraph("Period: $startDate to $endDate", subFont)
            sub.alignment = Element.ALIGN_CENTER
            sub.spacingAfter = 20f
            document.add(sub)

            val table = PdfPTable(3)
            table.widthPercentage = 100f
            table.setWidths(floatArrayOf(1f, 3f, 1f))

            table.addCell("Line")
            table.addCell("Description")
            table.addCell("Amount")

            lines.forEach { line ->
                table.addCell(line.lineNumber)
                table.addCell(line.title)
                table.addCell(formatCurrency(line.amount))
            }
            document.add(table)

            val totalFont = Font(Font.HELVETICA, 14f, Font.BOLD)
            val totalPara = Paragraph("\nTotal Deductible: $total", totalFont)
            totalPara.alignment = Element.ALIGN_RIGHT
            document.add(totalPara)

            document.close()
            println("PDF saved to: ${file.absolutePath}")

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

actual fun getPDFGenerator(): PDFGenerator = JvmPDFGenerator()

actual fun showToast(message: String) {
    javax.swing.SwingUtilities.invokeLater {
        javax.swing.JOptionPane.showMessageDialog(
            null,
            message,
            "Notification",
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        )
    }
}
actual fun getPlatform(): Platform = JVMPlatform()

actual fun shareFile(filePath: String) {
    // On Desktop, files are saved to ~/Downloads — no share sheet needed
}

actual val hasCamera: Boolean = false

actual fun getSafeDownloadFolder(): String {
    val home = System.getProperty("user.home")
    val downloads = File(home, "Downloads")
    if (!downloads.exists()) {
        downloads.mkdirs()
    }
    return downloads.absolutePath
}
