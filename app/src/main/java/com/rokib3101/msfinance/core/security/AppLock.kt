package com.rokib3101.msfinance.core.security

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * PIN lock state. Uses the same preference file as earlier versions; a legacy plain-text PIN is
 * upgraded to a salted hash the first time it is used.
 */
class AppLock(private val prefs: SharedPreferences) {

    private val _isPinSet = MutableStateFlow(false)
    val isPinSet: StateFlow<Boolean> = _isPinSet.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    init {
        migrateLegacyPin()
        _isPinSet.value = prefs.getString(KEY_HASH, null).orEmpty().isNotEmpty()
        _biometricEnabled.value = _isPinSet.value && prefs.getBoolean(KEY_BIOMETRIC, false)
        _isLocked.value = _isPinSet.value
    }

    private fun migrateLegacyPin() {
        val legacy = prefs.getString(KEY_LEGACY_PIN, null)
        if (!legacy.isNullOrEmpty() && prefs.getString(KEY_HASH, null).isNullOrEmpty()) {
            val salt = PinHasher.newSalt()
            prefs.edit()
                .putString(KEY_SALT, salt)
                .putString(KEY_HASH, PinHasher.hash(legacy, salt))
                .remove(KEY_LEGACY_PIN)
                .apply()
        } else if (legacy != null) {
            prefs.edit().remove(KEY_LEGACY_PIN).apply()
        }
    }

    fun setPin(pin: String): Boolean {
        if (!PinHasher.isValidPin(pin)) return false
        val salt = PinHasher.newSalt()
        prefs.edit()
            .putString(KEY_SALT, salt)
            .putString(KEY_HASH, PinHasher.hash(pin, salt))
            .apply()
        _isPinSet.value = true
        _isLocked.value = false
        return true
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_SALT, null) ?: return false
        val hash = prefs.getString(KEY_HASH, null) ?: return false
        val ok = PinHasher.matches(pin, salt, hash)
        if (ok) _isLocked.value = false
        return ok
    }

    fun removePin() {
        prefs.edit().remove(KEY_HASH).remove(KEY_SALT).remove(KEY_BIOMETRIC).apply()
        _isPinSet.value = false
        _biometricEnabled.value = false
        _isLocked.value = false
    }

    fun setBiometricEnabled(enabled: Boolean) {
        val value = enabled && _isPinSet.value
        _biometricEnabled.value = value
        prefs.edit().putBoolean(KEY_BIOMETRIC, value).apply()
    }

    fun lock() {
        if (_isPinSet.value) _isLocked.value = true
    }

    fun unlock() {
        _isLocked.value = false
    }

    private companion object {
        const val KEY_LEGACY_PIN = "app_lock_pin"
        const val KEY_HASH = "app_lock_pin_hash"
        const val KEY_SALT = "app_lock_pin_salt"
        const val KEY_BIOMETRIC = "app_lock_biometric"
    }
}
