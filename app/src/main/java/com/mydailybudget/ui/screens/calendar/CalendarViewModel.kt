package com.mydailybudget.ui.screens.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mydailybudget.data.local.AppDatabase
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.data.repository.TransactionRepository
import com.mydailybudget.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TransactionRepository(
        AppDatabase.getInstance(application).transactionDao()
    )

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow<LocalDate?>(LocalDate.now())
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

    private val zone = ZoneId.systemDefault()

    val monthTransactions: StateFlow<List<TransactionWithCategory>> = _currentMonth
        .flatMapLatest { month ->
            val start = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val end = month.atEndOfMonth().atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
            repository.getTransactionsByDate(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val daysWithTransactions: StateFlow<Map<Int, Set<TransactionType>>> = monthTransactions
        .map { transactions ->
            transactions.groupBy {
                Instant.ofEpochMilli(it.transaction.date).atZone(zone).toLocalDate().dayOfMonth
            }.mapValues { (_, txns) ->
                txns.map { it.transaction.type }.toSet()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val selectedDateTransactions: StateFlow<List<TransactionWithCategory>> = combine(
        monthTransactions, _selectedDate
    ) { transactions, date ->
        if (date == null) return@combine emptyList()
        val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
        transactions.filter { it.transaction.date in dayStart..dayEnd }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
        _selectedDate.value = null
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
        _selectedDate.value = null
    }

    fun selectDate(day: Int) {
        _selectedDate.value = _currentMonth.value.atDay(day)
    }
}
