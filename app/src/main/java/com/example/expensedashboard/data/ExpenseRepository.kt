package com.example.expensedashboard.data

import com.example.expensedashboard.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import retrofit2.Response

/**
 * Offline first.
 * - The screens read ONLY from Room (the expenses Flow).
 * - The API is asked first; Room is changed only after the API says yes.
 * Every write function throws if the API fails, and then Room is not touched.
 */
class ExpenseRepository(
    private val api: ExpenseApi,
    private val dao: ExpenseDao
) {

    /** What the Dashboard shows, online or offline. */
    val expenses: Flow<List<Expense>> =
        dao.observeAll().map { rows -> rows.map { it.toExpense() } }

    /** For the CSV export. */
    suspend fun getSavedExpenses(): List<Expense> = dao.getAll().map { it.toExpense() }

    /** When the app opens: load from the API, then save in Room. A failure saves nothing. */
    suspend fun refresh() {
        val fromApi = api.getExpenses().map { it.toExpense() }   // throws if it fails
        dao.replaceAll(fromApi.map { it.toEntity() })
    }

    /** POST (Save of a new one, or Undo), then save that one expense in Room. */
    suspend fun addExpense(expense: Expense) {
        api.addExpense(expense.toDto()).throwIfFailed()
        dao.upsert(expense.toEntity())
    }

    /** PUT (Save of an edit), then save that one expense in Room. */
    suspend fun updateExpense(expense: Expense) {
        api.updateExpense(expense.id, expense.toDto()).throwIfFailed()
        dao.upsert(expense.toEntity())
    }

    /** DELETE, then remove that one expense from Room. */
    suspend fun deleteExpense(id: String) {
        api.deleteExpense(id).throwIfFailed()
        dao.deleteById(id)
    }

    private fun Response<Unit>.throwIfFailed() {
        if (!isSuccessful) throw HttpException(this)
    }
}
