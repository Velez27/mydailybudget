package com.mydailybudget.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mydailybudget.R
import com.mydailybudget.data.local.ThemeMode
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.ui.components.AddTransactionSheet
import com.mydailybudget.ui.components.BottomNavBar
import com.mydailybudget.ui.components.BottomNavTab
import com.mydailybudget.ui.components.pressScale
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: HomeViewModel,
    onRequestNotificationPermission: () -> Unit = {},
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
    var editingTransaction by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val deletedLabel = stringResource(R.string.transaction_deleted)
    val undoLabel = stringResource(R.string.undo)

    val fabInteractionSource = remember { MutableInteractionSource() }

    fun deleteWithUndo(item: TransactionWithCategory) {
        viewModel.deleteTransaction(item.transaction)
        coroutineScope.launch {
            val result = snackbarHostState.showSnackbar(
                message = deletedLabel,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreTransaction(item.transaction)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    interactionSource = fabInteractionSource,
                    modifier = fabInteractionSource.pressScale(),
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
            BottomNavTab.HOME -> PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    coroutineScope.launch {
                        isRefreshing = true
                        delay(500)
                        isRefreshing = false
                    }
                },
                modifier = Modifier.padding(padding)
            ) {
                HomeContent(
                    totalIncome = totalIncome,
                    totalExpenses = totalExpenses,
                    recentTransactions = recentTransactions,
                    onTransactionClick = { editingTransaction = it },
                    onDeleteTransaction = { deleteWithUndo(it) },
                    onAddClick = { showAddTransaction = true }
                )
            }
            BottomNavTab.CALENDAR -> CalendarContent(
                viewModel = calendarViewModel,
                onTransactionClick = { editingTransaction = it },
                onDeleteTransaction = { deleteWithUndo(it) },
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
            onAddCategory = { viewModel.addCategory(it) },
            onUpdateCategory = { viewModel.updateCategory(it) }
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
            onAddCategory = { viewModel.addCategory(it) },
            onUpdateCategory = { viewModel.updateCategory(it) }
        )
    }

    if (showSettings) {
        SettingsBottomSheet(
            viewModel = viewModel,
            language = language,
            themeMode = themeMode,
            onLanguageChange = { viewModel.setLanguage(it) },
            onThemeModeChange = { viewModel.setThemeMode(it) },
            onRequestNotificationPermission = onRequestNotificationPermission,
            onDismiss = { showSettings = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    viewModel: HomeViewModel,
    language: String,
    themeMode: ThemeMode,
    onLanguageChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val localizedContext = LocalContext.current

    val reminderEnabled by viewModel.reminderEnabled.collectAsStateWithLifecycle()
    val reminderHour by viewModel.reminderHour.collectAsStateWithLifecycle()
    val reminderMinute by viewModel.reminderMinute.collectAsStateWithLifecycle()
    val reminderMessage by viewModel.reminderMessage.collectAsStateWithLifecycle()

    var showTimePicker by remember { mutableStateOf(false) }
    var showMessageEdit by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        CompositionLocalProvider(LocalContext provides localizedContext) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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

            // Language
            Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = language == "en", onClick = { onLanguageChange("en") }, label = { Text("English") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                FilterChip(selected = language == "es", onClick = { onLanguageChange("es") }, label = { Text("Español") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(20.dp))

            // Theme
            Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = themeMode == ThemeMode.SYSTEM, onClick = { onThemeModeChange(ThemeMode.SYSTEM) }, label = { Text(stringResource(R.string.theme_system)) },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                FilterChip(selected = themeMode == ThemeMode.LIGHT, onClick = { onThemeModeChange(ThemeMode.LIGHT) }, label = { Text(stringResource(R.string.theme_light)) },
                    leadingIcon = { Icon(Icons.Rounded.LightMode, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                FilterChip(selected = themeMode == ThemeMode.DARK, onClick = { onThemeModeChange(ThemeMode.DARK) }, label = { Text(stringResource(R.string.theme_dark)) },
                    leadingIcon = { Icon(Icons.Rounded.DarkMode, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(20.dp))

            // Reminders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            onRequestNotificationPermission()
                        } else {
                            viewModel.setReminderEnabled(false)
                        }
                    }
                )
            }

            if (reminderEnabled) {
                Spacer(modifier = Modifier.height(12.dp))

                // Time
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showTimePicker = true }
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.reminder_time), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        String.format(java.util.Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Message
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showMessageEdit = true }
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.reminder_message_label), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            reminderMessage.ifEmpty { stringResource(R.string.reminder_default_message) },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    Icon(Icons.Rounded.Settings, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        }
    }

    if (showTimePicker) {
        val tpConfirm = localizedContext.getString(R.string.confirm)
        val tpCancel = localizedContext.getString(R.string.cancel)
        val timeState = rememberTimePickerState(initialHour = reminderHour, initialMinute = reminderMinute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminderTime(timeState.hour, timeState.minute)
                    showTimePicker = false
                }) { Text(tpConfirm) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(tpCancel) }
            },
            text = { TimePicker(state = timeState) }
        )
    }

    if (showMessageEdit) {
        val msgTitle = localizedContext.getString(R.string.reminder_message_label)
        val msgPlaceholder = localizedContext.getString(R.string.reminder_default_message)
        val msgSave = localizedContext.getString(R.string.save)
        val msgCancel = localizedContext.getString(R.string.cancel)
        var msg by remember { mutableStateOf(reminderMessage) }
        AlertDialog(
            onDismissRequest = { showMessageEdit = false },
            title = { Text(msgTitle) },
            text = {
                OutlinedTextField(
                    value = msg,
                    onValueChange = { msg = it },
                    placeholder = { Text(msgPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminderMessage(msg)
                    showMessageEdit = false
                }) { Text(msgSave) }
            },
            dismissButton = {
                TextButton(onClick = { showMessageEdit = false }) { Text(msgCancel) }
            }
        )
    }
}
