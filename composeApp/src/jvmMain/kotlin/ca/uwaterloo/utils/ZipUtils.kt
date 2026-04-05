package ca.uwaterloo.utils

import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

actual object ZipUtils {
    actual fun zipFiles(filePaths: List<String>, zipFilePath: String) {
        val zipFile = File(zipFilePath)
        ZipOutputStream(FileOutputStream(zipFile)).use { zipOut ->
            filePaths.forEach { path ->
                val file = File(path)
                if (file.exists()) {
                    zipOut.putNextEntry(ZipEntry(file.name))
                    file.inputStream().use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeEntry()
                }
            }
        }
    }
}