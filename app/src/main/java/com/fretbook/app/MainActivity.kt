package com.fretbook.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.fretbook.app.ui.navigation.AppNavigation
import com.fretbook.app.ui.theme.FretbookTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // если откажут — приложение работает, просто без уведомлений (не навязываем)
        }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        askNotificationPermission()
        // com.fretbook.app.work.ReminderScheduler.scheduleTestOneShot(this) // раскомментить для демо уведомления
        com.fretbook.app.work.ReminderScheduler.schedule(this)

        setContent {
            val settingsVm: com.fretbook.app.ui.settings.SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
            val settings by settingsVm.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (settings.themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            FretbookTheme(
                darkTheme = darkTheme,
                seedColor = settings.seedColor
            ) {
                AppNavigation()
            }
        }
    }
}