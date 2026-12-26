package com.example.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.BannerAdSlot
import com.example.components.GlassCard
import com.example.components.SearchInputBar
import com.example.database.HistoryEntity
import com.example.settings.AppLanguage
import com.example.settings.UserSettings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.utils.AppStrings
import com.example.utils.ExportUtils
import com.example.utils.NumberFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    settings: UserSettings,
    query: String,
    items: List<HistoryEntity>,
    canRequestAds: Boolean,
    onQueryChange: (String) -> Unit,
    onTogglePin: (HistoryEntity) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearUnpinned: () -> Unit,
    onClearAll: () -> Unit,
    onReuseCalculation: (String, String) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = settings.language
    val bnDigits = settings.useBengaliDigits
    var confirmClear by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.navHistory.get(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${NumberFormatter.localize(items.size.toString(), bnDigits)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            SearchInputBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = AppStrings.searchHistory.get(lang),
                testTag = "history_search_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {
                        if (items.isEmpty()) onMessage(AppStrings.noHistory.get(lang))
                        else ExportUtils.exportHistoryToPdf(context, items)
                            .onFailure { onMessage("PDF export failed: ${it.message}") }
                    },
                    label = { Text("PDF") },
                    leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("export_pdf_btn")
                )
                AssistChip(
                    onClick = {
                        if (items.isEmpty()) onMessage(AppStrings.noHistory.get(lang))
                        else ExportUtils.exportHistoryToTxt(context, items)
                            .onFailure { onMessage("TXT export failed: ${it.message}") }
                    },
                    label = { Text("TXT") },
                    leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("export_txt_btn")
                )
                AssistChip(
                    onClick = { if (items.isNotEmpty()) confirmClear = true },
                    label = { Text(AppStrings.clearAll.get(lang)) },
                    leadingIcon = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("clear_history_btn")
                )
            }
        }

        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = AppStrings.noHistory.get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    GlassCard(
                        onClick = {
                            if (item.toolId == "basic_calc" || item.toolId == "sci_calc") {
                                onReuseCalculation(item.expression, item.result)
                            }
                        },
                        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, bottom = 8.dp, end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.toolName} • ${timeFmt.format(Date(item.timestamp))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = NumberFormatter.localize(item.expression, bnDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "= ${NumberFormatter.localize(item.result, bnDigits)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onTogglePin(item) }) {
                                    Icon(
                                        imageVector = if (item.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin",
                                        tint = if (item.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    ExportUtils.copyToClipboard(context, "Result", item.result)
                                    onMessage(AppStrings.copied.get(lang))
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteItem(item.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }

        BannerAdSlot(canRequestAds = canRequestAds, isAdFree = settings.isAdFreeActive)
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(if (lang == AppLanguage.BN) "হিস্ট্রি মুছবেন?" else "Clear History?") },
            text = { Text(if (lang == AppLanguage.BN) "পিন করা হিসাব রাখবেন নাকি সব মুছে ফেলবেন?" else "Keep pinned calculations or erase everything?") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    confirmClear = false
                }) { Text(if (lang == AppLanguage.BN) "সব মুছুন" else "Clear All", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onClearUnpinned()
                        confirmClear = false
                    }) { Text(if (lang == AppLanguage.BN) "শুধু আনপিন করা" else "Unpinned Only") }
                    TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
                }
            }
        )
    }
}
