package com.rokib3101.msfinance.ui.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PriceCheck
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.data.prefs.ThemeMode
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.SectionLabel
import com.rokib3101.msfinance.ui.components.SettingItem
import com.rokib3101.msfinance.ui.components.SettingsGroup
import com.rokib3101.msfinance.ui.viewmodel.BackupViewModel
import com.rokib3101.msfinance.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(settings: SettingsViewModel, backup: BackupViewModel, onBack: () -> Unit) {
    CollectMessages(backup.messages)
    val themeMode by settings.themeMode.collectAsStateWithLifecycle()
    val dynamic by settings.dynamicColor.collectAsStateWithLifecycle()

    val exportShopping = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(backup::exportShopping)
    }
    val importShopping = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(backup::importShopping)
    }
    val exportComparator = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(backup::exportComparator)
    }
    val importComparator = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(backup::importComparator)
    }

    Scaffold(topBar = { AppTopBar("Settings", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionLabel("Appearance")
            SettingsGroup {
                listOf(
                    ThemeMode.SYSTEM to "Follow system",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark"
                ).forEach { (mode, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = themeMode == mode, role = Role.RadioButton, onClick = { settings.setThemeMode(mode) })
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = themeMode == mode, onClick = null)
                        Text(label, modifier = Modifier.padding(start = 16.dp))
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    HorizontalDivider()
                    SettingItem(
                        title = "Dynamic colors",
                        subtitle = "Use your wallpaper's colors",
                        icon = Icons.Default.Palette,
                        trailing = { Switch(checked = dynamic, onCheckedChange = settings::setDynamicColor) }
                    )
                }
            }

            SectionLabel("Shopping Lists")
            SettingsGroup {
                SettingItem("Export shopping lists", Icons.Default.ShoppingCart, onClick = { exportShopping.launch(backup.shoppingName()) })
                HorizontalDivider()
                SettingItem(
                    "Import shopping lists", Icons.Default.FileOpen,
                    subtitle = "Adds the lists from a file to your existing ones",
                    onClick = { importShopping.launch(arrayOf("*/*")) }
                )
            }

            SectionLabel("Price Comparator")
            SettingsGroup {
                SettingItem("Export comparisons", Icons.Default.PriceCheck, onClick = { exportComparator.launch(backup.comparatorName()) })
                HorizontalDivider()
                SettingItem(
                    "Import comparisons", Icons.Default.FileDownload,
                    subtitle = "Adds the comparisons from a file to your existing ones",
                    onClick = { importComparator.launch(arrayOf("*/*")) }
                )
            }
        }
    }
}
