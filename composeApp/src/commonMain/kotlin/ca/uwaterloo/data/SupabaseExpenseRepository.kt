package ca.uwaterloo.data

import ca.uwaterloo.domain.Expense
import ca.uwaterloo.domain.ExpenseRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.IO

class SupabaseExpenseRepository : ExpenseRepository {

    private val client = SupabaseClient.client

    override suspend fun getExpenses(): List<Expense> = withContext(Dispatchers.Default) {
        client.from("expenses")
            .select()
            .decodeList<Expense>()
    }

    override suspend fun saveExpense(expense: Expense) {
        withContext(Dispatchers.Default) {
            client.from("expenses").upsert(expense)
        }
    }

    override suspend fun deleteExpense(expense: Expense) {
        withContext(Dispatchers.Default) {
            client.from("expenses").delete {
                filter {
                    eq("id", expense.id)
                }
            }
        }
    }

    suspend fun uploadReceiptImage(expenseId: String, imageBytes: ByteArray): String {
        return withContext(Dispatchers.IO) { // image helper func for upload
            val bucket = client.storage.from("receipts")
            val fileName = "$expenseId.jpg"

            // Pushing the actual file to the Storage Bucket
            bucket.upload(fileName, imageBytes) {
                upsert = true
            }

            // Getting the public URL so the DB can "point" to it
            bucket.publicUrl(fileName)
        }
    }

    suspend fun downloadReceiptImage(remotePath: String): ByteArray? {
        return withContext(Dispatchers.IO) { // image helper func for download
            try {
                val fileName = remotePath.substringAfterLast("/")
                val bucket = client.storage.from("receipts")
                bucket.downloadPublic(fileName)
            } catch (e: Exception) {
                println("Download failed for $remotePath: ${e.message}")
                null
            }
        }
    }
}