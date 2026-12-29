package com.example.expensedashboard.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Room 3: every function is either suspend or returns a Flow.
 */
@Dao
interface ExpenseDao {

    /** The Dashboard watches this. Room sends a new list after every change. */
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    suspend fun getAll(): List<ExpenseEntity>

    /** Add a new expense, or replace the one with the same id. */
    @Upsert
    suspend fun upsert(expense: ExpenseEntity)

    @Upsert
    suspend fun upsertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()

    /**
     * After a successful load: the API list becomes the saved list, in one step.
     * Only called once the API answered, so a failed load saves nothing.
     */
    @Transaction
    suspend fun replaceAll(expenses: List<ExpenseEntity>) {
        deleteAll()
        upsertAll(expenses)
    }
}
