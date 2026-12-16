package com.rokib3101.msfinance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rokib3101.msfinance.ui.cashcounter.CashCounterScreen
import com.rokib3101.msfinance.ui.comparator.ComparatorDetailScreen
import com.rokib3101.msfinance.ui.comparator.ComparatorListsScreen
import com.rokib3101.msfinance.ui.finance.AssetsScreen
import com.rokib3101.msfinance.ui.finance.CategoriesScreen
import com.rokib3101.msfinance.ui.finance.FinanceDashboardScreen
import com.rokib3101.msfinance.ui.finance.FinanceSettingsScreen
import com.rokib3101.msfinance.ui.finance.InsightsScreen
import com.rokib3101.msfinance.ui.finance.SummaryScreen
import com.rokib3101.msfinance.ui.finance.TransactionEntryScreen
import com.rokib3101.msfinance.ui.finance.TransactionHistoryScreen
import com.rokib3101.msfinance.ui.finance.TrashScreen
import com.rokib3101.msfinance.ui.finance.WalletsScreen
import com.rokib3101.msfinance.ui.home.HomeScreen
import com.rokib3101.msfinance.ui.settings.AboutScreen
import com.rokib3101.msfinance.ui.settings.PrivacyPolicyScreen
import com.rokib3101.msfinance.ui.settings.SettingsScreen
import com.rokib3101.msfinance.ui.settings.SocialMediaScreen
import com.rokib3101.msfinance.ui.shopping.ShoppingDetailScreen
import com.rokib3101.msfinance.ui.shopping.ShoppingListsScreen
import com.rokib3101.msfinance.ui.viewmodel.AppViewModels

@Composable
fun AppNavigation(
    vms: AppViewModels,
    pendingRoute: String?,
    onRouteHandled: () -> Unit
) {
    val nav: NavHostController = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    val idArg = listOf(navArgument("id") { type = NavType.StringType })

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onFinance = { nav.navigate(Routes.FINANCE) },
                onCashCounter = { nav.navigate(Routes.CASH_COUNTER) },
                onComparator = { nav.navigate(Routes.COMPARATOR) },
                onShopping = { nav.navigate(Routes.SHOPPING) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
                onAbout = { nav.navigate(Routes.ABOUT) },
                onSocial = { nav.navigate(Routes.SOCIAL) },
                onPrivacy = { nav.navigate(Routes.PRIVACY) }
            )
        }

        composable(Routes.FINANCE) {
            FinanceDashboardScreen(
                viewModel = vms.finance,
                onBack = back,
                onNewEntry = { nav.navigate(Routes.ENTRY) },
                onHistory = { nav.navigate(Routes.HISTORY) },
                onInsights = { nav.navigate(Routes.INSIGHTS) },
                onSettings = { nav.navigate(Routes.FINANCE_SETTINGS) },
                onAssets = { nav.navigate(Routes.ASSETS) },
                onSummary = { nav.navigate(Routes.SUMMARY) }
            )
        }
        composable(Routes.ENTRY) { TransactionEntryScreen(vms.finance, back) }
        composable(Routes.HISTORY) { TransactionHistoryScreen(vms.finance, back) }
        composable(Routes.INSIGHTS) { InsightsScreen(vms.finance, back) }
        composable(Routes.SUMMARY) { SummaryScreen(vms.finance, back) }
        composable(Routes.ASSETS) { AssetsScreen(vms.assets, back) }
        composable(Routes.WALLETS) { WalletsScreen(vms.finance, back) }
        composable(Routes.CATEGORIES) { CategoriesScreen(vms.finance, back) }
        composable(Routes.TRASH) { TrashScreen(vms.finance, back) }
        composable(Routes.FINANCE_SETTINGS) {
            FinanceSettingsScreen(
                finance = vms.finance,
                backup = vms.backup,
                settings = vms.settings,
                onWallets = { nav.navigate(Routes.WALLETS) },
                onCategories = { nav.navigate(Routes.CATEGORIES) },
                onTrash = { nav.navigate(Routes.TRASH) },
                onBack = back
            )
        }

        composable(Routes.CASH_COUNTER) { CashCounterScreen(vms.assets, back) }

        composable(Routes.COMPARATOR) {
            ComparatorListsScreen(vms.shopping, back) { id -> nav.navigate(Routes.comparatorDetail(id)) }
        }
        composable(Routes.COMPARATOR_DETAIL, arguments = idArg) { entry ->
            ComparatorDetailScreen(vms.shopping, entry.arguments?.getString("id").orEmpty(), back)
        }

        composable(Routes.SHOPPING) {
            ShoppingListsScreen(vms.shopping, back) { id -> nav.navigate(Routes.shoppingDetail(id)) }
        }
        composable(Routes.SHOPPING_DETAIL, arguments = idArg) { entry ->
            ShoppingDetailScreen(vms.shopping, vms.finance, entry.arguments?.getString("id").orEmpty(), back)
        }

        composable(Routes.SETTINGS) { SettingsScreen(vms.settings, vms.backup, back) }
        composable(Routes.ABOUT) { AboutScreen(back) }
        composable(Routes.SOCIAL) { SocialMediaScreen(back) }
        composable(Routes.PRIVACY) { PrivacyPolicyScreen(back) }
    }

    // A home-screen shortcut asked for a specific screen.
    LaunchedEffect(pendingRoute) {
        if (pendingRoute != null) {
            nav.navigate(pendingRoute) { launchSingleTop = true }
            onRouteHandled()
        }
    }
}
