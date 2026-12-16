package com.rokib3101.msfinance.ui.navigation

object Routes {
    const val HOME = "home"
    const val FINANCE = "finance"
    const val ENTRY = "finance/entry"
    const val HISTORY = "finance/history"
    const val INSIGHTS = "finance/insights"
    const val SUMMARY = "finance/summary"
    const val ASSETS = "finance/assets"
    const val WALLETS = "finance/wallets"
    const val CATEGORIES = "finance/categories"
    const val TRASH = "finance/trash"
    const val FINANCE_SETTINGS = "finance/settings"
    const val CASH_COUNTER = "cash_counter"
    const val COMPARATOR = "comparator"
    const val COMPARATOR_DETAIL = "comparator/{id}"
    const val SHOPPING = "shopping"
    const val SHOPPING_DETAIL = "shopping/{id}"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val SOCIAL = "social"
    const val PRIVACY = "privacy"

    fun comparatorDetail(id: String) = "comparator/$id"
    fun shoppingDetail(id: String) = "shopping/$id"

    // Home-screen shortcut actions (see res/xml/shortcuts.xml).
    const val ACTION_NEW_TRANSACTION = "com.rokib3101.msfinance.action.NEW_TRANSACTION"
    const val ACTION_CASH_COUNTER = "com.rokib3101.msfinance.action.CASH_COUNTER"
    const val ACTION_SHOPPING_LIST = "com.rokib3101.msfinance.action.SHOPPING_LIST"

    fun forShortcutAction(action: String?): String? = when (action) {
        ACTION_NEW_TRANSACTION -> ENTRY
        ACTION_CASH_COUNTER -> CASH_COUNTER
        ACTION_SHOPPING_LIST -> SHOPPING
        else -> null
    }
}
