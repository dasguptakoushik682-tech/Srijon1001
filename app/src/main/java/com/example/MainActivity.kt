package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AcademyRepository
import com.example.data.Course
import com.example.data.CourseCategory
import com.example.data.attemptSilentGoogleSignIn
import com.example.data.launchInteractiveGoogleSignIn
import com.example.data.performSafeSignOut
import com.example.ui.components.FeedbackBanner
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CoursePlayerScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HubDashboardScreen
import com.example.ui.screens.LiveClassesScreen
import com.example.ui.screens.MembershipsScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.PracticeStudioScreen
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.GuitarverseTheme
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBgSecondary
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AcademyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    COURSES("Courses", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_courses"),
    PLANS("Plans", Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium, "nav_plans"),
    STUDIO("Studio", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq, "nav_studio"),
    HUB("Hub", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, "nav_hub")
}

private sealed interface SubRoute {
    data object None : SubRoute
    data class Player(val course: Course) : SubRoute
    data object LiveClasses : SubRoute
    data object Portfolio : SubRoute
    data object Contact : SubRoute
    data object Admin : SubRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuitarverseTheme {
                GuitarverseRoot()
            }
        }
    }
}

@Composable
private fun GuitarverseRoot() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptSilentGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onSuccess = { currentUser = auth.currentUser },
                onDone = {}
            )
        }
    }

    val uidKey = currentUser?.uid ?: "guest"
    key(uidKey) {
        val user = currentUser
        val viewModel: AcademyViewModel = viewModel(
            key = uidKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    AcademyViewModel(
                        repository = AcademyRepository(db, auth),
                        currentUserId = user?.uid,
                        currentUserEmail = user?.email,
                        currentUserName = user?.displayName
                    )
                }
            }
        )

        GuitarverseAppShell(
            viewModel = viewModel,
            credentialManager = credentialManager,
            onAuthChanged = { currentUser = auth.currentUser }
        )
    }
}

