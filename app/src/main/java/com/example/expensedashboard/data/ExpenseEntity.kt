package com.example.expensedashboard.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.expensedashboard.Expense
import java.time.LocalDate

/**
 * One row of the "expenses" table in Room.
 * The date is stored as text "2026-12-01", so no type converter is needed
 * and ORDER BY date sorts it correctly.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val date: String,
    val remark: String?
)

fun ExpenseEntity.toExpense(): Expense = Expense(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    date = LocalDate.parse(date),
    remark = remark
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    date = date.toString(),
    remark = remark
)
