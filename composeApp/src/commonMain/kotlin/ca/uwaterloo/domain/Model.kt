package ca.uwaterloo.domain

import ca.uwaterloo.data.MockExpenseRepository
import ca.uwaterloo.data.MockTaxRepository

class Model(
    private val taxRepository: TaxRepository = MockTaxRepository(),
    private val expenseRepository: ExpenseRepository = MockExpenseRepository()
    // Add your stuff here guys
) {
    private var _taxLines: List<TaxLine> = emptyList()
    val taxLines: List<TaxLine> get() = _taxLines

    private var _expenses: List<Expense> = emptyList()
    val expenses: List<Expense> get() = _expenses
    // Add your stuff here guys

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

    // Add the functions you need guys to handle the data
    fun loadExpenses() {
        _expenses = expenseRepository.getExpenses()
        notifyObservers()
    }

    fun getTotalExpenses(): Double {
        return _expenses.sumOf { it.amount }
    }

    fun getBusinessExpenses(): Double {
        return _expenses.filter { it.category == "Business" }.sumOf { it.amount }
    }

    fun getPersonalExpenses(): Double {
        return _expenses.filter { it.category == "Personal" }.sumOf { it.amount }
    }
}
