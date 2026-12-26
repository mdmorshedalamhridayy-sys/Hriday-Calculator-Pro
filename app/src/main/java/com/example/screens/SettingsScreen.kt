package com.example.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.components.GlassCard
import com.example.repository.CalculatorRepository
import com.example.settings.AccentTheme
import com.example.settings.AppLanguage
import com.example.settings.ThemeMode
import com.example.settings.UserSettings
import com.example.utils.AppStrings
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: UserSettings,
    repository: CalculatorRepository,
    adManager: AdManager,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentTheme: (AccentTheme) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetBengaliDigits: (Boolean) -> Unit,
    onSetHaptic: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetPrecision: (Int) -> Unit,
    onSetCompactKeypad: (Boolean) -> Unit,
    onSetScientificDefault: (Boolean) -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onGrantAdFree: () -> Unit,
    onOpenAbout: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = settings.language
    var showPinDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = repository.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }.onSuccess {
                    onMessage("Backup saved successfully")
                }.onFailure {
                    onMessage("Backup failed: ${it.message}")
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
                    repository.importBackupJson(text).getOrThrow()
                }.onSuccess { (hCount, fCount) ->
                    onMessage("Restored $hCount history records & $fCount favorites")
                }.onFailure {
                    onMessage("Restore failed: Invalid backup file")
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = AppStrings.navSettings.get(lang),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Theme & Accents
        item {
            GlassCard {
                Text(AppStrings.appearance.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(if (lang == AppLanguage.BN) mode.labelBn else mode.labelEn) },
                            modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    if (lang == AppLanguage.BN) "অ্যাকসেন্ট কালার" else "Accent Gradient",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccentTheme.entries.forEach { accent ->
                        val selected = settings.accentTheme == accent
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(accent.primaryHex), Color(accent.secondaryHex))
                                    )
                                )
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .testTag("accent_${accent.name.lowercase()}")
                                .clickable { onSetAccentTheme(accent) }
                        )
                    }
                }
            }
        }

        // Language & Digits
        item {
            GlassCard {
                Text(AppStrings.languageSection.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { option ->
                        FilterChip(
                            selected = settings.language == option,
                            onClick = { onSetLanguage(option) },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("lang_${option.code}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                SettingToggleRow(
                    title = if (lang == AppLanguage.BN) "বাংলা সংখ্যা (০-৯)" else "Bengali Numerals (০-৯)",
                    checked = settings.useBengaliDigits,
                    onCheckedChange = onSetBengaliDigits
                )
            }
        }

        // Calculator Preferences
        item {
            GlassCard {
                Text(AppStrings.calculatorPrefs.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                SettingToggleRow(
                    title = if (lang == AppLanguage.BN) "হ্যাপটিক ভাইব্রেশন" else "Haptic Vibration",
                    checked = settings.hapticEnabled,
                    onCheckedChange = onSetHaptic
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingToggleRow(
                    title = if (lang == AppLanguage.BN) "কী-প্রেস সাউন্ড" else "Key Click Sound",
                    checked = settings.soundEnabled,
                    onCheckedChange = onSetSound
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingToggleRow(
                    title = if (lang == AppLanguage.BN) "কমপ্যাক্ট কীপ্যাড লেআউট" else "Compact Keypad Layout",
                    checked = settings.compactKeypad,
                    onCheckedChange = onSetCompactKeypad
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingToggleRow(
                    title = if (lang == AppLanguage.BN) "সায়েন্টিফিক প্যানেল চালু রাখুন" else "Open Scientific Panel by Default",
                    checked = settings.scientificDefault,
                    onCheckedChange = onSetScientificDefault
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (lang == AppLanguage.BN) "দশমিক ঘর (Precision)" else "Decimal Precision", style = MaterialTheme.typography.bodyMedium)
                    Text("${settings.decimalPrecision}", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.decimalPrecision.toFloat(),
                    onValueChange = { onSetPrecision(it.toInt()) },
                    valueRange = 2f..10f,
                    steps = 7
                )
            }
        }

        // Security / App Lock
        item {
            GlassCard {
                Text(AppStrings.securitySection.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (settings.appLockEnabled) {
                                if (lang == AppLanguage.BN) "৪-সংখ্যার পিন লক চালু" else "4-Digit PIN Lock Active"
                            } else {
                                if (lang == AppLanguage.BN) "পিন লক বন্ধ" else "PIN Lock Disabled"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (settings.appLockEnabled) onDisablePin() else showPinDialog = true
                        },
                        modifier = Modifier.testTag("app_lock_toggle_btn")
                    ) {
                        Text(if (settings.appLockEnabled) "Disable" else "Set PIN")
                    }
                }
            }
        }

        // Backup & Restore
        item {
            GlassCard {
                Text(AppStrings.dataSection.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { backupLauncher.launch("hriday_calc_backup.json") },
                        modifier = Modifier.weight(1f).testTag("backup_btn")
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup")
                    }
                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("restore_btn")
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
            }
        }

        // Ads & UMP Consent Management
        item {
            GlassCard {
                Text(AppStrings.adsSection.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (settings.isAdFreeActive) "24h Ad-Free Pass Active" else "Ads never interrupt number entry or calculating.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val act = context as? Activity
                            if (act != null) {
                                adManager.showRewardedForAdFree(
                                    activity = act,
                                    onRewardEarned = {
                                        onGrantAdFree()
                                        onMessage("Unlocked 24h ad-free experience!")
                                    },
                                    onUnavailable = { onMessage(it) }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("rewarded_ad_free_btn")
                    ) {
                        Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ad-Free 24h", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val act = context as? Activity
                            if (act != null) {
                                adManager.showPrivacyOptionsForm(act) { err ->
                                    onMessage(err ?: "Privacy preferences updated")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("privacy_consent_btn")
                    ) {
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Privacy", maxLines = 1)
                    }
                }
            }
        }

        // About Hriday Studio link
        item {
            GlassCard(
                onClick = onOpenAbout,
                modifier = Modifier.testTag("open_about_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(AppStrings.aboutStudio.get(lang), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("v1.0.0 • ${AppStrings.poweredBy.get(lang)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; newPin = "" },
            title = { Text("Set 4-Digit App Lock PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text("PIN (4 digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_pin_input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newPin.length == 4,
                    onClick = {
                        onEnablePin(newPin)
                        newPin = ""
                        showPinDialog = false
                        onMessage("App Lock enabled")
                    }
                ) { Text("Save PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; newPin = "" }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
