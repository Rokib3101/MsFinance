package com.rokib3101.msfinance.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.SettingItem
import com.rokib3101.msfinance.ui.components.SettingsGroup

private const val GITHUB_URL = "https://github.com/rokib3101"

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    Scaffold(topBar = { AppTopBar("About", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("MS Finance", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (version.isNotEmpty()) {
                Text("Version $version", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "MS Finance is a privacy-first personal finance management tool. Track income, expenses, wallets, " +
                    "cash counter, price comparator, and market checklists securely on your device.",
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun SocialMediaScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Scaffold(topBar = { AppTopBar("Social Media & Links", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Connect with Developer", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            SettingsGroup {
                SettingItem(
                    title = "GitHub",
                    subtitle = "github.com/rokib3101",
                    icon = Icons.Default.Code,
                    onClick = { uriHandler.openUri(GITHUB_URL) }
                )
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Scaffold(topBar = { AppTopBar("Privacy Policy", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Privacy First", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "MS Finance operates 100% locally on your device. Your financial data, transactions, assets, and " +
                        "checklists are stored on your device and never sent to external servers or cloud services.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Backups and exports are only written to the location you choose. Your PIN is stored on this " +
                        "device as a salted hash and is excluded from Android's automatic backups.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp
                )
            }
        }
    }
}
