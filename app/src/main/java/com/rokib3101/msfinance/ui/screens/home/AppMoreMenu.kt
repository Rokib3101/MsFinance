package com.rokib3101.msfinance.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun AppMoreMenu(
    onNavigateToAbout: () -> Unit,
    onNavigateToSocialMedia: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Settings") },
                onClick = {
                    expanded = false
                    onNavigateToSettings()
                }
            )
            DropdownMenuItem(
                text = { Text("About") },
                onClick = {
                    expanded = false
                    onNavigateToAbout()
                }
            )
            DropdownMenuItem(
                text = { Text("Social Media") },
                onClick = {
                    expanded = false
                    onNavigateToSocialMedia()
                }
            )
            DropdownMenuItem(
                text = { Text("Privacy Policy") },
                onClick = {
                    expanded = false
                    onNavigateToPrivacyPolicy()
                }
            )
        }
    }
}
