package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.data.KbCategory
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun KnowledgeBaseScreen(
    vm: ElectroMindViewModel,
    onAskAi: (String) -> Unit
) {
    val articles by vm.kbArticles.collectAsState()
    val query by vm.kbQuery.collectAsState()
    val selectedCategory by vm.kbCategory.collectAsState()
    val settings by vm.settings.collectAsState()
    val isArabic = settings.languageCode == "ar"

    var activeArticle by remember { mutableStateOf<KnowledgeArticle?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.kb_title),
            style = MaterialTheme.typography.headlineSmall,
            color = ElectroColors.TextPrimary
        )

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
            placeholder = { Text(stringResource(R.string.kb_search_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        // Category filter chips
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { vm.selectKbCategory(null) },
                label = { Text(stringResource(R.string.kb_all_categories)) }
            )
            KbCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { vm.selectKbCategory(cat) },
                    label = { Text(if (isArabic) cat.labelAr else cat.labelEn) }
                )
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
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeArticle = article },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
                        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isArabic) article.category.labelAr else article.category.labelEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectroColors.ElectricBlue
                            )
                            Text(
                                text = if (isArabic) article.titleAr else article.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectroColors.TextPrimary
                            )
                            Text(
                                text = if (isArabic) article.summaryAr else article.summaryEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectroColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    activeArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { activeArticle = null },
            containerColor = ElectroColors.Surface,
            title = {
                Text(
                    text = if (isArabic) article.titleAr else article.titleEn,
                    color = ElectroColors.TextPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isArabic) article.summaryAr else article.summaryEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.ElectricBlue
                    )
                    Text(
                        text = if (isArabic) article.detailsAr else article.detailsEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ElectroColors.TextPrimary
                    )
                    val diag = if (isArabic) article.diagnosticsAr else article.diagnosticsEn
                    if (diag.isNotBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ElectroColors.SurfaceElevated),
                            border = BorderStroke(1.dp, ElectroColors.TechViolet.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = diag,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectroColors.TextPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val title = if (isArabic) article.titleAr else article.titleEn
                        val prompt = if (isArabic) {
                            "اشرح لي بمزيد من التفصيل العملي: $title"
                        } else {
                            "Explain in practical diagnostic detail: $title"
                        }
                        activeArticle = null
                        onAskAi(prompt)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.TechViolet)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.kb_ask_ai), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeArticle = null }) {
                    Text("OK")
                }
            }
        )
    }
}
