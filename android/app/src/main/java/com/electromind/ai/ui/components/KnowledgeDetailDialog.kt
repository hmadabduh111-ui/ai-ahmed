package com.electromind.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.electromind.ai.R
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun KnowledgeDetailDialog(
    article: KnowledgeArticle,
    isArabic: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onAskAi: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = ElectroColors.Background,
            border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElectroColors.Surface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) {
                                "${article.section.labelAr} • ${article.category.labelAr}"
                            } else {
                                "${article.section.labelEn} • ${article.category.labelEn}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectroColors.ElectricBlue
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) article.titleAr else article.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElectroColors.TextPrimary
                        )
                        Text(
                            text = if (isArabic) article.titleEn else article.titleAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectroColors.TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) ElectroColors.Warning else ElectroColors.TextSecondary
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.kb_close),
                                tint = ElectroColors.TextPrimary
                            )
                        }
                    }
                }

                // Scrollable 13-Point Encyclopedia Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1 & 2. Vector Schematic Symbol Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ElectroColors.SurfaceElevated),
                        border = BorderStroke(1.dp, ElectroColors.ElectricBlue.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(ElectroColors.Background, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ComponentSymbolCanvas(
                                    illustrationKey = article.illustrationKey,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.kb_detail_symbol),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectroColors.ElectricBlue
                                )
                                if (article.symbolText.isNotBlank()) {
                                    Text(
                                        text = article.symbolText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = FontFamily.Monospace,
                                        color = ElectroColors.TextPrimary
                                    )
                                }
                                if (article.aliases.isNotBlank()) {
                                    Text(
                                        text = article.aliases,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectroColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 3. Primary Function / Summary
                    DetailSectionCard(
                        title = stringResource(R.string.kb_detail_function),
                        body = if (isArabic) article.summaryAr else article.summaryEn,
                        accent = ElectroColors.ElectricBlue
                    )

                    // 4. Operating Principle
                    val principle = if (isArabic) article.principleAr else article.principleEn
                    if (principle.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_principle),
                            body = principle,
                            accent = ElectroColors.TechViolet
                        )
                    }

                    // 5. Types & Variants
                    val types = if (isArabic) article.typesAr else article.typesEn
                    if (types.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_types),
                            body = types,
                            accent = ElectroColors.ElectricBlue
                        )
                    }

                    // 6. Pins & Pinout
                    val pins = if (isArabic) article.pinsAr else article.pinsEn
                    if (pins.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_pins),
                            body = pins,
                            accent = ElectroColors.BrightViolet
                        )
                    }

                    // 7. Specifications
                    val specs = if (isArabic) article.specsAr else article.specsEn
                    if (specs.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_specs),
                            body = specs,
                            accent = ElectroColors.ElectricBlue
                        )
                    }

                    // 8. Common Uses
                    val uses = if (isArabic) article.usesAr else article.usesEn
                    if (uses.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_uses),
                            body = uses,
                            accent = ElectroColors.Success
                        )
                    }

                    // 9. Common Faults
                    val faults = if (isArabic) article.faultsAr else article.faultsEn
                    if (faults.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_faults),
                            body = faults,
                            accent = ElectroColors.Warning
                        )
                    }

                    // 10. Safe Inspection & Testing
                    val testing = if (isArabic) article.testingAr else article.testingEn
                    if (testing.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_testing),
                            body = testing,
                            accent = ElectroColors.Success
                        )
                    }

                    // 11. Practical Examples
                    val examples = if (isArabic) article.examplesAr else article.examplesEn
                    if (examples.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_examples),
                            body = examples,
                            accent = ElectroColors.ElectricBlue
                        )
                    }

                    // 12. Similar Components & Differences
                    val similar = if (isArabic) article.similarAr else article.similarEn
                    if (similar.isNotBlank()) {
                        DetailSectionCard(
                            title = stringResource(R.string.kb_detail_similar),
                            body = similar,
                            accent = ElectroColors.TechViolet
                        )
                    }

                    // 13. Accuracy Note & Sources
                    val note = if (isArabic) article.confidenceNoteAr else article.confidenceNoteEn
                    if (note.isNotBlank() || article.sources.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
                            border = BorderStroke(1.dp, ElectroColors.Success.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.VerifiedUser,
                                        null,
                                        tint = ElectroColors.Success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.kb_detail_confidence),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ElectroColors.Success
                                    )
                                }
                                if (note.isNotBlank()) {
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ElectroColors.TextPrimary
                                    )
                                }
                                if (article.sources.isNotBlank()) {
                                    Text(
                                        text = "${stringResource(R.string.kb_detail_sources)}: ${article.sources}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectroColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElectroColors.Surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val title = if (isArabic) article.titleAr else article.titleEn
                            val prompt = if (isArabic) {
                                "اشرح لي بمزيد من التفصيل العملي والفحص الآمن: $title"
                            } else {
                                "Explain in practical diagnostic detail and safe testing steps: $title"
                            }
                            onDismiss()
                            onAskAi(prompt)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.TechViolet)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.kb_ask_ai), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    body: String,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ElectroColors.TextPrimary
            )
        }
    }
}
