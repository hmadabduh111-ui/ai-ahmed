package com.electromind.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.electromind.ai.R
import com.electromind.ai.data.ChatMessage
import com.electromind.ai.llm.ModelState
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun ChatScreen(
    vm: ElectroMindViewModel,
    onOpenSettings: () -> Unit
) {
    val messages by vm.messages.collectAsState()
    val streamingText by vm.streamingText.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val modelState by vm.modelState.collectAsState()
    val settings by vm.settings.collectAsState()

    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText) {
        val target = (messages.size + if (streamingText.isNotEmpty()) 1 else 0) - 1
        if (target >= 0) {
            listState.animateScrollToItem(target)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElectroColors.Surface)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.chat_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ElectroColors.TextPrimary
                )
                val statusText = when {
                    isGenerating -> stringResource(R.string.chat_generating)
                    modelState is ModelState.Ready -> (modelState as ModelState.Ready).fileName
                    else -> stringResource(R.string.model_not_loaded)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (modelState is ModelState.Ready) ElectroColors.ElectricBlue else ElectroColors.Warning
                )
            }
            Row {
                IconButton(onClick = { vm.startNewChat() }) {
                    Icon(
                        imageVector = Icons.Rounded.AddComment,
                        contentDescription = stringResource(R.string.chat_new),
                        tint = ElectroColors.TextPrimary
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = ElectroColors.ElectricBlue
                    )
                }
            }
        }

        // Info bar if no model is loaded
        if (modelState !is ModelState.Ready) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = ElectroColors.SurfaceElevated),
                border = BorderStroke(1.dp, ElectroColors.TechViolet.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(R.string.chat_no_model_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectroColors.TextSecondary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Messages List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty() && !isGenerating) {
                EmptyChatState(
                    onPickPrompt = { prompt -> vm.sendChatMessage(prompt) }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(Modifier.height(4.dp)) }
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }
                    if (isGenerating) {
                        item(key = "streaming_bubble") {
                            StreamingAssistantBubble(text = streamingText)
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }

        // Bottom Composer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElectroColors.Surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (settings.useKnowledgeBaseGrounding) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ElectroColors.TechViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.chat_kb_active),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectroColors.TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            stringResource(R.string.chat_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectroColors.ElectricBlue,
                        unfocusedBorderColor = ElectroColors.SurfaceBorder,
                        focusedContainerColor = ElectroColors.Background,
                        unfocusedContainerColor = ElectroColors.Background
                    )
                )

                if (isGenerating) {
                    Button(
                        onClick = { vm.stopGeneration() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.Danger),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Rounded.StopCircle, contentDescription = stringResource(R.string.chat_stop))
                    }
                } else {
                    Button(
                        onClick = {
                            val toSend = inputText
                            inputText = ""
                            vm.sendChatMessage(toSend)
                        },
                        enabled = inputText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectroColors.DeepBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.chat_send),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyChatState(onPickPrompt: (String) -> Unit) {
    val p1 = stringResource(R.string.chat_prompt_chip_1)
    val p2 = stringResource(R.string.chat_prompt_chip_2)
    val p3 = stringResource(R.string.chat_prompt_chip_3)
    val p4 = stringResource(R.string.chat_prompt_chip_4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.chat_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = ElectroColors.TextPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.chat_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = ElectroColors.TextSecondary
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(p1, p2, p3, p4).forEach { prompt ->
                AssistChip(
                    onClick = { onPickPrompt(prompt) },
                    label = { Text(prompt) }
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 330.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) Color.Transparent else ElectroColors.SurfaceElevated
            ),
            border = if (isUser) null else BorderStroke(
                1.dp,
                if (message.isSafetyWarning) ElectroColors.Warning else ElectroColors.SurfaceBorder
            )
        ) {
            Box(
                modifier = if (isUser) {
                    Modifier.background(
                        Brush.linearGradient(
                            listOf(ElectroColors.DeepBlue, ElectroColors.TechViolet)
                        )
                    )
                } else {
                    Modifier
                }
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isUser && message.isSafetyWarning) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                null,
                                tint = ElectroColors.Warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.safety_banner_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectroColors.Warning
                            )
                        }
                    }

                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isUser) Color.White else ElectroColors.TextPrimary
                    )

                    if (!isUser && message.references.isNotEmpty()) {
                        Text(
                            text = "${stringResource(R.string.chat_kb_sources)} ${message.references.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectroColors.ElectricBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingAssistantBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 330.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ElectroColors.SurfaceElevated),
            border = BorderStroke(1.dp, ElectroColors.ElectricBlue.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = ElectroColors.ElectricBlue
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.chat_generating),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectroColors.ElectricBlue
                    )
                }
                if (text.isNotBlank()) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ElectroColors.TextPrimary
                    )
                }
            }
        }
    }
}
