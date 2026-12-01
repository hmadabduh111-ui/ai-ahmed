package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.data.KbCategory
import com.electromind.ai.data.KbSection
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.data.LibraryFilterMode
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.components.ComponentSymbolCanvas
import com.electromind.ai.ui.components.KnowledgeDetailDialog
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun KnowledgeBaseScreen(
    vm: ElectroMindViewModel,
    onAskAi: (String) -> Unit,
    onPickKnowledgePack: () -> Unit
) {
    val articles by vm.kbArticles.collectAsState()
    val query by vm.kbQuery.collectAsState()
    val selectedSection by vm.kbSection.collectAsState()
    val selectedCategory by vm.kbCategory.collectAsState()
    val filterMode by vm.kbFilterMode.collectAsState()
    val favoriteSlugs by vm.kbFavoriteSlugs.collectAsState()
    val totalCount by vm.kbTotalCount.collectAsState()
    val ftsMode by vm.ftsMode.collectAsState()
    val importBanner by vm.packImportBanner.collectAsState()
    val settings by vm.settings.collectAsState()
    val isArabic = settings.languageCode == "ar"

    var activeArticle by remember { mutableStateOf<KnowledgeArticle?>(null) }

    val visibleCategories = remember(selectedSection) {
        if (selectedSection == null) KbCategory.entries else KbCategory.entries.filter { it.section == selectedSection }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Pack Import button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.kb_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElectroColors.TextPrimary
                )
                Text(
                    text = stringResource(R.string.kb_stats_badge, totalCount, ftsMode.uppercase()),
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectroColors.ElectricBlue
                )
            }
            OutlinedButton(
                onClick = onPickKnowledgePack,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.kb_import_pack),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }

        // Pack Import Status Banner
        importBanner?.let { banner ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (banner.isSuccess) {
                        ElectroColors.Success.copy(alpha = 0.12f)
                    } else {
                        ElectroColors.Danger.copy(alpha = 0.12f)
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (banner.isSuccess) ElectroColors.Success else ElectroColors.Danger
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) banner.messageAr else banner.messageEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectroColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { vm.clearPackImportBanner() }) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = query,
            onValueChange = { vm.updateKbQuery(it) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { vm.updateKbQuery("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                    }
                }
            },
            placeholder = { Text(stringResource(R.string.kb_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        // All / Favorites / Recent mode chips
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LibraryFilterMode.entries.forEach { mode ->
                FilterChip(
                    selected = filterMode == mode,
                    onClick = { vm.selectKbFilterMode(mode) },
                    leadingIcon = when (mode) {
                        LibraryFilterMode.FAVORITES -> {
                            { Icon(Icons.Rounded.Favorite, null, modifier = Modifier.size(15.dp)) }
                        }
                        LibraryFilterMode.RECENT -> {
                            { Icon(Icons.Rounded.History, null, modifier = Modifier.size(15.dp)) }
                        }
                        LibraryFilterMode.ALL -> null
                    },
                    label = { Text(if (isArabic) mode.labelAr else mode.labelEn) }
                )
            }
        }

        // Major Sections chips
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSection == null,
                onClick = { vm.selectKbSection(null) },
                label = { Text(stringResource(R.string.kb_all_categories)) }
            )
            KbSection.entries.forEach { sec ->
                FilterChip(
                    selected = selectedSection == sec,
                    onClick = { vm.selectKbSection(sec) },
                    label = { Text(if (isArabic) sec.labelAr else sec.labelEn) }
                )
            }
        }

        // Category chips within selected section
        if (visibleCategories.size > 1) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { vm.selectKbCategory(null) },
                    label = { Text(stringResource(R.string.kb_all_categories)) }
                )
                visibleCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { vm.selectKbCategory(cat) },
                        label = { Text(if (isArabic) cat.labelAr else cat.labelEn) }
                    )
                }
            }
        }

        if (articles.isEmpty()) {
            Text(
                text = stringResource(R.string.kb_no_results),
                style = MaterialTheme.typography.bodyMedium,
                color = ElectroColors.TextSecondary,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(articles, key = { it.slug }) { article ->
                    val isFav = article.slug in favoriteSlugs
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                vm.recordArticleView(article.slug)
                                activeArticle = article
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
                        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(ElectroColors.Background, RoundedCornerShape(12.dp))
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ComponentSymbolCanvas(
                                    illustrationKey = article.illustrationKey,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) {
                                            "${article.section.labelAr} • ${article.category.labelAr}"
                                        } else {
                                            "${article.section.labelEn} • ${article.category.labelEn}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectroColors.ElectricBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { vm.toggleFavorite(article.slug) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            tint = if (isFav) ElectroColors.Warning else ElectroColors.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = if (isArabic) article.titleAr else article.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectroColors.TextPrimary
                                )
                                Text(
                                    text = if (isArabic) article.summaryAr else article.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectroColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeArticle?.let { article ->
        KnowledgeDetailDialog(
            article = article,
            isArabic = isArabic,
            isFavorite = article.slug in favoriteSlugs,
            onToggleFavorite = { vm.toggleFavorite(article.slug) },
            onDismiss = { activeArticle = null },
            onAskAi = onAskAi
        )
    }
}
