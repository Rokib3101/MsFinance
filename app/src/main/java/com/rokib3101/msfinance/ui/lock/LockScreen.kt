package com.rokib3101.msfinance.ui.lock

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.security.AppLock
import com.rokib3101.msfinance.core.security.BiometricAuth
import com.rokib3101.msfinance.core.security.PinHasher
import kotlinx.coroutines.delay

private const val MAX_ATTEMPTS = 5
private const val COOLDOWN_MS = 30_000L

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
fun LockScreen(lock: AppLock, biometricEnabled: Boolean) {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var failures by remember { mutableStateOf(0) }
    var lockedUntil by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf<String?>(null) }

    val biometricAvailable = remember { BiometricAuth.isAvailable(context) }
    val biometricUsable = biometricEnabled && biometricAvailable
    fun promptBiometric() {
        context.findFragmentActivity()?.let { BiometricAuth.prompt(it) { lock.unlock() } }
    }

    LaunchedEffect(Unit) { if (biometricUsable) promptBiometric() }

    // Tick while the cooldown is running so the countdown updates.
    LaunchedEffect(lockedUntil) {
        while (System.currentTimeMillis() < lockedUntil) {
            now = System.currentTimeMillis()
            delay(500)
        }
        now = System.currentTimeMillis()
    }
    val waitSeconds = ((lockedUntil - now + 999) / 1000).coerceAtLeast(0)
    val waiting = waitSeconds > 0

    fun submit(entered: String) {
        if (lock.verifyPin(entered)) return
        failures++
        pin = ""
        if (failures >= MAX_ATTEMPTS) {
            failures = 0
            lockedUntil = System.currentTimeMillis() + COOLDOWN_MS
            now = System.currentTimeMillis()
            error = null
        } else {
            error = "Incorrect PIN"
        }
    }

    fun press(digit: String) {
        if (waiting || pin.length >= PinHasher.PIN_LENGTH) return
        pin += digit
        error = null
        if (pin.length == PinHasher.PIN_LENGTH) submit(pin)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(12.dp))
            Text("MS Finance is locked", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(PinHasher.PIN_LENGTH) { index ->
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < pin.length) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = when {
                    waiting -> "Too many attempts. Try again in ${Bangla.digits(waitSeconds.toString())}s"
                    error != null -> error!!
                    else -> "Enter your PIN"
                },
                color = if (waiting || error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(28.dp))

            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                    row.forEach { d -> KeyButton(label = d) { press(d) } }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                if (biometricUsable) {
                    IconKey(onClick = { promptBiometric() }) {
                        Icon(Icons.Default.Fingerprint, contentDescription = "Use biometrics")
                    }
                } else {
                    Spacer(Modifier.size(72.dp))
                }
                KeyButton(label = "0") { press("0") }
                IconKey(onClick = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }) {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
private fun KeyButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(72.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(Bangla.digits(label), fontSize = 24.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun IconKey(onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick, modifier = Modifier.size(72.dp)) { icon() }
    }
}
