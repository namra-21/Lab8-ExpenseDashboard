package com.example.expensedashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme

/**
 * D13: a "remaining" card with a progress bar.
 * Normal: the amount left, and a bar of how much is spent.
 * Over budget: the whole card turns red, with a warning icon and "Over budget by ...".
 *
 * Nothing here is stored: it is worked out every time from the budget and the total.
 */
@Composable
fun BudgetCard(budgetKhr: Double, spentKhr: Double, currency: String) {
    val leftKhr = budgetKhr - spentKhr
    val isOver = leftKhr < 0
    val spentFraction = if (budgetKhr > 0) (spentKhr / budgetKhr).toFloat().coerceIn(0f, 1f) else 1f

    val animatedFraction by animateFloatAsState(targetValue = spentFraction, label = "budgetBar")
    val containerColor by animateColorAsState(
        targetValue = if (isOver) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.tertiaryContainer,
        label = "budgetCard"
    )
    val contentColor =
        if (isOver) MaterialTheme.colorScheme.onErrorContainer
        else MaterialTheme.colorScheme.onTertiaryContainer
    val barColor = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isOver) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.small_spacing)))
                }
                Text(
                    text = stringResource(if (isOver) R.string.budget_over_title else R.string.budget_left_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
            Text(
                text = if (isOver) {
                    stringResource(R.string.budget_over_by, formatInCurrency(-leftKhr, currency))
                } else {
                    formatInCurrency(leftKhr, currency)
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
            LinearProgressIndicator(
                progress = { animatedFraction },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.bar_height))
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
            Text(
                text = stringResource(
                    R.string.budget_spent_of,
                    formatInCurrency(spentKhr, currency),
                    formatInCurrency(budgetKhr, currency)
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Lab 7 Part 1: the load from the API failed, so the list is what is saved on the phone. */
@Composable
fun LoadFailedBanner(onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(start = dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
            Text(
                text = stringResource(R.string.load_failed_offline),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = dimensionResource(R.dimen.item_spacing))
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BudgetCardPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        Column {
            BudgetCard(budgetKhr = 400_000.0, spentKhr = 138_000.0, currency = CURRENCY_KHR)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
            BudgetCard(budgetKhr = 80_000.0, spentKhr = 138_000.0, currency = CURRENCY_USD)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
            LoadFailedBanner(onRetry = {})
        }
    }
}
