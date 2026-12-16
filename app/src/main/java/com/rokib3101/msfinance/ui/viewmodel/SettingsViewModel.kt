package com.rokib3101.msfinance.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.rokib3101.msfinance.core.security.AppLock
import com.rokib3101.msfinance.data.prefs.SettingsStore
import com.rokib3101.msfinance.data.prefs.ThemeMode
import kotlinx.coroutines.flow.StateFlow

/** Appearance settings and the PIN lock. */
class SettingsViewModel(
    private val settings: SettingsStore,
    val lock: AppLock
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settings.themeMode
    val dynamicColor: StateFlow<Boolean> = settings.dynamicColor
    val isPinSet: StateFlow<Boolean> = lock.isPinSet
    val biometricEnabled: StateFlow<Boolean> = lock.biometricEnabled
    val isLocked: StateFlow<Boolean> = lock.isLocked

    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)
    fun setDynamicColor(enabled: Boolean) = settings.setDynamicColor(enabled)
}
