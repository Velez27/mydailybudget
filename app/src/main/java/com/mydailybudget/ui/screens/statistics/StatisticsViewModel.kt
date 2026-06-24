package com.mydailybudget.ui.screens.statistics

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mydailybudget.data.local.AppDatabase
import com.mydailybudget.data.local.entity.BudgetEntity
import com.mydailybudget.data.repository.BudgetRepository
import com.mydailybudget.data.repository.CategoryRepository
import com.mydailybudget.data.repository.TransactionRepository
import com.mydailybudget.domain.model.TransactionType
import com.mydailybudget.ui.components.charts.BudgetComparison
import com.mydailybudget.ui.components.charts.DailyAmount
import com.mydailybudget.ui.components.charts.DonutSlice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class StatsPeriod { WEEK, MONTH, THREE_MONTHS, YEAR }

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val transactionRepository = TransactionRepository(database.transactionDao())
    private val categoryRepository = CategoryRepository(database.categoryDao())
    private val budgetRepository = BudgetRepository(database.budgetDao())

    private val zone = ZoneId.systemDefault()

    private val _donutPeriod = MutableStateFlow(StatsPeriod.MONTH)
    val donutPeriod: StateFlow<StatsPeriod> = _donutPeriod.asStateFlow()

    private val _linePeriod = MutableStateFlow(StatsPeriod.MONTH)
    val linePeriod: StateFlow<StatsPeriod> = _linePeriod.asStateFlow()

    // Donut chart
    val donutSlices: StateFlow<List<DonutSlice>> = _donutPeriod
        .flatMapLatest { period ->
            val (start, end) = getDateRange(period)
            transactionRepository.getTransactionsByDate(start, end)
        }
        .map { transactions ->
            transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .groupBy { it.category }
                .map { (category, txns) ->
                    val color = try { Color(android.graphics.Color.parseColor(category.colorHex)) } catch (_: Exception) { Color.Gray }
                    DonutSlice(label = category.name, value = txns.sumOf { it.transaction.amount }, color = color)
                }
                .sortedByDescending { it.value }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Line chart
    val dailyAmounts: StateFlow<List<DailyAmount>> = _linePeriod
        .flatMapLatest { period ->
            val (start, end) = getDateRange(period)
            transactionRepository.getTransactionsByDate(start, end)
        }
        .map { transactions ->
            val (start, _) = getDateRange(_linePeriod.value)
            val startDate = Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
            fillGaps(transactions, startDate, LocalDate.now())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Budget comparisons
    private val currentMonthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
    private val currentMonthEnd = LocalDate.now().atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()

    val budgetComparisons: StateFlow<List<BudgetComparison>> = combine(
        categoryRepository.getCategoriesByType(TransactionType.EXPENSE),
        budgetRepository.allBudgets,
        transactionRepository.getTransactionsByDate(currentMonthStart, currentMonthEnd)
    ) { categories, budgets, transactions ->
        val expenseByCategory = transactions
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .groupBy { it.transaction.categoryId }
            .mapValues { (_, txns) -> txns.sumOf { it.transaction.amount } }

        categories.map { category ->
            val budget = budgets.find { it.categoryId == category.id }
            BudgetComparison(
                categoryId = category.id,
                categoryName = category.name,
                iconName = category.iconName,
                colorHex = category.colorHex,
                budgetAmount = budget?.monthlyAmount ?: 0.0,
                actualAmount = expenseByCategory[category.id] ?: 0.0
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDonutPeriod(period: StatsPeriod) { _donutPeriod.value = period }
    fun setLinePeriod(period: StatsPeriod) { _linePeriod.value = period }

    fun setBudget(categoryId: Long, amount: Double) {
        viewModelScope.launch {
            budgetRepository.setBudget(BudgetEntity(categoryId = categoryId, monthlyAmount = amount))
        }
    }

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
        transactions: List<com.mydailybudget.data.local.entity.TransactionWithCategory>,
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
