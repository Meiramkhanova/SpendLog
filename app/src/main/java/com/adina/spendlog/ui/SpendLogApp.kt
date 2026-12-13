package com.adina.spendlog.ui

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.adina.spendlog.ui.navigation.Routes
import com.adina.spendlog.ui.viewmodel.AppViewModelProvider
import com.adina.spendlog.ui.viewmodel.SpendLogViewModel
import com.adina.spendlog.ui.viewmodel.TransactionFormViewModel
import androidx.compose.material.icons.filled.CurrencyExchange
import com.adina.spendlog.ui.viewmodel.RatesViewModel
import com.adina.spendlog.ui.viewmodel.AuthViewModel
import androidx.compose.material.icons.filled.Person


@Composable
fun SpendLogApp(
    viewModel: SpendLogViewModel,
    authViewModel: AuthViewModel
) {
    val user by authViewModel.user.collectAsStateWithLifecycle()
    val isAuthenticated = user != null

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomBarRoutes

    LaunchedEffect(uiState.message) {
        val message = uiState.message ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message.text,
            actionLabel = message.actionLabel,
            duration = if (message.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
        )
        viewModel.consumeMessage(message.id)
        if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    BottomItem(navController, currentRoute, Routes.Transactions, "Entries", Icons.AutoMirrored.Filled.ListAlt)
                    NavigationBarItem(
                        selected = currentRoute == Routes.Overview,
                        onClick = { navController.navigateToTab(Routes.Overview) },
                        icon = {
                            BadgedBox(badge = {
                                if (uiState.overBudgetCount > 0) Badge { Text(uiState.overBudgetCount.toString()) }
                            }) {
                                Icon(Icons.Filled.Insights, contentDescription = null)
                            }
                        },
                        label = { Text("Overview") }
                    )
                    BottomItem(navController, currentRoute, Routes.Accounts, "Accounts", Icons.Filled.AccountBalanceWallet)
                    BottomItem(navController, currentRoute, Routes.Rates, "Rates", Icons.Filled.CurrencyExchange)
                    BottomItem(navController, currentRoute, Routes.Profile, "Profile", Icons.Filled.Person)
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.Transactions,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.Transactions) {
                TransactionsScreen(
                    uiState = uiState,
                    onAddTransaction = {
                    if (isAuthenticated) {
                        navController.navigate(Routes.newTransaction())
                    } else {
                        viewModel.showMessage("Sign in to add entries")
                    }
                        },
                    onLoadDemo = {
                        if (isAuthenticated) {
                            viewModel.loadDemoMonth()
                        } else {
                            viewModel.showMessage("Sign in to load demo data")
                        }
                    },
                    onOpenTransaction = { id -> navController.navigate(Routes.transactionDetail(id)) }
                )
            }
            composable(Routes.Overview) {
                OverviewScreen(
                    uiState = uiState,
                    onSaveBudget = { category, limit, isNew ->
                        if (isAuthenticated) viewModel.saveBudget(category, limit, isNew)
                        else viewModel.showMessage("Sign in to manage budgets")
                    },
                    onDeleteBudget = { category ->
                        if (isAuthenticated) viewModel.deleteBudget(category)
                        else viewModel.showMessage("Sign in to manage budgets")
                    },
                    onOpenCategory = { category -> navController.navigate(Routes.categoryHistory(category)) },
                    isAuthenticated = isAuthenticated
                )
            }
            composable(Routes.Accounts) {
                AccountsScreen(
                    uiState = uiState,
                    onSaveAccount = { draft ->
                        if (isAuthenticated) viewModel.saveAccount(draft)
                        else viewModel.showMessage("Sign in to manage accounts")
                    },
                    onDeleteAccount = { id ->
                        if (isAuthenticated) viewModel.deleteAccount(id)
                        else viewModel.showMessage("Sign in to manage accounts")
                    },
                    isAuthenticated = isAuthenticated
                )
            }
            composable(Routes.Rates) {
                val ratesViewModel: RatesViewModel = viewModel(factory = AppViewModelProvider.Factory)
                RatesScreen(viewModel = ratesViewModel)
            }
            composable(Routes.Profile) {
                ProfileScreen(
                    email = user?.email,
                    uid = user?.uid,
                    isAuthenticated = isAuthenticated,
                    onLogout = authViewModel::logout,
                    onSignIn = authViewModel::clearGuest
                )
            }
            composable(
                route = Routes.TransactionDetail,
                arguments = listOf(navArgument(Routes.TransactionIdArg) { type = NavType.IntType })
            ) { entry ->
                val transactionId = entry.arguments?.getInt(Routes.TransactionIdArg) ?: return@composable
                TransactionDetailScreen(
                    transactionId = transactionId,
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onEdit = { id ->
                        if (isAuthenticated) {
                            navController.navigate(Routes.editTransaction(id))
                        } else {
                            viewModel.showMessage("Sign in to edit entries")
                        }
                    },
                    onDelete = { id ->
                        if (isAuthenticated) {
                            viewModel.deleteTransaction(id)
                            navController.popBackStack()
                        } else {
                            viewModel.showMessage("Sign in to delete entries")
                        }
                    },
                    onOpenCategory = { category -> navController.navigate(Routes.categoryHistory(category)) },
                    isAuthenticated = isAuthenticated
                )
            }
            composable(
                route = Routes.TransactionForm,
                arguments = listOf(
                    navArgument(Routes.TransactionIdArg) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                val formViewModel: TransactionFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
                TransactionFormScreen(
                    viewModel = formViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { message ->
                        viewModel.showMessage(message)
                        navController.popBackStack()
                    },
                    onOpenAccounts = {
                        navController.popBackStack()
                        navController.navigateToTab(Routes.Accounts)
                    }
                )
            }
            composable(
                route = Routes.CategoryHistory,
                arguments = listOf(navArgument(Routes.CategoryArg) { type = NavType.StringType })
            ) { entry ->
                val category = entry.arguments?.getString(Routes.CategoryArg)?.let(Uri::decode) ?: return@composable
                CategoryHistoryScreen(
                    category = category,
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onOpenTransaction = { id -> navController.navigate(Routes.transactionDetail(id)) }
                )
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BottomItem(
    navController: NavHostController,
    currentRoute: String?,
    route: String,
    label: String,
    icon: ImageVector
) {
    NavigationBarItem(
        selected = currentRoute == route,
        onClick = { navController.navigateToTab(route) },
        icon = { Icon(icon, contentDescription = null) },
        label = { Text(label) }
    )
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
