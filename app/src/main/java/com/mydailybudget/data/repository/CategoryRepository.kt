package com.mydailybudget.data.repository

import com.mydailybudget.data.local.dao.CategoryDao
import com.mydailybudget.data.local.entity.CategoryEntity
import com.mydailybudget.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val dao: CategoryDao) {

    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()

    fun getCategoriesByType(type: TransactionType): Flow<List<CategoryEntity>> =
        dao.getCategoriesByType(type)

    suspend fun getCategoryCount(): Int = dao.getCategoryCount()

    suspend fun addCategory(category: CategoryEntity) = dao.insert(category)

    suspend fun updateCategory(category: CategoryEntity) = dao.update(category)

    suspend fun deleteCategory(category: CategoryEntity) = dao.delete(category)
}
