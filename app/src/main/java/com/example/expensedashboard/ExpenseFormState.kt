package com.example.expensedashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.util.UUID

/** The five form values, used for the starting values and to check "changed?". */
data class FormValues(
    val amountText: String,
    val currency: String,
    val category: String?,
    val date: LocalDate,
    val remark: String
)

/**
 * The one state holder for the Add/Edit form (Part 3).
 * It keeps what the user typed, which fields they have touched, and the rules.
 */
class ExpenseFormState(
    val editingId: String?,          // null = add, otherwise the id being edited
    private val initial: FormValues
) {
    var amountText by mutableStateOf(initial.amountText)
        private set
    var currency by mutableStateOf(initial.currency)
        private set
    var category by mutableStateOf(initial.category)
        private set
    var date by mutableStateOf(initial.date)
        private set
    var remark by mutableStateOf(initial.remark)
        private set

    // An error only shows after the user has typed in (or used) that field.
    var amountTouched by mutableStateOf(false)
        private set
    var categoryTouched by mutableStateOf(false)
        private set
    var remarkTouched by mutableStateOf(false)
        private set

    val isEditing: Boolean get() = editingId != null

    // ---- Rules -------------------------------------------------------------
    private val amount: Double? get() = amountText.toDoubleOrNull()
    val isAmountValid: Boolean get() = (amount ?: 0.0) > 0.0
    val isCategoryValid: Boolean get() = category != null
    val isRemarkValid: Boolean get() = remark.length <= MAX_REMARK_LENGTH

    /** Save is enabled only when every field passes its rule. */
    val isValid: Boolean get() = isAmountValid && isCategoryValid && isRemarkValid

    val showAmountError: Boolean get() = amountTouched && !isAmountValid
    val showCategoryError: Boolean get() = categoryTouched && !isCategoryValid
    val showRemarkError: Boolean get() = remarkTouched && !isRemarkValid

    /** True when any field is different from how the form opened. */
    val hasChanges: Boolean
        get() = FormValues(amountText, currency, category, date, remark) != initial

    // ---- Events ------------------------------------------------------------
    fun onAmountChange(text: String) {
        // Only digits and one dot can get in, even from a pasted value.
        var dotSeen = false
        val cleaned = text.filter { ch ->
            when {
                ch.isDigit() -> true
                ch == '.' && !dotSeen -> { dotSeen = true; true }
                else -> false
            }
        }.take(12)
        amountText = cleaned
        amountTouched = true
    }

    fun onCurrencyChange(value: String) {
        currency = value
    }

    /** Tapping the chosen chip again clears it, which shows "Choose a category". */
    fun onCategoryClick(value: String) {
        category = if (category == value) null else value
        categoryTouched = true
    }

    fun onDateChange(value: LocalDate) {
        date = value
    }

    fun onRemarkChange(text: String) {
        remark = text
        remarkTouched = true
    }

    /** A new expense gets a new id; an edit keeps its id. Call only when isValid. */
    fun toExpense(): Expense = Expense(
        id = editingId ?: UUID.randomUUID().toString(),
        amount = amount ?: 0.0,
        currency = currency,
        category = category.orEmpty(),
        date = date,
        remark = remark.trim().ifBlank { null }
    )

    companion object {
        /** Empty form for Add: today, and the default currency from Settings (KHR unless changed). */
        fun forNew(defaultCurrency: String = CURRENCY_KHR): ExpenseFormState = ExpenseFormState(
            editingId = null,
            initial = FormValues("", defaultCurrency, null, LocalDate.now(), "")
        )

        /** Form filled in with an existing expense for Edit. */
        fun forEdit(expense: Expense): ExpenseFormState = ExpenseFormState(
            editingId = expense.id,
            initial = FormValues(
                amountText = amountToText(expense.amount),
                currency = expense.currency,
                category = expense.category,
                date = expense.date,
                remark = expense.remark.orEmpty()
            )
        )

        /** Lets rememberSaveable keep the form through a rotation. */
        val Saver: Saver<ExpenseFormState, Any> = listSaver(
            save = { s ->
                listOf(
                    s.editingId,
                    s.initial.amountText, s.initial.currency, s.initial.category,
                    s.initial.date.toString(), s.initial.remark,
                    s.amountText, s.currency, s.category, s.date.toString(), s.remark,
                    s.amountTouched, s.categoryTouched, s.remarkTouched
                )
            },
            restore = { v ->
                ExpenseFormState(
                    editingId = v[0] as String?,
                    initial = FormValues(
                        amountText = v[1] as String,
                        currency = v[2] as String,
                        category = v[3] as String?,
                        date = LocalDate.parse(v[4] as String),
                        remark = v[5] as String
                    )
                ).apply {
                    amountText = v[6] as String
                    currency = v[7] as String
                    category = v[8] as String?
                    date = LocalDate.parse(v[9] as String)
                    remark = v[10] as String
                    amountTouched = v[11] as Boolean
                    categoryTouched = v[12] as Boolean
                    remarkTouched = v[13] as Boolean
                }
            }
        )
    }
}
