package com.rokib3101.msfinance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rokib3101.msfinance.core.security.AppLockService
import com.rokib3101.msfinance.data.repository.AssetRepository
import com.rokib3101.msfinance.data.repository.FinanceRepository
import com.rokib3101.msfinance.data.repository.ShoppingMarketRepository
import com.rokib3101.msfinance.ui.navigation.AppNavigation
import com.rokib3101.msfinance.ui.theme.MSFinanceTheme
import com.rokib3101.msfinance.ui.viewmodels.AssetViewModel
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodels.ShoppingViewModel
import com.rokib3101.msfinance.ui.viewmodels.ThemeSecurityViewModel
import java.io.PrintWriter
import java.io.StringWriter

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        try {
            val financeRepo = FinanceRepository(applicationContext)
            val assetRepo = AssetRepository(applicationContext)
            val shoppingRepo = ShoppingMarketRepository(applicationContext)
            val lockSvc = AppLockService(applicationContext)

            val financeViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FinanceViewModel(financeRepo) as T
                }
            })[FinanceViewModel::class.java]

            val assetViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AssetViewModel(assetRepo) as T
                }
            })[AssetViewModel::class.java]

            val shoppingViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ShoppingViewModel(shoppingRepo) as T
                }
            })[ShoppingViewModel::class.java]

            val themeViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ThemeSecurityViewModel(lockSvc, applicationContext) as T
                }
            })[ThemeSecurityViewModel::class.java]

            setContent {
                val themeMode by themeViewModel.themeMode.collectAsState()
                val dynamicColor by themeViewModel.dynamicColor.collectAsState()
                MSFinanceTheme(themeMode = themeMode, dynamicColor = dynamicColor) {
                    AppNavigation(
                        financeViewModel = financeViewModel,
                        assetViewModel = assetViewModel,
                        shoppingViewModel = shoppingViewModel,
                        themeViewModel = themeViewModel
                    )
                }
            }
        } catch (e: Throwable) {
            val sw = StringWriter()
            e.printStackTrace(PrintWriter(sw))
            val intent = Intent(this, CrashActivity::class.java).apply {
                putExtra("error_details", sw.toString())
            }
            startActivity(intent)
            finish()
        }
    }
}
