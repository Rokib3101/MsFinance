package com.rokib3101.msfinance.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppLockService(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ms_finance_security", Context.MODE_PRIVATE)

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isPinSet = MutableStateFlow(false)
    val isPinSet: StateFlow<Boolean> = _isPinSet.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    init {
        loadSecuritySettings()
    }

    fun loadSecuritySettings() {
        val pin = prefs.getString("app_lock_pin", null)
        val bio = prefs.getBoolean("app_lock_biometric", false)
        val pinExists = !pin.isNullOrEmpty()
        _isPinSet.value = pinExists
        _biometricEnabled.value = bio
        if (pinExists) {
            _isLocked.value = true
        }
    }

    fun isBiometricSupported(): Boolean {
        val biometricManager = BiometricManager.from(context)
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        return canAuth == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun setPin(pin: String): Boolean {
        return try {
            prefs.edit().putString("app_lock_pin", pin).apply()
            _isPinSet.value = true
            _isLocked.value = false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun verifyPin(enteredPin: String): Boolean {
        val storedPin = prefs.getString("app_lock_pin", null)
        if (storedPin == enteredPin) {
            _isLocked.value = false
            return true
        }
        return false
    }

    fun removePin() {
        prefs.edit()
            .remove("app_lock_pin")
            .remove("app_lock_biometric")
            .apply()
        _isPinSet.value = false
        _biometricEnabled.value = false
        _isLocked.value = false
    }

    fun setBiometricEnabled(enabled: Boolean) {
        _biometricEnabled.value = enabled
        prefs.edit().putBoolean("app_lock_biometric", enabled).apply()
    }

    fun lockApp() {
        if (_isPinSet.value) {
            _isLocked.value = true
        }
    }

    fun unlockApp() {
        _isLocked.value = false
    }
}
