package com.mydailybudget.ui.screens.export

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mydailybudget.data.local.AppDatabase
import com.mydailybudget.data.local.entity.TransactionWithCategory
import com.mydailybudget.data.repository.TransactionRepository
import com.mydailybudget.domain.model.TransactionType
import android.content.res.Configuration
import com.mydailybudget.data.local.PreferencesManager
import com.mydailybudget.util.PdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ExportViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TransactionRepository(
        AppDatabase.getInstance(application).transactionDao()
    )
    private val preferencesManager = PreferencesManager(application)
    private val zone = ZoneId.systemDefault()

    private val _startDate = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    val startDate: StateFlow<LocalDate> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow(LocalDate.now())
    val endDate: StateFlow<LocalDate> = _endDate.asStateFlow()

    private val _pdfUri = MutableStateFlow<Uri?>(null)
    val pdfUri: StateFlow<Uri?> = _pdfUri.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val transactions: StateFlow<List<TransactionWithCategory>> =
        kotlinx.coroutines.flow.combine(_startDate, _endDate) { start, end ->
            Pair(
                start.atStartOfDay(zone).toInstant().toEpochMilli(),
                end.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
            )
        }.flatMapLatest { (start, end) ->
            repository.getTransactionsByDate(start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalIncome: StateFlow<Double> = transactions.map { txns ->
        txns.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = transactions.map { txns ->
        txns.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setStartDate(date: LocalDate) { _startDate.value = date }
    fun setEndDate(date: LocalDate) { _endDate.value = date }

    fun generateReport() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isGenerating.value = true
                _error.value = null
                val app = getApplication<Application>()
                val language = preferencesManager.language.first()
                val locale = java.util.Locale.Builder().setLanguage(language).build()
                val config = Configuration(app.resources.configuration)
                config.setLocale(locale)
                val localizedContext = app.createConfigurationContext(config)
                val file = PdfGenerator(localizedContext).generate(
                    transactions = transactions.value,
                    startDate = _startDate.value,
                    endDate = _endDate.value,
                    totalIncome = totalIncome.value,
                    totalExpenses = totalExpenses.value
                )
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
                _pdfUri.value = uri
            } catch (e: Exception) {
                Log.e("ExportViewModel", "PDF generation failed", e)
                _error.value = e.message ?: "Error generating PDF"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun clearPdfUri() { _pdfUri.value = null }
    fun clearError() { _error.value = null }
}
