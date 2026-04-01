package ca.uwaterloo.data

import ca.uwaterloo.domain.Category
import ca.uwaterloo.domain.CategoryRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseCategoryRepository : CategoryRepository {

    private val client = SupabaseClient.client

    override suspend fun getCategories(): List<Category> = withContext(Dispatchers.Default) {
        client.from("categories")
            .select()
            .decodeList<Category>()
    }

    override suspend fun saveCategories(newCategories: List<Category>) {
        withContext(Dispatchers.Default) {
            client.from("categories").upsert(newCategories)
        }
    }
}
