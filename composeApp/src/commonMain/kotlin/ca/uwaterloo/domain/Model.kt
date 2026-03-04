package ca.uwaterloo.domain

import ca.uwaterloo.data.MockCategoryRepository
import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockReceiptRepository
import ca.uwaterloo.data.MockTaxRepository
import ca.uwaterloo.data.MockBudgetRepository

class Model(
    private val taxRepository: TaxRepository = MockTaxRepository(),
    private val budgetRepository: BudgetRepository = MockBudgetRepository(),
    private val expenseRepository: ExpenseRepository = MockExpenseRepository(),
    private val receiptRepository: ReceiptRepository = MockReceiptRepository(),
    private val categoryRepository: CategoryRepository = MockCategoryRepository()
    // Add your stuff here guys
) {
    private var _taxLines: List<TaxLine> = emptyList()
    val taxLines: List<TaxLine> get() = _taxLines

    private var _expenses: List<Expense> = emptyList()
    val expenses: List<Expense> get() = _expenses

    private var _budgets: List<Budget> = emptyList()
    val budgets: List<Budget> get() = _budgets

    private var _scannedReceipt: ScannedReceipt? = null
    val scannedReceipt: ScannedReceipt? get() = _scannedReceipt

    private var _categories: List<Category> = emptyList()
    val categories: List<Category> get() = _categories
    // tax lines and categories

    private val observers = mutableListOf<() -> Unit>()

    fun addObserver(observer: () -> Unit) {
        observers.add(observer)
    }

    private fun notifyObservers() {
        observers.forEach { it() }
    }

    fun loadTaxData() {
        _taxLines = taxRepository.getTaxLines()
        notifyObservers()
    }

    fun getTotalDeductible(): Double {
        var total = 0.0
        for (line in _taxLines) {
            total += line.amount
        }
        return total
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
        _expenses = expenseRepository.getExpenses()
        notifyObservers()
    }

    fun getTotalExpenses(): Double {
        return _expenses.sumOf { it.amount }
    }

    fun getBusinessExpenses(): Double {
        return _expenses.filter { it.taxCategory == "Business" }.sumOf { it.amount }
    }

    fun getPersonalExpenses(): Double {
        return _expenses.filter { it.taxCategory == "Personal" }.sumOf { it.amount }
    }

    // Add the functions you need guys to handle the data
    fun loadScannedReceipt() {
        _scannedReceipt = receiptRepository.getScannedReceipt()
        notifyObservers()
    }

    fun loadCategories() {
        _categories = categoryRepository.getCategories()
        notifyObservers()
    }

    fun loadBudget() {
        _budgets = budgetRepository.getBudgets()
        notifyObservers()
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

    fun addBudget(name: String, limit: Double, period: String, categoryId: String) {
        val newBudget = Budget(
            id = (budgets.size + 1).toString(),
            name = name,
            limit = limit,
            spent = 0.0,
            period = period,
            categoryId = categoryId
        )
        budgetRepository.saveBudget(newBudget)
        _budgets = budgetRepository.getBudgets()
        notifyObservers()
    }

    fun getCategoryOptions() = budgetRepository.getAvailableCategories()
    fun getPeriodOptions() = budgetRepository.getAvailablePeriods()

    fun isBudgetNameTaken(name: String): Boolean {
        return _budgets.any { it.name.equals(name, true) }
    }

    fun addExpense(receipt: ScannedReceipt) {
        val newExpense = Expense(
            id = (_expenses.size + 1).toString(),
            date = receipt.date,
            merchant = receipt.merchant,
            amount = receipt.amount,
            taxCategory = receipt.taxCategory,
            budgetCategory = receipt.budgetCategory,
            description = receipt.items.joinToString(", ") { it.name }
        )
        expenseRepository.saveExpense(newExpense)
        _expenses = expenseRepository.getExpenses()
        notifyObservers()
    }

    fun getTaxCategories(): List<String> = listOf("Business", "Personal", "Medical", "Charitable")

    fun getBudgetCategories(): List<String> = _budgets.map { it.name }
}
