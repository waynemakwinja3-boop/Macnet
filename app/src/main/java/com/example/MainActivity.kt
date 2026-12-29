package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ComputerTopic
import com.example.data.ResearchMode
import com.example.data.configureAppCheck
import com.example.ui.MacNetViewModel
import com.example.ui.screens.CodeLabScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.screens.SystemsLabScreen
import com.example.ui.theme.MacNetTheme
import kotlinx.coroutines.launch

private data class MacNetNavDest(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_DESTINATIONS = listOf(
    MacNetNavDest("explore", R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
    MacNetNavDest("systems", R.string.nav_systems, Icons.Filled.Memory, Icons.Outlined.Memory),
    MacNetNavDest("code", R.string.nav_code, Icons.Filled.Code, Icons.Outlined.Code),
    MacNetNavDest("research", R.string.nav_research, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val vm: MacNetViewModel = viewModel()
            val isDarkMode by vm.isDarkMode.collectAsStateWithLifecycle()

            MacNetTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MacNetApp(vm = vm, isDarkMode = isDarkMode)
                }
            }
        }
    }
}

@Composable
private fun MacNetApp(
    vm: MacNetViewModel,
    isDarkMode: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "explore"

    val completedLessonIds by vm.completedLessonIds.collectAsStateWithLifecycle()
    val bookmarkedEntities by vm.bookmarkedEntities.collectAsStateWithLifecycle()
    val bookmarkedIds by vm.bookmarkedIds.collectAsStateWithLifecycle()
    val threads by vm.threads.collectAsStateWithLifecycle()
    val activeThreadId by vm.activeThreadId.collectAsStateWithLifecycle()
    val activeMessages by vm.activeMessages.collectAsStateWithLifecycle()
    val researchMode by vm.researchMode.collectAsStateWithLifecycle()
    val aiStreamState by vm.aiStreamState.collectAsStateWithLifecycle()
    val quizLoading by vm.quizLoading.collectAsStateWithLifecycle()
    val quizError by vm.quizError.collectAsStateWithLifecycle()
    val quizSession by vm.quizSession.collectAsStateWithLifecycle()
    val workbenchState by vm.workbenchState.collectAsStateWithLifecycle()
    val cpuSimState by vm.cpuSimState.collectAsStateWithLifecycle()
    val cpuAutoRunning by vm.cpuAutoRunning.collectAsStateWithLifecycle()

    var selectedSystemsTab by remember { mutableIntStateOf(0) }
    var activeLessonTopic by remember { mutableStateOf<ComputerTopic?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val copiedMsg = stringResource(R.string.copied_to_clipboard)
    val savedMsg = stringResource(R.string.snippet_saved)
    val removedMsg = stringResource(R.string.snippet_removed)
    val lessonDoneMsg = stringResource(R.string.lesson_completed)

    fun showToast(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateTop(route: String) {
        activeLessonTopic = null
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchResearch(prompt: String?, mode: ResearchMode = ResearchMode.TUTOR, fresh: Boolean = false) {
        activeLessonTopic = null
        vm.setResearchMode(mode)
        navigateTop("research")
        if (!prompt.isNullOrBlank()) {
            vm.sendResearchPrompt(prompt, overrideMode = mode, startFreshThread = fresh)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && activeLessonTopic == null) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useRail && activeLessonTopic == null) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val lesson = activeLessonTopic
                    if (lesson != null) {
                        LessonDetailScreen(
                            topic = lesson,
                            isCompleted = lesson.id in completedLessonIds,
                            onBack = { activeLessonTopic = null },
                            onToggleComplete = {
                                val wasDone = lesson.id in completedLessonIds
                                vm.toggleLessonComplete(lesson.id)
                                if (!wasDone) showToast(lessonDoneMsg)
                            },
                            onAskGemini = { prompt ->
                                launchResearch(prompt, ResearchMode.TUTOR, fresh = false)
                            },
                            onQuizTopic = { title ->
                                launchResearch(title, ResearchMode.QUIZ, fresh = true)
                            },
                            onCopied = { showToast(copiedMsg) },
                            onSaveSnippet = { lang, code ->
                                vm.saveAiCodeSnippet(lang, code)
                                showToast(savedMsg)
                            }
                        )
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = "explore"
                        ) {
                            composable("explore") {
                                ExploreScreen(
                                    isDarkMode = isDarkMode,
                                    completedLessonIds = completedLessonIds,
                                    onToggleTheme = vm::toggleTheme,
                                    onOpenTopic = { topic -> activeLessonTopic = topic },
                                    onOpenSystemsLab = { tabIdx ->
                                        selectedSystemsTab = tabIdx
                                        navigateTop("systems")
                                    },
                                    onOpenCodeLab = { navigateTop("code") },
                                    onOpenResearch = { prompt ->
                                        launchResearch(prompt, ResearchMode.TUTOR, fresh = !prompt.isNullOrBlank())
                                    }
                                )
                            }
                            composable("systems") {
                                SystemsLabScreen(
                                    selectedTabIndex = selectedSystemsTab,
                                    onSelectTab = { selectedSystemsTab = it },
                                    cpuState = cpuSimState,
                                    cpuAutoRunning = cpuAutoRunning,
                                    onStepCpu = vm::stepCpu,
                                    onToggleAutoCpu = vm::toggleAutoRunCpu,
                                    onResetCpu = vm::resetCpu,
                                    onAskGemini = { prompt ->
                                        launchResearch(prompt, ResearchMode.TUTOR, fresh = true)
                                    }
                                )
                            }
                            composable("code") {
                                CodeLabScreen(
                                    bookmarkedEntities = bookmarkedEntities,
                                    bookmarkedIds = bookmarkedIds,
                                    workbenchState = workbenchState,
                                    onToggleBookmark = { snippet ->
                                        val wasSaved = snippet.id in bookmarkedIds
                                        vm.toggleBookmark(snippet)
                                        showToast(if (wasSaved) removedMsg else savedMsg)
                                    },
                                    onSaveAiSnippet = { lang, code ->
                                        vm.saveAiCodeSnippet(lang, code)
                                        showToast(savedMsg)
                                    },
                                    onRunWorkbench = vm::runCodeWorkbench,
                                    onResetWorkbench = vm::resetCodeWorkbench,
                                    onSendToResearch = { prompt ->
                                        launchResearch(prompt, ResearchMode.CODE_LAB, fresh = true)
                                    },
                                    onCopied = { showToast(copiedMsg) }
                                )
                            }
                            composable("research") {
                                ResearchScreen(
                                    mode = researchMode,
                                    messages = activeMessages,
                                    threads = threads,
                                    activeThreadId = activeThreadId,
                                    streamState = aiStreamState,
                                    quizLoading = quizLoading,
                                    quizError = quizError,
                                    quizSession = quizSession,
                                    onSetMode = vm::setResearchMode,
                                    onSendPrompt = { prompt -> vm.sendResearchPrompt(prompt) },
                                    onStopGeneration = vm::stopGeneration,
                                    onNewThread = vm::startNewThread,
                                    onSelectThread = vm::selectThread,
                                    onDeleteThread = vm::deleteThread,
                                    onSelectQuizAnswer = vm::selectQuizAnswer,
                                    onSubmitQuiz = vm::submitQuiz,
                                    onGenerateQuiz = vm::generateQuiz,
                                    onSaveSnippet = { lang, code ->
                                        vm.saveAiCodeSnippet(lang, code)
                                        showToast(savedMsg)
                                    },
                                    onCopied = { showToast(copiedMsg) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
