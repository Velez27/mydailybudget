package com.mydailybudget.ui.screens.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mydailybudget.R
import com.mydailybudget.ui.components.charts.BudgetChart
import com.mydailybudget.ui.components.charts.DonutChart
import com.mydailybudget.ui.components.charts.LineChart

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatisticsContent(
    viewModel: StatisticsViewModel,
    modifier: Modifier = Modifier
) {
    val donutSlices by viewModel.donutSlices.collectAsStateWithLifecycle()
    val donutPeriod by viewModel.donutPeriod.collectAsStateWithLifecycle()
    val dailyAmounts by viewModel.dailyAmounts.collectAsStateWithLifecycle()
    val linePeriod by viewModel.linePeriod.collectAsStateWithLifecycle()
    val budgetComparisons by viewModel.budgetComparisons.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(R.string.stats_categories, R.string.stats_trends, R.string.stats_budget)

    var budgetDialogCategoryId by remember { mutableStateOf<Long?>(null) }
    var budgetDialogCategoryName by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, labelRes ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = {
                        Text(
                            text = stringResource(labelRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                PeriodSelector(selected = donutPeriod, onSelect = { viewModel.setDonutPeriod(it) })
                Spacer(modifier = Modifier.height(16.dp))
                if (donutSlices.isEmpty()) {
                    EmptyState(stringResource(R.string.no_data_expenses))
                } else {
                    DonutChart(slices = donutSlices, centerLabel = stringResource(R.string.total_expenses_label))
                }
            }
            1 -> {
                PeriodSelector(selected = linePeriod, onSelect = { viewModel.setLinePeriod(it) })
                Spacer(modifier = Modifier.height(16.dp))
                if (dailyAmounts.isEmpty() || dailyAmounts.all { it.income == 0.0 && it.expense == 0.0 }) {
                    EmptyState(stringResource(R.string.no_data_period))
                } else {
                    LineChart(data = dailyAmounts)
                }
            }
            2 -> {
                Text(
                    text = stringResource(R.string.budget_month_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                BudgetChart(
                    items = budgetComparisons,
                    onSetBudget = { id, name ->
                        budgetDialogCategoryId = id
                        budgetDialogCategoryName = name
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    budgetDialogCategoryId?.let { categoryId ->
        SetBudgetDialog(
            categoryName = budgetDialogCategoryName,
            currentBudget = budgetComparisons.find { it.categoryId == categoryId }?.budgetAmount ?: 0.0,
            onDismiss = { budgetDialogCategoryId = null },
            onSave = { amount ->
                viewModel.setBudget(categoryId, amount)
                budgetDialogCategoryId = null
            }
        )
    }
}

@Composable
private fun SetBudgetDialog(
    categoryName: String,
    currentBudget: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var amountText by remember {
        mutableStateOf(if (currentBudget > 0) currentBudget.toLong().toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.set_budget_title)) },
        text = {
            Column {
                Text(categoryName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1) amountText = filtered
                    },
                    prefix = { Text("$", fontWeight = FontWeight.Bold) },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { amountText.toDoubleOrNull()?.let { onSave(it) } },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodSelector(selected: StatsPeriod, onSelect: (StatsPeriod) -> Unit) {
    val options = listOf(
        StatsPeriod.WEEK to R.string.period_week,
        StatsPeriod.MONTH to R.string.period_month,
        StatsPeriod.THREE_MONTHS to R.string.period_3months,
        StatsPeriod.YEAR to R.string.period_year
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (period, labelRes) ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().height(280.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.PieChart,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
