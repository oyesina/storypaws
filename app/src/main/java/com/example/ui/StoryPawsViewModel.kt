package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiLearningService
import com.example.data.AnimalGuide
import com.example.data.AppThemeId
import com.example.data.AvatarAccessory
import com.example.data.AvatarAnimal
import com.example.data.AvatarFrame
import com.example.data.BadgeId
import com.example.data.ChatMessage
import com.example.data.ClubhouseMessage
import com.example.data.LessonRecord
import com.example.data.LessonType
import com.example.data.ModerationResult
import com.example.data.PetSpecies
import com.example.data.StoryPawsRepository
import com.example.data.StoryScene
import com.example.data.UserProfile
import com.example.data.VoiceOption
import com.example.data.VoicePromptManager
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StoryPawsVM"

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface StoryUiState {
    data object Picking : StoryUiState
    data object Loading : StoryUiState
    data class Active(val scene: StoryScene, val guide: AnimalGuide, val topic: String) : StoryUiState
    data class Error(val message: String) : StoryUiState
}

class StoryPawsViewModel(
    private val userId: String,
    private val defaultDisplayName: String?,
    private val repository: StoryPawsRepository,
    private val aiService: AiLearningService,
    private val voiceManager: VoicePromptManager
) : ViewModel() {

    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking
    val isGeneratingVoice: StateFlow<Boolean> = voiceManager.isGeneratingVoice
    val activeVoiceId: StateFlow<String?> = voiceManager.activeVoiceId
    val voiceStatusNotice: StateFlow<String?> = voiceManager.voiceStatusNotice

    val profileState: StateFlow<DataState<UserProfile?>> = repository.observeProfile(userId)
        .map<UserProfile?, DataState<UserProfile?>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).message ?: "Could not load your profile."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val lessonsState: StateFlow<DataState<List<LessonRecord>>> = repository.observeLessons(userId)
        .map<List<LessonRecord>, DataState<List<LessonRecord>>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).message ?: "Could not load lessons."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val clubhouseState: StateFlow<DataState<List<ClubhouseMessage>>> = repository.observeClubhouseMessages(userId)
        .map<List<ClubhouseMessage>, DataState<List<ClubhouseMessage>>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).message ?: "Could not load clubhouse posts."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    private val _selectedGuide = MutableStateFlow(AnimalGuide.BARNABY)
    val selectedGuide: StateFlow<AnimalGuide> = _selectedGuide.asStateFlow()

    private val _storyState = MutableStateFlow<StoryUiState>(StoryUiState.Picking)
    val storyState: StateFlow<StoryUiState> = _storyState.asStateFlow()
    private var storySummarySoFar: String = ""

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome_${AnimalGuide.BARNABY.id}",
                isFromGuide = true,
                text = AnimalGuide.BARNABY.greeting,
                visualScene = AnimalGuide.BARNABY.defaultScene,
                keyFact = "Ask anything to earn stars & grow your pet!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    private val aiHistory = mutableListOf<Content>()

    private val _isChatBusy = MutableStateFlow(false)
    val isChatBusy: StateFlow<Boolean> = _isChatBusy.asStateFlow()

    private val _isModerating = MutableStateFlow(false)
    val isModerating: StateFlow<Boolean> = _isModerating.asStateFlow()

    private val _moderationFeedback = MutableStateFlow<ModerationResult?>(null)
    val moderationFeedback: StateFlow<ModerationResult?> = _moderationFeedback.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _newlyUnlockedBadge = MutableStateFlow<BadgeId?>(null)
    val newlyUnlockedBadge: StateFlow<BadgeId?> = _newlyUnlockedBadge.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(userId, defaultDisplayName)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Couldn't finish setting up profile." }
        }
    }

    private fun currentProfile(): UserProfile? =
        (profileState.value as? DataState.Success)?.data

    private fun notifyUnlocked(ids: List<String>) {
        val first = ids.firstOrNull() ?: return
        BadgeId.entries.firstOrNull { it.id == first }?.let { _newlyUnlockedBadge.value = it }
    }

    fun dismissBadgeDialog() {
        _newlyUnlockedBadge.value = null
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun clearModerationFeedback() {
        _moderationFeedback.value = null
    }

    fun clearVoiceStatusNotice() {
        voiceManager.clearVoiceStatusNotice()
    }

    fun speak(text: String) {
        val voice = currentProfile()?.voice() ?: VoiceOption.KORE
        voiceManager.speak(text, voice)
    }

    fun previewVoice(voice: VoiceOption) {
        voiceManager.speak(voice.sampleLine, voice)
    }

    fun selectVoice(voice: VoiceOption, preview: Boolean = true) {
        viewModelScope.launch {
            repository.updateVoice(voice)
                .onSuccess {
                    if (preview) {
                        voiceManager.speak(voice.sampleLine, voice)
                    } else {
                        _bannerMessage.value = "Reader voice set to ${voice.label}!"
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun stopSpeaking() {
        voiceManager.stop()
    }

    fun selectGuide(guide: AnimalGuide) {
        if (_selectedGuide.value == guide) return
        _selectedGuide.value = guide
        aiHistory.clear()
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome_${guide.id}_${System.currentTimeMillis()}",
                isFromGuide = true,
                text = guide.greeting,
                visualScene = guide.defaultScene,
                keyFact = guide.specialty
            )
        )
        _storyState.value = StoryUiState.Picking
    }

    fun startStory(guide: AnimalGuide, topic: String) {
        _selectedGuide.value = guide
        storySummarySoFar = ""
        viewModelScope.launch {
            _storyState.value = StoryUiState.Loading
            try {
                val p = currentProfile()
                val scene = aiService.generateStoryChapter(
                    guide = guide,
                    topic = topic,
                    chapter = 1,
                    previousSummary = "",
                    chosenOption = null,
                    childAge = p?.childAge?.toInt() ?: 0,
                    childName = p?.nickname.orEmpty()
                )
                storySummarySoFar = scene.text
                _storyState.value = StoryUiState.Active(scene, guide, topic)
                if (currentProfile()?.autoVoice == true) {
                    val voice = currentProfile()?.voice() ?: VoiceOption.KORE
                    voiceManager.speak("${scene.title}. ${scene.text} ${scene.voicePrompt}", voice)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Story generation timed out", e)
                _storyState.value = StoryUiState.Error("Our storybook took too long to open. Please try again!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Story generation failed", e)
                _storyState.value = StoryUiState.Error(e.localizedMessage ?: "Couldn't open this story right now.")
            }
        }
    }

    fun chooseStoryOption(option: String) {
        val active = _storyState.value as? StoryUiState.Active ?: return
        val nextChapter = (active.scene.chapter + 1).coerceAtMost(3)
        viewModelScope.launch {
            _storyState.value = StoryUiState.Loading
            try {
                val p = currentProfile()
                val scene = aiService.generateStoryChapter(
                    guide = active.guide,
                    topic = active.topic,
                    chapter = nextChapter,
                    previousSummary = storySummarySoFar,
                    chosenOption = option,
                    childAge = p?.childAge?.toInt() ?: 0,
                    childName = p?.nickname.orEmpty()
                )
                storySummarySoFar = "$storySummarySoFar ${scene.text}".takeLast(500)
                _storyState.value = StoryUiState.Active(scene, active.guide, active.topic)
                if (currentProfile()?.autoVoice == true) {
                    val voice = currentProfile()?.voice() ?: VoiceOption.KORE
                    voiceManager.speak(
                        "${scene.text} ${if (scene.isEnding) "Hooray, you finished the story!" else scene.voicePrompt}",
                        voice
                    )
                }
                if (scene.isEnding) {
                    currentProfile()?.let { profile ->
                        repository.completeLesson(
                            profile = profile,
                            lessonType = LessonType.STORY,
                            guideName = active.guide.displayName,
                            topic = active.topic,
                            minutes = 5,
                            starsEarned = 20
                        ).onSuccess { notifyUnlocked(it) }
                            .onFailure { _bannerMessage.value = it.localizedMessage }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Story continuation timed out", e)
                _storyState.value = StoryUiState.Error("The next page took too long. Let's try again!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Story continuation failed", e)
                _storyState.value = StoryUiState.Error(e.localizedMessage ?: "Couldn't turn the page right now.")
            }
        }
    }

    fun resetStoryPicker() {
        voiceManager.stop()
        _storyState.value = StoryUiState.Picking
    }

    fun sendChat(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || _isChatBusy.value) return
        val guide = _selectedGuide.value
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isFromGuide = false,
            text = clean,
            visualScene = guide.defaultScene
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatBusy.value = true

        viewModelScope.launch {
            try {
                val p = currentProfile()
                val reply = aiService.sendGuideChat(
                    guide = guide,
                    history = aiHistory.toList(),
                    userQuestion = clean,
                    childAge = p?.childAge?.toInt() ?: 0,
                    childName = p?.nickname.orEmpty()
                )
                aiHistory.add(content("user") { text(clean) })
                aiHistory.add(content("model") { text(reply.text) })
                _chatMessages.value = _chatMessages.value + reply
                if (currentProfile()?.autoVoice == true) {
                    val voice = currentProfile()?.voice() ?: VoiceOption.KORE
                    voiceManager.speak(reply.text, voice)
                }
                currentProfile()?.let { profile ->
                    repository.recordChatTurn(profile)
                        .onSuccess { notifyUnlocked(it) }
                    if ((profile.chatTurnsCount + 1L) % 3L == 0L) {
                        repository.completeLesson(
                            profile = profile,
                            lessonType = LessonType.CHAT,
                            guideName = guide.displayName,
                            topic = clean.take(40),
                            minutes = 3,
                            starsEarned = 10
                        ).onSuccess { notifyUnlocked(it) }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _bannerMessage.value = "${guide.displayName} is taking a quick nap. Please try asking again!"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _bannerMessage.value = e.localizedMessage ?: "Couldn't reach ${guide.displayName}."
            } finally {
                _isChatBusy.value = false
            }
        }
    }

    fun logDailyReadingMinutes(minutes: Int) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.completeLesson(
                profile = profile,
                lessonType = LessonType.READING_GOAL,
                guideName = "Daily Reading",
                topic = "Reading Challenge (+${minutes} min)",
                minutes = minutes,
                starsEarned = minutes * 3
            ).onSuccess {
                notifyUnlocked(it)
                _bannerMessage.value = "Awesome reading! +${minutes * 3} stars added!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Could not log reading time."
            }
        }
    }

    fun updateTheme(themeId: AppThemeId, darkMode: Boolean) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.updateTheme(profile, themeId, darkMode)
                .onSuccess { notifyUnlocked(it) }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun completeOnboarding(nickname: String, childAge: Int, animal: AvatarAnimal) {
        viewModelScope.launch {
            repository.completeOnboarding(nickname, childAge, animal)
                .onSuccess {
                    _bannerMessage.value = "Welcome to StoryPaws, ${nickname.ifBlank { "Explorer" }}!"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun saveAvatar(
        nickname: String,
        childAge: Int,
        animal: AvatarAnimal,
        bg: String,
        accessory: AvatarAccessory,
        frame: AvatarFrame
    ) {
        viewModelScope.launch {
            repository.updateAvatar(nickname, childAge, animal, bg, accessory, frame)
                .onSuccess { _bannerMessage.value = "Profile saved!" }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun updatePetChoice(species: PetSpecies, name: String) {
        viewModelScope.launch {
            repository.updatePetChoice(species, name)
                .onSuccess { _bannerMessage.value = "Say hi to ${name.ifBlank { species.defaultName }}!" }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun feedPet() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.interactWithPet(profile, xpGain = 25L, happinessGain = 15L, starCost = 10L)
                .onSuccess {
                    notifyUnlocked(it)
                    _bannerMessage.value = "${profile.petName} loved the berry snack! +25 XP"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun petBuddy() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.interactWithPet(profile, xpGain = 8L, happinessGain = 10L, starCost = 0L)
                .onSuccess { notifyUnlocked(it) }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun postClubhouseMessage(text: String, messageType: String, skipAiModeration: Boolean = false) {
        val profile = currentProfile() ?: return
        if (!profile.clubhousePosting) {
            _moderationFeedback.value = ModerationResult(false, "A parent turned off posting right now. You can still cheer friends!")
            return
        }
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _isModerating.value = true
            try {
                val mod = if (skipAiModeration) {
                    ModerationResult(true, "Approved sticker!")
                } else {
                    aiService.moderateClubhousePost(clean)
                }
                if (!mod.approved) {
                    _moderationFeedback.value = mod
                } else {
                    repository.postClubhouseMessage(profile, clean, messageType)
                        .onSuccess {
                            notifyUnlocked(it)
                            _moderationFeedback.value = ModerationResult(true, "Shared safely in the Clubhouse!")
                        }
                        .onFailure {
                            _moderationFeedback.value = ModerationResult(false, it.localizedMessage ?: "Couldn't post right now.")
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Moderation error", e)
                _moderationFeedback.value = ModerationResult(false, e.localizedMessage ?: "Safety checker is resting. Try a quick cheer sticker!")
            } finally {
                _isModerating.value = false
            }
        }
    }

    fun cheerMessage(messageId: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.cheerClubhouseMessage(profile, messageId)
                .onSuccess { notifyUnlocked(it) }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteClubhouseMessage(messageId)
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    fun updateParentSettings(dailyGoal: Int, autoVoice: Boolean, clubhousePosting: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    "dailyMinutesGoal" to dailyGoal.coerceIn(5, 60).toLong(),
                    "autoVoice" to autoVoice,
                    "clubhousePosting" to clubhousePosting
                )
            ).onSuccess { _bannerMessage.value = "Parent settings updated!" }
                .onFailure { _bannerMessage.value = it.localizedMessage }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
