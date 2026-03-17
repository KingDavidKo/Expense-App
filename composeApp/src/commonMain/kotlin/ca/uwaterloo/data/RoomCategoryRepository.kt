package ca.uwaterloo.data

import ca.uwaterloo.data.dao.CategoryDao
import ca.uwaterloo.data.entity.toDomain
import ca.uwaterloo.data.entity.toEntity
import ca.uwaterloo.domain.Category
import ca.uwaterloo.domain.CategoryRepository

class RoomCategoryRepository(private val categoryDao: CategoryDao) : CategoryRepository {
    override suspend fun getCategories(): List<Category> {
        return categoryDao.getAllCategories().map { it.toDomain() }
    }

    override suspend fun saveCategories(newCategories: List<Category>) {
        categoryDao.insertCategories(newCategories.map { it.toEntity() })
    }
}
