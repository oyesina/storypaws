package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import com.example.R

enum class AvatarAnimal(val label: String, val drawableRes: Int) {
    FOX("Fox", R.drawable.img_avatar_fox),
    BEAR("Bear", R.drawable.img_avatar_bear),
    OWL("Owl", R.drawable.img_avatar_owl),
    BUNNY("Bunny", R.drawable.img_avatar_bunny),
    FROG("Frog", R.drawable.img_avatar_frog),
    CAT("Cat", R.drawable.img_avatar_cat);

    companion object {
        fun fromRaw(raw: String): AvatarAnimal =
            entries.firstOrNull { it.name == raw } ?: FOX
    }
}

enum class VoiceOption(
    val geminiVoiceName: String,
    val label: String,
    val description: String,
    val sampleLine: String,
    val fallbackPitch: Float,
    val fallbackRate: Float
) {
    KORE(
        geminiVoiceName = "Kore",
        label = "Warm Storyteller",
        description = "Clear, cozy & soothing",
        sampleLine = "Once upon a sunny morning, a curious little fox opened a glowing storybook.",
        fallbackPitch = 1.0f,
        fallbackRate = 0.94f
    ),
    PUCK(
        geminiVoiceName = "Puck",
        label = "Playful Explorer",
        description = "Bright, upbeat & cheerful",
        sampleLine = "Hooray! Let's pack our curiosity hats and discover something amazing together!",
        fallbackPitch = 1.04f,
        fallbackRate = 0.98f
    ),
    AOEDE(
        geminiVoiceName = "Aoede",
        label = "Gentle Owl",
        description = "Soft, melodic & calm",
        sampleLine = "Look up at the twinkling sky—every little star has a wonderful secret to share.",
        fallbackPitch = 0.98f,
        fallbackRate = 0.90f
    ),
    LEDA(
        geminiVoiceName = "Leda",
        label = "Sunny Friend",
        description = "Youthful, friendly & sweet",
        sampleLine = "Hi there, explorer! I am so excited to read today's adventure with you!",
        fallbackPitch = 1.06f,
        fallbackRate = 0.96f
    ),
    CHARON(
        geminiVoiceName = "Charon",
        label = "Cozy Bear",
        description = "Warm, steady & deep",
        sampleLine = "Come sit by the big oak tree, friend. Let's turn the page and see what happens next.",
        fallbackPitch = 0.88f,
        fallbackRate = 0.92f
    );

    companion object {
        fun fromRaw(raw: String): VoiceOption =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: KORE
    }
}

enum class AvatarAccessory(val label: String) {
    NONE("None"),
    EXPLORER_HAT("Explorer"),
    FLOWER_CROWN("Flowers"),
    GLASSES("Glasses"),
    WIZARD_STAR("Star Hat"),
    HEADPHONES("Headphones");

