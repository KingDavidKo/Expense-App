package ca.uwaterloo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun DashboardScreen(
    // Pass in buttons
    onNavigateToExport: () -> Unit,
    onNavigateToUpload: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding()) {

        // Simple Header
        Text("My Expenses")
        Text("Overview of your spending")

        Spacer(modifier = Modifier.height(24.dp))

        // Summary Area
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding()) {
                Text("Total Balance")
                Text("$1,240.50")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Actions")
        Spacer(modifier = Modifier.height(8.dp))

        // Button to Upload
        Button(
            onClick = onNavigateToUpload,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload New Receipt")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Button to Export
        OutlinedButton(
            onClick = onNavigateToExport,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Export/Reports")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent List Placeholder
        Text("Recent Activity")
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text("Tim Hortons - $5.50")
        Text("Staples - $120.00")
        Text("Shell - $60.00")
    }
}

// Preview Block
@Preview(showBackground = true)
@Composable
fun DashBoardScreenPreview() {
    MaterialTheme {
        DashboardScreen(onNavigateToExport = {}, onNavigateToUpload = {})
    }
}