package com.rokib3101.msfinance

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rokib3101.msfinance.ui.lock.LockScreen
import com.rokib3101.msfinance.ui.navigation.AppNavigation
import com.rokib3101.msfinance.ui.navigation.Routes
import com.rokib3101.msfinance.ui.theme.MSFinanceTheme
import com.rokib3101.msfinance.ui.viewmodel.AppViewModels
import com.rokib3101.msfinance.ui.viewmodel.AssetViewModel
import com.rokib3101.msfinance.ui.viewmodel.BackupViewModel
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodel.SettingsViewModel
import com.rokib3101.msfinance.ui.viewmodel.ShoppingViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/** Single activity. Extends FragmentActivity because BiometricPrompt needs it. */
class MainActivity : FragmentActivity() {

    private val appContainer get() = (application as MsFinanceApp).container

    private val finance: FinanceViewModel by viewModels {
        viewModelFactory { initializer { FinanceViewModel(appContainer.finance) } }
    }
    private val assets: AssetViewModel by viewModels {
        viewModelFactory { initializer { AssetViewModel(appContainer.assets) } }
    }
    private val shopping: ShoppingViewModel by viewModels {
        viewModelFactory { initializer { ShoppingViewModel(appContainer.shopping) } }
    }
    private val backup: BackupViewModel by viewModels {
        viewModelFactory { initializer { BackupViewModel(appContainer.backup) } }
    }
    private val settings: SettingsViewModel by viewModels {
        viewModelFactory { initializer { SettingsViewModel(appContainer.settings, appContainer.lock) } }
    }

    private val pendingRoute = MutableStateFlow<String?>(null)
    private var stoppedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) pendingRoute.value = Routes.forShortcutAction(intent?.action)

        val vms = AppViewModels(finance, assets, shopping, backup, settings)
        setContent { AppRoot(vms) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        Routes.forShortcutAction(intent.action)?.let { pendingRoute.value = it }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        // Ask for the PIN again if the app was away for a while.
        if (stoppedAt != 0L && SystemClock.elapsedRealtime() - stoppedAt > RELOCK_AFTER_MS) {
            appContainer.lock.lock()
        }
        stoppedAt = 0L
    }

    @Composable
    private fun AppRoot(vms: AppViewModels) {
        val themeMode by vms.settings.themeMode.collectAsStateWithLifecycle()
        val dynamicColor by vms.settings.dynamicColor.collectAsStateWithLifecycle()
        val ready by appContainer.ready.collectAsStateWithLifecycle()
        val locked by vms.settings.isLocked.collectAsStateWithLifecycle()
        val biometric by vms.settings.biometricEnabled.collectAsStateWithLifecycle()
        val route by pendingRoute.collectAsStateWithLifecycle()

        MSFinanceTheme(themeMode = themeMode, dynamicColor = dynamicColor) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                when {
                    // Never show data before the PIN has been entered.
                    locked -> LockScreen(lock = vms.settings.lock, biometricEnabled = biometric)
                    !ready -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    else -> AppNavigation(
                        vms = vms,
                        pendingRoute = route,
                        onRouteHandled = { pendingRoute.value = null }
                    )
                }
            }
        }
    }

    private companion object {
        const val RELOCK_AFTER_MS = 60_000L
    }
}