    companion object {
        fun fromRaw(raw: String): AvatarAccessory =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class AvatarFrame(val label: String) {
    CLASSIC("Classic"),
    RAINBOW("Rainbow"),
    GOLD_STARS("Gold Stars"),
    MINT_LEAF("Mint Leaf");

    companion object {
        fun fromRaw(raw: String): AvatarFrame =
            entries.firstOrNull { it.name == raw } ?: CLASSIC
    }
}

enum class PetSpecies(val label: String, val defaultName: String, val tagline: String) {
    DRAGON("Sprout Dragon", "Mochi", "Loves adventure tales & stars!"),
    BUNNY("Cloud Bunny", "Pippin", "Grows tall with cozy reading!"),
    PUP("Star Pup", "Sunny", "Cheers loudly for daily streaks!");

    companion object {
        fun fromRaw(raw: String): PetSpecies =
            entries.firstOrNull { it.name == raw } ?: DRAGON
    }
}

enum class AppThemeId(val label: String, val subtitle: String) {
    MEADOW("Meadow Mint", "Fresh forest & sunny honey"),
    BERRY("Berry Picnic", "Playful pink & tangerine"),
    LAGOON("Starry Lagoon", "Bright aqua & lemon star"),
    MANGO("Mango Sunset", "Warm peach & grape magic");

    companion object {
        fun fromRaw(raw: String): AppThemeId =
            entries.firstOrNull { it.name == raw } ?: MEADOW
    }
}

enum class LessonType(val label: String) {
    STORY("Story"),
    CHAT("Animal Chat"),
    READING_GOAL("Daily Reading");

    companion object {
        fun fromRaw(raw: String): LessonType =
            entries.firstOrNull { it.name == raw } ?: STORY
    }
}

enum class VisualScene(val label: String) {
    FOREST("Enchanted Woods"),
    SPACE("Starry Space"),
    OCEAN("Coral Lagoon"),
    RAINBOW("Rainbow Sky"),
    GARDEN("Counting Garden"),
    FRIENDS("Treehouse Friends");

    companion object {
        fun fromRaw(raw: String): VisualScene =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FOREST
    }
}

enum class AnimalGuide(
    val id: String,
    val displayName: String,
    val specialty: String,
    val avatar: AvatarAnimal,
    val defaultScene: VisualScene,
    val greeting: String,
    val starterQuestions: List<String>,
    val storyTopics: List<String>,
    val personality: String
) {
    BARNABY(
        id = "barnaby",
        displayName = "Barnaby Bear",
        specialty = "Nature & Kindness",
        avatar = AvatarAnimal.BEAR,
        defaultScene = VisualScene.FOREST,
        greeting = "Hi friend! I'm Barnaby Bear. Let's explore forests, seasons, and kind hearts together!",
        starterQuestions = listOf(
            "How do trees drink water?",
            "Why do butterflies have colors?",
            "How can I be a good friend?"
        ),
        storyTopics = listOf("The Sharing Picnic", "Secret of the Acorn Tree", "Rainy Day Rescue"),
        personality = "warm, gentle, encouraging brown bear cub who loves nature, trees, gentle animals, and sharing kindness"
    ),
    PIP(
        id = "pip",
        displayName = "Pip the Owl",
        specialty = "Space & Science",
        avatar = AvatarAnimal.OWL,
        defaultScene = VisualScene.SPACE,
        greeting = "Hoo-ray! I'm Pip! Ask me about twinkling stars, rainbows, dinosaurs, or counting puzzles!",
        starterQuestions = listOf(
            "Why do stars twinkle?",
            "How is a rainbow made?",
            "Tell me a fun number puzzle!"
        ),
        storyTopics = listOf("Journey to Moonbase", "The Rainbow Bridge Lab", "Comet Countdown"),
        personality = "curious, cheerful little blue owl wearing round glasses who explains science, space, weather, and math with playful kid-friendly visuals"
    ),
    SUNNY(
        id = "sunny",
        displayName = "Sunny Fox",
        specialty = "Words & Stories",
        avatar = AvatarAnimal.FOX,
        defaultScene = VisualScene.RAINBOW,
        greeting = "Hey explorer! I'm Sunny Fox. Ready to invent silly rhymes, bold words, and magical quests?",
        starterQuestions = listOf(
            "Give me a silly rhyming poem!",
            "Teach me a new big word!",
            "Let's make up a mystery clue!"
        ),
        storyTopics = listOf("The Missing Golden Bookmark", "Island of Singing Frogs", "Cloud Castle Express"),
        personality = "imaginative, energetic orange fox who loves storytelling, rhyming, vocabulary words, and joyful creative adventures"
    )
}

enum class BadgeId(
    val id: String,
    val title: String,
    val description: String,
    val unlockHint: String
) {
    FIRST_STORY("FIRST_STORY", "Story Starter", "Finish your first lesson!", "Complete 1 story or reading goal"),
    CURIOUS_CHATTER("CURIOUS_CHATTER", "Curious Chatter", "Chat with an animal guide!", "Send 3 chat messages"),
    STREAK_3("STREAK_3", "3-Day Spark", "Read 3 days in a row!", "Keep a 3-day streak"),
    STREAK_7("STREAK_7", "Super Reader", "7-day reading streak!", "Keep a 7-day streak"),
    STAR_COLLECTOR("STAR_COLLECTOR", "Star Collector", "Earn 100 bright stars!", "Collect 100 stars"),
    PET_FRIEND("PET_FRIEND", "Pet Bestie", "Grow your virtual pet!", "Reach Pet Stage 2 (60 XP)"),
    THEME_ARTIST("THEME_ARTIST", "Palette Painter", "Try a new playful theme!", "Switch themes in the panel"),
    CLUB_CHEER("CLUB_CHEER", "Club Cheerleader", "Cheer a friend's win!", "Send 1 cheer or clubhouse post");
}

data class PetStageInfo(
    val stage: Int,
    val label: String,
    val minXp: Int,
    val nextXp: Int,
    val progress: Float
)

fun petStageForXp(xp: Int): PetStageInfo = when {
    xp < 60 -> PetStageInfo(1, "Cozy Egg", 0, 60, (xp / 60f).coerceIn(0f, 1f))
    xp < 150 -> PetStageInfo(2, "Tiny Hatchling", 60, 150, ((xp - 60) / 90f).coerceIn(0f, 1f))
    xp < 280 -> PetStageInfo(3, "Sprout Buddy", 150, 280, ((xp - 150) / 130f).coerceIn(0f, 1f))
    xp < 450 -> PetStageInfo(4, "Brave Explorer", 280, 450, ((xp - 280) / 170f).coerceIn(0f, 1f))
    else -> PetStageInfo(5, "Wonder Star", 450, 450, 1f)
}

fun readingLevelLabelForAge(age: Int): String = when {
    age <= 0 -> "All Ages"
    age <= 4 -> "Picture Tales"
    age <= 6 -> "Early Explorer"
    age <= 8 -> "Story Adventurer"
    else -> "Chapter Champion"
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nickname: String = "Little Reader",
    val childAge: Long = 0L,
    val onboardingDone: Boolean = false,
    val avatarAnimal: String = AvatarAnimal.FOX.name,
    val avatarBg: String = "SUNSHINE",
    val avatarAccessory: String = AvatarAccessory.EXPLORER_HAT.name,
    val avatarFrame: String = AvatarFrame.CLASSIC.name,
    val petSpecies: String = PetSpecies.DRAGON.name,
    val petName: String = "Mochi",
    val petXp: Long = 0L,
    val petHappiness: Long = 80L,
    val stars: Long = 20L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val lastReadDate: String = "",
    val dailyMinutesGoal: Long = 10L,
    val todayMinutes: Long = 0L,
    val totalMinutes: Long = 0L,
    val lessonsCompleted: Long = 0L,
    val chatTurnsCount: Long = 0L,
    val cheersGiven: Long = 0L,
    val themeChanges: Long = 0L,
    val earnedBadges: List<String> = emptyList(),
    val themeId: String = AppThemeId.MEADOW.name,
    val darkMode: Boolean = false,
    val autoVoice: Boolean = false,
    val voiceId: String = VoiceOption.KORE.name,
    val clubhousePosting: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun theme(): AppThemeId = AppThemeId.fromRaw(themeId)
    fun animal(): AvatarAnimal = AvatarAnimal.fromRaw(avatarAnimal)
    fun accessory(): AvatarAccessory = AvatarAccessory.fromRaw(avatarAccessory)
    fun frame(): AvatarFrame = AvatarFrame.fromRaw(avatarFrame)
    fun pet(): PetSpecies = PetSpecies.fromRaw(petSpecies)
    fun voice(): VoiceOption = VoiceOption.fromRaw(voiceId)
    fun effectiveTodayMinutes(today: String = todayDateKey()): Int =
        if (lastReadDate == today) todayMinutes.toInt() else 0
}

@Keep
@IgnoreExtraProperties
data class LessonRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonType: String = LessonType.STORY.name,
    val guideName: String = "",
    val topic: String = "",
    val minutes: Long = 5L,
    val starsEarned: Long = 10L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClubhouseMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "Reader",
    val senderAnimal: String = AvatarAnimal.FOX.name,
    val senderBg: String = "SUNSHINE",
    val badgeLabel: String = "",
    val messageType: String = "ACHIEVEMENT",
    val text: String = "",
    val room: String = "achievements",
    val moderationStatus: String = "APPROVED",
    val cheersCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class StoryScene(
    val title: String,
    val chapter: Int,
    val text: String,
    val voicePrompt: String,
    val visualScene: VisualScene,
    val funWord: String,
    val funWordMeaning: String,
    val choices: List<String>,
    val isEnding: Boolean
)

data class ChatMessage(
    val id: String,
    val isFromGuide: Boolean,
    val text: String,
    val visualScene: VisualScene,
    val keyFact: String = ""
)

data class ModerationResult(
    val approved: Boolean,
    val friendlyMessage: String
)

fun todayDateKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun yesterdayDateKey(): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -1)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

fun lastSevenDayKeys(): List<Pair<String, String>> {
    val fmtKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val fmtLabel = SimpleDateFormat("EEE", Locale.US)
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -6)
    return (0..6).map {
        val date = cal.time
        val pair = fmtKey.format(date) to fmtLabel.format(date)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        pair
    }
}

