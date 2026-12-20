package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimalGuide
import com.example.data.ChatMessage
import com.example.data.VoiceOption
import com.example.ui.StoryUiState
import com.example.ui.components.CustomAvatar
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StoryVisualCanvas
import com.example.ui.theme.StarGold

enum class LearnMode(val label: String) {
    STORIES("Stories"),
    CHAT("Animal Chat")
}

@Composable
fun LearnScreen(
    mode: LearnMode,
    selectedGuide: AnimalGuide,
    storyState: StoryUiState,
    chatMessages: List<ChatMessage>,
    isChatBusy: Boolean,
    isSpeaking: Boolean,
    isGeneratingVoice: Boolean,
    currentVoice: VoiceOption,
    onModeChange: (LearnMode) -> Unit,
    onSelectGuide: (AnimalGuide) -> Unit,
    onStartStory: (AnimalGuide, String) -> Unit,
    onChooseStoryOption: (String) -> Unit,
    onResetStory: () -> Unit,
    onSendChat: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onOpenVoicePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (mode == LearnMode.STORIES && storyState !is StoryUiState.Picking) {
        BackHandler { onResetStory() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            LearnMode.entries.forEachIndexed { idx, item ->
                SegmentedButton(
                    selected = mode == item,
                    onClick = { onModeChange(item) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = LearnMode.entries.size),
                    icon = {
                        Icon(
                            if (item == LearnMode.STORIES) Icons.Rounded.AutoStories else Icons.Rounded.Forum,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("learn_mode_${item.name.lowercase()}")
                ) {
                    Text(item.label)
                }
            }
        }

        // Animal guide selector pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(AnimalGuide.entries) { guide ->
                FilterChip(
                    selected = selectedGuide == guide,
                    onClick = { onSelectGuide(guide) },
                    label = { Text(guide.displayName) },
                    leadingIcon = {
                        CustomAvatar(
                            animal = guide.avatar,
                            bgKey = when (guide) {
                                AnimalGuide.BARNABY -> "MINT"
                                AnimalGuide.PIP -> "SKY"
                                AnimalGuide.SUNNY -> "PEACH"
                            },
                            size = 24.dp
                        )
                    }
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = onOpenVoicePicker,
                    label = { Text("Voice: ${currentVoice.label}") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.RecordVoiceOver,
                            contentDescription = "Choose narrator voice",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.testTag("learn_voice_picker_chip")
                )
            }
        }

        when (mode) {
            LearnMode.STORIES -> StorySection(
                guide = selectedGuide,
                state = storyState,
                isSpeaking = isSpeaking,
                isGeneratingVoice = isGeneratingVoice,
                onStartStory = onStartStory,
                onChooseOption = onChooseStoryOption,
                onResetStory = onResetStory,
                onSpeak = onSpeak,
                onStopSpeaking = onStopSpeaking
            )
            LearnMode.CHAT -> AnimalChatSection(
                guide = selectedGuide,
                messages = chatMessages,
                isBusy = isChatBusy,
                isSpeaking = isSpeaking,
                isGeneratingVoice = isGeneratingVoice,
                onSend = onSendChat,
                onSpeak = onSpeak,
                onStopSpeaking = onStopSpeaking
            )
        }
    }
}

@Composable
private fun StorySection(
    guide: AnimalGuide,
    state: StoryUiState,
    isSpeaking: Boolean,
    isGeneratingVoice: Boolean,
    onStartStory: (AnimalGuide, String) -> Unit,
    onChooseOption: (String) -> Unit,
    onResetStory: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeaking: () -> Unit
) {
    var customTopic by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (state) {
            StoryUiState.Picking -> {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                                StoryVisualCanvas(scene = guide.defaultScene, modifier = Modifier.fillMaxSize())
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CustomAvatar(
                                        animal = guide.avatar,
                                        bgKey = "SUNSHINE",
                                        size = 54.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.Black.copy(alpha = 0.45f)
                                    ) {
                                        Text(
                                            "${guide.displayName}'s Tales",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Pick a 3-chapter interactive adventure to earn +20 stars & grow your pet!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                items(guide.storyTopics) { topic ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartStory(guide, topic) }
                            .testTag("story_topic_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(topic, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Guided by ${guide.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                onClick = { onStartStory(guide, topic) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Begin")
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = customTopic,
                        onValueChange = { if (it.length <= 50) customTopic = it },
                        label = { Text("Or invent your own story idea!") },
                        placeholder = { Text("e.g. A puppy finds a rainbow kite") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (customTopic.isNotBlank()) {
                                        onStartStory(guide, customTopic.trim())
                                    }
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Start custom story")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            StoryUiState.Loading -> {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "${guide.displayName} is painting the next page...",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            is StoryUiState.Error -> {
                item {
                    ErrorBanner(message = state.message, onDismiss = onResetStory)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onResetStory,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pick another story")
                    }
                }
            }

            is StoryUiState.Active -> {
                item {
                    val scene = state.scene
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
                                StoryVisualCanvas(scene = scene.visualScene, modifier = Modifier.fillMaxSize())
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.88f)) {
                                        IconButton(onClick = onResetStory) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to stories", tint = Color(0xFF1F2D28))
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.45f)) {
                                        Text(
                                            "Chapter ${scene.chapter} of 3",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f)) {
                                        IconButton(
                                            onClick = {
                                                if (isSpeaking || isGeneratingVoice) onStopSpeaking()
                                                else onSpeak("${scene.title}. ${scene.text} ${scene.voicePrompt}")
                                            },
                                            modifier = Modifier.testTag("story_voice_button")
                                        ) {
                                            when {
                                                isGeneratingVoice -> CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                isSpeaking -> Icon(
                                                    Icons.Rounded.Stop,
                                                    contentDescription = "Stop reading aloud",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                else -> Icon(
                                                    Icons.Rounded.VolumeUp,
                                                    contentDescription = "Read story page aloud",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                                ) {
                                    Text(
                                        scene.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF1B2B25),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(scene.text, style = MaterialTheme.typography.bodyLarge)

                                // Fun vocabulary word pill
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = StarGold)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Word Spark: ${scene.funWord}", style = MaterialTheme.typography.titleSmall)
                                            Text(scene.funWordMeaning, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }

                                if (scene.isEnding) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Celebration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                "Story complete! +20 Stars & +40 Pet XP!",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = onResetStory,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Read Another Story")
                                    }
                                } else {
                                    Text(
                                        scene.voicePrompt,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    scene.choices.forEach { choice ->
                                        OutlinedButton(
                                            onClick = { onChooseOption(choice) },
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(choice, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalChatSection(
    guide: AnimalGuide,
    messages: List<ChatMessage>,
    isBusy: Boolean,
    isSpeaking: Boolean,
    isGeneratingVoice: Boolean,
    onSend: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeaking: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val activeScene = messages.lastOrNull { it.isFromGuide }?.visualScene ?: guide.defaultScene

    Column(modifier = Modifier.fillMaxSize()) {
        // Live Visualization Banner synced to chat topic!
        Card(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().height(104.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                StoryVisualCanvas(scene = activeScene, modifier = Modifier.fillMaxSize())
                Row(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomAvatar(animal = guide.avatar, bgKey = "SUNSHINE", size = 58.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            guide.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            activeScene.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromGuide) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (msg.isFromGuide) 6.dp else 20.dp,
                            bottomEnd = if (msg.isFromGuide) 20.dp else 6.dp
                        ),
                        color = if (msg.isFromGuide) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.primary,
                        tonalElevation = if (msg.isFromGuide) 2.dp else 0.dp,
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isFromGuide) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (msg.isFromGuide) {
                                    IconButton(
                                        onClick = {
                                            if (isSpeaking || isGeneratingVoice) onStopSpeaking() else onSpeak(msg.text)
                                        }
                                    ) {
                                        when {
                                            isGeneratingVoice -> CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            isSpeaking -> Icon(
                                                Icons.Rounded.Stop,
                                                contentDescription = "Stop reading answer",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            else -> Icon(
                                                Icons.Rounded.VolumeUp,
                                                contentDescription = "Read answer aloud",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (msg.keyFact.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        msg.keyFact,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (isBusy) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("${guide.displayName} is thinking...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Starter question chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            items(guide.starterQuestions) { q ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.clickable(enabled = !isBusy) { onSend(q) }
                ) {
                    Text(
                        q,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 160) draft = it },
                placeholder = { Text("Ask ${guide.displayName} anything...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f).testTag("animal_chat_input")
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                IconButton(
                    onClick = {
                        if (draft.isNotBlank() && !isBusy) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("animal_chat_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send question",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
