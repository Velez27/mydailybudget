package com.mydailybudget.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mydailybudget.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [Index("categoryId"), Index("date")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val description: String = "",
    val categoryId: Long,
    val type: TransactionType,
    val date: Long,
    val createdAt: Long = System.currentTimeMillis()
)
