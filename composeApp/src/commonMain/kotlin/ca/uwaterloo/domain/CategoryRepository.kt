package ca.uwaterloo.domain

interface CategoryRepository {
    fun getCategories(): List<Category>
}