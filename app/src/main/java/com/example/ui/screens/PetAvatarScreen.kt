package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvatarAccessory
import com.example.data.AvatarAnimal
import com.example.data.AvatarFrame
import com.example.data.BadgeId
import com.example.data.PetSpecies
import com.example.data.UserProfile
import com.example.data.petStageForXp
import com.example.data.readingLevelLabelForAge
import com.example.ui.components.BadgeMedallion
import com.example.ui.components.CustomAvatar
import com.example.ui.components.VirtualPetCanvas
import com.example.ui.theme.AvatarBgColors
import com.example.ui.theme.HeartPink
import com.example.ui.theme.StarGold

private enum class MeTab(val label: String) {
    PET("My Pet"),
    AVATAR("Avatar"),
    BADGES("Badges")
}

@Composable
fun PetAvatarScreen(
    profile: UserProfile,
    onFeedPet: () -> Unit,
    onPetBuddy: () -> Unit,
    onChangePet: (PetSpecies, String) -> Unit,
    onSaveAvatar: (String, Int, AvatarAnimal, String, AvatarAccessory, AvatarFrame) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(MeTab.PET) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            MeTab.entries.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    shape = SegmentedButtonDefaults.itemShape(idx, MeTab.entries.size),
                    modifier = Modifier.testTag("me_tab_${tab.name.lowercase()}")
                ) {
                    Text(tab.label)
                }
            }
        }

        when (activeTab) {
            MeTab.PET -> PetSection(profile, onFeedPet, onPetBuddy, onChangePet)
            MeTab.AVATAR -> AvatarCreatorSection(profile, onSaveAvatar)
            MeTab.BADGES -> BadgesGridSection(profile)
        }
    }
}

@Composable
private fun PetSection(
    profile: UserProfile,
    onFeedPet: () -> Unit,
    onPetBuddy: () -> Unit,
    onChangePet: (PetSpecies, String) -> Unit
) {
    val stageInfo = petStageForXp(profile.petXp.toInt())
    var petNameDraft by remember(profile.petName) { mutableStateOf(profile.petName) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pet_garden),
                        contentDescription = "Virtual pet sunny garden",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.TopStart).padding(14.dp)
                    ) {
                        Text(
                            "Stage ${stageInfo.stage}: ${stageInfo.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1A4331),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = "Mood", tint = HeartPink, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.petHappiness}%", style = MaterialTheme.typography.labelMedium, color = Color(0xFF331C26))
                        }
                    }
                    VirtualPetCanvas(
                        species = profile.pet(),
                        stage = stageInfo.stage,
                        happiness = profile.petHappiness.toInt(),
                        size = 185.dp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(profile.petName, style = MaterialTheme.typography.headlineMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.petXp} XP", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { stageInfo.progress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        if (stageInfo.stage < 5) "${stageInfo.nextXp - profile.petXp.toInt()} XP to next evolution!"
                        else "Max Wonder Star stage reached!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = onPetBuddy,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).testTag("pet_buddy_button")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pet (+8 XP)")
                        }
                        Button(
                            onClick = onFeedPet,
                            enabled = profile.stars >= 10L,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).testTag("feed_pet_button")
                        ) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Feed (10★)")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose Your Pet Companion", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PetSpecies.entries) { sp ->
                            FilterChip(
                                selected = profile.pet() == sp,
                                onClick = { onChangePet(sp, petNameDraft.ifBlank { sp.defaultName }) },
                                label = { Text(sp.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = petNameDraft,
                        onValueChange = { if (it.length <= 16) petNameDraft = it },
                        label = { Text("Pet Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilledTonalButton(
                        onClick = { onChangePet(profile.pet(), petNameDraft) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Pet Name")
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarCreatorSection(
    profile: UserProfile,
    onSave: (String, Int, AvatarAnimal, String, AvatarAccessory, AvatarFrame) -> Unit
) {
    var nick by remember(profile.nickname) { mutableStateOf(profile.nickname) }
    var age by remember(profile.childAge) {
        mutableStateOf(if (profile.childAge in 3L..12L) profile.childAge.toInt() else 6)
    }
    var animal by remember(profile.avatarAnimal) { mutableStateOf(profile.animal()) }
    var bgKey by remember(profile.avatarBg) { mutableStateOf(profile.avatarBg) }
    var accessory by remember(profile.avatarAccessory) { mutableStateOf(profile.accessory()) }
    var frame by remember(profile.avatarFrame) { mutableStateOf(profile.frame()) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomAvatar(animal = animal, bgKey = bgKey, accessory = accessory, frame = frame, size = 128.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(nick.ifBlank { "Little Reader" }, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }

        item {
            OutlinedTextField(
                value = nick,
                onValueChange = { if (it.length <= 20) nick = it },
                label = { Text("Reader Nickname") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("avatar_nickname_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Age", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Age $age • ${readingLevelLabelForAge(age)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((3..12).toList()) { option ->
                    FilterChip(
                        selected = age == option,
                        onClick = { age = option },
                        label = { Text("$option") }
                    )
                }
            }
        }

        item {
            Text("Animal Friend", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AvatarAnimal.entries) { item ->
                    val selected = animal == item
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(84.dp)
                            .clickable { animal = item }
                            .testTag("avatar_animal_${item.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CustomAvatar(
                                animal = item,
                                bgKey = bgKey,
                                accessory = AvatarAccessory.NONE,
                                frame = if (selected) frame else AvatarFrame.CLASSIC,
                                size = 58.dp
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Background Color", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarBgColors.forEach { (key, col) ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(
                                width = if (bgKey == key) 3.dp else 1.dp,
                                color = if (bgKey == key) MaterialTheme.colorScheme.primary else Color.White,
                                shape = CircleShape
                            )
                            .clickable { bgKey = key }
                    )
                }
            }
        }

        item {
            Text("Fun Accessory", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvatarAccessory.entries) { item ->
                    FilterChip(
                        selected = accessory == item,
                        onClick = { accessory = item },
                        label = { Text(item.label) }
                    )
                }
            }
        }

        item {
            Text("Badge Frame", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvatarFrame.entries) { item ->
                    FilterChip(
                        selected = frame == item,
                        onClick = { frame = item },
                        label = { Text(item.label) }
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onSave(nick, age, animal, bgKey, accessory, frame) },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_avatar_button")
            ) {
                Text("Save My Profile!", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun BadgesGridSection(profile: UserProfile) {
    val badges = BadgeId.entries
    val rows = badges.chunked(2)

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "${profile.earnedBadges.size} of ${badges.size} badges collected! Keep reading and chatting to unlock them all.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { badge ->
                    val unlocked = badge.id in profile.earnedBadges
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ),
                        border = if (unlocked) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BadgeMedallion(badge = badge, unlocked = unlocked, size = 64.dp)
                            Spacer(Modifier.height(10.dp))
                            Text(badge.title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (unlocked) badge.description else badge.unlockHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
