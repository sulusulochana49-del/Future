package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppPreferences
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.performGoogleSignOut
import com.example.data.ai.FutureReportAiService
import com.example.data.content.AppStrings.t
import com.example.data.local.FutureMapLocalDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.data.model.UserProfile
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.FutureMapRepository
import com.example.ui.BottomTab
import com.example.ui.FutureMapViewModel
import com.example.ui.SubScreen
import com.example.ui.components.AuroraBackground
import com.example.ui.screens.AiReportScreen
import com.example.ui.screens.CareerSelectionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DreamLifestyleScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.EducationSelectionScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FinancialGoalsScreen
import com.example.ui.screens.FutureTimelineScreen
import com.example.ui.screens.MyPlansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.Questions40Screen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TenthClassPlanningScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.FutureMapTheme
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.VoidBlack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            FutureMapAppRoot()
        }
    }
}

private enum class AppEntryStage { SPLASH, WELCOME, MAIN }

@Composable
private fun FutureMapAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { AppPreferences(context.applicationContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val settings by preferences.settingsFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.model.AppSettings()
    )

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var entryStage by remember { mutableStateOf(AppEntryStage.SPLASH) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    FutureMapTheme(isMalayalam = settings.language == AppLanguage.MALAYALAM) {
        when (entryStage) {
            AppEntryStage.SPLASH -> {
                SplashScreen(
                    language = settings.language,
                    onFinished = {
                        entryStage = if (currentUser != null || settings.guestMode) {
                            AppEntryStage.MAIN
                        } else {
                            AppEntryStage.WELCOME
                        }
                    }
                )
            }

            AppEntryStage.WELCOME -> {
                WelcomeScreen(
                    language = settings.language,
                    onLanguageChange = { lang -> scope.launch { preferences.setLanguage(lang) } },
                    onGoogleAuthSuccess = {
                        scope.launch { preferences.setGuestMode(false) }
                        currentUser = Firebase.auth.currentUser
                        entryStage = AppEntryStage.MAIN
                    },
                    onContinueAsGuest = {
                        scope.launch { preferences.setGuestMode(true) }
                        entryStage = AppEntryStage.MAIN
                    }
                )
            }

            AppEntryStage.MAIN -> {
                val activeUid = currentUser?.uid ?: "guest_local"
                val isGuest = currentUser == null

                // Key workspace by UID so switching Google accounts cleanly resets listeners & ViewModel state.
                key(activeUid) {
                    val vm: FutureMapViewModel = viewModel(
                        key = activeUid,
                        factory = viewModelFactory {
                            initializer {
                                val db = FutureMapLocalDatabase.getInstance(context.applicationContext)
                                val firestoreRepo = if (!isGuest) FirestoreRepository(context.applicationContext) else null
                                val repo = FutureMapRepository(
                                    isGuest = isGuest,
                                    guestDao = db.guestDao(),
                                    firestoreRepository = firestoreRepo
                                )
                                FutureMapViewModel(
                                    repository = repo,
                                    preferences = preferences,
                                    aiService = FutureReportAiService(),
                                    isGuest = isGuest,
                                    defaultDisplayName = currentUser?.displayName.orEmpty(),
                                    defaultEmail = currentUser?.email
                                )
                            }
                        }
                    )

                    FutureMapMainShell(
                        viewModel = vm,
                        isGuest = isGuest,
                        onUpgradeToGoogle = {
                            scope.launch { preferences.setGuestMode(false) }
                            currentUser = Firebase.auth.currentUser
                        },
                        onSignOut = {
                            if (isGuest) {
                                scope.launch { preferences.setGuestMode(false) }
                                entryStage = AppEntryStage.WELCOME
                            } else {
                                performGoogleSignOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        currentUser = null
                                        entryStage = AppEntryStage.WELCOME
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

private data class NavItemSpec(
    val tab: BottomTab,
    val labelEn: String,
    val labelMl: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun FutureMapMainShell(
    viewModel: FutureMapViewModel,
    isGuest: Boolean,
    onUpgradeToGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    val workspace by viewModel.workspace.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(BottomTab.HOME) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val lang = settings.language
    val activePlan = workspace.activePlan ?: FuturePlan()

    val navItems = remember {
        listOf(
            NavItemSpec(BottomTab.HOME, "Home", "ഹോം", Icons.Rounded.Home, Icons.Outlined.Home),
            NavItemSpec(BottomTab.EXPLORE, "Explore", "എക്സ്പ്ലോർ", Icons.Rounded.Explore, Icons.Outlined.Explore),
            NavItemSpec(BottomTab.PLANS, "My Plans", "പ്ലാനുകൾ", Icons.Rounded.Layers, Icons.Outlined.Layers),
            NavItemSpec(BottomTab.REPORTS, "Reports", "റിപ്പോർട്ട്", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavItemSpec(BottomTab.PROFILE, "Profile", "പ്രൊഫൈൽ", Icons.Rounded.Person, Icons.Outlined.Person)
        )
    }

    AuroraBackground(glowEnabled = settings.glowEffectsEnabled) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = GlassElevated,
                        contentColor = InkPrimary,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = MidnightNavy.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, GlassBorderBright.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        navItems.forEach { item ->
                            val selected = currentTab == item.tab && subScreen == SubScreen.NONE
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    subScreen = SubScreen.NONE
                                    currentTab = item.tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelEn,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (lang == AppLanguage.MALAYALAM) item.labelMl else item.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyanGlow,
                                    selectedTextColor = CyanGlow,
                                    unselectedIconColor = InkSecondary,
                                    unselectedTextColor = InkSecondary,
                                    indicatorColor = ElectricBlue.copy(alpha = 0.24f)
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (workspace.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CyanGlow)
                    }
                } else {
                    AnimatedContent(
                        targetState = Pair(currentTab, subScreen),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_transition"
                    ) { (tab, sub) ->
                        when (sub) {
                            SubScreen.TENTH_PLANNING -> TenthClassPlanningScreen(
                                language = lang,
                                plan = activePlan,
                                onUpdatePlan = viewModel::updateActivePlan,
                                onNext = { subScreen = SubScreen.EDUCATION_SELECTION },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.EDUCATION_SELECTION -> EducationSelectionScreen(
                                language = lang,
                                plan = activePlan,
                                onUpdatePlan = viewModel::updateActivePlan,
                                onNext = { subScreen = SubScreen.CAREER_SELECTION },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.CAREER_SELECTION -> CareerSelectionScreen(
                                language = lang,
                                plan = activePlan,
                                onUpdatePlan = viewModel::updateActivePlan,
                                onNext = { subScreen = SubScreen.QUESTIONS_40 },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.QUESTIONS_40 -> Questions40Screen(
                                language = lang,
                                plan = activePlan,
                                onSelectAnswer = viewModel::saveQuestionAnswer,
                                onOpenReports = {
                                    subScreen = SubScreen.NONE
                                    currentTab = BottomTab.REPORTS
                                },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.DREAM_LIFESTYLE -> DreamLifestyleScreen(
                                language = lang,
                                lifestyle = activePlan.lifestyle,
                                onUpdateLifestyle = viewModel::updateLifestyle,
                                onNext = { subScreen = SubScreen.FINANCIAL_GOALS },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.FINANCIAL_GOALS -> FinancialGoalsScreen(
                                language = lang,
                                financial = activePlan.financial,
                                onUpdateFinancial = viewModel::updateFinancial,
                                onNext = { subScreen = SubScreen.FUTURE_TIMELINE },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.FUTURE_TIMELINE -> FutureTimelineScreen(
                                language = lang,
                                plan = activePlan,
                                onToggleMilestone = viewModel::toggleMilestoneCompleted,
                                onAddMilestone = viewModel::addMilestone,
                                onDeleteMilestone = viewModel::deleteMilestone,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.EDIT_PROFILE -> EditProfileScreen(
                                language = lang,
                                initialProfile = workspace.profile ?: UserProfile(),
                                onSave = { updated ->
                                    viewModel.saveProfile(updated) { subScreen = SubScreen.NONE }
                                },
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.SETTINGS -> SettingsScreen(
                                settings = settings,
                                isGuest = isGuest,
                                onLanguageChange = viewModel::setLanguage,
                                onToggleHaptics = viewModel::toggleHaptics,
                                onToggleReminders = viewModel::toggleReminders,
                                onToggleGlow = viewModel::toggleGlowEffects,
                                onToggleAutoSave = viewModel::toggleAutoSave,
                                onClearGuestData = {
                                    viewModel.clearGuestData()
                                    onSignOut()
                                },
                                onSignOut = onSignOut,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                            SubScreen.NONE -> when (tab) {
                                BottomTab.HOME -> DashboardScreen(
                                    language = lang,
                                    isGuest = isGuest,
                                    profile = workspace.profile,
                                    activePlan = workspace.activePlan,
                                    totalPlans = workspace.plans.size,
                                    latestReport = workspace.reports.firstOrNull(),
                                    onLanguageChange = viewModel::setLanguage,
                                    onOpenSubScreen = { subScreen = it },
                                    onOpenReports = { currentTab = BottomTab.REPORTS },
                                    onOpenPlans = { currentTab = BottomTab.PLANS }
                                )
                                BottomTab.EXPLORE -> ExploreScreen(
                                    language = lang,
                                    activePlan = workspace.activePlan,
                                    onOpenSubScreen = { subScreen = it }
                                )
                                BottomTab.PLANS -> MyPlansScreen(
                                    language = lang,
                                    plans = workspace.plans,
                                    onSelectActive = viewModel::selectActivePlan,
                                    onCreatePlan = viewModel::createNewPlan,
                                    onDuplicatePlan = viewModel::duplicatePlan,
                                    onRenamePlan = viewModel::renamePlan,
                                    onDeletePlan = viewModel::deletePlan,
                                    onOpenTimeline = { subScreen = SubScreen.FUTURE_TIMELINE }
                                )
                                BottomTab.REPORTS -> AiReportScreen(
                                    language = lang,
                                    activePlan = workspace.activePlan,
                                    aiState = aiState,
                                    savedReports = workspace.reports,
                                    onGenerate = viewModel::generateAiReport,
                                    onDeleteReport = viewModel::deleteReport
                                )
                                BottomTab.PROFILE -> ProfileScreen(
                                    language = lang,
                                    isGuest = isGuest,
                                    profile = workspace.profile,
                                    plansCount = workspace.plans.size,
                                    reportsCount = workspace.reports.size,
                                    onEditProfile = { subScreen = SubScreen.EDIT_PROFILE },
                                    onOpenSettings = { subScreen = SubScreen.SETTINGS },
                                    onUpgradeToGoogle = onUpgradeToGoogle,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
