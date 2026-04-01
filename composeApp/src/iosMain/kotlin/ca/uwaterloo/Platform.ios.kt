package ca.uwaterloo

import platform.UIKit.UIDevice

import platform.UIKit.*
import platform.Foundation.*
import ca.uwaterloo.domain.TaxLine
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectMake
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSEC_PER_SEC
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

class IosPDFGenerator : PDFGenerator {
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun generateAndSave(fileName: String, lines: List<TaxLine>, total: String, startDate: String, endDate: String) {
        val renderer = UIGraphicsPDFRenderer(bounds = CGRectMake(0.0, 0.0, 612.0, 792.0))

        val data = renderer.PDFDataWithActions { context ->
            UIGraphicsBeginPDFPage()

            val titleFont = UIFont.boldSystemFontOfSize(20.0)
            val titleAttrs = mapOf<Any?, Any?>(NSFontAttributeName to titleFont)
            val title = NSAttributedString.create(string = "Tax Summary Report", attributes = titleAttrs)
            title.drawAtPoint(CGPointMake(50.0, 50.0))

            val subFont = UIFont.italicSystemFontOfSize(12.0)
            val subAttrs = mapOf<Any?, Any?>(NSFontAttributeName to subFont)
            val sub = NSAttributedString.create(string = "Period: $startDate to $endDate", attributes = subAttrs)
            sub.drawAtPoint(CGPointMake(50.0, 80.0))

            val normalFont = UIFont.systemFontOfSize(12.0)
            val normalAttrs = mapOf<Any?, Any?>(NSFontAttributeName to normalFont)

            var y = 120.0
            lines.forEach { line ->
                val lineText = NSAttributedString.create(string = "Line ${line.lineNumber}: ${line.title}", attributes = normalAttrs)
                lineText.drawAtPoint(CGPointMake(50.0, y))
                val amountText = NSAttributedString.create(string = "$${ca.uwaterloo.utils.formatCurrency(line.amount)}", attributes = normalAttrs)
                amountText.drawAtPoint(CGPointMake(450.0, y))
                y += 20.0
            }

            val boldFont = UIFont.boldSystemFontOfSize(14.0)
            val boldAttrs = mapOf<Any?, Any?>(NSFontAttributeName to boldFont)
            val totalText = NSAttributedString.create(string = "Total Deductible: $total", attributes = boldAttrs)
            totalText.drawAtPoint(CGPointMake(50.0, y + 20.0))
        }

        val path = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
        val filePath = "$path/$fileName"
        data.writeToFile(filePath, true)

        val activityController = UIActivityViewController(listOf(NSURL.fileURLWithPath(filePath)), null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(activityController, true, null)
    }
}

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun showToast(message: String) {
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
    val alert = UIAlertController.alertControllerWithTitle(
        title = null,
        message = message,
        preferredStyle = UIAlertControllerStyleAlert
    )
    rootViewController?.presentViewController(alert, animated = true, completion = null)

    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, 2L * NSEC_PER_SEC.toLong()),
        dispatch_get_main_queue()
    ) {
        alert.dismissViewControllerAnimated(true, completion = null)
    }
}

actual fun getPlatform(): Platform = IOSPlatform()
actual fun getPDFGenerator(): PDFGenerator = IosPDFGenerator()
actual fun getSafeDownloadFolder(): String {
    return NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
}
