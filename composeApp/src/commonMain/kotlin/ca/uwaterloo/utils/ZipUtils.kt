package ca.uwaterloo.utils

expect object ZipUtils {
    fun zipFiles(filePaths: List<String>, zipFilePath: String)
}