package com.rokib3101.msfinance.ui.screens.info

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.services.BackupRestoreService
import com.rokib3101.msfinance.ui.viewmodels.AppThemeMode
import com.rokib3101.msfinance.ui.viewmodels.ShoppingViewModel
import com.rokib3101.msfinance.ui.viewmodels.ThemeSecurityViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeViewModel: ThemeSecurityViewModel,
    shoppingViewModel: ShoppingViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val backupService = remember { BackupRestoreService(context) }

    val themeMode by themeViewModel.themeMode.collectAsState()

    val shoppingImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = backupService.importShoppingFromJson(it)
                if (success) {
                    shoppingViewModel.reload()
                    Toast.makeText(context, "Shopping List imported successfully!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Shopping List import failed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val comparatorImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = backupService.importComparatorFromJson(it)
                if (success) {
                    shoppingViewModel.reload()
                    Toast.makeText(context, "Price Comparator imported successfully!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Price Comparator import failed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("App Appearance", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Theme Mode", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = themeMode == AppThemeMode.LIGHT,
                            onClick = { themeViewModel.setThemeMode(AppThemeMode.LIGHT) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                        ) {
                            Text("Light")
                        }
                        SegmentedButton(
                            selected = themeMode == AppThemeMode.DARK,
                            onClick = { themeViewModel.setThemeMode(AppThemeMode.DARK) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                        ) {
                            Text("Dark")
                        }
                        SegmentedButton(
                            selected = themeMode == AppThemeMode.SYSTEM,
                            onClick = { themeViewModel.setThemeMode(AppThemeMode.SYSTEM) },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                        ) {
                            Text("System")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    val dynamicColor by themeViewModel.dynamicColor.collectAsState()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dynamic Color", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Use Material You wallpaper colors", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = dynamicColor,
                            onCheckedChange = { themeViewModel.setDynamicColor(it) }
                        )
                    }
                }
            }

            Text("Shopping List & Price Comparator Data", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    // Shopping List JSON
                    ListItem(
                        headlineContent = { Text("Export Shopping List JSON") },
                        supportingContent = { Text("Export market lists") },
                        leadingContent = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                val path = backupService.exportShoppingToJson()
                                if (path != null) {
                                    Toast.makeText(context, "Shopping list exported to Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("Import Shopping List JSON") },
                        supportingContent = { Text("Import market lists from JSON") },
                        leadingContent = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
                        modifier = Modifier.clickable {
                            shoppingImportLauncher.launch(arrayOf("application/json", "*/*"))
                        }
                    )
                    Divider()

                    // Price Comparator JSON
                    ListItem(
                        headlineContent = { Text("Export Price Comparator JSON") },
                        supportingContent = { Text("Export comparator lists") },
                        leadingContent = { Icon(Icons.Default.CompareArrows, contentDescription = null) },
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                val path = backupService.exportComparatorToJson()
                                if (path != null) {
                                    Toast.makeText(context, "Comparator exported to Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("Import Price Comparator JSON") },
                        supportingContent = { Text("Import comparator lists from JSON") },
                        leadingContent = { Icon(Icons.Default.GetApp, contentDescription = null) },
                        modifier = Modifier.clickable {
                            comparatorImportLauncher.launch(arrayOf("application/json", "*/*"))
                        }
                    )
                }
            }
        }
    }
}
