package ca.uwaterloo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import ca.uwaterloo.ui.BudgetPlannerScreen
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ca.uwaterloo.domain.Model
import ca.uwaterloo.ui.CreateBudgetScreen
import ca.uwaterloo.ui.DashboardScreen
import ca.uwaterloo.ui.ExportDataScreen
import ca.uwaterloo.ui.LoginScreen
import ca.uwaterloo.ui.UploadReceiptScreen
import ca.uwaterloo.ui.CategoriesScreen
import ca.uwaterloo.ui.viewmodel.BudgetPlannerViewModel
import ca.uwaterloo.ui.viewmodel.CategoriesViewModel
import ca.uwaterloo.ui.viewmodel.CreateBudgetViewModel
import ca.uwaterloo.ui.viewmodel.DashboardViewModel
import ca.uwaterloo.ui.viewmodel.ExportDataViewModel
import ca.uwaterloo.ui.viewmodel.UploadReceiptViewModel


// Tabs
enum class Screen {
    Login,
    Home,
    Upload,
    Categories,
    Budget,
    Export, // Sub-page
    CreateBudget // Sub-page
}

@Composable
fun MainNavigation() {
    var currentScreen by remember { mutableStateOf(Screen.Login) }
    val sharedModel = remember { Model() }
    val dashboardViewModel = remember { DashboardViewModel(sharedModel) }
    val uploadReceiptViewModel = remember { UploadReceiptViewModel(sharedModel) }
    val categoriesViewModel = remember { CategoriesViewModel(sharedModel) }
    val exportDataViewModel = remember { ExportDataViewModel(sharedModel) }
    val budgetPlannerViewModel = remember { BudgetPlannerViewModel(sharedModel) }
    val createBudgetViewModel = remember { CreateBudgetViewModel(sharedModel) }

    Scaffold(
        bottomBar = {
            // Only show bottom bar on the main tabs (not on sub-pages)
            if (currentScreen != Screen.Export && currentScreen != Screen.Upload && currentScreen != Screen.CreateBudget && currentScreen != Screen.Login) {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.Home,
                        onClick = { currentScreen = Screen.Home },
                        label = { Text("Home") },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Upload,
                        onClick = { currentScreen = Screen.Upload },
                        label = { Text("Upload") },
                        icon = { Icon(Icons.Default.Upload, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Categories,
                        onClick = { currentScreen = Screen.Categories },
                        label = { Text("Categories") },
                        icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Budget,
                        onClick = { currentScreen = Screen.Budget },
                        label = { Text("Budget") },
                        icon = { Icon(Icons.Default.PieChart, contentDescription = null) }
                    )
                }
            }
        }
    ) {
        // Part of scaffold's rules (innerPadding)
            innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.Login -> LoginScreen(
                    onLoginSuccess = { currentScreen = Screen.Home }
                )
                Screen.Home -> DashboardScreen(
                    onNavigateToExport = { currentScreen = Screen.Export },
                    onNavigateToUpload = { currentScreen = Screen.Upload },
                    onNavigateToReports = { /* TODO: Navigate to Reports */ },
                    onNavigateToTaxGuide = { /* TODO: Navigate to Tax Guide */ },
                    onNavigateToSettings = { /* TODO: Navigate to Settings */ },
                    viewModel = dashboardViewModel
                )
                Screen.Export -> ExportDataScreen(
                    onBack = { currentScreen = Screen.Home },
                    viewModel = exportDataViewModel
                )
                Screen.Upload -> UploadReceiptScreen(
                    onBack = { currentScreen = Screen.Home },
                    onSaveExpense = { currentScreen = Screen.Home },
                    viewModel = uploadReceiptViewModel
                )
                Screen.Categories -> CategoriesScreen(
                    viewModel = categoriesViewModel
                )
                Screen.Budget -> BudgetPlannerScreen(
                    onNavigateToCreateBudget = { currentScreen = Screen.CreateBudget },
                    viewModel = budgetPlannerViewModel
                )
                Screen.CreateBudget -> CreateBudgetScreen(
                    onBack = { currentScreen = Screen.Budget },
                    viewModel = createBudgetViewModel
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.padding(24.dp)) {
        Text("$name Screen Placeholder", style = MaterialTheme.typography.headlineSmall)
    }
}