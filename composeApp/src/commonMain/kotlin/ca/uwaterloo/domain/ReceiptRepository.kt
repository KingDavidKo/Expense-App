package ca.uwaterloo.domain

interface ReceiptRepository {
    fun getScannedReceipt(): ScannedReceipt
}