fun computeNextBadges(
    existing: List<String>,
    lessonsCompleted: Long,
    chatTurnsCount: Long,
    currentStreak: Long,
    stars: Long,
    petXp: Long,
    themeChanges: Long,
    cheersGiven: Long
): List<String> {
    val set = existing.toMutableSet()
    if (lessonsCompleted >= 1L) set.add(BadgeId.FIRST_STORY.id)
    if (chatTurnsCount >= 3L) set.add(BadgeId.CURIOUS_CHATTER.id)
    if (currentStreak >= 3L) set.add(BadgeId.STREAK_3.id)
    if (currentStreak >= 7L) set.add(BadgeId.STREAK_7.id)
    if (stars >= 100L) set.add(BadgeId.STAR_COLLECTOR.id)
    if (petXp >= 60L) set.add(BadgeId.PET_FRIEND.id)
    if (themeChanges >= 1L) set.add(BadgeId.THEME_ARTIST.id)
    if (cheersGiven >= 1L) set.add(BadgeId.CLUB_CHEER.id)
    return set.toList().take(20)
}

val QUICK_CLUBHOUSE_CHEERS = listOf(
    "I finished a fun story today!" to "ACHIEVEMENT",
    "I kept my reading streak going!" to "ACHIEVEMENT",
    "My virtual pet grew bigger!" to "ACHIEVEMENT",
    "Great job everyone! Keep reading!" to "CHEER",
    "Sending bright stars to all readers!" to "CHEER"
)

private val BLOCKED_TERMS = listOf(
    "stupid", "idiot", "hate", "dumb", "shut up", "loser", "ugly", "kill", "die", "mean",
    "phone", "address", "password", "school name", "@"
)

fun localKidSafetyCheck(text: String): ModerationResult? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
        return ModerationResult(false, "Write a happy message to share with the club!")
    }
    val lower = trimmed.lowercase(Locale.US)
    if (BLOCKED_TERMS.any { it in lower }) {
        return ModerationResult(
            false,
            "Pip the Owl gently paused this post. Let's keep our clubhouse kind and never share private info!"
        )
    }
    val digits = lower.count { it.isDigit() }
    if (digits >= 7) {
        return ModerationResult(
            false,
            "Remember never to share phone numbers or private numbers in the clubhouse!"
        )
    }
    return null
}
