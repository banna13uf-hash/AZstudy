package com.example.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.SocialPdfSlot
import com.example.model.SubjectId
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DoubtSolverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuestionListScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SocialPdfViewerScreen
import com.example.ui.screens.SocialScienceScreen
import com.example.ui.screens.SubjectChaptersScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SandstoneMuted

private object Routes {
    const val HOME = "home"
    const val DOUBT_SOLVER = "doubt_solver"
    const val SEARCH = "search"
    const val BOOKMARKS = "bookmarks"
    const val CHAPTERS = "chapters/{subjectId}"
    const val QUESTIONS = "questions/{subjectId}/{chapterId}?questionId={questionId}"
    const val SOCIAL_SCIENCE = "social_science"
    const val PDF_VIEWER = "pdf_viewer/{slotId}"

    fun chapters(subjectId: SubjectId) = "chapters/${subjectId.id}"
    fun questions(subjectId: SubjectId, chapterId: String, questionId: String? = null): String {
        val base = "questions/${subjectId.id}/$chapterId"
        return if (!questionId.isNullOrBlank()) "$base?questionId=${Uri.encode(questionId)}" else base
    }
    fun pdfViewer(slot: SocialPdfSlot) = "pdf_viewer/${slot.slotId}"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val TOP_NAV_ITEMS = listOf(
    TopNavItem(Routes.HOME, "Subjects", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem(Routes.DOUBT_SOLVER, "AI Doubt", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_doubt"),
    TopNavItem(Routes.SOCIAL_SCIENCE, "Social PDF", Icons.Filled.PictureAsPdf, Icons.Outlined.PictureAsPdf, "nav_social"),
    TopNavItem(Routes.SEARCH, "Search", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    TopNavItem(Routes.BOOKMARKS, "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks")
)

@Composable
fun AZStudyApp(
    viewModel: StudyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resumeState by viewModel.resumeState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchSubjectFilter by viewModel.searchSubjectFilter.collectAsStateWithLifecycle()
    val pdfStatusMessage by viewModel.pdfStatusMessage.collectAsStateWithLifecycle()

    val doubtMessages by viewModel.activeDoubtMessages.collectAsStateWithLifecycle()
    val doubtSessions by viewModel.doubtSessions.collectAsStateWithLifecycle()
    val doubtUiState by viewModel.doubtUiState.collectAsStateWithLifecycle()
    val selectedDoubtSubject by viewModel.selectedDoubtSubject.collectAsStateWithLifecycle()
    val selectedMarksOption by viewModel.selectedMarksOption.collectAsStateWithLifecycle()
    val hinglishMode by viewModel.hinglishMode.collectAsStateWithLifecycle()
    val pendingPhotoBitmap by viewModel.pendingPhotoBitmap.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showTopLevelNav = currentRoute in setOf(
        Routes.HOME,
        Routes.SOCIAL_SCIENCE,
        Routes.SEARCH,
        Routes.BOOKMARKS
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MidnightNavy,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = ObsidianIndigo,
                        tonalElevation = 0.dp
                    ) {
                        TOP_NAV_ITEMS.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrightGold,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = ElevatedNavy,
                                    unselectedIconColor = SandstoneMuted,
                                    unselectedTextColor = SandstoneMuted
                                ),
                                modifier = Modifier.testTag(item.tag)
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
                if (showTopLevelNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = ObsidianIndigo,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TOP_NAV_ITEMS.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrightGold,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = ElevatedNavy,
                                    unselectedIconColor = SandstoneMuted,
                                    unselectedTextColor = SandstoneMuted
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = uiState) {
                        is StudyLoadState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = ImperialGold)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Preparing A Z STUDY Offline Bank...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrightGold
                                )
                            }
                        }

                        is StudyLoadState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = RubyCrimson
                                )
                            }
                        }

                        is StudyLoadState.Ready -> {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.HOME,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(Routes.HOME) {
                                    HomeScreen(
                                        state = state,
                                        resumeState = resumeState,
                                        onSubjectClick = { subjectId ->
                                            navController.navigate(Routes.chapters(subjectId))
                                        },
                                        onOpenSocialPdfVault = {
                                            navController.navigate(Routes.SOCIAL_SCIENCE) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenDoubtSolver = {
                                            navController.navigate(Routes.DOUBT_SOLVER) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onResumeStudy = { resume ->
                                            navController.navigate(
                                                Routes.questions(
                                                    subjectId = resume.subjectId,
                                                    chapterId = resume.chapterId,
                                                    questionId = resume.questionId
                                                )
                                            )
                                        },
                                        onOpenBookmarks = {
                                            navController.navigate(Routes.BOOKMARKS) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }

                                composable(Routes.DOUBT_SOLVER) {
                                    DoubtSolverScreen(
                                        messages = doubtMessages,
                                        sessions = doubtSessions,
                                        doubtUiState = doubtUiState,
                                        selectedSubject = selectedDoubtSubject,
                                        selectedMarks = selectedMarksOption,
                                        hinglishMode = hinglishMode,
                                        pendingPhotoBitmap = pendingPhotoBitmap,
                                        onSelectSubject = viewModel::selectDoubtSubject,
                                        onSelectMarks = viewModel::selectDoubtMarks,
                                        onToggleHinglish = viewModel::setHinglishMode,
                                        onAttachImageUri = viewModel::attachPhotoFromUri,
                                        onClearPendingPhoto = viewModel::clearPendingPhoto,
                                        onSendDoubt = viewModel::sendDoubt,
                                        onNewChat = viewModel::newDoubtChat,
                                        onClearChat = viewModel::clearActiveDoubtChat,
                                        onOpenSession = viewModel::openDoubtSession,
                                        onDeleteSession = viewModel::deleteDoubtSession,
                                        onDismissError = viewModel::dismissDoubtError,
                                        loadMessageBitmap = viewModel::loadDoubtMessageBitmap,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(Routes.SEARCH) {
                                    val results = viewModel.filterQuestions(
                                        questions = state.allQuestions,
                                        subjectId = searchSubjectFilter,
                                        query = searchQuery
                                    )
                                    SearchScreen(
                                        query = searchQuery,
                                        selectedSubject = searchSubjectFilter,
                                        results = results,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onSubjectFilterChange = viewModel::updateSearchSubjectFilter,
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onToggleCompleted = viewModel::toggleCompleted,
                                        onSelectMcqOption = viewModel::selectMcqOption,
                                        onQuestionEngaged = viewModel::recordStudyPosition
                                    )
                                }

                                composable(Routes.BOOKMARKS) {
                                    BookmarksScreen(
                                        state = state,
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onToggleCompleted = viewModel::toggleCompleted,
                                        onSelectMcqOption = viewModel::selectMcqOption,
                                        onQuestionEngaged = viewModel::recordStudyPosition,
                                        onResetProgress = viewModel::resetProgress
                                    )
                                }

                                composable(
                                    route = Routes.CHAPTERS,
                                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                                ) { entry ->
                                    val subjectId = SubjectId.fromId(entry.arguments?.getString("subjectId").orEmpty())
                                    val overview = state.subjectOverviews.firstOrNull { it.subjectId == subjectId }
                                    val chapters = state.chaptersBySubject[subjectId].orEmpty()

                                    SubjectChaptersScreen(
                                        subjectId = subjectId,
                                        overview = overview,
                                        chapters = chapters,
                                        onBack = { navController.popBackStack() },
                                        onOpenAllQuestions = {
                                            navController.navigate(Routes.questions(subjectId, "all"))
                                        },
                                        onOpenChapter = { chapterId ->
                                            navController.navigate(Routes.questions(subjectId, chapterId))
                                        },
                                        onOpenSocialPdfVault = if (subjectId.hasPdfVault) {
                                            { navController.navigate(Routes.SOCIAL_SCIENCE) }
                                        } else null,
                                        pdfReadyCount = state.socialPdfDocs.count { it.isAvailable }
                                    )
                                }

                                composable(
                                    route = Routes.QUESTIONS,
                                    arguments = listOf(
                                        navArgument("subjectId") { type = NavType.StringType },
                                        navArgument("chapterId") { type = NavType.StringType },
                                        navArgument("questionId") {
                                            type = NavType.StringType
                                            nullable = true
                                            defaultValue = null
                                        }
                                    )
                                ) { entry ->
                                    val subjectId = SubjectId.fromId(entry.arguments?.getString("subjectId").orEmpty())
                                    val chapterIdArg = entry.arguments?.getString("chapterId").orEmpty()
                                    val initialQuestionId = entry.arguments?.getString("questionId")
                                    val chapterId = if (chapterIdArg == "all") null else chapterIdArg
                                    val chapterInfo = chapterId?.let { cid ->
                                        state.chaptersBySubject[subjectId]?.firstOrNull { it.id == cid }
                                    }
                                    val list = viewModel.filterQuestions(
                                        questions = state.allQuestions,
                                        subjectId = subjectId,
                                        chapterId = chapterId
                                    )

                                    QuestionListScreen(
                                        subjectId = subjectId,
                                        chapterInfo = chapterInfo,
                                        questions = list,
                                        initialQuestionId = initialQuestionId,
                                        onBack = { navController.popBackStack() },
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onToggleCompleted = viewModel::toggleCompleted,
                                        onSelectMcqOption = viewModel::selectMcqOption,
                                        onQuestionEngaged = viewModel::recordStudyPosition
                                    )
                                }

                                composable(Routes.SOCIAL_SCIENCE) {
                                    SocialScienceScreen(
                                        pdfDocs = state.socialPdfDocs,
                                        statusMessage = pdfStatusMessage,
                                        onBack = { navController.popBackStack() },
                                        onImportPdf = viewModel::importSocialPdf,
                                        onRemovePdf = viewModel::removeSocialPdf,
                                        onOpenPdf = { slot ->
                                            navController.navigate(Routes.pdfViewer(slot))
                                        },
                                        onDismissStatus = viewModel::clearPdfStatusMessage
                                    )
                                }

                                composable(
                                    route = Routes.PDF_VIEWER,
                                    arguments = listOf(navArgument("slotId") { type = NavType.StringType })
                                ) { entry ->
                                    val slot = SocialPdfSlot.fromSlotId(entry.arguments?.getString("slotId").orEmpty())
                                    val doc = state.socialPdfDocs.firstOrNull { it.slot == slot && it.isAvailable }
                                    if (doc != null) {
                                        SocialPdfViewerScreen(
                                            doc = doc,
                                            renderPage = viewModel::renderPdfPage,
                                            onPageChanged = { pageIdx ->
                                                viewModel.updateSocialPdfLastPage(slot, pageIdx)
                                            },
                                            onBack = { navController.popBackStack() }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("PDF not found.", color = SandstoneMuted)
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
