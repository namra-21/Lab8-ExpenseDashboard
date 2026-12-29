package com.example.expensedashboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect

/** What the screens need to know about notifications. */
class NotificationPermissionState(
    val enabled: Boolean,
    val turnOn: () -> Unit
)

/**
 * Lab 8 Part 1: the POST_NOTIFICATIONS runtime permission.
 * - Asks once, at the first start, on Android 13+.
 * - "Don't allow" never blocks anything: enabled is just false, and the banner shows.
 * - turnOn asks again while Android still allows it, otherwise opens the app's
 *   notification settings so the user can switch them on there.
 * - Checks again every time the app comes back (e.g. from the Settings app).
 */
@Composable
fun rememberNotificationPermission(
    askOnStart: Boolean,
    onAsked: () -> Unit
): NotificationPermissionState {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var enabled by remember { mutableStateOf(Notifications.areEnabled(context)) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.d(TAG, "Notification permission granted: $granted")
        enabled = Notifications.areEnabled(context)
    }

    // Back from the Settings app (or any other app): check again.
    LifecycleResumeEffect(Unit) {
        enabled = Notifications.areEnabled(context)
        onPauseOrDispose { }
    }

    // First start: ask once.
    LaunchedEffect(askOnStart) {
        if (askOnStart) {
            onAsked()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifications.hasPermission(context)) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    return NotificationPermissionState(
        enabled = enabled,
        turnOn = {
            val canAskAgain = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !Notifications.hasPermission(context) &&
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
            if (canAskAgain) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openNotificationSettings(context)
            }
        }
    )
}

/** The phone's notification settings for this app. */
private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

/** D15: a banner at the top of the Dashboard, with a button to turn notifications on. */
@Composable
fun NotificationsOffBanner(onTurnOn: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(start = dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Notifications,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
            Text(
                text = stringResource(R.string.notifications_off),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = dimensionResource(R.dimen.item_spacing))
            )
            TextButton(onClick = onTurnOn) { Text(stringResource(R.string.turn_on)) }
        }
    }
}
