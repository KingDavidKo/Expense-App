classDiagram
    DashboardViewModel --> Model : uses
    UploadReceiptViewModel --> Model : uses
    ExpenseDetailViewModel --> Model : uses
    BudgetPlannerViewModel --> Model : uses
    CreateBudgetViewModel --> Model : uses
    LoginViewModel --> Model : uses
    SignupViewModel --> Model : uses
    ResetPasswordViewModel --> Model : uses
    CategoriesViewModel --> Model : uses
    ExportDataViewModel --> Model : uses
    AITaxAdvisorViewModel --> Model : uses

    Model --> ExpenseRepository : depends on
    Model --> BudgetRepository : depends on
    Model --> CategoryRepository : depends on
    Model --> TaxRepository : depends on
    Model --> AuthRepository : depends on
    Model --> ReceiptRepository : depends on
    Model --> ReceiptScanningService : depends on

    ExpenseRepository ..> Expense : manages
    BudgetRepository ..> Budget : manages
    CategoryRepository ..> Category : manages
    TaxRepository ..> TaxLine : manages
    ReceiptRepository ..> ScannedReceipt : provides
    ReceiptScanningService ..> ScannedReceipt : returns

    Budget --> Category : associated by categoryId
    Expense --> Category : categorized by taxCategory/budgetCategory
    ScannedReceipt --> ReceiptItem : contains

    class DashboardViewModel {
        <<Presentation>>
        -Model model
        +DashboardUiState uiState
        +supports: DashboardScreen
}

    class UploadReceiptViewModel {
        <<Presentation>>
        -Model model
        +UploadReceiptUiState uiState
        +supports: UploadReceiptScreen
    }

    class ExpenseDetailViewModel {
        <<Presentation>>
        -Model model
        +ExpenseDetailUiState uiState
        +supports: ExpenseDetailScreen
    }

    class BudgetPlannerViewModel {
        <<Presentation>>
        -Model model
        +BudgetPlannerUiState uiState
        +supports: BudgetPlannerScreen
    }

    class CreateBudgetViewModel {
        <<Presentation>>
        -Model model
        +CreateBudgetUiState uiState
        +supports: CreateBudgetScreen
    }

    class LoginViewModel {
        <<Presentation>>
        -Model model
        +LoginUiState uiState
        +supports: LoginScreen
    }

    class SignupViewModel {
        <<Presentation>>
        -Model model
        +SignupUiState uiState
        +supports: SignupScreen
    }

    class ResetPasswordViewModel {
        <<Presentation>>
        -Model model
        +ResetPasswordUiState uiState
        +supports: ResetPasswordScreen
    }

    class CategoriesViewModel {
        <<Presentation>>
        -Model model
        +CategoriesUiState uiState
        +supports: CategoriesScreen
    }

    class ExportDataViewModel {
        <<Presentation>>
        -Model model
        +ExportDataUiState uiState
        +supports: ExportDataScreen
    }

    class AITaxAdvisorViewModel {
        <<Presentation>>
        -Model model
        +AITaxAdvisorUiState uiState
        +supports: AITaxAdvisorScreen
    }

    class Model {
        <<Domain>>
        -List~Expense~ expenses
        -List~Budget~ budgets
        -List~Category~ categories
        -List~TaxLine~ taxLines
        -ScannedReceipt scannedReceipt
        +loadExpenses()
        +loadBudget()
        +loadCategories()
        +loadTaxLines()
        +refreshAllData()
        +addExpense(expense)
        +updateExpense(expense)
        +deleteExpense(expense)
        +scanReceipt(imageBytes)
        +generateCSV(path, lines)
    }

    class Expense {
        <<Domain Entity>>
        +String id
        +String date
        +String merchant
        +Double amount
        +String taxCategory
        +String craTaxLineNumber
        +String budgetCategory
        +String description
        +String receiptImagePath
    }

    class Category {
        <<Domain Entity>>
        +String id
        +String name
        +String expenseCategory
        +Boolean isTaxDeductible
        +String taxTip
        +String userId
    }

    class Budget {
        <<Domain Entity>>
        +String id
        +String name
        +Double limit
        +Double spent
        +String period
        +String categoryId
    }

    class TaxLine {
        <<Domain Entity>>
        +String lineNumber
        +String title
        +Double amount
        +Int receiptCount
        +String userId
    }

    class ScannedReceipt {
        <<Domain Entity>>
        +String merchant
        +Double amount
        +String date
        +String taxCategory
        +String craTaxLineNumber
        +String budgetCategory
        +String creditCard
        +List~ReceiptItem~ items
        +String imagePath
    }

    class ReceiptItem {
        <<Domain Entity>>
        +String name
        +Double price
    }

    class ExpenseRepository {
        <<Persistence>>
        <<interface>>
        +getExpenses() List~Expense~
        +saveExpense(expense)
        +deleteExpense(expense)
    }

    class BudgetRepository {
        <<Persistence>>
        <<interface>>
        +getBudgets() List~Budget~
        +saveBudget(budget)
        +updateBudget(budget)
        +deleteBudget(budget)
    }

    class CategoryRepository {
        <<Persistence>>
        <<interface>>
        +getCategories() List~Category~
        +saveCategories(newCategories)
    }

    class TaxRepository {
        <<Persistence>>
        <<interface>>
        +getTaxLines() List~TaxLine~
        +saveTaxLines(lines)
    }

    class AuthRepository {
        <<Persistence>>
        <<interface>>
        +login(email, password) Boolean
        +signUp(email, password) Boolean
        +resetPassword(email) Boolean
        +isLoggedIn() Boolean
        +getCurrentUserId() String?
        }

    class ReceiptRepository {
        <<Persistence>>
        <<interface>>
        +getScannedReceipt() ScannedReceipt
    }

    class ReceiptScanningService {
        <<Persistence>>
        <<interface>>
        +scanReceipt(imageBytes, taxCategories, taxLines, budgetCategories) Result~ScannedReceipt~
    }
