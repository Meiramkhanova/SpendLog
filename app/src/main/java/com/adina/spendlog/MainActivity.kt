package com.adina.spendlog

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adina.spendlog.ui.SpendLogApp
import com.adina.spendlog.ui.auth.AuthScreen
import com.adina.spendlog.ui.theme.SpendLogTheme
import com.adina.spendlog.ui.viewmodel.AppViewModelProvider
import com.adina.spendlog.ui.viewmodel.AuthViewModel
import com.adina.spendlog.ui.viewmodel.SpendLogViewModel

class MainActivity : ComponentActivity() {

    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — Worker still runs; notification may be skipped */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            SpendLogTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
                    val user by authViewModel.user.collectAsStateWithLifecycle()
                    val isGuest by authViewModel.isGuest.collectAsStateWithLifecycle()

                    if (user == null && !isGuest) {
                        AuthScreen(viewModel = authViewModel)
                    } else {
                        val spendLogViewModel: SpendLogViewModel =
                            viewModel(factory = AppViewModelProvider.Factory)
                        SpendLogApp(
                            viewModel = spendLogViewModel,
                            authViewModel = authViewModel
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
