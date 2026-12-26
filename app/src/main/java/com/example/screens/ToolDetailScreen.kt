package com.example.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.components.GlassCard
import com.example.components.GradientActionButton
import com.example.settings.AppLanguage
import com.example.settings.UserSettings
import com.example.tools.CalculatorTool
import com.example.tools.ToolInputField
import com.example.tools.ToolInputType
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalBrandColors
import com.example.utils.AppStrings
import com.example.utils.ExportUtils
import com.example.utils.NumberFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolDetailScreen(
    tool: CalculatorTool,
    isFavorite: Boolean,
    settings: UserSettings,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveResult: (String, com.example.tools.ToolResult) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brand = LocalBrandColors.current
    val lang = settings.language
    val bnDigits = settings.useBengaliDigits

    val inputs = remember(tool.id) {
        mutableStateMapOf<String, String>().apply {
            tool.fields.forEach { put(it.key, it.defaultValue) }
        }
    }

    val liveResult = remember(tool.id, inputs.toMap()) {
        runCatching { tool.compute(inputs.toMap()) }
            .getOrElse {
                com.example.tools.ToolResult(
                    primaryLabelEn = "Error",
                    primaryLabelBn = "ত্রুটি",
                    primaryValue = "—",
                    error = it.message ?: "Calculation error"
                )
            }
    }

    fun summaryExpr(): String = tool.fields.take(4).joinToString(", ") { f ->
        "${f.labelEn.substringBefore(" ")}=${inputs[f.key] ?: ""}"
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("tool_back_btn")) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.BN) tool.nameBn else tool.nameEn,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = if (lang == AppLanguage.BN) tool.category.titleBn else tool.category.titleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("tool_detail_fav_btn")) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = if (lang == AppLanguage.BN) tool.descBn else tool.descEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Highlighted Gradient Result Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(brand.primaryBrush)
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.BN) liveResult.primaryLabelBn else liveResult.primaryLabelEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = liveResult.error ?: NumberFormatter.localize(liveResult.primaryValue, bnDigits),
                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("tool_primary_result")
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActionChipButton(
                                icon = Icons.Outlined.BookmarkAdded,
                                label = AppStrings.save.get(lang),
                                onClick = {
                                    if (liveResult.error == null) {
                                        onSaveResult(summaryExpr(), liveResult)
                                        onMessage(AppStrings.savedHistory.get(lang))
                                    }
                                },
                                testTag = "tool_save_btn"
                            )
                            ActionChipButton(
                                icon = Icons.Outlined.ContentCopy,
                                label = AppStrings.copy.get(lang),
                                onClick = {
                                    ExportUtils.copyToClipboard(context, tool.nameEn, liveResult.primaryValue)
                                    onMessage(AppStrings.copied.get(lang))
                                },
                                testTag = "tool_copy_btn"
                            )
                            ActionChipButton(
                                icon = Icons.Outlined.Share,
                                label = AppStrings.share.get(lang),
                                onClick = {
                                    val shareBody = buildString {
                                        appendLine("${tool.nameEn} — Hriday Calculator Pro")
                                        appendLine("${liveResult.primaryLabelEn}: ${liveResult.primaryValue}")
                                        liveResult.rows.forEach { appendLine("• ${it.labelEn}: ${it.value}") }
                                    }
                                    ExportUtils.shareText(context, tool.nameEn, shareBody)
                                },
                                testTag = "tool_share_btn"
                            )
                        }
                    }
                }
            }

            // Inputs Card
            item {
                GlassCard(contentPadding = PaddingValues(16.dp)) {
                    tool.fields.forEachIndexed { idx, field ->
                        if (idx > 0) Spacer(Modifier.height(12.dp))
                        ToolFieldEditor(
                            field = field,
                            value = inputs[field.key] ?: "",
                            language = lang,
                            onValueChange = { inputs[field.key] = it }
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                tool.fields.forEach { inputs[it.key] = it.defaultValue }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("tool_reset_btn")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.reset.get(lang))
                        }
                        GradientActionButton(
                            text = "${AppStrings.calculate.get(lang)} & ${AppStrings.save.get(lang)}",
                            icon = Icons.Outlined.Calculate,
                            onClick = {
                                if (liveResult.error == null) {
                                    onSaveResult(summaryExpr(), liveResult)
                                    onMessage(AppStrings.savedHistory.get(lang))
                                } else {
                                    onMessage(liveResult.error)
                                }
                            },
                            testTag = "tool_calculate_save_btn",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Detailed Breakdown Card
            if (liveResult.rows.isNotEmpty() && liveResult.error == null) {
                item {
                    GlassCard(contentPadding = PaddingValues(16.dp)) {
                        Text(
                            text = AppStrings.breakdown.get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(10.dp))
                        liveResult.rows.forEachIndexed { i, row ->
                            if (i > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.BN) row.labelBn else row.labelEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = NumberFormatter.localize(row.value, bnDigits),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    fontWeight = if (row.highlight) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (row.highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Formula Card
            if (liveResult.formula.isNotBlank()) {
                item {
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = AppStrings.formula.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = liveResult.formula,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolFieldEditor(
    field: ToolInputField,
    value: String,
    language: AppLanguage,
    onValueChange: (String) -> Unit
) {
    val label = if (language == AppLanguage.BN) field.labelBn else field.labelEn
    when (val t = field.type) {
        is ToolInputType.Select -> {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(label) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("field_${field.key}")
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    t.options.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt) },
                            onClick = {
                                onValueChange(opt)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        else -> {
            val kbType = when (t) {
                ToolInputType.Number -> KeyboardType.Decimal
                ToolInputType.Integer -> KeyboardType.Number
                else -> KeyboardType.Text
            }
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                placeholder = if (field.hintEn.isNotEmpty()) { { Text(field.hintEn) } } else null,
                suffix = if (field.suffix.isNotEmpty()) { { Text(field.suffix, fontFamily = JetBrainsMonoFamily) } } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = kbType),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("field_${field.key}")
            )
        }
    }
}

@Composable
private fun ActionChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
        }
    }
}
