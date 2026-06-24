package com.mydailybudget.data.repository

import com.mydailybudget.data.local.dao.BudgetDao
import com.mydailybudget.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val dao: BudgetDao) {

    val allBudgets: Flow<List<BudgetEntity>> = dao.getAllBudgets()

    suspend fun setBudget(budget: BudgetEntity) = dao.upsert(budget)

    suspend fun deleteBudget(budget: BudgetEntity) = dao.delete(budget)
}
