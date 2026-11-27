package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.core.AppPreferences
import com.example.core.PreferencesStore
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.data.AlorAiRepository
import com.example.data.AlorRepository
import com.example.data.AppConfig
import com.example.data.Course
import com.example.data.DefaultCatalog
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ManualUpiPaymentSheet
import com.example.ui.screens.MembershipCardScreen
import com.example.ui.screens.MentorServiceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StudentRegistrationDialog
import com.example.ui.screens.TestScreen
import com.example.ui.theme.AlorDishariTheme
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AlorViewModel
import com.example.viewmodel.DataState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton

enum class MainTab { HOME, LEARN, TEST, PROGRESS, PROFILE }

enum class SubScreen { NONE, TALK_WITH_MENTOR, MEMBERSHIP_CARD, AI_ASSISTANT, ADMIN_DASHBOARD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration BEFORE Compose UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val prefsStore = remember(context) { PreferencesStore(context.applicationContext) }
            val prefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = AppPreferences())
            val scope = rememberCoroutineScope()

            AlorDishariTheme(darkTheme = prefs.darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AlorRootApp(
                        language = prefs.language,
                        darkTheme = prefs.darkTheme,
                        onLanguageChange = { lang -> scope.launch { prefsStore.setLanguage(lang) } },
                        onDarkThemeChange = { dark -> scope.launch { prefsStore.setDarkTheme(dark) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun AlorRootApp(
    language: AppLanguage,
    darkTheme: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var firebaseRetryTick by remember { mutableStateOf(0) }

    // Safe Firebase Auth initialization — Firebase errors must never crash or blank the homepage
    val authResult: Result<FirebaseAuth> = remember(firebaseRetryTick) {
        runCatching { Firebase.auth }
            .onFailure { Log.e("AlorRootApp", "FirebaseAuth initialization failed", it) }
    }
    val auth = authResult.getOrNull()
    val firebaseInitError = authResult.exceptionOrNull()?.let {
        "Cloud sign-in is temporarily unavailable (${it.localizedMessage ?: "Firebase init error"}). You can still browse all ALOR DISHARI courses."
    }

    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    val user = currentUser

    // Holds an intended course checkout (e.g., SHAKTIMAN COURSE ₹5 Buy Now) across login transition
    var pendingCheckoutCourse by remember { mutableStateOf<Course?>(null) }
    var showAuthScreen by remember { mutableStateOf(false) }

    // Silent Credential Manager auto-sign-in attempt on launch (never blocks or crashes homepage)
    LaunchedEffect(auth) {
        if (auth != null && auth.currentUser == null) {
            runCatching {
                val cm = CredentialManager.create(context)
                attemptAutoSignIn(
                    context = context,
                    credentialManager = cm,
                    onAuthSuccess = { showAuthScreen = false },
                    onUnauthenticated = { /* Stay on public Alor Dishari homepage until user signs in or clicks Buy Now */ },
                    scope = scope
                )
            }.onFailure { err ->
                Log.w("AlorRootApp", "CredentialManager auto-sign-in unavailable: ${err.message}")
            }
        }
    }

    if (user == null) {
        if (showAuthScreen && auth != null) {
            AuthScreen(
                language = language,
                pendingCourse = pendingCheckoutCourse,
                onLanguageChange = onLanguageChange,
                onBack = {
                    showAuthScreen = false
                    pendingCheckoutCourse = null
                },
                onAuthSuccess = {
                    showAuthScreen = false
                }
            )
        } else {
            // Public ALOR DISHARI Homepage (zero Firestore reads/writes when unauthenticated)
            AlorPublicHomeShell(
                language = language,
                darkTheme = darkTheme,
                startupNotice = firebaseInitError,
                onRetryStartup = if (firebaseInitError != null) {
                    {
                        configureAppCheck(context, null)
                        firebaseRetryTick++
                    }
                } else null,
                onLanguageChange = onLanguageChange,
                onDarkThemeChange = onDarkThemeChange,
                onRequestSignIn = { courseForCheckout ->
                    if (auth != null) {
                        pendingCheckoutCourse = courseForCheckout
                        showAuthScreen = true
                    } else {
                        configureAppCheck(context, null)
                        firebaseRetryTick++
                    }
                }
            )
        }
    } else {
        key(user.uid) {
            AlorAuthenticatedShell(
                currentUserId = user.uid,
                currentUserEmail = user.email,
                currentUserEmailVerified = user.isEmailVerified,
                initialCheckoutCourse = pendingCheckoutCourse,
                onConsumedInitialCheckout = { pendingCheckoutCourse = null },
                language = language,
                darkTheme = darkTheme,
                onLanguageChange = onLanguageChange,
                onDarkThemeChange = onDarkThemeChange
            )
        }
    }
}

/**
 * Unauthenticated public landing shell displaying the real ALOR DISHARI homepage directly on app launch.
 * Uses local DefaultCatalog only — zero Firestore queries or listeners are created while signed out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlorPublicHomeShell(
    language: AppLanguage,
    darkTheme: Boolean,
    startupNotice: String? = null,
    onRetryStartup: (() -> Unit)? = null,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onRequestSignIn: (Course?) -> Unit
) {
    val strings = remember(language) { stringsFor(language) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = AppConstants.ACADEMY_SHORT_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldBright
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavyPrimary,
                        titleContentColor = GoldBright,
                        actionIconContentColor = PureWhite
                    ),
                    actions = {
                        TextButton(
                            onClick = {
                                onLanguageChange(
                                    if (language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
                                )
                            },
                            modifier = Modifier.testTag("public_language_toggle")
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) "বাংলা" else "EN",
                                color = GoldBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        IconButton(
                            onClick = { onDarkThemeChange(!darkTheme) },
                            modifier = Modifier.testTag("public_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = PureWhite
                            )
                        }
                        TextButton(
                            onClick = { onRequestSignIn(null) },
                            modifier = Modifier.testTag("public_topbar_login_button")
                        ) {
                            Text(
                                text = "Sign In",
                                color = PureWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = { Icon(Icons.Filled.Home, contentDescription = strings.navHome) },
                            label = { Text(strings.navHome) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.MenuBook, contentDescription = strings.navLearn) },
                            label = { Text(strings.navLearn) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Quiz, contentDescription = strings.navTest) },
                            label = { Text(strings.navTest) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Analytics, contentDescription = strings.navProgress) },
                            label = { Text(strings.navProgress) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Person, contentDescription = strings.navProfile) },
                            label = { Text(strings.navProfile) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        NavigationRailItem(
                            selected = true,
                            onClick = {},
                            icon = { Icon(Icons.Filled.Home, contentDescription = strings.navHome) },
                            label = { Text(strings.navHome) }
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.MenuBook, contentDescription = strings.navLearn) },
                            label = { Text(strings.navLearn) }
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Quiz, contentDescription = strings.navTest) },
                            label = { Text(strings.navTest) }
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Analytics, contentDescription = strings.navProgress) },
                            label = { Text(strings.navProgress) }
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { onRequestSignIn(null) },
                            icon = { Icon(Icons.Outlined.Person, contentDescription = strings.navProfile) },
                            label = { Text(strings.navProfile) }
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        HomeScreen(
                            isSignedIn = false,
                            profile = null,
                            courses = DefaultCatalog.defaultCourses,
                            notices = DefaultCatalog.defaultNotices,
                            enrollments = emptyList(),
                            payments = emptyList(),
                            membership = null,
                            language = language,
                            startupNotice = startupNotice,
                            onRetryStartup = onRetryStartup,
                            onSignInClick = { onRequestSignIn(null) },
                            onEnrolCourse = { course -> onRequestSignIn(course) },
                            onOpenTalkWithMentor = { onRequestSignIn(null) },
                            onOpenMembershipCard = { onRequestSignIn(null) },
                            onOpenAiAssistant = { onRequestSignIn(null) },
                            onOpenTests = { onRequestSignIn(null) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlorAuthenticatedShell(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserEmailVerified: Boolean,
    initialCheckoutCourse: Course?,
    onConsumedInitialCheckout: () -> Unit,
    language: AppLanguage,
    darkTheme: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val strings = remember(language) { stringsFor(language) }
    var dbRetryTick by remember { mutableStateOf(0) }

    val firestoreResult = remember(context, dbRetryTick) {
        runCatching {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(databaseId)
        }.onFailure { err ->
            Log.e("AlorAuthenticatedShell", "Firestore initialization failed", err)
        }
    }
    val firestoreDb = firestoreResult.getOrNull()
    if (firestoreDb == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Unable to connect to ALOR DISHARI Cloud",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = firestoreResult.exceptionOrNull()?.localizedMessage
                        ?: "Cloud database could not be initialized. Please retry or sign out to return to the homepage.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { dbRetryTick++ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retry Connection")
                }
                OutlinedButton(
                    onClick = {
                        if (credentialManager != null) {
                            signOut(credentialManager = credentialManager, scope = scope)
                        } else {
                            runCatching { Firebase.auth.signOut() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Return to Homepage")
                }
            }
        }
        return
    }

    val viewModel: AlorViewModel = viewModel(
        key = "${currentUserId}_$dbRetryTick",
        factory = viewModelFactory {
            initializer {
                AlorViewModel(
                    repository = AlorRepository(firestoreDb),
                    aiRepository = AlorAiRepository(),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserEmailVerified = currentUserEmailVerified
                )
            }
        }
    )

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val configState by viewModel.appConfig.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val materials by viewModel.studyMaterials.collectAsStateWithLifecycle()
    val paymentsState by viewModel.myPayments.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.myEnrollments.collectAsStateWithLifecycle()
    val enquiriesState by viewModel.myMentorEnquiries.collectAsStateWithLifecycle()
    val membershipState by viewModel.myMembership.collectAsStateWithLifecycle()
    val attemptsState by viewModel.myTestAttempts.collectAsStateWithLifecycle()
    val attendanceState by viewModel.myAttendance.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminData by viewModel.adminData.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val verificationResult by viewModel.verificationResult.collectAsStateWithLifecycle()
    val verificationChecked by viewModel.verificationChecked.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data
    val appConfig = (configState as? DataState.Success)?.data ?: AppConfig()
    val payments = (paymentsState as? DataState.Success)?.data ?: emptyList()
    val enrollments = (enrollmentsState as? DataState.Success)?.data ?: emptyList()
    val enquiries = (enquiriesState as? DataState.Success)?.data ?: emptyList()
    val membership = (membershipState as? DataState.Success)?.data
    val attempts = (attemptsState as? DataState.Success)?.data ?: emptyList()
    val attendance = (attendanceState as? DataState.Success)?.data ?: emptyList()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var pendingCoursePayment by remember { mutableStateOf<Course?>(null) }
    var showMentorPaymentSheet by remember { mutableStateOf(false) }
    var dismissedFirstTimeReg by remember { mutableStateOf(false) }

    // Immediately resume course checkout (e.g., SHAKTIMAN COURSE ₹5) after signing in
    LaunchedEffect(initialCheckoutCourse) {
        if (initialCheckoutCourse != null) {
            pendingCoursePayment = initialCheckoutCourse
            onConsumedInitialCheckout()
        }
    }

    val showFirstTimeRegistration = profile != null &&
        !profile.profileCompleted &&
        !dismissedFirstTimeReg &&
        pendingCoursePayment == null

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner, errorBanner) {
        val msg = errorBanner ?: statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanners()
        }
    }

    // Back button returns to Home from secondary tabs
    if (subScreen == SubScreen.NONE && currentTab != MainTab.HOME) {
        BackHandler { currentTab = MainTab.HOME }
    }

    data class NavDest(
        val tab: MainTab,
        val label: String,
        val selectedIcon: ImageVector,
        val unselectedIcon: ImageVector
    )

    val destinations = remember(strings) {
        listOf(
            NavDest(MainTab.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            NavDest(MainTab.LEARN, strings.navLearn, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
            NavDest(MainTab.TEST, strings.navTest, Icons.Filled.Quiz, Icons.Outlined.Quiz),
            NavDest(MainTab.PROGRESS, strings.navProgress, Icons.Filled.Analytics, Icons.Outlined.Analytics),
            NavDest(MainTab.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (subScreen == SubScreen.NONE) {
                    TopAppBar(
                        title = {
                            Text(
                                text = AppConstants.ACADEMY_SHORT_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldBright
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyPrimary,
                            titleContentColor = GoldBright,
                            actionIconContentColor = PureWhite
                        ),
                        actions = {
                            TextButton(
                                onClick = {
                                    onLanguageChange(
                                        if (language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
                                    )
                                },
                                modifier = Modifier.testTag("topbar_language_toggle")
                            ) {
                                Text(
                                    text = if (language == AppLanguage.EN) "বাংলা" else "EN",
                                    color = GoldBright,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            IconButton(
                                onClick = { onDarkThemeChange(!darkTheme) },
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle theme",
                                    tint = PureWhite
                                )
                            }
                            IconButton(
                                onClick = { subScreen = SubScreen.AI_ASSISTANT },
                                modifier = Modifier.testTag("topbar_ai_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "ALOR AI Assistant",
                                    tint = GoldBright
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && subScreen == SubScreen.NONE) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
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
                if (useNavRail && subScreen == SubScreen.NONE) {
                    NavigationRail {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Main Content Viewport (Adaptive max width on tablets/landscape)
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            when (subScreen) {
                                SubScreen.TALK_WITH_MENTOR -> MentorServiceScreen(
                                    enquiries = enquiries,
                                    feeInr = appConfig.mentorFeeInr,
                                    onBack = { subScreen = SubScreen.NONE },
                                    onStartMentorPayment = { showMentorPaymentSheet = true },
                                    onSubmitQuestion = { id, topic, q ->
                                        viewModel.submitVerifiedMentorQuestion(id, topic, q)
                                    }
                                )

                                SubScreen.MEMBERSHIP_CARD -> MembershipCardScreen(
                                    profile = profile,
                                    membership = membership,
                                    appConfig = appConfig,
                                    verificationResult = verificationResult,
                                    verificationChecked = verificationChecked,
                                    language = language,
                                    onBack = { subScreen = SubScreen.NONE },
                                    onApplyMembership = { name, cls, session, phone, photo, utr, shot ->
                                        viewModel.submitMembershipApplication(
                                            name, cls, session, phone, photo, utr, shot
                                        )
                                    },
                                    onVerifyToken = { viewModel.verifyQrToken(it) },
                                    onClearVerification = { viewModel.clearVerificationState() }
                                )

                                SubScreen.AI_ASSISTANT -> AiAssistantScreen(
                                    aiState = aiState,
                                    language = language,
                                    onBack = { subScreen = SubScreen.NONE },
                                    onSendPrompt = { viewModel.askAlorAi(it, language) }
                                )

                                SubScreen.ADMIN_DASHBOARD -> {
                                    if (isAdmin) {
                                        AdminDashboardScreen(
                                            adminData = adminData,
                                            courses = courses,
                                            appConfig = appConfig,
                                            onBack = { subScreen = SubScreen.NONE },
                                            onVerifyPayment = { pay, note -> viewModel.verifyPaymentAdmin(pay, note) },
                                            onRejectPayment = { pay, reason -> viewModel.rejectPaymentAdmin(pay, reason) },
                                            onRenewShaktiman = { viewModel.renewShaktimanAdmin(it) },
                                            onRespondMentor = { id, status, reply, ch ->
                                                viewModel.respondMentorEnquiryAdmin(id, status, reply, ch)
                                            },
                                            onUpdateMembershipPolicy = { days, label ->
                                                viewModel.updateMembershipPolicyAdmin(days, label)
                                            },
                                            onUpdateCoursePrice = { course, price ->
                                                viewModel.updateCoursePriceAdmin(course, price)
                                            },
                                            onPublishNotice = { title, msg, cat ->
                                                viewModel.publishNoticeAdmin(title, msg, cat)
                                            },
                                            onMarkAttendance = { student, status, mode ->
                                                viewModel.markAttendanceAdmin(student, status, mode)
                                            }
                                        )
                                    } else {
                                        subScreen = SubScreen.NONE
                                    }
                                }

                                SubScreen.NONE -> when (currentTab) {
                                    MainTab.HOME -> HomeScreen(
                                        isSignedIn = true,
                                        profile = profile,
                                        courses = courses,
                                        notices = notices,
                                        enrollments = enrollments,
                                        payments = payments,
                                        membership = membership,
                                        language = language,
                                        onSignInClick = {},
                                        onEnrolCourse = { pendingCoursePayment = it },
                                        onOpenTalkWithMentor = { subScreen = SubScreen.TALK_WITH_MENTOR },
                                        onOpenMembershipCard = { subScreen = SubScreen.MEMBERSHIP_CARD },
                                        onOpenAiAssistant = { subScreen = SubScreen.AI_ASSISTANT },
                                        onOpenTests = { currentTab = MainTab.TEST }
                                    )

                                    MainTab.LEARN -> LearnScreen(
                                        materials = materials,
                                        isShaktimanActive = viewModel.isShaktimanActive(),
                                        language = language,
                                        onRenewShaktiman = {
                                            courses.firstOrNull { it.category == "SHAKTIMAN" }?.let {
                                                pendingCoursePayment = it
                                            }
                                        },
                                        onOpenAiAssistant = { subScreen = SubScreen.AI_ASSISTANT }
                                    )

                                    MainTab.TEST -> TestScreen(
                                        language = language,
                                        onSubmitAttempt = { exam, c, w, u, onSaved ->
                                            viewModel.submitTestAttempt(exam, c, w, u, onSaved)
                                        }
                                    )

                                    MainTab.PROGRESS -> ProgressScreen(
                                        attempts = attempts,
                                        enrollments = enrollments,
                                        attendance = attendance,
                                        language = language,
                                        onRenewShaktiman = {
                                            courses.firstOrNull { it.category == "SHAKTIMAN" }?.let {
                                                pendingCoursePayment = it
                                            }
                                        }
                                    )

                                    MainTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        enrollments = enrollments,
                                        payments = payments,
                                        membership = membership,
                                        enquiries = enquiries,
                                        language = language,
                                        darkTheme = darkTheme,
                                        onLanguageChange = onLanguageChange,
                                        onDarkThemeChange = onDarkThemeChange,
                                        onSaveProfile = { n, em, ph, c, s, m, pic, pPh, pEm, addr ->
                                            viewModel.updateProfile(n, em, ph, c, s, m, pic, pPh, pEm, addr)
                                        },
                                        onLinkedAccountUpdated = { em, ph, msg ->
                                            viewModel.syncLinkedAccountContact(em, ph, msg)
                                        },
                                        onRenewShaktiman = {
                                            courses.firstOrNull { it.category == "SHAKTIMAN" }?.let {
                                                pendingCoursePayment = it
                                            }
                                        },
                                        onOpenMembershipCard = { subScreen = SubScreen.MEMBERSHIP_CARD },
                                        onOpenTalkWithMentor = { subScreen = SubScreen.TALK_WITH_MENTOR },
                                        onOpenAdminDashboard = {
                                            if (isAdmin) subScreen = SubScreen.ADMIN_DASHBOARD
                                        },
                                        onSignOut = {
                                            if (credentialManager != null) {
                                                signOut(credentialManager = credentialManager, scope = scope)
                                            } else {
                                                runCatching { Firebase.auth.signOut() }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // One-time Student Registration Form for newly authenticated students (never asks again once saved)
    if (showFirstTimeRegistration) {
        StudentRegistrationDialog(
            profile = profile,
            isFirstTimeRegistration = true,
            onDismiss = { dismissedFirstTimeReg = true },
            onSave = { name, email, phone, cls, session, mode, photo, parentPhone, parentEmail, address ->
                dismissedFirstTimeReg = true
                viewModel.updateProfile(name, email, phone, cls, session, mode, photo, parentPhone, parentEmail, address)
            }
        )
    }

    // Course / Shaktiman / Power Batch Manual UPI Payment Checkout Sheet
    pendingCoursePayment?.let { course ->
        ManualUpiPaymentSheet(
            title = course.title,
            subtitle = if (course.category == "SHAKTIMAN") {
                "SHAKTIMAN COURSE (Master Course) • Only ₹${course.priceInr} • 1 Calendar Month validity (Asia/Kolkata) begins upon Admin verification."
            } else {
                "${course.classLevel} • Session ${course.session} • Confirm class & session before submitting UTR."
            },
            amountInr = course.priceInr,
            onDismiss = { pendingCoursePayment = null },
            onSubmitUtr = { utr, screenshot ->
                viewModel.submitCoursePayment(course, utr, screenshot)
            }
        )
    }

    // Talk With Mentor ₹5 Manual UPI Payment Sheet
    if (showMentorPaymentSheet) {
        ManualUpiPaymentSheet(
            title = "Talk With Mentor — ${AppConstants.MENTOR_NAME}",
            subtitle = "Pay ₹${appConfig.mentorFeeInr} via UPI and submit UTR. Once verified by Admin, your consultation form unlocks.",
            amountInr = appConfig.mentorFeeInr,
            onDismiss = { showMentorPaymentSheet = false },
            onSubmitUtr = { utr, screenshot ->
                viewModel.submitMentorPayment(utr, screenshot)
            }
        )
    }
}
