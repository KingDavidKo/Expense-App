package ca.uwaterloo.domain

import androidx.compose.runtime.mutableStateListOf
import ca.uwaterloo.data.MockCategoryRepository
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockReceiptScanningService
import ca.uwaterloo.data.MockTaxRepository
import ca.uwaterloo.data.MockBudgetRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import ca.uwaterloo.data.SupabaseAuthRepository


class Model(
    private val taxRepository: TaxRepository = MockTaxRepository(),
    private val budgetRepository: BudgetRepository = MockBudgetRepository(),
    private val expenseRepository: ExpenseRepository = MockExpenseRepository(),
    private val receiptRepository: ReceiptRepository = MockReceiptRepository(),
    private val categoryRepository: CategoryRepository = MockCategoryRepository(),
    private val authRepository: AuthRepository = SupabaseAuthRepository(),
    private val receiptScanningService: ReceiptScanningService = MockReceiptScanningService(),
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
) {
    private val supportedCraTaxLines = listOf(
        TaxLine("8521", "Motor vehicle expenses", 0.0, 0),
        TaxLine("8810", "Business-use-of-home", 0.0, 0),
        TaxLine("33099", "Medical expenses", 0.0, 0),
        TaxLine("34900", "Donations", 0.0, 0),
        TaxLine("9270", "Office expenses", 0.0, 0),
        TaxLine("00000", "Non-deductible / personal expenses", 0.0, 0),
    )

    private var _taxLines = mutableStateListOf<TaxLine>()
    val taxLines: List<TaxLine> get() = _taxLines

    private var _expenses = mutableStateListOf<Expense>()
    val expenses: List<Expense> get() = _expenses

    private var _budgets = mutableStateListOf<Budget>()
    val budgets: List<Budget> get() = _budgets

    private var _scannedReceipt: ScannedReceipt? = null
    val scannedReceipt: ScannedReceipt? get() = _scannedReceipt

    private var _categories = mutableStateListOf<Category>()
    val categories: List<Category> get() = _categories
    // tax lines and categories

    private val observers = mutableListOf<() -> Unit>()

    init {
        loadCategories()
        loadExpenses()
        loadBudget()
        loadTaxLines()

        seedDatabase()
    }

    fun addObserver(observer: () -> Unit) {
        observers.add(observer)
    }

    private fun notifyObservers() {
        observers.forEach { it() }
    }

    fun loadTaxLines() {
        scope.launch {
            val data = taxRepository.getTaxLines()
            _taxLines.clear()
            _taxLines.addAll(data)
            notifyObservers()
        }
    }

    fun getTotalDeductible(): Double {
        return _taxLines
            .filter { it.lineNumber != "00000" }
            .sumOf { it.amount }
    }

    fun getTotalReceiptCount(): Int {
        var total = 0
        for (line in _taxLines) {
            total += line.receiptCount
        }
        return total
    }

    fun generateCSVData(): String {
        // TODO: Implement this
        val table = generateTaxTable()
        println(table)
        return table
    }

    fun generatePDFData(): String {
        // TODO: Implement this
        val table = generateTaxTable()
        println(table)
        return table
    }

    private fun generateTaxTable(): String {
        var table = "Line Number, Title, Amount, Receipts\n"
        for (line in _taxLines) {
            table += "${line.lineNumber}, ${line.title}, ${line.amount}, ${line.receiptCount} \n"
        }
        return table
    }

    fun loadExpenses() {
        scope.launch {
            val data = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(data)
            syncTaxLinesWithExpenses(data)
            notifyObservers()
        }
    }

    fun getTotalExpenses(): Double {
        return _expenses.sumOf { it.amount }
    }

    fun getBusinessExpenses(): Double {
        return _expenses.filter { it.taxCategory == "business" }.sumOf { it.amount }
    }

    fun getPersonalExpenses(): Double {
        return _expenses.filter { it.taxCategory == "personal" }.sumOf { it.amount }
    }

    fun updateExpense(expense: Expense) {
        scope.launch {
            val normalized = expense.copy(
                taxCategory = normalizeTaxCategory(expense.taxCategory),
                budgetCategory = normalizeBudgetCategory(expense.budgetCategory)
            )
            expenseRepository.saveExpense(normalized)
            val data = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(data)
            syncTaxLinesWithExpenses(data)
            notifyObservers()
        }
    }

    fun deleteExpense(expense: Expense) {
        scope.launch {
            expenseRepository.deleteExpense(expense)
            val data = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(data)
            syncTaxLinesWithExpenses(data)
            notifyObservers()
        }
    }

    suspend fun scanReceipt(imageBytes: ByteArray): Result<ScannedReceipt> {
        val result = receiptScanningService.scanReceipt(
            imageBytes = imageBytes,
            taxCategories = getTaxCategories(),
            taxLines = getCraTaxLinesForScanning(),
            budgetCategories = getBudgetCategories()
        )
        result.onSuccess { _scannedReceipt = it }
        return result
    }

    // Add the functions you need guys to handle the data
    fun loadScannedReceipt() {
        _scannedReceipt = receiptRepository.getScannedReceipt()
        notifyObservers()
    }

    fun loadCategories() {
        scope.launch {
            val data = categoryRepository.getCategories()
            _categories.clear()
            _categories.addAll(data)
            notifyObservers()
        }
    }

    fun loadBudget() {
        scope.launch {
            val data = budgetRepository.getBudgets()
            _budgets.clear()
            _budgets.addAll(data)
            notifyObservers()
        }
    }

    fun getTotalBudgetLimit(): Double {
        var total = 0.0
        for (budget in _budgets) {
            total += budget.limit
        }
        return total
    }
    fun getBudgetsWithActualSpent(): List<Budget> {
        return _budgets.map { budget ->
            val spent = _expenses
                .filter { it.budgetCategory == budget.name }
                .sumOf { it.amount }
            budget.copy(spent = spent)
        }
    }

    fun getTotalBudgetSpent(): Double {
        return getBudgetsWithActualSpent().sumOf { it.spent }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun addBudget(name: String, limit: Double, period: String, categoryId: String) {
        scope.launch {
            val newBudget = Budget(
                id = Uuid.random().toString(), // updated with uiud random to avoid collision
                name = name,
                limit = limit,
                spent = 0.0,
                period = period,
                categoryId = categoryId
            )
            budgetRepository.saveBudget(newBudget)
            val data = budgetRepository.getBudgets()
            _budgets.clear()
            _budgets.addAll(data)
            notifyObservers()
        }
    }

    fun deleteBudget(budget: Budget) {
        scope.launch {
            val affectedExpenses = _expenses.filter { it.budgetCategory == budget.name }
            for (expense in affectedExpenses) {
                val updated = expense.copy(budgetCategory = "Not assigned a budget")
                expenseRepository.saveExpense(updated)
            }

            budgetRepository.deleteBudget(budget)

            val expenseData = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(expenseData)

            val data = budgetRepository.getBudgets()
            _budgets.clear()
            _budgets.addAll(data)
            notifyObservers()
        }
    }

    fun updateBudget(updatedBudget: Budget) {
        scope.launch {
            budgetRepository.updateBudget(updatedBudget)
            val data = budgetRepository.getBudgets()
            _budgets.clear()
            _budgets.addAll(data)
            notifyObservers()
        }
    }

    fun getCategoryOptions() = budgetRepository.getAvailableCategories()
    fun getPeriodOptions() = budgetRepository.getAvailablePeriods()

    fun isBudgetNameTaken(name: String): Boolean {
        return _budgets.any { it.name.equals(name, true) }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun addExpense(receipt: ScannedReceipt) {
        scope.launch {
            val normalizedTaxCategory = normalizeTaxCategory(receipt.taxCategory)
            val normalizedBudgetCategory = normalizeBudgetCategory(receipt.budgetCategory)
            val newExpense = Expense(
                id = Uuid.random().toString(),
                date = receipt.date,
                merchant = receipt.merchant,
                amount = receipt.amount,
                taxCategory = normalizedTaxCategory,
                budgetCategory = normalizedBudgetCategory,
                description = receipt.items.joinToString(", ") { it.name },
                receiptImagePath = receipt.imagePath
            )
            expenseRepository.saveExpense(newExpense)
            val data = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(data)
            syncTaxLinesWithExpenses(data)
            notifyObservers()
        }
    }

    fun getTaxCategories(): List<String> {
        val categoryIds = _categories.map { it.id }
        return if (categoryIds.isNotEmpty()) categoryIds else listOf(
            "business",
            "personal",
            "medical",
            "charitable"
        )
    }

    fun getBudgetCategories(): List<String> {
        val budgetNames = _budgets.map { it.name }
        return if (budgetNames.isNotEmpty()) budgetNames else listOf("Not assigned a budget")
    }

    fun getCraTaxLinesForScanning(): List<TaxLine> {
        val existingByNumber = _taxLines.associateBy { it.lineNumber }
        return supportedCraTaxLines.map { supported ->
            val existing = existingByNumber[supported.lineNumber]
            if (existing != null) supported.copy(title = existing.title) else supported
        }
    }

    private suspend fun syncTaxLinesWithExpenses(expenses: List<Expense>) {
        val definitions = getCraTaxLinesForScanning().associateBy { it.lineNumber }
        val aggregates = mutableMapOf<String, Pair<Double, Int>>()

        for (expense in expenses) {
            val lineNumber = resolveTaxLineForExpense(expense)
            val current = aggregates[lineNumber] ?: (0.0 to 0)
            aggregates[lineNumber] = (current.first + expense.amount) to (current.second + 1)
        }

        val updatedLines = definitions.values.map { line ->
            val aggregate = aggregates[line.lineNumber] ?: (0.0 to 0)
            line.copy(amount = aggregate.first, receiptCount = aggregate.second)
        }.sortedBy { it.lineNumber }

        taxRepository.saveTaxLines(updatedLines)
        _taxLines.clear()
        _taxLines.addAll(updatedLines)
    }

    private fun normalizeTaxCategory(raw: String): String {
        val value = raw.trim()
        if (value.isBlank()) return getTaxCategories().first()

        val byId = _categories.firstOrNull { it.id.equals(value, ignoreCase = true) }?.id
        if (byId != null) return byId

        val byName = _categories.firstOrNull { it.name.equals(value, ignoreCase = true) }?.id
        if (byName != null) return byName

        val byExpenseCategory = _categories.firstOrNull {
            it.expenseCategory.equals(value, ignoreCase = true)
        }?.id
        if (byExpenseCategory != null) return byExpenseCategory

        return when (value.lowercase()) {
            "business", "business expense" -> "business"
            "personal" -> "personal"
            "medical", "health", "healthcare" -> "medical"
            "charitable", "charity", "donation", "donations" -> "charitable"
            else -> getTaxCategories().first()
        }
    }

    private fun normalizeBudgetCategory(raw: String): String {
        val budgets = getBudgetCategories()
        val value = raw.trim()

        if (value.isBlank()) return budgets.first()

        return budgets.firstOrNull { it.equals(value, ignoreCase = true) }
            ?: budgets.first()
    }

    private fun resolveTaxLineForExpense(expense: Expense): String {
        val category = normalizeTaxCategory(expense.taxCategory)
        val haystack = listOf(
            expense.merchant,
            expense.description,
            expense.budgetCategory
        ).joinToString(" ").lowercase()

        if (category == "medical") return "33099"
        if (category == "charitable") return "34900"
        if (category == "personal") return "00000"

        val isMotorVehicle = listOf(
            "fuel", "gas", "transport", "uber", "taxi", "parking", "vehicle", "auto", "car", "shell", "esso", "petro"
        ).any { haystack.contains(it) }
        if (isMotorVehicle) return "8521"

        val isHomeOffice = listOf(
            "home office", "rent", "mortgage", "utilities", "hydro", "internet", "workspace", "home"
        ).any { haystack.contains(it) }
        if (isHomeOffice) return "8810"

        return "9270"
    }

    // Supabase login
    suspend fun login(email: String, password: String): Boolean {
        return authRepository.login(email, password)
    }

    // Supabase signup
    suspend fun signUp(email: String, password: String): Boolean {
        return authRepository.signUp(email, password)
    }


    fun seedDatabase() {
        scope.launch {
            val currentCategories = categoryRepository.getCategories()
            if (currentCategories.isEmpty()) {
                val initialCategories = listOf(
                    Category("business", "Business Expense", "Business", true, "Claim 100%"),
                    Category("personal", "Personal", "Personal", false, null),
                    Category("medical", "Medical", "Medical", true, "Deductible over 3%"),
                    Category("charitable", "Charitable Donation", "Charitable", true, "Credits apply")
                )
                categoryRepository.saveCategories(initialCategories)
                loadCategories()
            }

            val currentExpenses = expenseRepository.getExpenses()
            if (currentExpenses.isEmpty()) {
                val initialExpenses = listOf(
                    Expense("1", "2026-01-24", "Tim Hortons", 12.50, "personal", "Dining Out", "Coffee & Donuts"),
                    Expense("2", "2026-01-23", "Staples", 89.99, "business", "Business Expenses", "Office Supplies"),
                    Expense("3", "2026-01-22", "Shell", 65.00, "business", "Fuel & Transport", "Fuel"),
                    Expense("4", "2026-01-21", "Steam", 123.45, "personal", "Entertainment", "Game"),
                    Expense("5", "2026-01-20", "Amazon.ca", 45.99, "business", "Business Expenses", "Tech Equipment")
                )
                initialExpenses.forEach { expenseRepository.saveExpense(it) }
                loadExpenses()
            }

            val currentBudgets = budgetRepository.getBudgets()
            if (currentBudgets.isEmpty()) {
                val initialBudgets = listOf(
                    Budget("business", "Business Expenses", 500.0, 0.0, "Monthly", "business"),
                    Budget("personal", "Personal Spending", 300.0, 0.0, "Monthly", "personal"),
                    Budget("dining", "Dining Out", 150.0, 0.0, "Monthly", "dining"),
                    Budget("fuel", "Fuel & Transport", 200.0, 0.0, "Monthly", "fuel")
                )

                initialBudgets.forEach {
                    budgetRepository.saveBudget(it)
                }
                loadBudget()
            }

            val currentTaxLines = taxRepository.getTaxLines()
            if (currentTaxLines.isEmpty()) {
                val initialLines = supportedCraTaxLines
                taxRepository.saveTaxLines(initialLines)
                loadTaxLines()
            }

            val expenseData = expenseRepository.getExpenses()
            _expenses.clear()
            _expenses.addAll(expenseData)
            syncTaxLinesWithExpenses(expenseData)
            notifyObservers()
        }
    }
}
