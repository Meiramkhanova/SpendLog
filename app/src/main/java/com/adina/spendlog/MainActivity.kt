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

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpendLogTheme {
                val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val user by authViewModel.user.collectAsStateWithLifecycle()

                if (user == null) {
                    AuthScreen(viewModel = authViewModel)
                } else {
                    val spendLogViewModel: SpendLogViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    SpendLogApp(viewModel = spendLogViewModel)
                }
            }
        }
    }
}