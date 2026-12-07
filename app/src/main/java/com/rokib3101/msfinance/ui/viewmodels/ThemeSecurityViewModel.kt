package com.rokib3101.msfinance.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import com.rokib3101.msfinance.core.security.AppLockService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

class ThemeSecurityViewModel(
    val lockService: AppLockService,
    private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("ms_finance_theme", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(getSavedThemeMode())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _dynamicColor = MutableStateFlow(prefs.getBoolean("dynamic_color", true))
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    private fun getSavedThemeMode(): AppThemeMode {
        val saved = prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
        return try {
            AppThemeMode.valueOf(saved)
        } catch (_: Exception) {
            AppThemeMode.SYSTEM
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun setDynamicColor(enabled: Boolean) {
        _dynamicColor.value = enabled
        prefs.edit().putBoolean("dynamic_color", enabled).apply()
    }
}
