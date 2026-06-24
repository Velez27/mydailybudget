package com.mydailybudget.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mydailybudget.R
import com.mydailybudget.data.local.ThemeMode
import com.mydailybudget.ui.components.AddTransactionSheet
import com.mydailybudget.ui.components.BottomNavBar
import com.mydailybudget.ui.components.BottomNavTab
import com.mydailybudget.ui.screens.calendar.CalendarContent
import com.mydailybudget.ui.screens.calendar.CalendarViewModel
import com.mydailybudget.ui.screens.export.ExportContent
import com.mydailybudget.ui.screens.export.ExportViewModel
import com.mydailybudget.ui.screens.home.HomeContent
import com.mydailybudget.ui.screens.home.HomeViewModel
import com.mydailybudget.ui.screens.statistics.StatisticsContent
import com.mydailybudget.ui.screens.statistics.StatisticsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: HomeViewModel,
    calendarViewModel: CalendarViewModel = viewModel(),
    statisticsViewModel: StatisticsViewModel = viewModel(),
    exportViewModel: ExportViewModel = viewModel()
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var showAddTransaction by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<com.mydailybudget.data.local.entity.TransactionWithCategory?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (selectedTab) {
                            BottomNavTab.HOME -> stringResource(R.string.app_name)
                            BottomNavTab.CALENDAR -> stringResource(R.string.tab_calendar)
                            BottomNavTab.STATISTICS -> stringResource(R.string.tab_statistics)
                            BottomNavTab.REPORTS -> stringResource(R.string.tab_reports)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (selectedTab == BottomNavTab.HOME) {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.settings)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        floatingActionButton = {
            if (selectedTab == BottomNavTab.HOME) {
                FloatingActionButton(
                    onClick = { showAddTransaction = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = stringResource(R.string.add_transaction))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (selectedTab) {
            BottomNavTab.HOME -> HomeContent(
                totalIncome = totalIncome,
                totalExpenses = totalExpenses,
                recentTransactions = recentTransactions,
                onTransactionClick = { editingTransaction = it },
                modifier = Modifier.padding(padding)
            )
            BottomNavTab.CALENDAR -> CalendarContent(
                viewModel = calendarViewModel,
                onTransactionClick = { editingTransaction = it },
                modifier = Modifier.padding(padding)
            )
            BottomNavTab.STATISTICS -> StatisticsContent(
                viewModel = statisticsViewModel,
                modifier = Modifier.padding(padding)
            )
            BottomNavTab.REPORTS -> ExportContent(
                viewModel = exportViewModel,
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (showAddTransaction) {
        AddTransactionSheet(
            categories = allCategories,
            onDismiss = { showAddTransaction = false },
            onSave = { amount, categoryId, type, description, date ->
                viewModel.addTransaction(amount, categoryId, type, description, date)
            },
            onAddCategory = { viewModel.addCategory(it) }
        )
    }

    editingTransaction?.let { item ->
        AddTransactionSheet(
            categories = allCategories,
            editItem = item,
            onDismiss = { editingTransaction = null },
            onSave = { _, _, _, _, _ -> },
            onUpdate = { id, amount, categoryId, type, description, date ->
                viewModel.updateTransaction(id, amount, categoryId, type, description, date)
            },
            onDelete = { txn ->
                viewModel.deleteTransaction(txn.transaction)
            },
            onAddCategory = { viewModel.addCategory(it) }
        )
    }

    if (showSettings) {
        SettingsBottomSheet(
            language = language,
            themeMode = themeMode,
            onLanguageChange = { viewModel.setLanguage(it) },
            onThemeModeChange = { viewModel.setThemeMode(it) },
            onDismiss = { showSettings = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    language: String,
    themeMode: ThemeMode,
    onLanguageChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val localizedContext = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        CompositionLocalProvider(LocalContext provides localizedContext) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = language == "en",
                    onClick = { onLanguageChange("en") },
                    label = { Text("English") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                FilterChip(
                    selected = language == "es",
                    onClick = { onLanguageChange("es") },
                    label = { Text("Español") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                    label = { Text(stringResource(R.string.theme_system)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                FilterChip(
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                    label = { Text(stringResource(R.string.theme_light)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                FilterChip(
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { onThemeModeChange(ThemeMode.DARK) },
                    label = { Text(stringResource(R.string.theme_dark)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
        }
    }
}
