package com.example.expensedashboard

import java.time.LocalDate

/**
 * Only for the @Preview functions in Android Studio.
 * The running app never uses this: its expenses come from the API.
 */
internal val previewExpenses: List<Expense> = listOf(
    Expense("preview-1", 3.50, CURRENCY_USD, "Food", LocalDate.now(), "Hot Pot with Friends"),
    Expense("preview-2", 8000.0, CURRENCY_KHR, "Transport", LocalDate.now().minusDays(1), "PassApp Tuk Tuk"),
    Expense("preview-3", 8.00, CURRENCY_USD, "Study", LocalDate.now().minusDays(2), null)
)
