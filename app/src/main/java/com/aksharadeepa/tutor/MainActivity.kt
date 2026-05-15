package com.aksharadeepa.tutor

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aksharadeepa.tutor.ui.AksharaDeepaAppRoot
import com.aksharadeepa.tutor.ui.LocalAppContainer
import com.aksharadeepa.tutor.ui.theme.AksharaDeepaTheme
import com.aksharadeepa.tutor.viewmodel.AppViewModel
import com.aksharadeepa.tutor.viewmodel.AppViewModelFactory

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val container = (application as AksharaDeepaApp).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                val viewModel: AppViewModel = viewModel(
                    factory = AppViewModelFactory(
                        container.repository,
                        container.preferences,
                        container.reminderScheduler
                    )
                )
                val settings by viewModel.settings.collectAsState()
                AksharaDeepaTheme(darkTheme = settings.darkTheme) {
                    AksharaDeepaAppRoot(viewModel)
                }
            }
        }
    }
}
