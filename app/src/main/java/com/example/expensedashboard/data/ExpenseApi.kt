package com.example.expensedashboard.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * The class Expense API, the same four requests as the Postman collection.
 * The X-DB-NAME header is not written here: the interceptor in NetworkModule adds it to every request.
 */
interface ExpenseApi {

    @GET("expenses")
    suspend fun getExpenses(): List<ExpenseDto>

    @POST("expenses")
    suspend fun addExpense(@Body expense: ExpenseDto): Response<Unit>

    @PUT("expenses/{id}")
    suspend fun updateExpense(@Path("id") id: String, @Body expense: ExpenseDto): Response<Unit>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String): Response<Unit>
}
