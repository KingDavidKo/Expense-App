package ca.uwaterloo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ReceiptTest {
    @Test
    fun receiptItemInstantiationTest() {
        val item = ReceiptItem(name = "Coffee", price = 4.25)
        assertEquals("Coffee", item.name)
        assertEquals(4.25, item.price)
    }

    @Test
    fun scannedReceiptInstantiationTest() {
        val receipt = ScannedReceipt(
            merchant = "Tim Hortons",
            amount = 12.50,
            date = "2026-03-31",
            taxCategory = "personal",
            craTaxLineNumber = "",
            budgetCategory = "Dining",
            creditCard = "**** 1234",
            items = listOf(ReceiptItem("Coffee", 4.25), ReceiptItem("Sandwich", 8.25)),
            imagePath = "/tmp/tims.jpg"
        )
        // testing the fields of a receipt
        assertEquals("Tim Hortons", receipt.merchant)
        assertEquals(12.50, receipt.amount)
        assertEquals("2026-03-31", receipt.date)
        assertEquals("personal", receipt.taxCategory)
        assertEquals("Dining", receipt.budgetCategory)
        assertEquals("**** 1234", receipt.creditCard)
        assertEquals(2, receipt.items.size)
        assertEquals("/tmp/tims.jpg", receipt.imagePath)
    }
}
