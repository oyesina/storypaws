package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiLearningService
import com.example.data.AppThemeId
import com.example.data.StoryPawsRepository
import com.example.data.UserProfile
import com.example.data.VoicePromptManager
import com.example.data.attemptAutoSignIn
import com.example.data.configureAppCheck
import com.example.data.signOutUser
import com.example.ui.DataState
import com.example.ui.StoryPawsViewModel
import com.example.ui.components.AuthScreen
import com.example.ui.components.BadgeCelebrationDialog
import com.example.ui.components.ErrorBanner
import com.example.ui.components.ThemeControlSheet
import com.example.ui.components.TopResourceBar
import com.example.ui.screens.ChildSetupScreen
import com.example.ui.screens.ClubhouseScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnMode
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PetAvatarScreen
import com.example.ui.theme.StoryPawsTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    LEARN("Learn", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    PET("Pet", Icons.Rounded.Pets, Icons.Outlined.Pets),
    CLUB("Club", Icons.Rounded.Forum, Icons.Outlined.Forum)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI or ViewModels.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            StoryPawsRoot()
        }
    }
}

@Composable
private fun StoryPawsRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            // Let the initial frame finish its SurfaceSyncGroup transaction before binding Play Services.
            kotlinx.coroutines.delay(350L)
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    if (currentUser == null) {
        StoryPawsTheme(themeId = AppThemeId.MEADOW, darkMode = false) {
            Surface(modifier = Modifier.fillMaxSize()) {
                AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
            }
        }
    } else {
        val user = currentUser!!
        key(user.uid) {
            val viewModel: StoryPawsViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        StoryPawsViewModel(
                            userId = user.uid,
                            defaultDisplayName = user.displayName,
                            repository = StoryPawsRepository(context.applicationContext),
                            aiService = AiLearningService(),
                            voiceManager = VoicePromptManager(context.applicationContext)
                        )
                    }
                }
            )
            StoryPawsApp(
                viewModel = viewModel,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun StoryPawsApp(
    viewModel: StoryPawsViewModel,
    onSignOut: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val clubhouseState by viewModel.clubhouseState.collectAsStateWithLifecycle()
    val selectedGuide by viewModel.selectedGuide.collectAsStateWithLifecycle()
    val storyState by viewModel.storyState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatBusy by viewModel.isChatBusy.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isGeneratingVoice by viewModel.isGeneratingVoice.collectAsStateWithLifecycle()
    val activeVoiceId by viewModel.activeVoiceId.collectAsStateWithLifecycle()
    val voiceStatusNotice by viewModel.voiceStatusNotice.collectAsStateWithLifecycle()
    val isModerating by viewModel.isModerating.collectAsStateWithLifecycle()
    val moderationFeedback by viewModel.moderationFeedback.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val newlyUnlockedBadge by viewModel.newlyUnlockedBadge.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: UserProfile()
    val lessons = (lessonsState as? DataState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var learnMode by remember { mutableStateOf(LearnMode.STORIES) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showParentDashboard by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        bannerMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    val profileStateVal = profileState
    val needsOnboarding = profileStateVal is DataState.Success &&
        profileStateVal.data != null &&
        !profileStateVal.data.onboardingDone

    StoryPawsTheme(themeId = profile.theme(), darkMode = profile.darkMode) {
        if (needsOnboarding) {
            ChildSetupScreen(
                profile = profile,
                onCompleteSetup = { name, age, animal ->
                    viewModel.completeOnboarding(name, age, animal)
                }
            )
        } else if (showParentDashboard) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                ParentDashboardScreen(
                    profile = profile,
                    lessons = lessons,
                    activeVoiceId = activeVoiceId,
                    isGeneratingVoice = isGeneratingVoice,
                    isSpeaking = isSpeaking,
                    voiceNotice = voiceStatusNotice,
                    onBack = { showParentDashboard = false },
                    onSaveSettings = viewModel::updateParentSettings,
                    onSelectVoice = { voice -> viewModel.selectVoice(voice, preview = true) },
                    onPreviewVoice = viewModel::previewVoice,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onSignOut = onSignOut
                )
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopResourceBar(
                        profile = profile,
                        onOpenThemes = { showThemeSheet = true },
                        onOpenParent = { showParentDashboard = true }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (val pState = profileState) {
                        DataState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        is DataState.Error -> Box(Modifier.padding(16.dp)) {
                            ErrorBanner(message = pState.message, onDismiss = {})
                        }
                        is DataState.Success -> {
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    profile = profile,
                                    lessons = lessons,
                                    isSpeaking = isSpeaking,
                                    onSpeakPrompt = viewModel::speak,
                                    onStopSpeaking = viewModel::stopSpeaking,
                                    onLogReadingMinutes = viewModel::logDailyReadingMinutes,
                                    onStartStoryWithGuide = { guide ->
                                        viewModel.selectGuide(guide)
                                        learnMode = LearnMode.STORIES
                                        currentTab = AppTab.LEARN
                                    },
                                    onStartChatWithGuide = { guide ->
                                        viewModel.selectGuide(guide)
                                        learnMode = LearnMode.CHAT
                                        currentTab = AppTab.LEARN
                                    },
                                    onOpenPetTab = { currentTab = AppTab.PET }
                                )
                                AppTab.LEARN -> LearnScreen(
                                    mode = learnMode,
                                    selectedGuide = selectedGuide,
                                    storyState = storyState,
                                    chatMessages = chatMessages,
                                    isChatBusy = isChatBusy,
                                    isSpeaking = isSpeaking,
                                    isGeneratingVoice = isGeneratingVoice,
                                    currentVoice = profile.voice(),
                                    onModeChange = { learnMode = it },
                                    onSelectGuide = viewModel::selectGuide,
                                    onStartStory = viewModel::startStory,
                                    onChooseStoryOption = viewModel::chooseStoryOption,
                                    onResetStory = viewModel::resetStoryPicker,
                                    onSendChat = viewModel::sendChat,
                                    onSpeak = viewModel::speak,
                                    onStopSpeaking = viewModel::stopSpeaking,
                                    onOpenVoicePicker = { showThemeSheet = true }
                                )
                                AppTab.PET -> PetAvatarScreen(
                                    profile = profile,
                                    onFeedPet = viewModel::feedPet,
                                    onPetBuddy = viewModel::petBuddy,
                                    onChangePet = viewModel::updatePetChoice,
                                    onSaveAvatar = viewModel::saveAvatar
                                )
                                AppTab.CLUB -> ClubhouseScreen(
                                    profile = profile,
                                    messagesState = clubhouseState,
                                    isModerating = isModerating,
                                    moderationFeedback = moderationFeedback,
                                    onClearModeration = viewModel::clearModerationFeedback,
                                    onPostMessage = viewModel::postClubhouseMessage,
                                    onCheerMessage = viewModel::cheerMessage,
                                    onDeleteOwnMessage = viewModel::deleteMessage
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showThemeSheet) {
            ThemeControlSheet(
                currentTheme = profile.theme(),
                darkMode = profile.darkMode,
                currentVoice = profile.voice(),
                activeVoiceId = activeVoiceId,
                isGeneratingVoice = isGeneratingVoice,
                isSpeaking = isSpeaking,
                voiceNotice = voiceStatusNotice,
                onSelectTheme = { next -> viewModel.updateTheme(next, profile.darkMode) },
                onToggleDarkMode = { dark -> viewModel.updateTheme(profile.theme(), dark) },
                onSelectVoice = { voice -> viewModel.selectVoice(voice, preview = true) },
                onPreviewVoice = viewModel::previewVoice,
                onStopSpeaking = viewModel::stopSpeaking,
                onDismiss = {
                    viewModel.clearVoiceStatusNotice()
                    showThemeSheet = false
                }
            )
        }

        newlyUnlockedBadge?.let { badge ->
            BadgeCelebrationDialog(badge = badge, onDismiss = viewModel::dismissBadgeDialog)
        }
    }
}
