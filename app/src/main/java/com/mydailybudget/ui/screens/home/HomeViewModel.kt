package com.mydailybudget.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mydailybudget.data.local.AppDatabase
import com.mydailybudget.data.local.PreferencesManager
import com.mydailybudget.data.local.ThemeMode
import com.mydailybudget.data.local.entity.CategoryEntity
import com.mydailybudget.data.local.entity.TransactionEntity
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.data.repository.CategoryRepository
import com.mydailybudget.data.repository.TransactionRepository
import com.mydailybudget.domain.model.TransactionType
import com.mydailybudget.util.ReminderManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)
    private val database = AppDatabase.getInstance(application)
    private val transactionRepository = TransactionRepository(database.transactionDao())
    private val categoryRepository = CategoryRepository(database.categoryDao())

    val language: StateFlow<String> = preferencesManager.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val themeMode: StateFlow<ThemeMode> = preferencesManager.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val totalIncome: StateFlow<Double> = transactionRepository.totalIncome
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = transactionRepository.totalExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val recentTransactions: StateFlow<List<TransactionWithCategory>> =
        transactionRepository.getRecentTransactions(5)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<CategoryEntity>> =
        categoryRepository.allCategories
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setLanguage(lang: String) {
        viewModelScope.launch { preferencesManager.setLanguage(lang) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun addTransaction(
        amount: Double,
        categoryId: Long,
        type: TransactionType,
        description: String,
        date: Long
    ) {
        viewModelScope.launch {
            transactionRepository.addTransaction(
                TransactionEntity(
                    amount = amount,
                    categoryId = categoryId,
                    type = type,
                    description = description,
                    date = date
                )
            )
        }
    }

    fun updateTransaction(
        id: Long,
        amount: Double,
        categoryId: Long,
        type: TransactionType,
        description: String,
        date: Long
    ) {
        viewModelScope.launch {
            transactionRepository.updateTransaction(
                TransactionEntity(
                    id = id,
                    amount = amount,
                    categoryId = categoryId,
                    type = type,
                    description = description,
                    date = date
                )
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }

    fun restoreTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.addTransaction(transaction)
        }
    }

    fun addCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.addCategory(category)
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category)
        }
    }

    // Reminders
    private val reminderManager = ReminderManager(application)

    init {
        viewModelScope.launch {
            val enabled = preferencesManager.reminderEnabled.first()
            if (enabled) {
                val hour = preferencesManager.reminderHour.first()
                val minute = preferencesManager.reminderMinute.first()
                reminderManager.schedule(hour, minute)
            }
        }
    }

    val reminderEnabled: StateFlow<Boolean> = preferencesManager.reminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val reminderHour: StateFlow<Int> = preferencesManager.reminderHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

    val reminderMinute: StateFlow<Int> = preferencesManager.reminderMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val reminderMessage: StateFlow<String> = preferencesManager.reminderMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setReminderEnabled(enabled)
            if (enabled) {
                val hour = preferencesManager.reminderHour.first()
                val minute = preferencesManager.reminderMinute.first()
                reminderManager.schedule(hour, minute)
            } else {
                reminderManager.cancel()
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesManager.setReminderTime(hour, minute)
            if (preferencesManager.reminderEnabled.first()) {
                reminderManager.schedule(hour, minute)
            }
        }
    }

    fun setReminderMessage(message: String) {
        viewModelScope.launch {
            preferencesManager.setReminderMessage(message)
        }
    }
}
