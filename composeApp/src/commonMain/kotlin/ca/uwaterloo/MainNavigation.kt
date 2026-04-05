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
import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.Model
import ca.uwaterloo.ui.AITaxAdvisorScreen
import ca.uwaterloo.ui.CreateBudgetScreen
import ca.uwaterloo.ui.DashboardScreen
import ca.uwaterloo.ui.AllExpensesScreen
import ca.uwaterloo.ui.ExpenseDetailScreen
import ca.uwaterloo.ui.ExportDataScreen
import ca.uwaterloo.ui.LoginScreen
import ca.uwaterloo.ui.ResetPasswordScreen
import ca.uwaterloo.ui.SignupScreen
import ca.uwaterloo.ui.UploadReceiptScreen
import ca.uwaterloo.ui.CategoriesScreen
import ca.uwaterloo.ui.viewmodel.BudgetPlannerViewModel
import ca.uwaterloo.ui.viewmodel.AITaxAdvisorViewModel
import ca.uwaterloo.ui.viewmodel.CategoriesViewModel
import ca.uwaterloo.ui.viewmodel.CreateBudgetViewModel
import ca.uwaterloo.ui.viewmodel.DashboardViewModel
import ca.uwaterloo.ui.viewmodel.ExpenseDetailViewModel
import ca.uwaterloo.ui.viewmodel.ExportDataViewModel
import ca.uwaterloo.ui.viewmodel.UploadReceiptViewModel
import ca.uwaterloo.ui.viewmodel.LoginViewModel
import ca.uwaterloo.ui.viewmodel.ResetPasswordViewModel
import ca.uwaterloo.ui.viewmodel.SignupViewModel

// Tabs
enum class Screen {
    Login,
    Signup,
    ResetPassword,
    Home,
    Upload,
    Categories,
    Budget,
    AITaxAdvisor, // Sub-page
    Export, // Sub-page
    CreateBudget, // Sub-page
    ExpenseDetail, // Sub-page
    AllExpenses // Sub-page
}

@Composable
fun MainNavigation(model: Model) {
    var currentScreen by remember { mutableStateOf(Screen.Login) }
    val dashboardViewModel = remember { DashboardViewModel(model) }
    val uploadReceiptViewModel = remember { UploadReceiptViewModel(model) }
    val categoriesViewModel = remember { CategoriesViewModel(model) }
    val aiTaxAdvisorViewModel = remember { AITaxAdvisorViewModel(model) }
    val exportDataViewModel = remember { ExportDataViewModel(model) }
    val budgetPlannerViewModel = remember { BudgetPlannerViewModel(model) }
    val createBudgetViewModel = remember { CreateBudgetViewModel(model) }
    val expenseDetailViewModel = remember { ExpenseDetailViewModel(model) }
    val loginViewModel = remember { LoginViewModel(model) }
    val signupViewModel = remember { SignupViewModel(model) }
    val resetPasswordViewModel = remember { ResetPasswordViewModel(model) }

    Scaffold(
        bottomBar = {
            // Only show bottom bar on the main tabs (not on sub-pages)
            if (currentScreen != Screen.Export && currentScreen != Screen.Upload && currentScreen != Screen.CreateBudget && currentScreen != Screen.Login && currentScreen != Screen.Signup && currentScreen != Screen.ResetPassword && currentScreen != Screen.ExpenseDetail && currentScreen != Screen.AllExpenses && currentScreen != Screen.AITaxAdvisor) {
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
                    onLoginSuccess = { currentScreen = Screen.Home },
                    onNavigateToSignup = { currentScreen = Screen.Signup },
                    onNavigateToResetPassword = { currentScreen = Screen.ResetPassword },
                    viewModel = loginViewModel
                )
                Screen.Signup -> SignupScreen(
                    onBackToLogin = { currentScreen = Screen.Login },
                    onCreateAccount = { _, _ -> currentScreen = Screen.Login },
                    viewModel = signupViewModel
                )
                Screen.ResetPassword -> ResetPasswordScreen(
                    onBackToLogin = { currentScreen = Screen.Login },
                    viewModel = resetPasswordViewModel
                )
                Screen.Home -> DashboardScreen(
                    onNavigateToExport = { currentScreen = Screen.Export },
                    onNavigateToUpload = { currentScreen = Screen.Upload },
                    onLogout = { currentScreen = Screen.Login }, // logout feature implemented March 28
                    onNavigateToReports = { /* TODO: Navigate to Reports */ },
                    onNavigateToTaxGuide = { /* TODO: Navigate to Tax Guide */ },
                    onNavigateToSettings = { /* TODO: Navigate to Settings */ },
                    onNavigateToExpenseDetail = { expense ->
                        expenseDetailViewModel.selectExpense(expense)
                        currentScreen = Screen.ExpenseDetail
                    },
                    onNavigateToAllExpenses = { currentScreen = Screen.AllExpenses },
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
                    onNavigateToAiTaxAdvisor = { currentScreen = Screen.AITaxAdvisor },
                    viewModel = categoriesViewModel
                )
                Screen.AITaxAdvisor -> AITaxAdvisorScreen(
                    onBack = { currentScreen = Screen.Categories },
                    viewModel = aiTaxAdvisorViewModel
                )
                Screen.Budget -> BudgetPlannerScreen(
                    onNavigateToCreateBudget = { currentScreen = Screen.CreateBudget },
                    viewModel = budgetPlannerViewModel
                )
                Screen.CreateBudget -> CreateBudgetScreen(
                    onBack = { currentScreen = Screen.Budget },
                    viewModel = createBudgetViewModel
                )
                Screen.ExpenseDetail -> ExpenseDetailScreen(
                    onBack = { currentScreen = Screen.Home },
                    viewModel = expenseDetailViewModel
                )
                Screen.AllExpenses -> AllExpensesScreen(
                    onBack = { currentScreen = Screen.Home },
                    onExpenseClick = { expense ->
                        expenseDetailViewModel.selectExpense(expense)
                        currentScreen = Screen.ExpenseDetail
                    },
                    viewModel = dashboardViewModel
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
