package ca.uwaterloo

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ExpenseTracker",
        state = rememberWindowState(width = 390.dp, height = 844.dp),
        resizable = false,
    ) {
        App()
    }
}
