package com.example.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ads.NativeAdCard
import com.example.components.GlassCard
import com.example.components.SearchInputBar
import com.example.components.SectionHeader
import com.example.components.StatTile
import com.example.components.ToolCardRow
import com.example.database.HistoryEntity
import com.example.settings.AppLanguage
import com.example.settings.UserSettings
import com.example.tools.ToolCatalog
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalBrandColors
import com.example.utils.AppStrings
import com.example.utils.BengaliDateUtils
import com.example.utils.NumberFormatter

@Composable
fun HomeScreen(
    settings: UserSettings,
    todayCalcs: Int,
    totalCalcs: Int,
    toolsUsed: Int,
    favoriteIds: Set<String>,
    recentHistory: List<HistoryEntity>,
    canRequestAds: Boolean,
    onOpenBasicCalc: () -> Unit,
    onOpenScientific: () -> Unit,
    onOpenAllTools: () -> Unit,
    onOpenBdHub: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = settings.language
    val bnDigits = settings.useBengaliDigits
    val brand = LocalBrandColors.current
    val dualDate = remember { BengaliDateUtils.todayDualDate() }
    val featuredTools = remember { ToolCatalog.featuredIds.mapNotNull { ToolCatalog.findById(it) } }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_studio_1798264927767) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Brand Banner with generated art & Dual Gregorian/Bengali date
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onOpenBasicCalc() }
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_studio_1798264927767,
                    contentDescription = "Hriday Studio banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE6070914),
                                    Color(0x990D1128),
                                    Color(0x3306B6D4)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.BN) dualDate.bengaliDateBn else dualDate.bengaliDateEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF67E8F9),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.BN) dualDate.gregorianBn else dualDate.gregorianEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                    Column {
                        Text(
                            text = AppStrings.appName.get(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = AppStrings.poweredBy.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC4B5FD),
                            maxLines = 1
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.BN) {
                                "${NumberFormatter.toBengaliDigits(ToolCatalog.totalCount.toString())}+ প্রফেশনাল অফলাইন ক্যালকুলেটর"
                            } else {
                                "${ToolCatalog.totalCount}+ Pro Offline Calculators & BD Suite"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Quick Search launcher
        item {
            SearchInputBar(
                query = "",
                onQueryChange = { if (it.isNotEmpty()) onSearchSubmit(it) },
                placeholder = AppStrings.searchTools.get(lang),
                testTag = "home_search_bar"
            )
        }

        // Daily Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = AppStrings.calculationsToday.get(lang),
                    value = NumberFormatter.localize(todayCalcs.toString(), bnDigits),
                    icon = Icons.Outlined.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = AppStrings.totalCalcs.get(lang),
                    value = NumberFormatter.localize(totalCalcs.toString(), bnDigits),
                    icon = Icons.Outlined.History,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = AppStrings.availableTools.get(lang),
                    value = NumberFormatter.localize("${ToolCatalog.totalCount}+", bnDigits),
                    icon = Icons.Outlined.GridView,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Action Tiles
        item {
            SectionHeader(title = AppStrings.quickActions.get(lang))
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile(
                    label = AppStrings.basicCalc.get(lang),
                    icon = Icons.Outlined.Calculate,
                    accent = true,
                    onClick = onOpenBasicCalc,
                    testTag = "quick_basic",
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    label = AppStrings.scientificCalc.get(lang),
                    icon = Icons.Outlined.Functions,
                    accent = false,
                    onClick = onOpenScientific,
                    testTag = "quick_scientific",
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    label = AppStrings.bdSpecialHub.get(lang),
                    icon = Icons.Outlined.Landscape,
                    accent = false,
                    onClick = onOpenBdHub,
                    testTag = "quick_bd_hub",
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    label = AppStrings.favorites.get(lang),
                    icon = Icons.Outlined.StarOutline,
                    accent = false,
                    onClick = onOpenFavorites,
                    testTag = "quick_favorites",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Featured Tools
        item {
            SectionHeader(
                title = if (lang == AppLanguage.BN) "জনপ্রিয় টুলস ও বাংলাদেশ হাব" else "Featured & BD Essentials",
                actionLabel = AppStrings.allTools.get(lang),
                onAction = onOpenAllTools
            )
        }

        items(featuredTools, key = { it.id }) { tool ->
            ToolCardRow(
                tool = tool,
                isFavorite = tool.id in favoriteIds,
                language = lang,
                onClick = { onOpenTool(tool.id) },
                onToggleFavorite = { onToggleFavorite(tool.id) }
            )
        }

        // Native Ad Slot (gracefully collapsed offline or during ad-free pass)
        item {
            NativeAdCard(
                canRequestAds = canRequestAds,
                isAdFree = settings.isAdFreeActive
            )
        }

        // Recent History Preview
        if (recentHistory.isNotEmpty()) {
            item {
                SectionHeader(
                    title = AppStrings.recentCalculations.get(lang),
                    actionLabel = AppStrings.navHistory.get(lang),
                    onAction = onOpenHistory
                )
            }
            items(recentHistory.take(4), key = { it.id }) { item ->
                GlassCard(
                    onClick = onOpenHistory,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.toolName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = NumberFormatter.localize(item.expression, bnDigits),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = NumberFormatter.localize(item.result, bnDigits),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Extra spacer for bottom bar
        item {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    accent: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val brand = LocalBrandColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (accent) brand.primaryBrush else androidx.compose.ui.graphics.SolidColor(brand.glassSurface))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (accent) Color.White else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
