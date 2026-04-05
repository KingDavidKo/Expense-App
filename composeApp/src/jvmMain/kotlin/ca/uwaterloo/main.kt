package ca.uwaterloo

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import expensetracker.composeapp.generated.resources.Res
import expensetracker.composeapp.generated.resources.icon
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    val icon = painterResource(Res.drawable.icon)
    Window(
        onCloseRequest = ::exitApplication,
        title = "ExpenseTracker",
        state = rememberWindowState(width = 390.dp, height = 844.dp),
        resizable = false,
        icon = icon,
    ) {
        App()
    }
}
