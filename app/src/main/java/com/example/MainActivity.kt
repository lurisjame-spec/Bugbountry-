package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.GeminiTutorService
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.AppDatabase
import com.example.data.remote.CloudSyncRepository
import com.example.security.AppPreferencesState
import com.example.security.SecureApiKeyStore
import com.example.security.configureAppCheck
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FlowchartViewerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InteractiveQuizScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.PracticeLabsScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsLibraryScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.BugBountyTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SyncBannerState
import com.example.ui.viewmodel.TutorViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_ROADMAP = "roadmap"
const val ROUTE_TOOLS = "tools"
const val ROUTE_TUTOR = "tutor"
const val ROUTE_NOTEBOOK = "notebook"
const val ROUTE_FLOWCHART = "flowchart"
const val ROUTE_LABS = "labs"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_LESSON_PATTERN = "lesson/{lessonId}"

private data class TopLevelTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val TOP_LEVEL_TABS = listOf(
    TopLevelTab(ROUTE_HOME, "Home", Icons.Filled.Home, "nav_home"),
    TopLevelTab(ROUTE_ROADMAP, "Roadmap", Icons.Filled.Map, "nav_roadmap"),
    TopLevelTab(ROUTE_TOOLS, "Tools", Icons.Filled.Build, "nav_tools"),
    TopLevelTab(ROUTE_TUTOR, "AI Tutor", Icons.Filled.Psychology, "nav_tutor"),
    TopLevelTab(ROUTE_NOTEBOOK, "Notebook", Icons.Filled.NoteAlt, "nav_notebook")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check before enableEdgeToEdge / setContent / ViewModels.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val appContext = applicationContext
            val keyStore = remember(appContext) { SecureApiKeyStore(appContext) }
            val prefs by keyStore.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = AppPreferencesState()
            )
            val currentUser by Firebase.auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            BugBountyTheme(darkTheme = prefs.darkMode) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = {})
                } else {
                    key(user.uid) {
                        AuthenticatedAppShell(
                            user = user,
                            keyStore = keyStore
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    user: FirebaseUser,
    keyStore: SecureApiKeyStore
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_${user.uid}",
        factory = viewModelFactory {
            initializer {
                val dbId = appContext.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                val localDb = AppDatabase.getInstance(appContext)
                val repo = CloudSyncRepository(db = firestore, localDb = localDb)
                MainViewModel(
                    syncRepository = repo,
                    keyStore = keyStore,
                    currentUserId = user.uid,
                    displayName = user.displayName ?: user.email ?: "Bug Hunter"
                )
            }
        }
    )

    val tutorViewModel: TutorViewModel = viewModel(
        key = "tutor_${user.uid}",
        factory = viewModelFactory {
            initializer {
                TutorViewModel(geminiTutorService = GeminiTutorService(keyStore))
            }
        }
    )

    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val bannerState by mainViewModel.bannerState.collectAsStateWithLifecycle()
    val messages by tutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorState by tutorViewModel.tutorState.collectAsStateWithLifecycle()
    val connectionStatus by tutorViewModel.connectionStatus.collectAsStateWithLifecycle()
    val isTestingConnection by tutorViewModel.isTestingConnection.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute in TOP_LEVEL_TABS.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    var pendingTutorPrompt by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(bannerState) {
        val msg = bannerState as? SyncBannerState.Message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg.text)
        mainViewModel.clearBanner()
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar {
                        TOP_LEVEL_TABS.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isTopLevel) Modifier.padding(innerPadding) else Modifier
                    )
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        TOP_LEVEL_TABS.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeDashboardScreen(
                            uiState = uiState,
                            displayName = user.displayName ?: user.email ?: "Hunter",
                            onToggleDarkMode = mainViewModel::setDarkMode,
                            onSelectDifficulty = mainViewModel::setDifficultyFilter,
                            onOpenFlowchartImage = { navController.navigate(ROUTE_FLOWCHART) },
                            onOpenStep = { step ->
                                if (step.lessons.size == 1) {
                                    navController.navigate("lesson/${step.lessons.first().id}")
                                } else {
                                    navigateTopLevel(ROUTE_ROADMAP)
                                }
                            },
                            onOpenQuiz = { navController.navigate(ROUTE_QUIZ) },
                            onOpenLabs = { navController.navigate(ROUTE_LABS) },
                            onOpenNotebook = { navigateTopLevel(ROUTE_NOTEBOOK) },
                            onOpenTutor = { navigateTopLevel(ROUTE_TUTOR) },
                            onOpenSettings = { navController.navigate(ROUTE_SETTINGS) }
                        )
                    }

                    composable(ROUTE_ROADMAP) {
                        RoadmapScreen(
                            uiState = uiState,
                            onSelectLesson = { lesson ->
                                navController.navigate("lesson/${lesson.id}")
                            },
                            onToggleComplete = mainViewModel::toggleLessonCompleted,
                            onToggleBookmark = mainViewModel::toggleLessonBookmarked,
                            onOpenOriginalDiagram = { navController.navigate(ROUTE_FLOWCHART) }
                        )
                    }

                    composable(ROUTE_TOOLS) {
                        ToolsLibraryScreen()
                    }

                    composable(ROUTE_TUTOR) {
                        TutorScreen(
                            messages = messages,
                            tutorState = tutorState,
                            preferences = uiState.preferences,
                            initialPrompt = pendingTutorPrompt,
                            onConsumeInitialPrompt = { pendingTutorPrompt = null },
                            onSendMessage = tutorViewModel::sendMessage,
                            onClearChat = tutorViewModel::clearChat,
                            onOpenSettings = { navController.navigate(ROUTE_SETTINGS) }
                        )
                    }

                    composable(ROUTE_NOTEBOOK) {
                        NotebookScreen(
                            notes = uiState.notes,
                            bugReports = uiState.bugReports,
                            onSaveNote = mainViewModel::saveNote,
                            onDeleteNote = mainViewModel::deleteNote,
                            onSaveBugReport = mainViewModel::saveBugReport,
                            onDeleteBugReport = mainViewModel::deleteBugReport
                        )
                    }

                    composable(
                        route = ROUTE_LESSON_PATTERN,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val lesson = CurriculumCatalog.findLesson(lessonId)
                            ?: CurriculumCatalog.lessons.first()
                        val progress = uiState.progressMap[lesson.id]
                        LessonDetailScreen(
                            lesson = lesson,
                            isCompleted = progress?.completed == true,
                            isBookmarked = progress?.bookmarked == true,
                            onBack = { navController.popBackStack() },
                            onToggleComplete = { mainViewModel.toggleLessonCompleted(lesson.id) },
                            onToggleBookmark = { mainViewModel.toggleLessonBookmarked(lesson.id) },
                            onSaveNote = { title, content ->
                                mainViewModel.saveNote(null, lesson.id, title, content)
                            },
                            onAskTutor = { prompt ->
                                pendingTutorPrompt = prompt
                                navController.popBackStack()
                                navigateTopLevel(ROUTE_TUTOR)
                            }
                        )
                    }

                    composable(ROUTE_FLOWCHART) {
                        FlowchartViewerScreen(onBack = { navController.popBackStack() })
                    }

                    composable(ROUTE_LABS) {
                        PracticeLabsScreen(
                            labCompletions = uiState.labCompletions,
                            onMarkLabCompleted = mainViewModel::markLabCompleted,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_QUIZ) {
                        InteractiveQuizScreen(
                            recentAttempts = uiState.quizAttempts,
                            onRecordAttempt = mainViewModel::recordQuizAttempt,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            preferences = uiState.preferences,
                            userEmail = user.email.orEmpty(),
                            userId = user.uid,
                            cloudSyncError = uiState.cloudSyncError,
                            connectionResult = connectionStatus,
                            isTestingConnection = isTestingConnection,
                            onToggleDarkMode = mainViewModel::setDarkMode,
                            onSelectAuthMode = {
                                tutorViewModel.clearConnectionStatus()
                                mainViewModel.setAuthMode(it)
                            },
                            onSelectKeyTier = {
                                tutorViewModel.clearConnectionStatus()
                                mainViewModel.setKeyTier(it)
                            },
                            onSelectModelId = {
                                tutorViewModel.clearConnectionStatus()
                                mainViewModel.setModelId(it)
                            },
                            onSaveApiKey = { rawKey, tier ->
                                tutorViewModel.clearConnectionStatus()
                                mainViewModel.saveApiKey(rawKey, tier)
                            },
                            onClearApiKey = {
                                tutorViewModel.clearConnectionStatus()
                                mainViewModel.clearApiKey()
                            },
                            onTestConnection = tutorViewModel::testConnection,
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
