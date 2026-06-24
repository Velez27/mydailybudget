package com.mydailybudget.ui.screens.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mydailybudget.R
import com.mydailybudget.ui.components.charts.DonutChart
import com.mydailybudget.ui.components.charts.LineChart

@Composable
fun StatisticsContent(
    viewModel: StatisticsViewModel,
    modifier: Modifier = Modifier
) {
    val donutSlices by viewModel.donutSlices.collectAsStateWithLifecycle()
    val donutPeriod by viewModel.donutPeriod.collectAsStateWithLifecycle()
    val dailyAmounts by viewModel.dailyAmounts.collectAsStateWithLifecycle()
    val linePeriod by viewModel.linePeriod.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(R.string.stats_categories, R.string.stats_trends, R.string.stats_budget)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Tab selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, labelRes ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(stringResource(labelRes)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> CategoriesTab(
                slices = donutSlices,
                period = donutPeriod,
                onPeriodChange = { viewModel.setDonutPeriod(it) }
            )
            1 -> TrendsTab(
                dailyAmounts = dailyAmounts,
                period = linePeriod,
                onPeriodChange = { viewModel.setLinePeriod(it) }
            )
            2 -> BudgetTab()
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PeriodSelector(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit
) {
    val options = listOf(
        StatsPeriod.WEEK to R.string.period_week,
        StatsPeriod.MONTH to R.string.period_month,
        StatsPeriod.THREE_MONTHS to R.string.period_3months,
        StatsPeriod.YEAR to R.string.period_year
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (period, labelRes) ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = { Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun CategoriesTab(
    slices: List<com.mydailybudget.ui.components.charts.DonutSlice>,
    period: StatsPeriod,
    onPeriodChange: (StatsPeriod) -> Unit
) {
    PeriodSelector(selected = period, onSelect = onPeriodChange)
    Spacer(modifier = Modifier.height(16.dp))

    if (slices.isEmpty()) {
        EmptyState(stringResource(R.string.no_data_expenses))
    } else {
        DonutChart(
            slices = slices,
            centerLabel = stringResource(R.string.total_expenses_label)
        )
    }
}

@Composable
private fun TrendsTab(
    dailyAmounts: List<com.mydailybudget.ui.components.charts.DailyAmount>,
    period: StatsPeriod,
    onPeriodChange: (StatsPeriod) -> Unit
) {
    PeriodSelector(selected = period, onSelect = onPeriodChange)
    Spacer(modifier = Modifier.height(16.dp))

    if (dailyAmounts.isEmpty() || dailyAmounts.all { it.income == 0.0 && it.expense == 0.0 }) {
        EmptyState(stringResource(R.string.no_data_period))
    } else {
        LineChart(data = dailyAmounts)
    }
}

@Composable
private fun BudgetTab() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.coming_soon),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
