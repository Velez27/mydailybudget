package com.mydailybudget.ui.screens.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mydailybudget.data.local.AppDatabase
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.data.repository.TransactionRepository
import com.mydailybudget.domain.model.TransactionType
import com.mydailybudget.ui.components.charts.DailyAmount
import com.mydailybudget.ui.components.charts.DonutSlice
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class StatsPeriod { WEEK, MONTH, THREE_MONTHS, YEAR }

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TransactionRepository(
        AppDatabase.getInstance(application).transactionDao()
    )

    private val zone = ZoneId.systemDefault()

    private val _donutPeriod = MutableStateFlow(StatsPeriod.MONTH)
    val donutPeriod: StateFlow<StatsPeriod> = _donutPeriod.asStateFlow()

    private val _linePeriod = MutableStateFlow(StatsPeriod.MONTH)
    val linePeriod: StateFlow<StatsPeriod> = _linePeriod.asStateFlow()

    val donutSlices: StateFlow<List<DonutSlice>> = _donutPeriod
        .flatMapLatest { period ->
            val (start, end) = getDateRange(period)
            repository.getTransactionsByDate(start, end)
        }
        .map { transactions ->
            transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .groupBy { it.category }
                .map { (category, txns) ->
                    val color = try {
                        Color(android.graphics.Color.parseColor(category.colorHex))
                    } catch (_: Exception) { Color.Gray }
                    DonutSlice(
                        label = category.name,
                        value = txns.sumOf { it.transaction.amount },
                        color = color
                    )
                }
                .sortedByDescending { it.value }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyAmounts: StateFlow<List<DailyAmount>> = _linePeriod
        .flatMapLatest { period ->
            val (start, end) = getDateRange(period)
            repository.getTransactionsByDate(start, end)
        }
        .map { transactions ->
            val (start, _) = getDateRange(_linePeriod.value)
            val startDate = Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
            val endDate = LocalDate.now()
            fillGaps(transactions, startDate, endDate)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDonutPeriod(period: StatsPeriod) { _donutPeriod.value = period }
    fun setLinePeriod(period: StatsPeriod) { _linePeriod.value = period }

    private fun getDateRange(period: StatsPeriod): Pair<Long, Long> {
        val now = LocalDate.now()
        val start = when (period) {
            StatsPeriod.WEEK -> now.minusWeeks(1)
            StatsPeriod.MONTH -> now.minusMonths(1)
            StatsPeriod.THREE_MONTHS -> now.minusMonths(3)
            StatsPeriod.YEAR -> now.minusYears(1)
        }
        return Pair(
            start.atStartOfDay(zone).toInstant().toEpochMilli(),
            now.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
        )
    }

    private fun fillGaps(
        transactions: List<TransactionWithCategory>,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DailyAmount> {
        val grouped = transactions.groupBy {
            Instant.ofEpochMilli(it.transaction.date).atZone(zone).toLocalDate()
        }
        return generateSequence(startDate) { it.plusDays(1) }
            .takeWhile { !it.isAfter(endDate) }
            .map { date ->
                val dayTxns = grouped[date] ?: emptyList()
                DailyAmount(
                    date = date,
                    income = dayTxns.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount },
                    expense = dayTxns.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount }
                )
            }
            .toList()
    }
}
