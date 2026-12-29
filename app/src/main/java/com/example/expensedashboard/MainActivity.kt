package com.example.expensedashboard

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensedashboard.data.ThemeMode
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme

/**
 * AppCompatActivity (not ComponentActivity) so the in-app language switch works on every Android version.
 */
class MainActivity : AppCompatActivity() {

    /** Goes up each time a notification asks to open the Dashboard. */
    private val openDashboardSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        // Only on a fresh start: a rotation or language change reuses the same intent.
        if (savedInstanceState == null) handleNotificationTap(intent)
        enableEdgeToEdge()
        setContent {
            // Lab 7: the theme comes from Settings (DataStore), so a change repaints the app at once.
            val settingsViewModel: SettingsViewModel = viewModel()
            val settings by settingsViewModel.settings.collectAsState()
            val darkTheme = when (settings?.theme) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                else -> isSystemInDarkTheme()
            }

            // Status bar icons follow the app's theme, not only the phone's.
            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                )
            }

            ExpenseDashboardTheme(darkTheme = darkTheme) {
                ExpenseNavApp(
                    settingsViewModel = settingsViewModel,
                    openDashboardSignal = openDashboardSignal.intValue
                )
            }
        }
    }

    /** The app was already open (launchMode singleTop) and a notification was tapped. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationTap(intent)
    }

    private fun handleNotificationTap(intent: Intent?) {
        if (intent?.action == ACTION_OPEN_DASHBOARD) {
            Log.d(TAG, "Notification tapped: open the Dashboard")
            openDashboardSignal.intValue++
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }
}
