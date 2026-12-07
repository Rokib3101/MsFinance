package com.rokib3101.msfinance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rokib3101.msfinance.ui.screens.cashcounter.CashCounterScreen
import com.rokib3101.msfinance.ui.screens.comparator.UnitPriceComparatorDetailScreen
import com.rokib3101.msfinance.ui.screens.comparator.UnitPriceComparatorScreen
import com.rokib3101.msfinance.ui.screens.finance.*
import com.rokib3101.msfinance.ui.screens.home.HomeScreen
import com.rokib3101.msfinance.ui.screens.info.AboutScreen
import com.rokib3101.msfinance.ui.screens.info.PrivacyPolicyScreen
import com.rokib3101.msfinance.ui.screens.info.SettingsScreen
import com.rokib3101.msfinance.ui.screens.info.SocialMediaScreen
import com.rokib3101.msfinance.ui.screens.security.AppLockGuard
import com.rokib3101.msfinance.ui.screens.shopping.MarketDetailScreen
import com.rokib3101.msfinance.ui.screens.shopping.ShoppingListScreen
import com.rokib3101.msfinance.ui.viewmodels.AssetViewModel
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodels.ShoppingViewModel
import com.rokib3101.msfinance.ui.viewmodels.ThemeSecurityViewModel

object Routes {
    const val HOME = "home"
    const val FINANCE = "finance"
    const val FINANCE_ENTRY = "finance/entry"
    const val FINANCE_HISTORY = "finance/history"
    const val FINANCE_INSIGHTS = "finance/insights"
    const val FINANCE_SUMMARY = "finance/summary"
    const val FINANCE_ASSETS = "finance/assets"
    const val FINANCE_WALLETS = "finance/wallets"
    const val FINANCE_CATEGORIES = "finance/categories"
    const val FINANCE_TRASH = "finance/trash"
    const val FINANCE_SETTINGS = "finance/settings"
    const val CASH_COUNTER = "cash_counter"
    const val COMPARATOR = "comparator"
    const val COMPARATOR_DETAIL = "comparator/detail/{id}/{title}"
    const val SHOPPING = "shopping"
    const val SHOPPING_DETAIL = "shopping/detail/{id}/{title}"
    const val ABOUT = "about"
    const val SOCIAL_MEDIA = "social_media"
    const val PRIVACY_POLICY = "privacy_policy"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    financeViewModel: FinanceViewModel,
    assetViewModel: AssetViewModel,
    shoppingViewModel: ShoppingViewModel,
    themeViewModel: ThemeSecurityViewModel
) {
    AppLockGuard(lockService = themeViewModel.lockService) {
        NavHost(navController = navController, startDestination = Routes.HOME) {
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateToFinance = { navController.navigate(Routes.FINANCE) },
                    onNavigateToCashCounter = { navController.navigate(Routes.CASH_COUNTER) },
                    onNavigateToComparator = { navController.navigate(Routes.COMPARATOR) },
                    onNavigateToShopping = { navController.navigate(Routes.SHOPPING) },
                    onNavigateToAbout = { navController.navigate(Routes.ABOUT) },
                    onNavigateToSocialMedia = { navController.navigate(Routes.SOCIAL_MEDIA) },
                    onNavigateToPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                    onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(Routes.FINANCE) {
                FinanceDashboardScreen(
                    viewModel = financeViewModel,
                    onNavigateToEntry = { navController.navigate(Routes.FINANCE_ENTRY) },
                    onNavigateToHistory = { navController.navigate(Routes.FINANCE_HISTORY) },
                    onNavigateToInsights = { navController.navigate(Routes.FINANCE_INSIGHTS) },
                    onNavigateToSettings = { navController.navigate(Routes.FINANCE_SETTINGS) },
                    onNavigateToAssets = { navController.navigate(Routes.FINANCE_ASSETS) },
                    onNavigateToSummary = { navController.navigate(Routes.FINANCE_SUMMARY) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_ENTRY) {
                TransactionEntryScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_HISTORY) {
                TransactionHistoryScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_INSIGHTS) {
                SmartInsightsScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_SUMMARY) {
                MonthlySummaryScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_ASSETS) {
                AssetListScreen(
                    viewModel = assetViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_WALLETS) {
                WalletManagementScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_CATEGORIES) {
                CategoryManagementScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_TRASH) {
                TrashManagementScreen(
                    viewModel = financeViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FINANCE_SETTINGS) {
                FinanceSettingsScreen(
                    viewModel = financeViewModel,
                    assetViewModel = assetViewModel,
                    themeViewModel = themeViewModel,
                    onNavigateToWallets = { navController.navigate(Routes.FINANCE_WALLETS) },
                    onNavigateToCategories = { navController.navigate(Routes.FINANCE_CATEGORIES) },
                    onNavigateToTrash = { navController.navigate(Routes.FINANCE_TRASH) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CASH_COUNTER) {
                CashCounterScreen(
                    financeViewModel = financeViewModel,
                    assetViewModel = assetViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.COMPARATOR) {
                UnitPriceComparatorScreen(
                    viewModel = shoppingViewModel,
                    onNavigateToDetail = { id, title ->
                        navController.navigate("comparator/detail/$id/$title")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.COMPARATOR_DETAIL,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                UnitPriceComparatorDetailScreen(
                    listId = id,
                    listTitle = title,
                    viewModel = shoppingViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SHOPPING) {
                ShoppingListScreen(
                    viewModel = shoppingViewModel,
                    onNavigateToDetail = { id, title ->
                        navController.navigate("shopping/detail/$id/$title")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.SHOPPING_DETAIL,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                MarketDetailScreen(
                    listId = id,
                    listTitle = title,
                    viewModel = shoppingViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ABOUT) {
                AboutScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(Routes.SOCIAL_MEDIA) {
                SocialMediaScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(Routes.PRIVACY_POLICY) {
                PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    themeViewModel = themeViewModel,
                    shoppingViewModel = shoppingViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
