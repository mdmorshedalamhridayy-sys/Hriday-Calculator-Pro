package com.example.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.settings.UserSettings
import com.example.ui.CalculatorUiState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalBrandColors
import com.example.utils.AppStrings
import com.example.utils.ExportUtils
import com.example.utils.FeedbackHelper
import com.example.utils.NumberFormatter

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    settings: UserSettings,
    onToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleParen: () -> Unit,
    onToggleSci: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onToggleSciNotation: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySub: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryClear: () -> Unit,
    onPaste: (String) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val brand = LocalBrandColors.current
    val bnDigits = settings.useBengaliDigits
    val lang = settings.language

    fun feedback(strong: Boolean = false) {
        FeedbackHelper.performKeyFeedback(view, context, settings.hapticEnabled, settings.soundEnabled, strong)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Glassmorphic Display Panel
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.scientificExpanded) 0.25f else 0.30f),
            shape = RoundedCornerShape(26.dp),
            color = brand.glassSurface,
            border = BorderStroke(1.dp, brand.glassBorder),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Display Status + Clipboard Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusChip(
                            label = if (settings.angleUnitDegrees) "DEG" else "RAD",
                            active = true,
                            onClick = {
                                feedback()
                                onToggleAngleUnit()
                            },
                            testTag = "calc_angle_toggle"
                        )
                        StatusChip(
                            label = "SCI",
                            active = state.scientificExpanded,
                            onClick = {
                                feedback()
                                onToggleSci()
                            },
                            testTag = "calc_sci_toggle"
                        )
                        StatusChip(
                            label = "E",
                            active = state.scientificNotationForced,
                            onClick = {
                                feedback()
                                onToggleSciNotation()
                            },
                            testTag = "calc_sci_notation_toggle"
                        )
                        if (state.hasMemory) {
                            StatusChip(label = "M", active = true, onClick = { feedback(); onMemoryRecall() }, testTag = "calc_mem_badge")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                feedback()
                                ExportUtils.copyToClipboard(context, "Result", state.displayResult)
                                onMessage(AppStrings.copied.get(lang))
                            },
                            modifier = Modifier.testTag("calc_copy_btn")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                feedback()
                                val pasted = ExportUtils.pasteFromClipboard(context)
                                if (!pasted.isNullOrBlank()) onPaste(pasted)
                            },
                            modifier = Modifier.testTag("calc_paste_btn")
                        ) {
                            Icon(Icons.Outlined.ContentPaste, contentDescription = "Paste", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                feedback()
                                ExportUtils.shareText(
                                    context,
                                    "Hriday Calculator Pro",
                                    "${state.expression.ifBlank { "Value" }} = ${state.displayResult}"
                                )
                            },
                            modifier = Modifier.testTag("calc_share_btn")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Expression + Live Preview + Result
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = NumberFormatter.localize(state.expression.ifBlank { " " }, bnDigits),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_expression_text")
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.errorText ?: NumberFormatter.localize(state.displayResult, bnDigits),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = when {
                                state.displayResult.length > 14 -> 26.sp
                                state.displayResult.length > 10 -> 32.sp
                                else -> 42.sp
                            }
                        ),
                        color = if (state.errorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_result_text")
                    )
                    if (state.previewResult.isNotBlank() && state.errorText == null) {
                        Text(
                            text = "= ${NumberFormatter.localize(state.previewResult, bnDigits)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("calc_preview_text")
                        )
                    }
                }
            }
        }

        // Memory bar (MC, MR, M+, M-, Quick Sci Functions toggle)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MemoryKey("MC", enabled = state.hasMemory, onClick = { feedback(); onMemoryClear() }, modifier = Modifier.weight(1f))
            MemoryKey("MR", enabled = state.hasMemory, onClick = { feedback(); onMemoryRecall() }, modifier = Modifier.weight(1f))
            MemoryKey("M+", enabled = true, onClick = { feedback(); onMemoryAdd() }, modifier = Modifier.weight(1f))
            MemoryKey("M-", enabled = true, onClick = { feedback(); onMemorySub() }, modifier = Modifier.weight(1f))
            MemoryKey("√", enabled = true, onClick = { feedback(); onToken("√(") }, modifier = Modifier.weight(1f))
            MemoryKey("x²", enabled = true, onClick = { feedback(); onToken("^2") }, modifier = Modifier.weight(1f))
        }

        // Collapsible Scientific Panel
        AnimatedVisibility(
            visible = state.scientificExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val sciRows = listOf(
                    listOf("sin" to "sin(", "cos" to "cos(", "tan" to "tan(", "ln" to "ln(", "log" to "log("),
                    listOf("sin⁻¹" to "asin(", "cos⁻¹" to "acos(", "tan⁻¹" to "atan(", "eˣ" to "exp(", "xʸ" to "^"),
                    listOf("π" to "π", "e" to "e", "x!" to "!", "∛" to "cbrt(", "1/x" to "^(-1)")
                )
                sciRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { (label, token) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(brand.keypadOperator)
                                    .testTag("sci_key_$label")
                                    .clickable {
                                        feedback()
                                        onToken(token)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Main Keypad Grid
        val buttonSpacing = if (settings.compactKeypad) 6.dp else 9.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.scientificExpanded) 0.56f else 0.70f),
            verticalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                CalcKey("AC", KeyStyle.DANGER, Modifier.weight(1f), testTag = "key_ac") { feedback(true); onClear() }
                CalcKey("( )", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_paren") { feedback(); onToggleParen() }
                CalcKey("%", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_pct") { feedback(); onToken("%") }
                CalcKey("÷", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_div") { feedback(); onToken("÷") }
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                CalcKey(NumberFormatter.localize("7", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_7") { feedback(); onToken("7") }
                CalcKey(NumberFormatter.localize("8", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_8") { feedback(); onToken("8") }
                CalcKey(NumberFormatter.localize("9", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_9") { feedback(); onToken("9") }
                CalcKey("×", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_mul") { feedback(); onToken("×") }
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                CalcKey(NumberFormatter.localize("4", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_4") { feedback(); onToken("4") }
                CalcKey(NumberFormatter.localize("5", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_5") { feedback(); onToken("5") }
                CalcKey(NumberFormatter.localize("6", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_6") { feedback(); onToken("6") }
                CalcKey("−", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_sub") { feedback(); onToken("−") }
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                CalcKey(NumberFormatter.localize("1", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_1") { feedback(); onToken("1") }
                CalcKey(NumberFormatter.localize("2", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_2") { feedback(); onToken("2") }
                CalcKey(NumberFormatter.localize("3", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_3") { feedback(); onToken("3") }
                CalcKey("+", KeyStyle.OPERATOR, Modifier.weight(1f), testTag = "key_add") { feedback(); onToken("+") }
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                CalcKey(NumberFormatter.localize("0", bnDigits), KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_0") { feedback(); onToken("0") }
                CalcKey(".", KeyStyle.DIGIT, Modifier.weight(1f), testTag = "key_dot") { feedback(); onToken(".") }
                CalcBackspaceKey(Modifier.weight(1f)) { feedback(); onBackspace() }
                CalcKey("=", KeyStyle.EQUALS, Modifier.weight(1f), testTag = "key_eq") { feedback(true); onEvaluate() }
            }
        }
    }
}

private enum class KeyStyle { DIGIT, OPERATOR, DANGER, EQUALS }

@Composable
private fun CalcKey(
    label: String,
    style: KeyStyle,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val brand = LocalBrandColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = if (pressed) 0.94f else 1f

    val bgColor = when (style) {
        KeyStyle.DIGIT -> brand.keypadSurface
        KeyStyle.OPERATOR -> brand.keypadOperator
        KeyStyle.DANGER -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
        KeyStyle.EQUALS -> Color.Transparent
    }
    val textColor = when (style) {
        KeyStyle.DIGIT -> MaterialTheme.colorScheme.onSurface
        KeyStyle.OPERATOR -> MaterialTheme.colorScheme.secondary
        KeyStyle.DANGER -> MaterialTheme.colorScheme.error
        KeyStyle.EQUALS -> Color.White
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (style == KeyStyle.EQUALS) Modifier.background(brand.primaryBrush)
                else Modifier.background(bgColor)
            )
            .testTag(testTag)
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontSize = if (style == KeyStyle.OPERATOR) 22.sp else 23.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun CalcBackspaceKey(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val brand = LocalBrandColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(brand.keypadSurface)
            .testTag("key_backspace")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Backspace,
            contentDescription = "Backspace",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun MemoryKey(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(brand.glassSurface)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            maxLines = 1
        )
    }
}

@Composable
private fun StatusChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (active) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent
                )
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
