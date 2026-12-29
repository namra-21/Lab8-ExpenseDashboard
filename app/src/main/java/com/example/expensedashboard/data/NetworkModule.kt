package com.example.expensedashboard.data

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** The class API. Written with a slash at the end, as the collection says. */
private const val BASE_URL = "https://expense-tracker-db.vercel.app/"

/**
 * Your GUID: the name of your own database on the server.
 * Paste the SAME GUID you put in Postman's db_name variable. Keep it for Labs 6 to 8.
 * This is the only place it is written.
 */
private const val DB_NAME = "960f5338-bc58-4b61-b111-25d466ce0682"

object NetworkModule {

    /** Adds the X-DB-NAME header to every request. */
    private val dbNameInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("X-DB-NAME", DB_NAME)
            .build()
        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(dbNameInterceptor)
        // The server can be slow to wake up; give it time so a working network never shows the error.
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    /** ignoreUnknownKeys: the app still loads when the API sends a field it does not know, like createdBy. */
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true     // always send "remark": null instead of leaving it out
    }

    val api: ExpenseApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ExpenseApi::class.java)
}
