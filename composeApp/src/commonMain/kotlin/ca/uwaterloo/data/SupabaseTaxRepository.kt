package ca.uwaterloo.data

import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.domain.TaxRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseTaxRepository : TaxRepository {

    private val client = SupabaseClient.client

    override suspend fun getTaxLines(): List<TaxLine> = withContext(Dispatchers.Default) {
        client.from("tax_lines")
            .select()
            .decodeList<TaxLine>()
    }
// try catch logging during sync implemented
    override suspend fun saveTaxLines(lines: List<TaxLine>) {
        withContext(Dispatchers.Default) {
            try {
                client.from("tax_lines").upsert(lines)
            } catch (e: Exception) {
                println("Tax Sync Error: ${e.message}")
            }
        }
    }
}
