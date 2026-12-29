package com.example.expensedashboard

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val CHANNEL_BUDGET = "budget_warnings"
const val CHANNEL_PUSH = "push_messages"          // also named in AndroidManifest.xml for FCM
const val ACTION_OPEN_DASHBOARD = "com.example.expensedashboard.OPEN_DASHBOARD"

private const val BUDGET_NOTIFICATION_ID = 1001
private const val REQUEST_OPEN_DASHBOARD = 0

/**
 * Notification channels and the two kinds of notification the app shows.
 */
object Notifications {

    /** Android 8+ needs a channel for every notification. Called once in ExpenseApplication. */
    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_BUDGET,
                context.getString(R.string.channel_budget_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = context.getString(R.string.channel_budget_description) }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_PUSH,
                context.getString(R.string.channel_push_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = context.getString(R.string.channel_push_description) }
        )
    }

    /** True when the app may show notifications (permission given and not turned off in Settings). */
    fun areEnabled(context: Context): Boolean =
        hasPermission(context) && NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** The POST_NOTIFICATIONS permission only exists on Android 13 (API 33) and later. */
    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Opens MainActivity on the Dashboard. Used when a notification (or its button) is tapped. */
    fun openDashboardIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_DASHBOARD
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_OPEN_DASHBOARD,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /**
     * Part 2, D14 "with action button":
     * title "Budget Warning!", body = the new expense's remark (or its category),
     * big text with this month's total, and an "Open Dashboard" button.
     */
    fun showBudgetWarning(context: Context, body: String, details: String) {
        if (!hasPermission(context)) return   // the user said no: do nothing, never crash

        val openDashboard = openDashboardIntent(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.ic_launcher_background))
            .setContentTitle(context.getString(R.string.budget_warning_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n$details"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openDashboard)          // tap the notification: Dashboard
            .addAction(                                 // or tap the button: Dashboard
                R.drawable.ic_notification,
                context.getString(R.string.open_dashboard),
                openDashboard
            )
            .setAutoCancel(true)
            .build()

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            NotificationManagerCompat.from(context).notify(BUDGET_NOTIFICATION_ID, notification)
        }
    }

    /** Part 3: an FCM message that arrives while the app is open. */
    fun showPush(context: Context, title: String, body: String) {
        if (!hasPermission(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_PUSH)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.ic_launcher_background))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openDashboardIntent(context))
            .setAutoCancel(true)
            .build()

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
        }
    }
}
