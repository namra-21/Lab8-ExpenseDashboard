package com.example.expensedashboard

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Part 3: FCM.
 * - App closed / in the background: Android shows the console message by itself
 *   (channel and icon from AndroidManifest.xml).
 * - App open: onMessageReceived is called, and we show it as a notification here.
 */
class ExpenseMessagingService : FirebaseMessagingService() {

    /** A new registration token (first start, reinstall, cleared data). */
    override fun onNewToken(token: String) {
        Log.d(TAG, "FCM registration token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: ""
        Log.d(TAG, "FCM message received: $title / $body")
        Notifications.showPush(this, title, body)
    }
}
