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
        val pageWidth = 612.0
        val pageHeight = 792.0

        val path = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
        val filePath = "$path/$fileName"

        // Use UIKit PDF context — avoids CoreFoundation toll-free bridging issues in K/N
        UIGraphicsBeginPDFContextToFile(filePath, CGRectMake(0.0, 0.0, pageWidth, pageHeight), null)
        UIGraphicsBeginPDFPage()

        val titleAttrs = mapOf<Any?, Any?>(NSFontAttributeName to UIFont.boldSystemFontOfSize(20.0))
        val subAttrs = mapOf<Any?, Any?>(NSFontAttributeName to UIFont.italicSystemFontOfSize(12.0))
        val normalAttrs = mapOf<Any?, Any?>(NSFontAttributeName to UIFont.systemFontOfSize(12.0))
        val boldAttrs = mapOf<Any?, Any?>(NSFontAttributeName to UIFont.boldSystemFontOfSize(14.0))

        ("Tax Summary Report" as NSString).drawAtPoint(CGPointMake(50.0, 50.0), withAttributes = titleAttrs)
        ("Period: $startDate to $endDate" as NSString).drawAtPoint(CGPointMake(50.0, 80.0), withAttributes = subAttrs)

        var y = 120.0
        lines.forEach { line ->
            ("Line ${line.lineNumber}: ${line.title}" as NSString).drawAtPoint(CGPointMake(50.0, y), withAttributes = normalAttrs)
            ("$${ca.uwaterloo.utils.formatCurrency(line.amount)}" as NSString).drawAtPoint(CGPointMake(450.0, y), withAttributes = normalAttrs)
            y += 20.0
        }

        ("Total Deductible: $total" as NSString).drawAtPoint(CGPointMake(50.0, y + 20.0), withAttributes = boldAttrs)

        UIGraphicsEndPDFContext()

        // Show share sheet
        val activityController = UIActivityViewController(listOf(NSURL.fileURLWithPath(filePath)), null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(activityController, true, null)
    }
}

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun showToast(message: String) {
    val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    val presented = rootViewController.presentedViewController

    if (presented != null && presented !is UIAlertController) return

    if (presented is UIAlertController) {
        presented.dismissViewControllerAnimated(false) {
            presentToastAlert(rootViewController, message)
        }
    } else {
        presentToastAlert(rootViewController, message)
    }
}

private fun presentToastAlert(viewController: UIViewController, message: String) {
    val alert = UIAlertController.alertControllerWithTitle(
        title = null,
        message = message,
        preferredStyle = UIAlertControllerStyleAlert
    )
    viewController.presentViewController(alert, animated = true, completion = null)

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

actual fun shareFile(filePath: String) {
    val url = NSURL.fileURLWithPath(filePath)
    val activityController = UIActivityViewController(listOf(url), null)
    val rootVC = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return

    // dismiss any existing presentation before showing share sheet
    if (rootVC.presentedViewController != null) {
        rootVC.dismissViewControllerAnimated(false) {
            rootVC.presentViewController(activityController, true, null)
        }
    } else {
        rootVC.presentViewController(activityController, true, null)
    }
}

actual val hasCamera: Boolean = true
