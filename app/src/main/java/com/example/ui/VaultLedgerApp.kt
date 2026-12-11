package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.CurrencyBadgePill
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.CurrencyScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.LedgerScreen

object VaultRoutes {
    const val LEDGER = "ledger"
    const val GOALS = "goals"
    const val CALCULATORS = "calculators"
    const val CURRENCIES = "currencies"
}

private data class VaultNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    VaultNavItem(VaultRoutes.LEDGER, "Ledger", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    VaultNavItem(VaultRoutes.GOALS, "Goals", Icons.Rounded.Savings, Icons.Outlined.Savings),
    VaultNavItem(VaultRoutes.CALCULATORS, "Calculators", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    VaultNavItem(VaultRoutes.CURRENCIES, "Currencies", Icons.Rounded.CurrencyExchange, Icons.Outlined.CurrencyExchange)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultLedgerApp(
    viewModel: VaultViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: VaultRoutes.LEDGER

    var showAddTransactionSheet by remember { mutableStateOf(false) }
    var showAddGoalSheet by remember { mutableStateOf(false) }
    var showTopCurrencyPicker by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "VaultLedger",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        CurrencyBadgePill(
                            currency = uiState.baseCurrency,
                            onClick = { showTopCurrencyPicker = true },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("topbar_base_currency_btn")
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (currentRoute) {
                    VaultRoutes.LEDGER -> {
                        ExtendedFloatingActionButton(
                            onClick = { showAddTransactionSheet = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Add Entry") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_transaction")
                        )
                    }
                    VaultRoutes.GOALS -> {
                        ExtendedFloatingActionButton(
                            onClick = { showAddGoalSheet = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("New Goal") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_goal")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = VaultRoutes.LEDGER,
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        composable(VaultRoutes.LEDGER) {
                            LedgerScreen(
                                uiState = uiState,
                                onBaseCurrencyChange = viewModel::setBaseCurrency,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onFilterTypeChange = viewModel::setFilterType,
                                onCategoryFilterToggle = viewModel::setCategoryFilter,
                                onSaveTransaction = viewModel::saveTransaction,
                                onDeleteTransaction = viewModel::deleteTransaction,
                                showAddSheet = showAddTransactionSheet,
                                onOpenAddSheet = { showAddTransactionSheet = true },
                                onCloseAddSheet = { showAddTransactionSheet = false }
                            )
                        }
                        composable(VaultRoutes.GOALS) {
                            GoalsScreen(
                                uiState = uiState,
                                onSaveGoal = viewModel::saveGoal,
                                onDeleteGoal = viewModel::deleteGoal,
                                onAdjustGoalProgress = viewModel::adjustGoalProgress,
                                showAddSheet = showAddGoalSheet,
                                onOpenAddSheet = { showAddGoalSheet = true },
                                onCloseAddSheet = { showAddGoalSheet = false }
                            )
                        }
                        composable(VaultRoutes.CALCULATORS) {
                            CalculatorsScreen(
                                uiState = uiState,
                                onCalculatorCurrencyChange = viewModel::setCalculatorCurrency
                            )
                        }
                        composable(VaultRoutes.CURRENCIES) {
                            CurrencyScreen(
                                uiState = uiState,
                                onConverterPairChange = viewModel::setConverterPair,
                                onUpdateRate = viewModel::updateCurrencyRate,
                                onTogglePinned = viewModel::toggleCurrencyPinned,
                                onSyncLiveRates = viewModel::syncLiveCurrencyRates,
                                onResetRates = viewModel::resetAllCurrencyRates,
                                onDismissSyncMessage = viewModel::clearRateSyncMessage
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTopCurrencyPicker) {
        CurrencyPickerSheet(
            title = "Primary Base Currency",
            currencies = uiState.currencies,
            selectedCode = uiState.baseCurrency.code,
            onSelect = { viewModel.setBaseCurrency(it.code) },
            onDismiss = { showTopCurrencyPicker = false }
        )
    }
}
