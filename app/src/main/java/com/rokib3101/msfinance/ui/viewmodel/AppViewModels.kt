package com.rokib3101.msfinance.ui.viewmodel

/** The view models shared across screens (all owned by [com.rokib3101.msfinance.MainActivity]). */
class AppViewModels(
    val finance: FinanceViewModel,
    val assets: AssetViewModel,
    val shopping: ShoppingViewModel,
    val backup: BackupViewModel,
    val settings: SettingsViewModel
)
