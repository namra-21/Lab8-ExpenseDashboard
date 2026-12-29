package com.example.expensedashboard

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme
import java.time.YearMonth

/** Value of the filter for "All". */
const val FILTER_ALL = ""

/**
 * Stateless dashboard: the UI state, the chosen filter and every event come in as parameters.
 * Lab 6: the content follows the one UI state from the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: ExpensesUiState,
    onRetry: () -> Unit,
    defaultCurrency: String,
    monthlyBudgetUsd: Double,
    onSettingsClick: () -> Unit,
    notificationsEnabled: Boolean,
    onTurnOnNotifications: () -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onAddClick: () -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
                actions = {
                    // Lab 7: the gear opens Settings as a child screen.
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            // D5: the FAB opens the empty form. Only shown once the list has loaded.
            if (uiState is ExpensesUiState.Success) {
                FloatingActionButton(onClick = onAddClick) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_expense))
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            // D10: skeleton rows while the list loads.
            ExpensesUiState.Loading -> LoadingView(modifier = Modifier.padding(innerPadding))

            // D11: full-screen error with Retry.
            ExpensesUiState.Error -> ErrorView(
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )

            is ExpensesUiState.Success -> DashboardContent(
                expenses = uiState.expenses,
                loadFailed = uiState.loadFailed,
                onRetry = onRetry,
                defaultCurrency = defaultCurrency,
                monthlyBudgetUsd = monthlyBudgetUsd,
                notificationsEnabled = notificationsEnabled,
                onTurnOnNotifications = onTurnOnNotifications,
                innerPadding = innerPadding,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected,
                onExpenseClick = onExpenseClick,
                onDeleteExpense = onDeleteExpense
            )
        }
    }
}

/** The Lab 5 dashboard content: total, categories, filter and list. */
@Composable
private fun DashboardContent(
    expenses: List<Expense>,
    loadFailed: Boolean,
    onRetry: () -> Unit,
    defaultCurrency: String,
    monthlyBudgetUsd: Double,
    notificationsEnabled: Boolean,
    onTurnOnNotifications: () -> Unit,
    innerPadding: PaddingValues,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {
    // Part 4: a plain val for the filtered list.
    val shownExpenses =
        if (selectedCategory == FILTER_ALL) expenses
        else expenses.filter { it.category == selectedCategory }

    // Part 5: the total follows the filter, in KHR, for this month.
    val thisMonth = YearMonth.now()
    val totalKhr = shownExpenses
        .filter { YearMonth.from(it.date) == thisMonth }
        .sumOf { it.amountInKhr() }

    // Lab 7 Part 3: this month's total of EVERY expense, whatever the filter.
    // The budget left is worked out here from the budget and the total; it is never stored.
    val spentThisMonthKhr = expenses
        .filter { YearMonth.from(it.date) == thisMonth }
        .sumOf { it.amountInKhr() }
    val budgetKhr = monthlyBudgetUsd * KHR_PER_USD

    // The category view gives the overview of everything.
    val categoryTotals = expenses
        .groupBy { it.category }
        .map { (category, items) -> category to items.sumOf { it.amountInKhr() } }
        .sortedByDescending { it.second }

    // Lab 4: changes much less often than the list, so derivedStateOf.
    val isEmpty by remember(expenses) { derivedStateOf { expenses.isEmpty() } }

    val screenPadding = dimensionResource(R.dimen.screen_padding)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(
            start = screenPadding,
            top = screenPadding,
            end = screenPadding,
            bottom = dimensionResource(R.dimen.list_bottom_padding)
        ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing))
    ) {
        // Lab 8 D15: notifications are off -> banner with "Turn on".
        if (!notificationsEnabled) {
            item { NotificationsOffBanner(onTurnOn = onTurnOnNotifications) }
        }
        // Lab 7 Part 1: the last load failed, so these are the expenses saved on the phone.
        if (loadFailed) {
            item { LoadFailedBanner(onRetry = onRetry) }
        }
        item { TotalCard(totalKhr, defaultCurrency) }
        item {
            BudgetCard(
                budgetKhr = budgetKhr,
                spentKhr = spentThisMonthKhr,
                currency = defaultCurrency
            )
        }
        item { CategoryCard(categoryTotals, defaultCurrency) }
        item {
            Text(
                text = stringResource(R.string.recent_expenses),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.item_spacing))
            )
        }
        // D9: a chip row filter.
        item {
            CategoryFilterRow(selected = selectedCategory, onSelected = onCategorySelected)
        }
        when {
            isEmpty -> item { EmptyMessage(stringResource(R.string.no_expenses)) }
            shownExpenses.isEmpty() -> item { EmptyMessage(stringResource(R.string.no_expenses_in_category)) }
            else -> items(shownExpenses, key = { it.id }) { expense ->
                ExpenseRow(
                    expense = expense,
                    onClick = { onExpenseClick(expense) },
                    onDelete = { onDeleteExpense(expense) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Sections
// ---------------------------------------------------------------------------

@Composable
fun TotalCard(totalKhr: Double, currency: String) {
    // Part 5: counts to the new value in about half a second.
    // With "Remove animations" on, Compose skips the animation and the number changes at once.
    val animatedTotal by animateFloatAsState(
        targetValue = totalKhr.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "total"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Text(
                text = stringResource(R.string.month_total),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
            Text(
                text = formatInCurrency(animatedTotal.toDouble(), currency),
                style = MaterialTheme.typography.displaySmall
            )
        }
    }
}

@Composable
fun CategoryCard(categoryTotals: List<Pair<String, Double>>, currency: String) {
    val maxTotal = categoryTotals.maxOfOrNull { it.second } ?: 0.0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Text(
                text = stringResource(R.string.spending_by_category),
                style = MaterialTheme.typography.titleMedium
            )
            categoryTotals.forEach { (category, total) ->
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = categoryLabel(category),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = formatInCurrency(total, currency), style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.bar_height))
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(if (maxTotal > 0) (total / maxTotal).toFloat() else 0f)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

/** D9: "All" plus each of my categories, as a scrollable chip row. */
@Composable
fun CategoryFilterRow(selected: String, onSelected: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing))) {
        item {
            FilterChip(
                selected = selected == FILTER_ALL,
                onClick = { onSelected(FILTER_ALL) },
                label = { Text(stringResource(R.string.filter_all)) }
            )
        }
        items(CATEGORIES) { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = { Text(categoryLabel(category)) }
            )
        }
    }
}

