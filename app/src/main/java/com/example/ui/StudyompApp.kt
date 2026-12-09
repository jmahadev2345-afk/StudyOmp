package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.ai.StudyompAiService
import com.example.data.DifficultyLevel
import com.example.data.PracticeMode
import com.example.data.QuestionType
import com.example.data.StudyLanguage
import com.example.data.StudyompRepository
import com.example.data.UiState
import com.example.ui.components.AddMaterialDialog
import com.example.ui.components.CustomizeDashboardDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.ProfileSettingsDialog
import com.example.ui.components.StudyompTopBar
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.GlobalSmartSearchScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MathEngineScreen
import com.example.ui.screens.PracticeZoneScreen
import com.example.ui.screens.SubjectLibraryScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    LIBRARY("Library", Icons.AutoMirrored.Filled.MenuBook),
    PRACTICE("Practice", Icons.Default.Quiz),
    MATH("Math", Icons.Default.Calculate),
    AI_TUTOR("AI Tutor", Icons.Default.AutoAwesome)
}

@Composable
fun StudyompRoot(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(850)
        showSplash = false
    }

    if (showSplash) {
        StudyompSplashScreen()
        return
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            StudyompAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "Scholar",
                userEmail = user.email,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode
            )
        }
    }
}

@Composable
private fun StudyompAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val viewModel: StudyompViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                StudyompViewModel(
                    repository = StudyompRepository(db),
                    aiService = StudyompAiService(),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val materialsState by viewModel.customMaterialsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.practiceReportsState.collectAsStateWithLifecycle()
    val historyState by viewModel.searchHistoryState.collectAsStateWithLifecycle()
    val aiNotesState by viewModel.aiNotesState.collectAsStateWithLifecycle()

    val practiceSession by viewModel.practiceState.collectAsStateWithLifecycle()
    val tutorTurns by viewModel.aiTutorTurns.collectAsStateWithLifecycle()
    val tutorStream by viewModel.aiStreamingState.collectAsStateWithLifecycle()
    val mathAiState by viewModel.mathAiExplanation.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val materials = (materialsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()
    val aiNotes = (aiNotesState as? UiState.Success)?.data.orEmpty()

    val selectedClass = profile?.selectedClass ?: 10
    val selectedBoard = profile?.selectedBoard ?: "NCERT"
    val preferredLanguage = StudyLanguage.entries.firstOrNull { it.code == profile?.preferredLanguage }
        ?: StudyLanguage.BILINGUAL

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var addMaterialSubject by remember { mutableStateOf<String?>(null) }
    var selectedLibrarySubjectId by remember { mutableStateOf<String?>(null) }
    var practiceInitialSubject by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val isCompactWidth = LocalConfiguration.current.screenWidthDp < 600

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!showGlobalSearch) {
                StudyompTopBar(
                    isDarkMode = isDarkMode,
                    notificationCount = if ((profile?.questionsSolvedToday ?: 0) < (profile?.dailyGoalQuestions ?: 20)) 1 else 0,
                    onToggleTheme = {
                        val next = !isDarkMode
                        onToggleDarkMode(next)
                        viewModel.updateThemePreferenceInProfile(next)
                    },
                    onOpenSearch = { showGlobalSearch = true },
                    onOpenNotifications = { showNotificationsDialog = true },
                    onOpenProfile = { showProfileDialog = true }
                )
            }
        },
        bottomBar = {
            if (!showGlobalSearch && isCompactWidth) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!showGlobalSearch && !isCompactWidth) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                if (showGlobalSearch) {
                    GlobalSmartSearchScreen(
                        customMaterials = materials,
                        reports = reports,
                        aiNotes = aiNotes,
                        searchHistory = history,
                        onSearch = viewModel::searchEverywhere,
                        onRecordHistory = viewModel::recordSearch,
                        onDeleteHistory = viewModel::deleteSearchHistory,
                        onNavigateResult = { dest ->
                            showGlobalSearch = false
                            when (dest) {
                                is SearchDestination.OpenSubject -> {
                                    selectedLibrarySubjectId = dest.subjectId
                                    activeTab = MainTab.LIBRARY
                                }
                                is SearchDestination.OpenPractice -> {
                                    practiceInitialSubject = dest.subjectName
                                    activeTab = MainTab.PRACTICE
                                }
                                is SearchDestination.OpenAiNote -> {
                                    activeTab = MainTab.AI_TUTOR
                                }
                                is SearchDestination.AskAiQuery -> {
                                    activeTab = MainTab.AI_TUTOR
                                    viewModel.sendTutorMessage(dest.prompt, "General", preferredLanguage)
                                }
                            }
                        },
                        onClose = { showGlobalSearch = false }
                    )
                } else {
                    when (activeTab) {
                        MainTab.HOME -> HomeDashboardScreen(
                            profile = profile,
                            reports = reports,
                            onOpenSearch = { showGlobalSearch = true },
                            onCustomizeDashboard = { showCustomizeDialog = true },
                            onOpenProfile = { showProfileDialog = true },
                            onOpenSubject = { subjId ->
                                selectedLibrarySubjectId = subjId
                                activeTab = MainTab.LIBRARY
                            },
                            onOpenPractice = { subjName ->
                                practiceInitialSubject = subjName
                                activeTab = MainTab.PRACTICE
                            },
                            onOpenMathEngine = { activeTab = MainTab.MATH },
                            onOpenAiTutor = { activeTab = MainTab.AI_TUTOR },
                            onOpenSyllabusStudio = { addMaterialSubject = "Mathematics" },
                            onStartDailyPractice = {
                                viewModel.startLocalPractice(
                                    subjectName = "Mixed",
                                    chapterTitle = "Daily 5-Question Booster",
                                    mode = PracticeMode.DAILY,
                                    difficulty = DifficultyLevel.MEDIUM,
                                    questionType = QuestionType.MCQ,
                                    count = 5
                                )
                                activeTab = MainTab.PRACTICE
                            }
                        )

                        MainTab.LIBRARY -> SubjectLibraryScreen(
                            selectedClass = selectedClass,
                            selectedBoard = selectedBoard,
                            selectedSubjectId = selectedLibrarySubjectId,
                            customMaterials = materials,
                            onClassBoardChange = viewModel::updateClassAndBoard,
                            onSelectSubject = { subjId, chTitle ->
                                selectedLibrarySubjectId = subjId
                                if (subjId != null && chTitle != null) {
                                    viewModel.recordLastStudied(subjId, chTitle)
                                }
                            },
                            onOpenPracticeForSubject = { subjName, chTitle ->
                                practiceInitialSubject = subjName
                                viewModel.startLocalPractice(
                                    subjectName = subjName,
                                    chapterTitle = chTitle,
                                    mode = PracticeMode.CHAPTER_WISE,
                                    difficulty = DifficultyLevel.MEDIUM,
                                    questionType = QuestionType.MCQ,
                                    count = 5
                                )
                                activeTab = MainTab.PRACTICE
                            },
                            onOpenAddMaterial = { subjName -> addMaterialSubject = subjName },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onDeleteMaterial = viewModel::deleteCustomMaterial
                        )

                        MainTab.PRACTICE -> PracticeZoneScreen(
                            selectedClass = selectedClass,
                            selectedBoard = selectedBoard,
                            preferredLanguage = preferredLanguage,
                            initialSubjectName = practiceInitialSubject,
                            session = practiceSession,
                            recentReports = reports,
                            onStartOffline = viewModel::startLocalPractice,
                            onStartAi = viewModel::startAiPractice,
                            onSelectAnswer = viewModel::setAnswerForCurrent,
                            onCheckAnswer = viewModel::checkCurrentAnswer,
                            onRetryQuestion = viewModel::retryCurrentQuestion,
                            onNextOrFinish = viewModel::nextOrFinishPractice,
                            onPrevious = viewModel::previousQuestion,
                            onRetryWrong = viewModel::retryIncorrectQuestions,
                            onExitSession = viewModel::exitPracticeSession
                        )

                        MainTab.MATH -> MathEngineScreen(
                            preferredLanguage = preferredLanguage,
                            mathAiState = mathAiState,
                            onStartMathDrill = { topic, diff, cnt ->
                                viewModel.startMathEnginePractice(topic, diff, cnt)
                                activeTab = MainTab.PRACTICE
                            },
                            onExplainMathWithAi = viewModel::explainMathWithAi
                        )

                        MainTab.AI_TUTOR -> AiTutorScreen(
                            turns = tutorTurns,
                            streamingState = tutorStream,
                            savedNotes = aiNotes,
                            preferredLanguage = preferredLanguage,
                            onSendPrompt = viewModel::sendTutorMessage,
                            onSaveNote = viewModel::saveTutorTurnToNotes
                        )
                    }
                }
            }
        }
    }

    if (showCustomizeDialog) {
        CustomizeDashboardDialog(
            activeSections = profile?.dashboardSections ?: emptyList(),
            onDismiss = { showCustomizeDialog = false },
            onSave = { sections ->
                viewModel.updateDashboardSections(sections)
                showCustomizeDialog = false
            }
        )
    }

    if (showProfileDialog) {
        ProfileSettingsDialog(
            profile = profile,
            userEmail = userEmail,
            onDismiss = { showProfileDialog = false },
            onUpdateClassBoard = viewModel::updateClassAndBoard,
            onUpdateGoals = viewModel::updateStudyGoals,
            onSignOut = {
                showProfileDialog = false
                signOutUser(credentialManager, scope)
            }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            profile = profile,
            recentTestCount = reports.size,
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (addMaterialSubject != null) {
        AddMaterialDialog(
            defaultClass = selectedClass,
            defaultBoard = selectedBoard,
            defaultSubject = addMaterialSubject ?: "Mathematics",
            onDismiss = { addMaterialSubject = null },
            onAdd = viewModel::addCustomMaterial
        )
    }
}
