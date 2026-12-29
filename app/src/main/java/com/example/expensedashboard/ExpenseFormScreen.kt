package com.example.expensedashboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * The Add/Edit form. D7: chip row category picker. D8: a full-width Save button at the bottom.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormScreen(
    state: ExpenseFormState,
    onSave: (Expense) -> Unit,
    onClose: () -> Unit
) {
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Back with changes asks first. Back without changes closes at once.
    val onBackRequest: () -> Unit = {
        if (state.hasChanges) {
            showDiscardDialog = true
        } else {
            onClose()
        }
    }
    // The phone's Back: only intercepted when there are changes;
    // otherwise NavDisplay handles it and closes the form.
    BackHandler(enabled = state.hasChanges) { showDiscardDialog = true }

    val spacing = dimensionResource(R.dimen.item_spacing)

    Scaffold(
        topBar = {
            BackTopBar(
                title = stringResource(
                    if (state.isEditing) R.string.form_edit_title else R.string.form_add_title
                ),
                onBack = onBackRequest
            )
        },
        bottomBar = {
            // D8: Save at the bottom, gray until every field passes.
            Button(
                onClick = { onSave(state.toExpense()) },
                enabled = state.isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(dimensionResource(R.dimen.screen_padding))
                    .height(dimensionResource(R.dimen.save_button_height))
            ) {
                Text(stringResource(R.string.save))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            // ---- Amount + currency ------------------------------------------
            Row(verticalAlignment = Alignment.Top) {
                OutlinedTextField(
                    value = state.amountText,
                    onValueChange = state::onAmountChange,
                    label = { Text(stringResource(R.string.label_amount)) },
                    singleLine = true,
                    isError = state.showAmountError,
                    supportingText = {
                        AnimatedError(visible = state.showAmountError) {
                            Text(stringResource(R.string.amount_error))
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(spacing))
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.currency_top_offset))
                ) {
                    val options = listOf(CURRENCY_KHR, CURRENCY_USD)
                    options.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = state.currency == option,
                            onClick = { state.onCurrencyChange(option) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                        ) {
                            Text(option)
                        }
                    }
                }
            }

            // ---- Category (D7: chip row) --------------------------------------
            Text(
                text = stringResource(R.string.label_category),
                style = MaterialTheme.typography.titleSmall,
                color = if (state.showCategoryError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                CATEGORIES.forEach { category ->
                    val selected = state.category == category
                    FilterChip(
                        selected = selected,
                        onClick = { state.onCategoryClick(category) },
                        label = { Text(categoryLabel(category)) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else null
                    )
                }
            }
            AnimatedError(visible = state.showCategoryError) {
                Text(
                    text = stringResource(R.string.category_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.card_padding))
                )
            }

            // ---- Date: from a calendar only, never typed ----------------------
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formatDate(state.date),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_date)) },
                    trailingIcon = {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.choose_date))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // A clear layer on top so a tap anywhere on the field opens the calendar.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            // ---- Remark: optional, at most 60 characters ----------------------
            OutlinedTextField(
                value = state.remark,
                onValueChange = state::onRemarkChange,
                label = { Text(stringResource(R.string.remark_label)) },
                isError = state.showRemarkError,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedError(visible = state.showRemarkError) {
                                Text(stringResource(R.string.remark_error))
                            }
                        }
                        Text(
                            stringResource(
                                R.string.remark_counter,
                                state.remark.length,
                                MAX_REMARK_LENGTH
                            )
                        )
                    }
                },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // ---- Calendar dialog ---------------------------------------------------
    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date.toUtcMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { state.onDateChange(it.toLocalDate()) }
                    showDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // ---- Discard changes? --------------------------------------------------
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_title)) },
            text = { Text(stringResource(R.string.discard_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    onClose()
                }) { Text(stringResource(R.string.discard)) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.keep_editing))
                }
            }
        )
    }
}

/**
 * An error message that slides in under its field; the fields below move down smoothly.
 * It is a top-level function (not inside a Row or Column), so it uses the plain
 * AnimatedVisibility and can be called from anywhere, even inside a Row.
 */
@Composable
private fun AnimatedError(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        content()
    }
}

/** The Material date picker works in UTC milliseconds. */
private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Preview(showBackground = true)
@Composable
fun AddFormPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        ExpenseFormScreen(state = ExpenseFormState.forNew(), onSave = {}, onClose = {})
    }
}

@Preview(showBackground = true)
@Composable
fun EditFormPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        ExpenseFormScreen(
            state = ExpenseFormState.forEdit(previewExpenses.first()),
            onSave = {},
            onClose = {}
        )
    }
}
