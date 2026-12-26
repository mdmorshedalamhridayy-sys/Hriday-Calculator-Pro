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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.BannerAdSlot
import com.example.components.SearchInputBar
import com.example.components.ToolCardRow
import com.example.settings.AppLanguage
import com.example.settings.UserSettings
import com.example.tools.CalculatorTool
import com.example.tools.ToolCategory
import com.example.utils.AppStrings
import com.example.utils.NumberFormatter

@Composable
fun ToolsScreen(
    settings: UserSettings,
    query: String,
    selectedCategory: ToolCategory?,
    bdOnly: Boolean,
    favoritesOnly: Boolean,
    tools: List<CalculatorTool>,
    favoriteIds: Set<String>,
    canRequestAds: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (ToolCategory?) -> Unit,
    onToggleBdOnly: (Boolean) -> Unit,
    onToggleFavOnly: (Boolean) -> Unit,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = settings.language
    val bnDigits = settings.useBengaliDigits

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
                    text = AppStrings.allTools.get(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${NumberFormatter.localize(tools.size.toString(), bnDigits)} ${if (lang == AppLanguage.BN) "টি" else "tools"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            SearchInputBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = AppStrings.searchTools.get(lang),
                testTag = "tools_search_input"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null && !bdOnly && !favoritesOnly,
                        onClick = { onSelectCategory(null) },
                        label = { Text(if (lang == AppLanguage.BN) "সব" else "All") },
                        modifier = Modifier.testTag("filter_all")
                    )
                }
                item {
                    FilterChip(
                        selected = bdOnly,
                        onClick = { onToggleBdOnly(!bdOnly) },
                        label = { Text(AppStrings.bdSpecialHub.get(lang)) },
                        modifier = Modifier.testTag("filter_bd")
                    )
                }
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { onToggleFavOnly(!favoritesOnly) },
                        label = { Text("${AppStrings.favorites.get(lang)} (${favoriteIds.size})") },
                        modifier = Modifier.testTag("filter_favorites")
                    )
                }
                items(ToolCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(if (lang == AppLanguage.BN) cat.titleBn else cat.titleEn) },
                        modifier = Modifier.testTag("filter_cat_${cat.id}")
                    )
                }
            }
        }

        if (tools.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (favoritesOnly) AppStrings.noFavorites.get(lang)
                    else if (lang == AppLanguage.BN) "কোনো টুল পাওয়া যায়নি"
                    else "No matching calculator found",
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
                items(tools, key = { it.id }) { tool ->
                    ToolCardRow(
                        tool = tool,
                        isFavorite = tool.id in favoriteIds,
                        language = lang,
                        onClick = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool.id) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }

        // Non-intrusive banner ad docked safely outside calculator inputs
        BannerAdSlot(canRequestAds = canRequestAds, isAdFree = settings.isAdFreeActive)
    }
}
