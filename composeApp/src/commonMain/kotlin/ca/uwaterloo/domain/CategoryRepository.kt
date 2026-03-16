package ca.uwaterloo.domain

interface CategoryRepository {
    suspend fun getCategories(): List<Category>
    suspend fun saveCategories(newCategories: List<Category>)
}