@Composable
fun EmptyMessage(text: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))
        )
    }
}

/** D3 row: tap opens the Detail screen; the trash button deletes (with Undo). */
@Composable
fun ExpenseRow(expense: Expense, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.card_padding),
                    top = dimensionResource(R.dimen.item_spacing),
                    bottom = dimensionResource(R.dimen.item_spacing)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val label = categoryLabel(expense.category)
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.row_icon_size))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatDate(expense.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                expense.remark?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = formatAmount(expense.amount, expense.currency),
                style = MaterialTheme.typography.titleMedium
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete_expense),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Khmer", showBackground = true, locale = "km")
@Composable
fun DashboardPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        DashboardScreen(
            uiState = ExpensesUiState.Success(previewExpenses),
            onRetry = {},
            defaultCurrency = CURRENCY_KHR,
            monthlyBudgetUsd = 100.0,
            onSettingsClick = {},
            notificationsEnabled = false,
            onTurnOnNotifications = {},
            selectedCategory = FILTER_ALL,
            onCategorySelected = {},
            onAddClick = {},
            onExpenseClick = {},
            onDeleteExpense = {}
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
fun EmptyDashboardPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        DashboardScreen(
            uiState = ExpensesUiState.Success(emptyList()),
            onRetry = {},
            defaultCurrency = CURRENCY_KHR,
            monthlyBudgetUsd = 100.0,
            onSettingsClick = {},
            notificationsEnabled = false,
            onTurnOnNotifications = {},
            selectedCategory = FILTER_ALL,
            onCategorySelected = {},
            onAddClick = {},
            onExpenseClick = {},
            onDeleteExpense = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseRowPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        ExpenseRow(expense = previewExpenses.first(), onClick = {}, onDelete = {})
    }
}
