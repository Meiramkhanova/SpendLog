package com.adina.spendlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adina.spendlog.ui.SpendLogApp
import com.adina.spendlog.ui.auth.AuthScreen
import com.adina.spendlog.ui.theme.SpendLogTheme
import com.adina.spendlog.ui.viewmodel.AppViewModelProvider
import com.adina.spendlog.ui.viewmodel.AuthViewModel
import com.adina.spendlog.ui.viewmodel.SpendLogViewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}