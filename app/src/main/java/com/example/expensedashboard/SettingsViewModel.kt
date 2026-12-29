package com.example.expensedashboard

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensedashboard.data.AppSettings
import com.example.expensedashboard.data.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The result of an export, for the message. */
sealed interface ExportResult {
    data class Success(val count: Int, val location: String) : ExportResult
    data object Failure : ExportResult
}

/**
 * Settings (DataStore) and the CSV export.
 * Every change is saved at once, and the Flow sends the new value to every screen.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as ExpenseApplication).container
    private val settingsRepository = container.settingsRepository

    /** null until DataStore has been read the first time. */
    val settings: StateFlow<AppSettings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    fun setDefaultCurrency(currency: String) {
        viewModelScope.launch { settingsRepository.setDefaultCurrency(currency) }
    }

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setNotificationPromptShown() {
        viewModelScope.launch { settingsRepository.setNotificationPromptShown() }
    }

    fun setMonthlyBudgetUsd(budgetUsd: Double) {
        viewModelScope.launch { settingsRepository.setMonthlyBudgetUsd(budgetUsd) }
    }

    /** Writes every saved expense to the CSV file, then saves the "Last export" time. */
    fun exportExpenses(onResult: (ExportResult) -> Unit) {
        viewModelScope.launch {
            val result = try {
                val expenses = container.expenseRepository.getSavedExpenses()
                val location = withContext(Dispatchers.IO) { container.csvExporter.export(expenses) }
                settingsRepository.setLastExport(System.currentTimeMillis())
                Log.d(TAG, "Exported ${expenses.size} expenses to $location")
                ExportResult.Success(expenses.size, location)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Export failed", e)
                ExportResult.Failure
            }
            onResult(result)
        }
    }
}
