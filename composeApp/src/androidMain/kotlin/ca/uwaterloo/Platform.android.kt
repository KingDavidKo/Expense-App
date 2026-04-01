package ca.uwaterloo

import android.os.Build

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import ca.uwaterloo.domain.TaxLine

import android.content.Context
import android.widget.Toast
import androidx.annotation.RequiresApi
import ca.uwaterloo.data.appContext
import ca.uwaterloo.utils.formatCurrency

class AndroidPDFGenerator(private val context: Context) : PDFGenerator {
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun generateAndSave(fileName: String, lines: List<TaxLine>, total: String, startDate: String, endDate: String) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint()

        var y = 50f
        paint.textSize = 20f
        canvas.drawText("Tax Summary Report", 50f, y, paint)

        y += 25f
        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("Period: $startDate to $endDate", 50f, y, paint)

        y += 40f
        paint.textSize = 12f
        lines.forEach { line ->
            canvas.drawText("Line ${line.lineNumber}: ${line.title}", 50f, y, paint)
            canvas.drawText("$${formatCurrency(line.amount)}", 450f, y, paint)
            y += 20f
        }
        canvas.drawText("Total Deductible: $total", 50f, y + 20f, paint)
        pdfDocument.finishPage(page)

        try {
            val folderPath = getSafeDownloadFolder()
            val file = File(folderPath, fileName)

            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("application/pdf"),
                null
            )
            Toast.makeText(context, "PDF Saved to Downloads", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            Toast.makeText(context, "Error saving PDF", Toast.LENGTH_SHORT).show()
        }
    }
}

actual fun getSafeDownloadFolder(): String {
    val downloadFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

    if (!downloadFolder.exists()) {
        downloadFolder.mkdirs()
    }

    return downloadFolder.absolutePath
}

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()
actual fun getPDFGenerator(): PDFGenerator {
    return AndroidPDFGenerator(appContext)
}

actual fun showToast(message: String) {
    Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
}

actual fun shareFile(filePath: String) {
    // On Android, files are saved to public Downloads — no share sheet needed
}

actual val hasCamera: Boolean = true

