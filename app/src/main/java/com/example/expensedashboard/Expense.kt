package com.example.expensedashboard

import java.time.LocalDate

const val TAG = "SreypovExpense"

/** Part 5: the fixed rate, written once. 1 USD = 4,000 KHR. */
const val KHR_PER_USD = 4000.0

/** Remark rule from the form table. */
const val MAX_REMARK_LENGTH = 60

const val CURRENCY_KHR = "KHR"
const val CURRENCY_USD = "USD"

/** My own categories. The keys are stored; the labels shown come from strings.xml. */
val CATEGORIES = listOf("Food", "Drink", "Transport", "Shopping", "Entertainment", "Study")

data class Expense(
    val id: String,          // UUID.randomUUID().toString(), made by the app
    val amount: Double,
    val currency: String,    // "KHR" or "USD"
    val category: String,
    val date: LocalDate,
    val remark: String? = null
)

/** Every total is in KHR. A USD expense counts at the fixed rate. */
fun Expense.amountInKhr(): Double =
    if (currency == CURRENCY_USD) amount * KHR_PER_USD else amount
