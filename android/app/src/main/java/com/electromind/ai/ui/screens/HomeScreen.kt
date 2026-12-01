package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.ScreenRoute
import com.electromind.ai.llm.ModelState
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun HomeScreen(
    vm: ElectroMindViewModel,
    onNavigate: (String) -> Unit,
    onPickModel: () -> Unit
) {
    val settings by vm.settings.collectAsState()
    val modelState by vm.modelState.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val isArabic = settings.languageCode == "ar"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ElectroColors.DeepBlue, ElectroColors.TechViolet)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = ElectroColors.TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectroColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row {
                IconButton(onClick = { onNavigate(ScreenRoute.About.route) }) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.nav_about),
                        tint = ElectroColors.TextSecondary
                    )
                }
                IconButton(onClick = { onNavigate(ScreenRoute.Settings.route) }) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = ElectroColors.ElectricBlue
                    )
                }
            }
        }

        // Local Model Status Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
            border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ElectroColors.DeepBlue.copy(alpha = 0.18f),
                                ElectroColors.TechViolet.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (val state = modelState) {
                    is ModelState.Ready -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = ElectroColors.Success)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.model_ready),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectroColors.Success
                            )
                        }
                        Text(
                            text = "${state.fileName} (${state.sizeMb} MB)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectroColors.TextPrimary
                        )
                        Button(
                            onClick = { onNavigate(ScreenRoute.Chat.route) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.DeepBlue)
                        ) {
                            Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.open_chat_btn), color = Color.White)
                        }
                    }

                    is ModelState.Importing -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, null, tint = ElectroColors.ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.settings_copying_model, state.progressPercent),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectroColors.ElectricBlue
                            )
                        }
                        LinearProgressIndicator(
                            progress = { state.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = ElectroColors.ElectricBlue
                        )
                    }

                    is ModelState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, null, tint = ElectroColors.TechViolet)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.model_loading),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectroColors.TextPrimary
                            )
                        }
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = ElectroColors.TechViolet
                        )
                    }

                    is ModelState.Error -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = ElectroColors.Danger)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) state.messageAr else state.messageEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectroColors.Danger
                            )
                        }
                        OutlinedButton(onClick = onPickModel, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.select_model_btn))
                        }
                    }

                    ModelState.Unloaded -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, null, tint = ElectroColors.Warning)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.model_not_loaded),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectroColors.TextPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.model_not_loaded_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectroColors.TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPickModel,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.TechViolet)
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.select_model_btn),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { onNavigate(ScreenRoute.Chat.route) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(R.string.open_chat_btn),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Tools Grid
        Text(
            text = stringResource(R.string.quick_tools_title),
            style = MaterialTheme.typography.titleMedium,
            color = ElectroColors.TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickToolCard(
                title = stringResource(R.string.nav_chat),
                icon = Icons.Rounded.Chat,
                accent = ElectroColors.ElectricBlue,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Chat.route) }
            )
            QuickToolCard(
                title = stringResource(R.string.nav_library),
                icon = Icons.Rounded.MenuBook,
                accent = ElectroColors.TechViolet,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Library.route) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickToolCard(
                title = stringResource(R.string.nav_calculators),
                icon = Icons.Rounded.Calculate,
                accent = ElectroColors.Success,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Calculators.route) }
            )
            QuickToolCard(
                title = stringResource(R.string.nav_history),
                icon = Icons.Rounded.History,
                accent = ElectroColors.BrightViolet,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.History.route) }
            )
        }

        // Recent Sessions
        Text(
            text = stringResource(R.string.recent_sessions_title),
            style = MaterialTheme.typography.titleMedium,
            color = ElectroColors.TextPrimary
        )

        if (sessions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
                border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
            ) {
                Text(
                    text = stringResource(R.string.no_recent_sessions),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectroColors.TextSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            sessions.take(3).forEach { session ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.openSession(session.id)
                            onNavigate(ScreenRoute.Chat.route)
                        },
                    colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
                    border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ElectroColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.history_messages_count, session.messageCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectroColors.ElectricBlue
                        )
                    }
                }
            }
        }

        // Safety Policy Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ElectroColors.Warning.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, ElectroColors.Warning.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = ElectroColors.Warning,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.safety_banner_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectroColors.Warning,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.safety_banner_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElectroColors.SurfaceElevated),
        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ElectroColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
