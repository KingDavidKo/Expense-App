package ca.uwaterloo.domain

import androidx.compose.runtime.mutableStateListOf
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockReceiptScanningService
import ca.uwaterloo.data.SupabaseBudgetRepository
import ca.uwaterloo.data.SupabaseCategoryRepository
import ca.uwaterloo.data.SupabaseExpenseRepository
import ca.uwaterloo.data.SupabaseTaxRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import ca.uwaterloo.data.SupabaseAuthRepository
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.SYSTEM


class Model(
    private val taxRepository: TaxRepository = SupabaseTaxRepository(),
    private val budgetRepository: BudgetRepository = SupabaseBudgetRepository(),
    private val expenseRepository: ExpenseRepository = SupabaseExpenseRepository(),
    private val receiptRepository: ReceiptRepository = MockReceiptRepository(),
    private val categoryRepository: CategoryRepository = SupabaseCategoryRepository(),
    private val authRepository: AuthRepository = SupabaseAuthRepository(),
    private val receiptScanningService: ReceiptScanningService = MockReceiptScanningService(),
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
) {
    private val supportedCraTaxLines = listOf(
        TaxLine("8520", "Advertising"),
        TaxLine("8521", "Business"),
        TaxLine("8523", "Travel"),
        TaxLine("8710", "Utilities"),
        TaxLine("8810", "Home Office"),
        TaxLine("9060", "Shipping"),
        TaxLine("9270", "Office"),
        TaxLine("20800", "RRSP"),
        TaxLine("21400", "Childcare"),
        TaxLine("33099", "Medical"),
        TaxLine("34900", "Charitable"),
        TaxLine("0000", "Personal"),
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

//        seedDatabase()
    }

    fun addObserver(observer: () -> Unit) {
        observers.add(observer)
    }

    private fun notifyObservers() {
        observers.forEach { it() }
    }

    fun loadTaxLines() {
        scope.launch {
            try {
                if (authRepository.isLoggedIn()) {
                    val data = taxRepository.getTaxLines()
                    _taxLines.clear()
                    _taxLines.addAll(data)
                    notifyObservers()
                }
            } catch (e: Exception) {
                println("Load TaxLines Error: ${e.message}")
            }
        }
    }

    fun getTotalDeductible(): Double {
        return _taxLines
            .filter { it.lineNumber != "0000" }
            .sumOf { it.amount }
    }

    fun getTotalReceiptCount(): Int {
        var total = 0
        for (line in _taxLines) {
            total += line.receiptCount
        }
        return total
    }

    fun generateCSV(fullPath: String, lines: List<TaxLine>) {
        val table = generateTaxTable(lines)
        val path = fullPath.toPath()
        try {
            path.parent?.let { FileSystem.SYSTEM.createDirectories(it) }
            FileSystem.SYSTEM.write(path) {
                writeUtf8(table)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun generateTaxTable(lines: List<TaxLine>): String {
        var table = "Line Number, Title, Amount, Receipts\n"
        for (line in lines) {
            table += "${line.lineNumber}, ${line.title}, ${line.amount}, ${line.receiptCount}\n"
        }
        return table
    }

    fun getTaxLinesForRange(startDate: String, endDate: String): List<TaxLine> {
        val filtered = _expenses.filter { it.date in startDate..endDate }

        return filtered.groupBy { it.taxCategory.lowercase() }.map { (category, expensesInCategory) ->
            val dbLookup = _taxLines.find {
                it.title.equals(category, ignoreCase = true) || it.lineNumber == category
            }

            TaxLine(
                lineNumber = dbLookup?.lineNumber ?: "NA",
                title = dbLookup?.title ?: category.replaceFirstChar { it.uppercase() },
                amount = expensesInCategory.sumOf { it.amount },
                receiptCount = expensesInCategory.size
            )
        }
    }

    fun loadExpenses() {
        scope.launch {
            try {
                // Only fetch if we have a session
                if (authRepository.isLoggedIn()) {
                    val data = expenseRepository.getExpenses()
                    _expenses.clear()
                    _expenses.addAll(data)
                    syncTaxLinesWithExpenses(data)
                    notifyObservers()
                }
            } catch (e: Exception) {
                println("Load Expenses Error: ${e.message}")
            }
        }
    }

    fun refreshAllData() {
        loadExpenses()
        loadCategories()
        loadBudget()
        loadTaxLines()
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
                craTaxLineNumber = normalizeCraTaxLineNumber(expense.craTaxLineNumber),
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

    suspend fun generateReceiptsZip(
        fullPath: String,
        startDate: String,
        endDate: String
    ) = withContext(Dispatchers.IO) {
        val expensesToExport = _expenses.filter {
            it.date in startDate..endDate && !it.receiptImagePath.isNullOrBlank()
        }

        if (expensesToExport.isEmpty()) throw Exception("No images found for this period.")

        val tempDir = fullPath.toPath().parent!!.div("temp_receipts_export")
        FileSystem.SYSTEM.createDirectories(tempDir)
        val localFiles = mutableListOf<String>()

        try {
            val repo = expenseRepository as? SupabaseExpenseRepository

            expensesToExport.forEach { expense ->
                val bytes = repo?.downloadReceiptImage(expense.receiptImagePath!!)
                if (bytes != null) {
                    val fileName = "${expense.merchant.replace(" ", "_")}_${expense.date}_${expense.id.take(4)}.jpg"
                    val filePath = tempDir.div(fileName)

                    FileSystem.SYSTEM.write(filePath) { write(bytes) }
                    localFiles.add(filePath.toString())
                }
            }

            if (localFiles.isNotEmpty()) {
                ca.uwaterloo.utils.ZipUtils.zipFiles(localFiles, fullPath)
            } else {
                throw Exception("Failed to download any images from cloud storage.")
            }
        } finally {
            FileSystem.SYSTEM.deleteRecursively(tempDir)
        }
    }

    // Add the functions you need guys to handle the data
    fun loadScannedReceipt() {
        _scannedReceipt = receiptRepository.getScannedReceipt()
        notifyObservers()
    }

    fun loadCategories() {
        scope.launch {
            try {
                if (authRepository.isLoggedIn()) {
                    val data = categoryRepository.getCategories()
                    _categories.clear()
                    _categories.addAll(data)
                    notifyObservers()
                }
            } catch (e: Exception) {
                println("Load Categories Error: ${e.message}")
            }
        }
    }

    fun loadBudget() {
        scope.launch {
            try {
                if (authRepository.isLoggedIn()) {
                    val data = budgetRepository.getBudgets()
                    _budgets.clear()
                    _budgets.addAll(data)
                    notifyObservers()
                }
            } catch (e: Exception) {
                println("Load Budgets Error: ${e.message}")
            }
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
            try {
                val expenseId = Uuid.random().toString()
                var remoteImageUrl: String? = null

                // Handle image upload
                receipt.imagePath?.let { localPathString ->
                    try {
                        val path = localPathString.toPath()
                        if (FileSystem.SYSTEM.exists(path)) {
                            val imageBytes = FileSystem.SYSTEM.read(path) { readByteArray() }
                            val repo = expenseRepository as? SupabaseExpenseRepository
                            remoteImageUrl = repo?.uploadReceiptImage(expenseId, imageBytes)
                        }
                    } catch (imageError: Exception) {
                        println("Image upload failed: ${imageError.message}")
                    }
                }

                val newExpense = Expense(
                    id = expenseId,
                    date = receipt.date,
                    merchant = receipt.merchant,
                    amount = receipt.amount,
                    taxCategory = normalizeTaxCategory(receipt.taxCategory),
                    craTaxLineNumber = normalizeCraTaxLineNumber(receipt.craTaxLineNumber),
                    budgetCategory = normalizeBudgetCategory(receipt.budgetCategory),
                    description = receipt.items.joinToString(", ") { it.name },
                    receiptImagePath = remoteImageUrl
                )

                expenseRepository.saveExpense(newExpense)

                val data = expenseRepository.getExpenses()
                _expenses.clear()
                _expenses.addAll(data)
                notifyObservers()

                syncTaxLinesWithExpenses(data)

            } catch (e: Exception) {
                println("Upload/Save Failed: ${e.message}")
            }
        }
    }

    suspend fun uploadImage(imageId: String, bytes: ByteArray): String? {
        val repo = expenseRepository as? SupabaseExpenseRepository
        return repo?.uploadReceiptImage(imageId, bytes)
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
        return listOf("None") + budgetNames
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

        // Get the current user ID from Supabase
        val currentUserId = authRepository.getCurrentUserId()

        for (expense in expenses) {
            val lineNumber = if (expense.craTaxLineNumber.isNotBlank()
                && definitions.containsKey(expense.craTaxLineNumber)
            ) {
                expense.craTaxLineNumber
            } else {
                "0000"
            }
            val current = aggregates[lineNumber] ?: (0.0 to 0)
            aggregates[lineNumber] = (current.first + expense.amount) to (current.second + 1)
        }

        val updatedLines = definitions.values.map { line ->
            val aggregate = aggregates[line.lineNumber] ?: (0.0 to 0)
            TaxLine(
                lineNumber = line.lineNumber,
                title = line.title,
                amount = aggregate.first,
                receiptCount = aggregate.second,
                userId = currentUserId
            )
        }.sortedBy { it.lineNumber }

        _taxLines.clear()
        _taxLines.addAll(updatedLines)

        try {
            taxRepository.saveTaxLines(updatedLines)
        } catch (e: Exception) {
            println("Tax Sync Error: ${e.message}")
        }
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

        if (value.isBlank() || value.equals("None", ignoreCase = true)) return ""

        return budgets.firstOrNull { it.equals(value, ignoreCase = true) }
            ?: ""
    }

    private fun normalizeCraTaxLineNumber(raw: String): String {
        val value = raw.trim().lowercase()

        // If we already have a valid numeric CRA code, keep it
        if (value.matches(Regex("\\d+"))) return value

        // Map category names to actual CRA Line Numbers
        return when (value) {
            "medical", "health" -> "33099"  // Official CRA code for Medical
            "business"          -> "8521"   // Example Business code
            "charitable"        -> "34900"  // Official CRA code for Donations
            else -> "0000"                  // Fallback to Personal
        }
    }

    // Supabase login
    suspend fun login(email: String, password: String): Boolean {
        val success = authRepository.login(email, password)
        if (success) {
            seedDatabase()
        }
        return success
    }

    // Supabase signup
    suspend fun signUp(email: String, password: String): Boolean {
        return authRepository.signUp(email, password)
    }

    // Supabase password reset
    suspend fun resetPassword(email: String): Boolean {
        return try {
            authRepository.resetPassword(email)
            true
        } catch (e: Exception) {
            println("Reset request failed: ${e.message}")
            false
        }
    }

    suspend fun verifyResetCode(email: String, code: String): Boolean {
        return try {
            authRepository.verifyResetCode(email, code)
            true
        } catch (e: Exception) {
            println("Verification failed: ${e.message}")
            false
        }
    }

    suspend fun updateUserPassword(newPassword: String): Boolean {
        return try {
            authRepository.updateUserPassword(newPassword)
            true
        } catch (e: Exception) {
            println("Update failed: ${e.message}")
            false
        }
    }

    fun seedDatabase() {
        scope.launch(Dispatchers.IO) {
            try {
                val userId = authRepository.getCurrentUserId()
                if (userId == null) {
                    println("DEBUG: Seed skipped - No authenticated user found.")
                    return@launch
                }
                val userCategories = categoryRepository.getCategories().filter { it.userId == userId }
//                val currentCategories = categoryRepository.getCategories()
                if (userCategories.isEmpty() /*currentCategories.isEmpty()*/) {
                    val initialCategories = listOf(
                        Category("business", "Business Expense", "Business", true, "Claim 100%"),
                        Category("personal", "Personal", "Personal", false, null),
                        Category("medical", "Medical", "Medical", true, "Deductible over 3%"),
                        Category("charitable", "Charitable Donation", "Charitable", true, "Credits apply")
                    ).map { it.copy(userId = userId) }
                    categoryRepository.saveCategories(initialCategories)
                }

                val currentTaxLines = taxRepository.getTaxLines()
                if (currentTaxLines.isEmpty()) {
                    println("DEBUG: Tax lines empty. User: $userId")

                    val personalizedTaxes = supportedCraTaxLines.map { it.copy(userId = userId) }
                    taxRepository.saveTaxLines(personalizedTaxes)
                }

                withContext(Dispatchers.Main) {
                    loadCategories()
                    loadTaxLines()
                    notifyObservers()
                    println("DEBUG: Database seeding and UI refresh complete.")
                }

            } catch (e: Exception) {
                println("DEBUG ERROR: seedDatabase failed: ${e.message}")
            }
        }
    }
}