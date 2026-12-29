package com.example.expensedashboard

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.expensedashboard.data.CsvExporter
import com.example.expensedashboard.data.ExpenseDatabase
import com.example.expensedashboard.data.ExpenseRepository
import com.example.expensedashboard.data.NetworkModule
import com.example.expensedashboard.data.ReceiptStore
import com.example.expensedashboard.data.SettingsRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Creates the database, the repositories and the exporter once for the whole app.
 * Registered in AndroidManifest.xml with android:name=".ExpenseApplication".
 */
class ExpenseApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Lab 8: notification channels, and the FCM token in Logcat.
        Notifications.createChannels(this)
        logFcmToken()
    }

    /** Part 3: writes this phone's registration token to Logcat (filter: SreypovExpense). */
    private fun logFcmToken() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            Log.w(TAG, "Firebase is not set up yet: put google-services.json in the app/ folder")
            return
        }
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d(TAG, "FCM registration token: ${task.result}")
            } else {
                Log.e(TAG, "Could not get the FCM token", task.exception)
            }
        }
    }
}

class AppContainer(context: Context) {
    private val database = ExpenseDatabase.create(context)

    val expenseRepository = ExpenseRepository(
        api = NetworkModule.api,
        dao = database.expenseDao()
    )
    val settingsRepository = SettingsRepository(context)
    val csvExporter = CsvExporter(context)
    val receiptStore = ReceiptStore(context)
}
