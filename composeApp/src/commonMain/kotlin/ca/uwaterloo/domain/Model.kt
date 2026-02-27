package ca.uwaterloo.domain

import ca.uwaterloo.data.MockTaxRepository

class Model (
    private val taxRepository: TaxRepository = MockTaxRepository()
    // Add your stuff here guys
) {
    private var _taxLines: List<TaxLine> = emptyList()
    val taxLines: List<TaxLine> get() = _taxLines
    // Add your stuff here guys

    private val observers = mutableListOf<() -> Unit>()

    fun addObserver(observer: () -> Unit) {
        observers.add(observer)
    }

    private fun notifyObservers() {
        observers.forEach { it() }
    }

    //Add the functions you need guys to handle the data
    fun loadTaxData() {
        _taxLines = taxRepository.getTaxLines()
        notifyObservers();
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
}
