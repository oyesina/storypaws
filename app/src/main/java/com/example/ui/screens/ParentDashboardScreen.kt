package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LessonRecord
import com.example.data.LessonType
import com.example.data.UserProfile
import com.example.data.VoiceOption
import com.example.data.lastSevenDayKeys
import com.example.ui.components.VoicePickerSection
import com.example.ui.components.WeeklyBarChart
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.StarGold
import com.example.ui.theme.StreakFlame

@Composable
fun ParentDashboardScreen(
    profile: UserProfile,
    lessons: List<LessonRecord>,
    activeVoiceId: String?,
    isGeneratingVoice: Boolean,
    isSpeaking: Boolean,
    voiceNotice: String?,
    onBack: () -> Unit,
    onSaveSettings: (Int, Boolean, Boolean) -> Unit,
    onSelectVoice: (VoiceOption) -> Unit,
    onPreviewVoice: (VoiceOption) -> Unit,
    onStopSpeaking: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    // Simple gentle grown-up check so young readers don't accidentally edit parent settings
    var unlocked by remember { mutableStateOf(false) }
    var gateInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("parent_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to app")
            }
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Parent Dashboard", style = MaterialTheme.typography.titleLarge)
        }

        if (!unlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("Grown-Up Check", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "To view progress & safety controls, solve: 8 + 7 = ?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = gateInput,
                    onValueChange = {
                        gateInput = it.filter { ch -> ch.isDigit() }.take(3)
                        gateError = false
                    },
                    label = { Text("Answer") },
                    isError = gateError,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.width(180.dp).testTag("parent_gate_input")
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (gateInput == "15") unlocked = true else gateError = true
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("parent_gate_submit")
                ) {
                    Text("Open Dashboard")
                }
            }
            return
        }

        var goal by remember(profile.dailyMinutesGoal) { mutableStateOf(profile.dailyMinutesGoal.toInt()) }
        var autoVoice by remember(profile.autoVoice) { mutableStateOf(profile.autoVoice) }
        var clubhousePosting by remember(profile.clubhousePosting) { mutableStateOf(profile.clubhousePosting) }

        val sevenDays = lastSevenDayKeys()
        val minutesByDate = lessons.groupBy { it.dateKey }.mapValues { entry -> entry.value.sumOf { it.minutes.toInt() } }
        val chartData = sevenDays.map { (key, label) -> label to (minutesByDate[key] ?: 0) }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val ageText = if (profile.childAge > 0) " • Age ${profile.childAge} (${com.example.data.readingLevelLabelForAge(profile.childAge.toInt())})" else ""
                Text(
                    "Tracking ${profile.nickname}'s reading journey$ageText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // KPI grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Total Minutes", "${profile.totalMinutes}", Icons.Rounded.Schedule, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        KpiTile("Lessons Done", "${profile.lessonsCompleted}", Icons.Rounded.AutoStories, LeafGreen, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Current Streak", "${profile.currentStreak}d", Icons.Rounded.LocalFireDepartment, StreakFlame, Modifier.weight(1f))
                        KpiTile("Badges Earned", "${profile.earnedBadges.size}/8", Icons.Rounded.EmojiEvents, StarGold, Modifier.weight(1f))
                    }
                }
            }

            // Weekly Activity Bar Chart
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Last 7 Days Reading", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        WeeklyBarChart(
                            dayMinutes = chartData,
                            modifier = Modifier.fillMaxWidth().height(170.dp)
                        )
                    }
                }
            }

            // Controls Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Safety & Reading Controls", style = MaterialTheme.typography.titleMedium)
                        Text("Daily Reading Goal", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 15, 20, 30).forEach { mins ->
                                FilterChip(
                                    selected = goal == mins,
                                    onClick = { goal = mins },
                                    label = { Text("${mins}m") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-Read Voice Prompts", style = MaterialTheme.typography.titleSmall)
                                Text("Speak story pages aloud automatically", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = autoVoice, onCheckedChange = { autoVoice = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Allow Clubhouse Posting", style = MaterialTheme.typography.titleSmall)
                                Text("AI-moderated posts & achievement stickers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = clubhousePosting, onCheckedChange = { clubhousePosting = it })
                        }
                        Button(
                            onClick = { onSaveSettings(goal, autoVoice, clubhousePosting) },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("save_parent_settings_button")
                        ) {
                            Text("Save Controls")
                        }
                        Spacer(Modifier.height(4.dp))
                        VoicePickerSection(
                            selectedVoice = profile.voice(),
                            activeVoiceId = activeVoiceId,
                            isGeneratingVoice = isGeneratingVoice,
                            isSpeaking = isSpeaking,
                            voiceNotice = voiceNotice,
                            onSelectVoice = onSelectVoice,
                            onPreviewVoice = onPreviewVoice,
                            onStopSpeaking = onStopSpeaking
                        )
                    }
                }
            }

            // Recent Activity Log
            item {
                Text("Recent Completed Lessons", style = MaterialTheme.typography.titleMedium)
            }
            if (lessons.isEmpty()) {
                item {
                    Text(
                        "No lessons recorded yet. Finish a story or log reading minutes to see progress here!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(lessons.take(12), key = { it.id }) { lesson ->
                    val typeLabel = LessonType.fromRaw(lesson.lessonType).label
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.topic, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "$typeLabel • ${lesson.guideName} • ${lesson.dateKey}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${lesson.minutes}m / +${lesson.starsEarned}★",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Sign Out
            item {
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tint.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(9.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge)
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
