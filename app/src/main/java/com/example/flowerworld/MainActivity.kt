package com.example.flowerworld

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flowerworld.navigation.AppNavigation
import com.example.flowerworld.ui.AppLanguageProvider
import com.example.flowerworld.ui.theme.FlowerWorldTheme
import com.example.flowerworld.ui.withLanguage

class MainActivity : ComponentActivity() {
    private val viewModel: RootViewModel by viewModels { RootViewModel.Factory }

    /** Applies the language chosen in the settings (the device language until one is chosen). */
    override fun attachBaseContext(newBase: Context) {
        // the activity is not attached yet, so neither `application` nor a ViewModel is available here
        val container = (newBase.applicationContext as FlowerWorldApp).container
        super.attachBaseContext(newBase.withLanguage(container.settingsRepository.language.value))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            val language by viewModel.language.collectAsStateWithLifecycle()
            // the language is switched in place, without restarting the activity
            AppLanguageProvider(language) {
                FlowerWorldTheme {
                    AppNavigation()
                }
            }
        }
    }

    /** Android 13+ needs the user's consent to show the watering reminders. */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
            .launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