@Composable
private fun GuitarverseAppShell(
    viewModel: AcademyViewModel,
    credentialManager: CredentialManager,
    onAuthChanged: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var courseFilterCategory by remember { mutableStateOf(CourseCategory.ALL) }
    var authLoading by remember { mutableStateOf(false) }

    val navigateToTab: (MainTab) -> Unit = { tab ->
        subRoute = SubRoute.None
        activeTab = tab
    }

    val handleGoogleSignIn: () -> Unit = {
        authLoading = true
        launchInteractiveGoogleSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onSuccess = {
                authLoading = false
                onAuthChanged()
            },
            onError = { msg ->
                authLoading = false
                viewModel.showError(msg)
            },
            onCancelled = {
                authLoading = false
            }
        )
    }

    val handleSignOut: () -> Unit = {
        performSafeSignOut(credentialManager, scope) {
            onAuthChanged()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
    ) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = StudioBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isExpanded && subRoute is SubRoute.None) {
                    NavigationBar(
                        containerColor = StudioBgSecondary,
                        contentColor = TextPrimary,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AccentNeon,
                                    selectedTextColor = AccentNeon,
                                    indicatorColor = AccentPrimary.copy(alpha = 0.25f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.tag)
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
                if (isExpanded && subRoute is SubRoute.None) {
                    NavigationRail(
                        containerColor = StudioBgSecondary,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AccentNeon,
                                    selectedTextColor = AccentNeon,
                                    indicatorColor = StudioCard,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                    ) {
                        FeedbackBanner(
                            statusMessage = state.statusBanner,
                            errorMessage = state.errorBanner,
                            onDismiss = { viewModel.clearBanners() }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (val route = subRoute) {
                                is SubRoute.Player -> CoursePlayerScreen(
                                    course = route.course,
                                    state = state,
                                    onBack = { subRoute = SubRoute.None },
                                    onToggleLessonComplete = { lId, cId -> viewModel.toggleLessonComplete(lId, cId) },
                                    onOpenPlans = { navigateToTab(MainTab.PLANS) },
                                    onShowResourceNotice = { viewModel.showStatus(it) }
                                )
                                SubRoute.LiveClasses -> LiveClassesScreen(
                                    state = state,
                                    onBack = { subRoute = SubRoute.None },
                                    onToggleReserve = { viewModel.toggleReservation(it) },
                                    onOpenPlans = { navigateToTab(MainTab.PLANS) }
                                )
                                SubRoute.Portfolio -> PortfolioScreen(
                                    state = state,
                                    onBack = { subRoute = SubRoute.None },
                                    onPlaySample = { viewModel.showStatus(it) }
                                )
                                SubRoute.Contact -> ContactScreen(
                                    state = state,
                                    onBack = { subRoute = SubRoute.None },
                                    onSubmitContact = { n, e, s, m, done ->
                                        viewModel.submitContact(n, e, s, m, done)
                                    },
                                    onShowNotice = { viewModel.showStatus(it) }
                                )
                                SubRoute.Admin -> AdminConsoleScreen(
                                    state = state,
                                    onBack = { subRoute = SubRoute.None },
                                    onToggleDemoAdmin = { viewModel.toggleDemoAdminPreview(it) },
                                    onAddCourse = { t, d, c, diff, tier, dur ->
                                        viewModel.addCourse(t, d, c, diff, tier, dur)
                                    },
                                    onDeleteCourse = { viewModel.deleteCourse(it) },
                                    onAddLiveClass = { t, sched, dur, tier, max ->
                                        viewModel.addLiveClass(t, sched, dur, tier, max)
                                    },
                                    onUpdateSettings = { h, s, n, b, sup ->
                                        viewModel.updateSiteSettings(h, s, n, b, sup)
                                    }
                                )
                                SubRoute.None -> when (activeTab) {
                                    MainTab.HOME -> HomeScreen(
                                        state = state,
                                        onExploreCourses = {
                                            courseFilterCategory = CourseCategory.ALL
                                            navigateToTab(MainTab.COURSES)
                                        },
                                        onWatchPerformance = { subRoute = SubRoute.Portfolio },
                                        onOpenPlans = { navigateToTab(MainTab.PLANS) },
                                        onOpenLiveClasses = { subRoute = SubRoute.LiveClasses },
                                        onOpenPracticeStudio = { navigateToTab(MainTab.STUDIO) },
                                        onOpenContact = { subRoute = SubRoute.Contact },
                                        onSelectCategory = { cat ->
                                            courseFilterCategory = cat
                                            navigateToTab(MainTab.COURSES)
                                        },
                                        onOpenCourse = { subRoute = SubRoute.Player(it) }
                                    )
                                    MainTab.COURSES -> CoursesScreen(
                                        state = state,
                                        initialCategory = courseFilterCategory,
                                        onOpenCourse = { subRoute = SubRoute.Player(it) },
                                        onOpenPlans = { navigateToTab(MainTab.PLANS) }
                                    )
                                    MainTab.PLANS -> MembershipsScreen(
                                        state = state,
                                        onSelectDemoTier = { viewModel.selectDemoPreviewTier(it) }
                                    )
                                    MainTab.STUDIO -> PracticeStudioScreen(
                                        state = state,
                                        onBpmChange = { viewModel.setBpm(it) },
                                        onBeatsChange = { viewModel.setBeatsPerMeasure(it) },
                                        onToggleMetronome = { viewModel.toggleMetronome() },
                                        onFocusChange = { viewModel.setTimerFocus(it) },
                                        onToggleTimer = { viewModel.toggleTimer() },
                                        onResetTimer = { viewModel.resetTimer() },
                                        onSaveSession = { viewModel.saveTimerSession(it) }
                                    )
                                    MainTab.HUB -> HubDashboardScreen(
                                        state = state,
                                        authLoading = authLoading,
                                        onGoogleSignIn = handleGoogleSignIn,
                                        onSignOut = handleSignOut,
                                        onUpdateProfile = { name, bio, skill, goal ->
                                            viewModel.updateProfile(name, bio, skill, goal)
                                        },
                                        onOpenLiveClasses = { subRoute = SubRoute.LiveClasses },
                                        onOpenPortfolio = { subRoute = SubRoute.Portfolio },
                                        onOpenContact = { subRoute = SubRoute.Contact },
                                        onOpenAdminConsole = { subRoute = SubRoute.Admin },
                                        onOpenPlans = { navigateToTab(MainTab.PLANS) },
                                        onOpenCourse = { subRoute = SubRoute.Player(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
