package com.mydailybudget.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val categoryId: Long,
    val monthlyAmount: Double,
    val createdAt: Long = System.currentTimeMillis()
)
