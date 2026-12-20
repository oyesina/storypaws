package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimalGuide
import com.example.data.BadgeId
import com.example.data.LessonRecord
import com.example.data.UserProfile
import com.example.data.lastSevenDayKeys
import com.example.data.petStageForXp
import com.example.ui.components.BadgeMedallion
import com.example.ui.components.CustomAvatar
import com.example.ui.components.VirtualPetCanvas
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.StarGold
import com.example.ui.theme.StreakFlame

@Composable
fun HomeScreen(
    profile: UserProfile,
    lessons: List<LessonRecord>,
    isSpeaking: Boolean,
    onSpeakPrompt: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onLogReadingMinutes: (Int) -> Unit,
    onStartStoryWithGuide: (AnimalGuide) -> Unit,
    onStartChatWithGuide: (AnimalGuide) -> Unit,
    onOpenPetTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayRead = profile.effectiveTodayMinutes()
    val goal = profile.dailyMinutesGoal.toInt().coerceAtLeast(5)
    val progress = (todayRead.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val petStage = petStageForXp(profile.petXp.toInt())
    val activeDates = lessons.map { it.dateKey }.toSet()
    val weekDays = lastSevenDayKeys()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Storybook Hero Greeting Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_world_hero),
                        contentDescription = "StoryPaws meadow world",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0E2A22).copy(alpha = 0.78f),
                                        Color(0xFF0E2A22).copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(
                                text = "Hi, ${profile.nickname}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ready for today's story adventure?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartStoryWithGuide(AnimalGuide.BARNABY) },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = Color(0xFF3E2200)),
                                modifier = Modifier.testTag("hero_start_story_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Read Story", fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.88f)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) onStopSpeaking()
                                        else onSpeakPrompt("Hi ${profile.nickname}! You have a ${profile.currentStreak} day reading streak. Pick an animal friend to start a story or chat!")
                                    },
                                    modifier = Modifier.testTag("hero_voice_button")
                                ) {
                                    Icon(
                                        if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                        contentDescription = "Read welcome aloud",
                                        tint = Color(0xFF1B5E49)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Reading Challenge + 7-Day Streak Strip
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = StreakFlame.copy(alpha = 0.16f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = StreakFlame,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Daily Reading Challenge", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "$todayRead / $goal min today  •  ${profile.currentStreak}-day streak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                if (isSpeaking) onStopSpeaking()
                                else onSpeakPrompt("Today's reading challenge: read for $goal minutes! You have read $todayRead minutes so far.")
                            }
                        ) {
                            Icon(
                                Icons.Rounded.VolumeUp,
                                contentDescription = "Read daily challenge aloud",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 1f) LeafGreen else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp))
                    )

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { (dateKey, label) ->
                            val done = dateKey in activeDates || (dateKey == profile.lastReadDate && profile.currentStreak > 0)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (done) StreakFlame else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Pets,
                                            contentDescription = if (done) "$label completed" else "$label pending",
                                            tint = if (done) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onLogReadingMinutes(5) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).testTag("log_5_min_button")
                        ) {
                            Text("+5 min read")
                        }
                        Button(
                            onClick = { onLogReadingMinutes(10) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).testTag("log_10_min_button")
                        ) {
                            Text("+10 min read")
                        }
                    }
                }
            }
        }

        // 3. Animal Friends Banner & Guide Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Meet Your Animal Guides", style = MaterialTheme.typography.titleLarge)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(128.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_animal_guides),
                        contentDescription = "Barnaby Bear, Pip the Owl, and Sunny Fox waving together",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(AnimalGuide.entries) { guide ->
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CustomAvatar(
                                        animal = guide.avatar,
                                        bgKey = when (guide) {
                                            AnimalGuide.BARNABY -> "MINT"
                                            AnimalGuide.PIP -> "SKY"
                                            AnimalGuide.SUNNY -> "PEACH"
                                        },
                                        size = 44.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(guide.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                        Text(
                                            guide.specialty,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = { onStartStoryWithGuide(guide) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Story", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { onStartChatWithGuide(guide) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Chat", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Mini Virtual Pet & Latest Badges Preview
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPetTab() }
                    .testTag("home_pet_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VirtualPetCanvas(
                        species = profile.pet(),
                        stage = petStage.stage,
                        happiness = profile.petHappiness.toInt(),
                        size = 86.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${profile.petName} • Stage ${petStage.stage}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            petStage.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { petStage.progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${profile.earnedBadges.size} / ${BadgeId.entries.size} badges unlocked",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open pet and badges",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 5. Quick Badge Ribbon
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your Reward Badges", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(BadgeId.entries) { badge ->
                        val unlocked = badge.id in profile.earnedBadges
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(70.dp)
                        ) {
                            BadgeMedallion(badge = badge, unlocked = unlocked, size = 56.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                badge.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (unlocked) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
