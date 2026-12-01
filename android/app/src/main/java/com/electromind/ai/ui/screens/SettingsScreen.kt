package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.llm.ModelState
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.theme.ElectroColors
import java.util.Locale

@Composable
fun SettingsScreen(
    vm: ElectroMindViewModel,
    onBack: () -> Unit,
    onPickModel: () -> Unit,
    onPickKnowledgePack: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val settings by vm.settings.collectAsState()
    val modelState by vm.modelState.collectAsState()
    val deviceSnap by vm.deviceSnapshot.collectAsState()
    val kbCount by vm.kbTotalCount.collectAsState()
    val ftsMode by vm.ftsMode.collectAsState()
    val packBanner by vm.packImportBanner.collectAsState()
    val isArabic = settings.languageCode == "ar"

    LaunchedEffect(Unit) {
        vm.refreshDeviceSnapshot()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                }
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ElectroColors.TextPrimary
                )
            }
            IconButton(onClick = onOpenAbout) {
                Icon(Icons.Rounded.Info, contentDescription = stringResource(R.string.nav_about), tint = ElectroColors.ElectricBlue)
            }
        }

        // Local Model Management
        SectionCard(title = stringResource(R.string.settings_model_section)) {
            Text(
                text = stringResource(R.string.settings_recommended_model),
                style = MaterialTheme.typography.labelMedium,
                color = ElectroColors.ElectricBlue
            )

            when (val st = modelState) {
                is ModelState.Ready -> {
                    Text(
                        text = "${stringResource(R.string.settings_model_file)}: ${st.fileName} (${st.sizeMb} MB)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.Success
                    )
                }
                is ModelState.Importing -> {
                    Text(
                        text = stringResource(R.string.settings_copying_model, st.progressPercent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.ElectricBlue
                    )
                    LinearProgressIndicator(
                        progress = { st.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is ModelState.Loading -> {
                    Text(stringResource(R.string.model_loading), color = ElectroColors.TechViolet)
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                is ModelState.Error -> {
                    Text(
                        text = if (isArabic) st.messageAr else st.messageEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.Danger
                    )
                }
                ModelState.Unloaded -> {
                    Text(
                        text = stringResource(R.string.model_not_loaded),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectroColors.TextSecondary
                    )
                }
            }

            Button(
                onClick = onPickModel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.TechViolet)
            ) {
                Icon(Icons.Rounded.FolderOpen, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings_pick_model), color = Color.White)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { vm.unloadModel() },
                    modifier = Modifier.weight(1f),
                    enabled = modelState is ModelState.Ready
                ) {
                    Text(stringResource(R.string.settings_unload_model))
                }
                OutlinedButton(
                    onClick = { vm.deleteStoredModel() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.settings_delete_model), color = ElectroColors.Danger)
                }
            }
        }

        // Performance & Device Guard
        SectionCard(title = stringResource(R.string.settings_perf_section)) {
            Text(
                text = stringResource(R.string.settings_ram_info, deviceSnap.availableMb, deviceSnap.totalMb),
                style = MaterialTheme.typography.bodyMedium,
                color = if (deviceSnap.isLowMemory) ElectroColors.Warning else ElectroColors.TextPrimary
            )
            Text(
                text = stringResource(
                    R.string.settings_thermal_status,
                    if (isArabic) deviceSnap.thermalStatusLabelAr else deviceSnap.thermalStatusLabelEn
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (deviceSnap.shouldThrottleThreads) ElectroColors.Warning else ElectroColors.Success
            )

            Text(
                text = "${stringResource(R.string.settings_context_size)}: ${settings.contextTokens}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectroColors.TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(512, 1024, 1536, 2048).forEach { ctx ->
                    FilterChip(
                        selected = settings.contextTokens == ctx,
                        onClick = { vm.setContextTokens(ctx) },
                        label = { Text("$ctx") }
                    )
                }
            }

            Text(
                text = "${stringResource(R.string.settings_threads)}: ${settings.cpuThreads}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectroColors.TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 4, 6).forEach { th ->
                    FilterChip(
                        selected = settings.cpuThreads == th,
                        onClick = { vm.setCpuThreads(th) },
                        label = { Text("$th") }
                    )
                }
            }

            Text(
                text = "${stringResource(R.string.settings_temperature)}: ${String.format(Locale.US, "%.2f", settings.temperature)}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectroColors.TextSecondary
            )
            Slider(
                value = settings.temperature,
                onValueChange = { vm.setTemperature(it) },
                valueRange = 0.1f..0.9f
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_kb_rag),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = settings.useKnowledgeBaseGrounding,
                    onCheckedChange = { vm.setKnowledgeBaseGrounding(it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_battery_saver),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = settings.batteryThermalGuard,
                    onCheckedChange = { vm.setBatteryThermalGuard(it) }
                )
            }
        }

        // Local Encyclopedia Pack Management
        SectionCard(title = stringResource(R.string.kb_pack_section_title)) {
            Text(
                text = stringResource(R.string.kb_stats_badge, kbCount, ftsMode.uppercase()),
                style = MaterialTheme.typography.labelLarge,
                color = ElectroColors.ElectricBlue
            )
            Text(
                text = stringResource(R.string.kb_pack_section_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = ElectroColors.TextSecondary
            )
            packBanner?.let { banner ->
                Text(
                    text = if (isArabic) banner.messageAr else banner.messageEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (banner.isSuccess) ElectroColors.Success else ElectroColors.Danger
                )
            }
            OutlinedButton(
                onClick = onPickKnowledgePack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.MenuBook, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.kb_import_pack))
            }
        }

        // Language Selection
        SectionCard(title = stringResource(R.string.settings_language_section)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = settings.languageCode == "ar",
                    onClick = { vm.setLanguage("ar") },
                    label = { Text(stringResource(R.string.settings_language_ar)) }
                )
                FilterChip(
                    selected = settings.languageCode == "en",
                    onClick = { vm.setLanguage("en") },
                    label = { Text(stringResource(R.string.settings_language_en)) }
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ElectroColors.Surface),
        border = BorderStroke(1.dp, ElectroColors.SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ElectroColors.ElectricBlue
            )
            content()
        }
    }
}
