package ca.uwaterloo.data

import ca.uwaterloo.domain.ReceiptItem
import ca.uwaterloo.domain.ReceiptRepository
import ca.uwaterloo.domain.ScannedReceipt

class MockReceiptRepository : ReceiptRepository {
    override fun getScannedReceipt(): ScannedReceipt = ScannedReceipt(
        merchant = "Canadian Tire",
        amount = 157.89,
        date = "2026-01-26",
        taxCategory = "business",
        craTaxLineNumber = "8521",
        budgetCategory = "Fuel & Transport",
        creditCard = "**** 4532",
        items = listOf(
            ReceiptItem("Winter Tires", 139.99),
            ReceiptItem("Installation", 15.00),
            ReceiptItem("Tax", 2.90)
        )
    )
} // mock receipt data (tested)
