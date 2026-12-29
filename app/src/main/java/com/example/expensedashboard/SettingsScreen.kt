package com.example.expensedashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.data.AppSettings
import com.example.expensedashboard.data.ThemeMode
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * D12: grouped cards — "Display", "Budget" and "Data".
 * Every change is saved at once with DataStore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    isExporting: Boolean,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onCurrencyChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onBudgetChange: (Double) -> Unit,
    onExport: () -> Unit
) {
    Scaffold(
        topBar = { BackTopBar(title = stringResource(R.string.settings_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.section_spacing))
        ) {
            // ---- Display ------------------------------------------------------
            SettingsGroup(title = stringResource(R.string.settings_group_display)) {
                // Language: English or Khmer for the whole app, or follow the phone.
                SettingLabel(stringResource(R.string.setting_language))
                ChoiceRow(
                    options = AppLanguage.entries,
                    selected = language,
                    label = { languageLabel(it) },
                    onSelect = onLanguageChange
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.item_spacing)))
                SettingLabel(stringResource(R.string.setting_default_currency))
                ChoiceRow(
                    options = listOf(CURRENCY_KHR, CURRENCY_USD),
                    selected = settings.defaultCurrency,
                    label = { it },
                    onSelect = onCurrencyChange
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.item_spacing)))
                SettingLabel(stringResource(R.string.setting_theme))
                ChoiceRow(
                    options = ThemeMode.entries,
                    selected = settings.theme,
                    label = { themeLabel(it) },
                    onSelect = onThemeChange
                )
            }

            // ---- Budget -------------------------------------------------------
            SettingsGroup(title = stringResource(R.string.settings_group_budget)) {
                BudgetField(initialUsd = settings.monthlyBudgetUsd, onBudgetChange = onBudgetChange)
            }

            // ---- Data ---------------------------------------------------------
            SettingsGroup(title = stringResource(R.string.settings_group_data)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.setting_export),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.setting_export_hint, EXPORT_FILE_DISPLAY_NAME),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
                    Button(onClick = onExport, enabled = !isExporting) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.small_spacing)))
                        Text(stringResource(R.string.export))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.item_spacing)))
                Text(
                    text = stringResource(
                        R.string.last_export,
                        settings.lastExportMillis?.let { formatDateTime(it) }
                            ?: stringResource(R.string.last_export_never)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** The file name shown in Settings, kept in one place with the exporter. */
private val EXPORT_FILE_DISPLAY_NAME = com.example.expensedashboard.data.EXPORT_FILE_NAME

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.small_spacing),
                bottom = dimensionResource(R.dimen.small_spacing)
            )
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                content = content
            )
        }
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyLarge)
    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChoiceRow(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
            ) {
                Text(label(option))
            }
        }
    }
}

/** "English" and "ខ្មែរ" are always written in their own language, so anyone can find theirs. */
@Composable
private fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.SYSTEM -> stringResource(R.string.language_system)
    AppLanguage.ENGLISH -> "English"
    AppLanguage.KHMER -> "ខ្មែរ"
}

@Composable
private fun themeLabel(theme: ThemeMode): String = when (theme) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
}

/** Monthly budget in USD. Each valid number is saved at once; the Dashboard follows. */
@Composable
private fun BudgetField(initialUsd: Double, onBudgetChange: (Double) -> Unit) {
    var text by rememberSaveable { mutableStateOf(amountToText(initialUsd)) }
    val value = text.toDoubleOrNull()
    val isValid = value != null && value >= 0

    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            var dotSeen = false
            val cleaned = input.filter { ch ->
                when {
                    ch.isDigit() -> true
                    ch == '.' && !dotSeen -> { dotSeen = true; true }
                    else -> false
                }
            }.take(10)
            text = cleaned
            cleaned.toDoubleOrNull()?.let { if (it >= 0) onBudgetChange(it) }
        },
        label = { Text(stringResource(R.string.setting_monthly_budget)) },
        prefix = { Text("$") },
        suffix = { Text(CURRENCY_USD) },
        singleLine = true,
        isError = !isValid,
        supportingText = {
            Text(
                stringResource(
                    if (isValid) R.string.budget_hint else R.string.budget_error
                )
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

/** "Dec 21, 2026, 3:05 PM" in the phone's language and time zone. */
private fun formatDateTime(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        SettingsScreen(
            settings = AppSettings(lastExportMillis = System.currentTimeMillis()),
            isExporting = false,
            language = AppLanguage.SYSTEM,
            onLanguageChange = {},
            onBack = {},
            onCurrencyChange = {},
            onThemeChange = {},
            onBudgetChange = {},
            onExport = {}
        )
    }
}
