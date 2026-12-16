package com.rokib3101.msfinance

import android.app.Application
import android.content.Context
import android.content.Intent
import com.rokib3101.msfinance.core.security.AppLock
import com.rokib3101.msfinance.data.backup.BackupManager
import com.rokib3101.msfinance.data.prefs.SettingsStore
import com.rokib3101.msfinance.data.repo.AssetRepository
import com.rokib3101.msfinance.data.repo.FinanceRepository
import com.rokib3101.msfinance.data.repo.ShoppingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

/** Owns the app-wide singletons: repositories, settings and the app lock. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val dataDir = appContext.filesDir

    val finance = FinanceRepository(dataDir)
    val assets = AssetRepository(dataDir)
    val shopping = ShoppingRepository(dataDir)
    val backup = BackupManager(appContext.contentResolver, finance, assets, shopping)
    val settings = SettingsStore(appContext.getSharedPreferences("ms_finance_theme", Context.MODE_PRIVATE))
    val lock = AppLock(appContext.getSharedPreferences("ms_finance_security", Context.MODE_PRIVATE))

    private val _ready = MutableStateFlow(false)
    /** True once all data has been read from disk. */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    init {
        scope.launch {
            finance.load()
            assets.load()
            shopping.load()
            _ready.value = true
        }
    }
}

class MsFinanceApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        installCrashScreen()
        container = AppContainer(this)
    }

    /** Shows the stack trace in [CrashActivity] instead of silently closing the app. */
    private fun installCrashScreen() {
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                val trace = StringWriter().also { throwable.printStackTrace(PrintWriter(it)) }.toString()
                val intent = Intent(this, CrashActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    putExtra(CrashActivity.EXTRA_DETAILS, trace.take(20_000))
                }
                startActivity(intent)
            } catch (_: Throwable) {
            }
            android.os.Process.killProcess(android.os.Process.myPid())
            exitProcess(10)
        }
    }
}
