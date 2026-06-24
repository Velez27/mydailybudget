package com.mydailybudget.data.repository

import com.mydailybudget.data.local.dao.TransactionDao
import com.mydailybudget.data.local.entity.TransactionEntity
import com.mydailybudget.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {

    val allTransactions: Flow<List<TransactionWithCategory>> =
        dao.getAllTransactionsWithCategory()

    fun getRecentTransactions(limit: Int = 5): Flow<List<TransactionWithCategory>> =
        dao.getRecentTransactionsWithCategory(limit)

    fun getTransactionsByDate(startOfDay: Long, endOfDay: Long): Flow<List<TransactionWithCategory>> =
        dao.getTransactionsByDate(startOfDay, endOfDay)

    val totalIncome: Flow<Double> = dao.getTotalIncome()

    val totalExpenses: Flow<Double> = dao.getTotalExpenses()

    suspend fun addTransaction(transaction: TransactionEntity) = dao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) = dao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) = dao.delete(transaction)
}
