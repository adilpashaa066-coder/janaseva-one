package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.CategoryTab
import com.example.data.GeminiAiRepository
import com.example.data.JanasevaRepository
import com.example.data.LocalPrefsStore
import com.example.data.SchemeItem
import com.example.data.VerifiedSeedData
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.firebase.performSignOut
import com.example.ui.admin.AdminCentreScreen
import com.example.ui.admin.ConfirmDeleteDialog
import com.example.ui.admin.SchemeEditorDialog
import com.example.ui.business.BusinessChatbotScreen
import com.example.ui.business.BusinessExpertHelpScreen
import com.example.ui.business.BusinessHomeScreen
import com.example.ui.business.BusinessSchemesScreen
import com.example.ui.components.ProfileSheet
import com.example.ui.components.SchemeDetailSheet
import com.example.ui.components.ZoneBottomNavBar
import com.example.ui.components.ZoneTopBar
import com.example.ui.components.paletteFor
import com.example.ui.farmer.FarmerChatbotScreen
import com.example.ui.farmer.FarmerExpertHelpScreen
import com.example.ui.farmer.FarmerHomeScreen
import com.example.ui.farmer.FarmerSchemesScreen
import com.example.ui.labour.LabourChatbotScreen
import com.example.ui.labour.LabourExpertHelpScreen
import com.example.ui.labour.LabourHomeScreen
import com.example.ui.labour.LabourSchemesScreen
import com.example.ui.starting.CategorySelectionScreen
import com.example.ui.starting.ProfileSetupScreen
import com.example.ui.starting.SplashLoginScreen
import com.example.ui.theme.GlobalBackground
import com.example.ui.theme.GlobalPrimary
import com.example.ui.theme.JanasevaTheme
import com.example.ui.women.WomenChatbotScreen
import com.example.ui.women.WomenExpertHelpScreen
import com.example.ui.women.WomenHomeScreen
import com.example.ui.women.WomenSchemesScreen
import com.example.viewmodel.AppRoute
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured before any Firebase service call or ViewModel creation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            JanasevaTheme {
                JanasevaRoot()
            }
        }
    }
}

@Composable
private fun JanasevaRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val localPrefs = remember(context) { LocalPrefsStore(context.applicationContext) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var splashLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var autoSignInAttempted by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (!autoSignInAttempted && Firebase.auth.currentUser == null) {
            autoSignInAttempted = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { /* User stays on SplashLoginScreen to tap Sign In */ },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        SplashLoginScreen(
            selectedLanguage = splashLanguage,
            onLanguageSelected = { lang ->
                splashLanguage = lang
                scope.launch { localPrefs.savePreferredLanguage(lang) }
            },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedApp(
                uid = user.uid,
                displayName = user.displayName.orEmpty(),
                credentialManager = credentialManager,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    uid: String,
    displayName: String,
    credentialManager: CredentialManager,
    onSignedOut: () -> Unit
) {
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val viewModel: MainViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    uid = uid,
                    repository = JanasevaRepository(appContext),
                    aiRepository = GeminiAiRepository(),
                    localPrefs = LocalPrefsStore(appContext)
                )
            }
        }
    )

    val route by viewModel.currentRoute.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val language by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val chatUiState by viewModel.chatUiState.collectAsStateWithLifecycle()
    val cloudSchemes by viewModel.cloudSchemes.collectAsStateWithLifecycle()
    val cloudExperts by viewModel.cloudExperts.collectAsStateWithLifecycle()
    val cloudNotifications by viewModel.cloudNotifications.collectAsStateWithLifecycle()
    val savedSchemes by viewModel.savedSchemes.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val myInquiries by viewModel.myInquiries.collectAsStateWithLifecycle()

    // Admin streams
    val adminBusy by viewModel.adminBusy.collectAsStateWithLifecycle()
    val adminMessage by viewModel.adminMessage.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminInquiries by viewModel.adminInquiries.collectAsStateWithLifecycle()
    val adminProposals by viewModel.adminSchemeUpdates.collectAsStateWithLifecycle()
    val adminAuditLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()

    var selectedSchemeDetail by remember { mutableStateOf<SchemeItem?>(null) }
    var inlineEditScheme by remember { mutableStateOf<SchemeItem?>(null) }
    var inlineDeleteScheme by remember { mutableStateOf<SchemeItem?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    fun reactiveSchemes(category: CategoryKey): List<SchemeItem> {
        val remote = cloudSchemes.filter { it.category == category.key }
        return if (remote.isNotEmpty()) remote else VerifiedSeedData.schemesFor(category)
    }

    fun reactiveExperts(category: CategoryKey) =
        cloudExperts.filter { it.category == category.key }
            .ifEmpty { VerifiedSeedData.expertsFor(category) }

    fun reactiveNotifications(category: CategoryKey) =
        cloudNotifications.filter { it.category == "all" || it.category == category.key }
            .ifEmpty { VerifiedSeedData.defaultNotificationsFor(category) }

    val activeRoute = route
    if (activeRoute == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GlobalBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = GlobalPrimary,
                strokeWidth = 3.dp
            )
        }
        return
    }

    when (activeRoute) {
        AppRoute.ProfileSetup -> {
            val canGoBack = profile?.profileComplete == true
            ProfileSetupScreen(
                existingProfile = profile,
                defaultName = displayName,
                selectedLanguage = language,
                isSaving = isSaving,
                canGoBack = canGoBack,
                onBack = {
                    val existingCat = CategoryKey.fromKey(profile?.selectedCategory)
                    if (existingCat != null) viewModel.switchTab(existingCat, CategoryTab.HOME)
                    else viewModel.navigateToCategorySelection()
                },
                onLanguageSelected = { viewModel.setLanguage(it) },
                onSave = { name, age, gender, occ, state, dist, lang ->
                    viewModel.saveProfileAndContinue(
                        fullName = name,
                        age = age,
                        gender = gender,
                        occupation = occ,
                        state = state,
                        district = dist,
                        language = lang,
                        returnToWorkspace = canGoBack
                    )
                }
            )
        }

        AppRoute.CategorySelection -> {
            CategorySelectionScreen(
                language = language,
                isAdminUser = viewModel.isAdminUser,
                onEditProfile = { viewModel.navigateToProfileSetup() },
                onSelectCategory = { viewModel.selectCategory(it) },
                onOpenAdminCentre = { viewModel.navigateToAdminCentre() }
            )
        }

        AppRoute.AdminCentre -> {
            val allSchemes = cloudSchemes.ifEmpty { VerifiedSeedData.allSchemes }
            val allExperts = cloudExperts.ifEmpty { VerifiedSeedData.allExperts }
            val allNotifications = cloudNotifications.ifEmpty {
                CategoryKey.entries.flatMap { VerifiedSeedData.defaultNotificationsFor(it) }
            }
            AdminCentreScreen(
                isAdminUser = viewModel.isAdminUser,
                adminBusy = adminBusy,
                adminMessage = adminMessage,
                schemes = allSchemes,
                experts = allExperts,
                users = adminUsers,
                proposals = adminProposals,
                inquiries = adminInquiries,
                notifications = allNotifications,
                auditLogs = adminAuditLogs,
                onBack = {
                    val existingCat = CategoryKey.fromKey(profile?.selectedCategory)
                    if (existingCat != null) viewModel.switchTab(existingCat, CategoryTab.HOME)
                    else viewModel.navigateToCategorySelection()
                },
                onDismissMessage = { viewModel.clearAdminMessage() },
                onSeedCatalog = { viewModel.adminSeedCatalog() },
                onSaveScheme = { viewModel.adminSaveScheme(it) },
                onDeleteScheme = { viewModel.adminDeleteScheme(it) },
                onSaveExpert = { viewModel.adminSaveExpert(it) },
                onDeleteExpert = { viewModel.adminDeleteExpert(it) },
                onRunAiMonitor = { viewModel.adminRunAiSchemeMonitor(it) },
                onReviewProposal = { id, approved -> viewModel.adminReviewProposal(id, approved) },
                onDeleteProposal = { id -> viewModel.adminDeleteProposal(id) },
                onDraftInquiryReply = { viewModel.adminDraftInquiryReply(it) },
                onApproveInquiryReply = { id, reply -> viewModel.adminApproveInquiryReply(id, reply) },
                onDeleteInquiry = { id -> viewModel.adminDeleteInquiry(id) },
                onPublishNotification = { cat, title, body -> viewModel.adminPublishNotification(cat, title, body) },
                onUpdateNotification = { id, cat, title, body -> viewModel.adminUpdateNotification(id, cat, title, body) },
                onDeleteNotification = { id -> viewModel.adminDeleteNotification(id) }
            )
        }

        is AppRoute.CategoryWorkspace -> {
            val category = activeRoute.category
            val tab = activeRoute.tab
            val palette = paletteFor(category)
            val zoneSchemes = reactiveSchemes(category)
            val zoneExperts = reactiveExperts(category)
            val zoneNotifications = reactiveNotifications(category)
            val locationLabel = listOfNotNull(
                profile?.district?.takeIf { it.isNotBlank() },
                profile?.state?.takeIf { it.isNotBlank() }
            ).joinToString(", ").ifBlank { category.displayName }

            val zoneIcon = when (category) {
                CategoryKey.FARMER -> Icons.Rounded.Agriculture
                CategoryKey.WOMEN -> Icons.Rounded.Diversity3
                CategoryKey.BUSINESS -> Icons.Rounded.Storefront
                CategoryKey.LABOUR -> Icons.Rounded.Engineering
            }

            if (tab != CategoryTab.HOME) {
                BackHandler { viewModel.switchTab(category, CategoryTab.HOME) }
            }

            Scaffold(
                containerColor = palette.bg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Box(modifier = Modifier.background(palette.bg).statusBarsPadding()) {
                        ZoneTopBar(
                            zoneTitle = category.zoneTitle,
                            locationLabel = locationLabel,
                            icon = zoneIcon,
                            palette = palette,
                            language = language,
                            isAdminUser = viewModel.isAdminUser,
                            onAdminClick = { viewModel.navigateToAdminCentre() },
                            onSwitchClick = { viewModel.navigateToCategorySelection() },
                            onProfileClick = { showProfileSheet = true }
                        )
                    }
                },
                bottomBar = {
                    ZoneBottomNavBar(
                        category = category,
                        selectedTab = tab,
                        language = language,
                        onSelectTab = { viewModel.switchTab(category, it) }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (category) {
                        CategoryKey.FARMER -> when (tab) {
                            CategoryTab.HOME -> FarmerHomeScreen(
                                profile = profile,
                                language = language,
                                schemes = zoneSchemes,
                                notifications = zoneNotifications,
                                onExploreSchemes = { viewModel.switchTab(category, CategoryTab.SCHEMES) },
                                onOpenScheme = { selectedSchemeDetail = it }
                            )
                            CategoryTab.SCHEMES -> FarmerSchemesScreen(
                                schemes = zoneSchemes,
                                savedSchemes = savedSchemes,
                                onOpenScheme = { selectedSchemeDetail = it },
                                onToggleSave = { viewModel.toggleSaveScheme(it) }
                            )
                            CategoryTab.CHATBOT -> FarmerChatbotScreen(
                                language = language,
                                messages = chatMessages,
                                chatUiState = chatUiState,
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onSendMessage = { viewModel.sendChatMessage(category, it) }
                            )
                            CategoryTab.EXPERT_HELP -> FarmerExpertHelpScreen(
                                language = language,
                                experts = zoneExperts
                            )
                        }

                        CategoryKey.WOMEN -> when (tab) {
                            CategoryTab.HOME -> WomenHomeScreen(
                                profile = profile,
                                language = language,
                                schemes = zoneSchemes,
                                notifications = zoneNotifications,
                                onExploreSchemes = { viewModel.switchTab(category, CategoryTab.SCHEMES) },
                                onOpenScheme = { selectedSchemeDetail = it }
                            )
                            CategoryTab.SCHEMES -> WomenSchemesScreen(
                                schemes = zoneSchemes,
                                savedSchemes = savedSchemes,
                                onOpenScheme = { selectedSchemeDetail = it },
                                onToggleSave = { viewModel.toggleSaveScheme(it) }
                            )
                            CategoryTab.CHATBOT -> WomenChatbotScreen(
                                language = language,
                                messages = chatMessages,
                                chatUiState = chatUiState,
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onSendMessage = { viewModel.sendChatMessage(category, it) }
                            )
                            CategoryTab.EXPERT_HELP -> WomenExpertHelpScreen(
                                language = language,
                                experts = zoneExperts
                            )
                        }

                        CategoryKey.BUSINESS -> when (tab) {
                            CategoryTab.HOME -> BusinessHomeScreen(
                                profile = profile,
                                language = language,
                                schemes = zoneSchemes,
                                notifications = zoneNotifications,
                                onExploreSchemes = { viewModel.switchTab(category, CategoryTab.SCHEMES) },
                                onOpenScheme = { selectedSchemeDetail = it }
                            )
                            CategoryTab.SCHEMES -> BusinessSchemesScreen(
                                schemes = zoneSchemes,
                                savedSchemes = savedSchemes,
                                onOpenScheme = { selectedSchemeDetail = it },
                                onToggleSave = { viewModel.toggleSaveScheme(it) }
                            )
                            CategoryTab.CHATBOT -> BusinessChatbotScreen(
                                language = language,
                                messages = chatMessages,
                                chatUiState = chatUiState,
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onSendMessage = { viewModel.sendChatMessage(category, it) }
                            )
                            CategoryTab.EXPERT_HELP -> BusinessExpertHelpScreen(
                                language = language,
                                experts = zoneExperts
                            )
                        }

                        CategoryKey.LABOUR -> when (tab) {
                            CategoryTab.HOME -> LabourHomeScreen(
                                profile = profile,
                                language = language,
                                schemes = zoneSchemes,
                                notifications = zoneNotifications,
                                onExploreSchemes = { viewModel.switchTab(category, CategoryTab.SCHEMES) },
                                onOpenScheme = { selectedSchemeDetail = it }
                            )
                            CategoryTab.SCHEMES -> LabourSchemesScreen(
                                schemes = zoneSchemes,
                                savedSchemes = savedSchemes,
                                onOpenScheme = { selectedSchemeDetail = it },
                                onToggleSave = { viewModel.toggleSaveScheme(it) }
                            )
                            CategoryTab.CHATBOT -> LabourChatbotScreen(
                                language = language,
                                messages = chatMessages,
                                chatUiState = chatUiState,
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onSendMessage = { viewModel.sendChatMessage(category, it) }
                            )
                            CategoryTab.EXPERT_HELP -> LabourExpertHelpScreen(
                                language = language,
                                experts = zoneExperts
                            )
                        }
                    }
                }
            }

            selectedSchemeDetail?.let { scheme ->
                SchemeDetailSheet(
                    scheme = scheme,
                    palette = palette,
                    language = language,
                    isSaved = savedSchemes.any { it.schemeId == scheme.stableId },
                    isAdminUser = viewModel.isAdminUser,
                    onAdminEdit = {
                        selectedSchemeDetail = null
                        inlineEditScheme = scheme
                    },
                    onAdminDelete = {
                        selectedSchemeDetail = null
                        inlineDeleteScheme = scheme
                    },
                    onToggleSave = { viewModel.toggleSaveScheme(scheme) },
                    onDismiss = { selectedSchemeDetail = null }
                )
            }

            inlineEditScheme?.let { target ->
                SchemeEditorDialog(
                    initial = target,
                    onSave = { updated ->
                        viewModel.adminSaveScheme(updated)
                        inlineEditScheme = null
                    },
                    onDismiss = { inlineEditScheme = null }
                )
            }

            inlineDeleteScheme?.let { target ->
                ConfirmDeleteDialog(
                    title = "Delete Scheme?",
                    message = "Remove \"${target.title}\" from the verified catalog?",
                    onConfirm = {
                        viewModel.adminDeleteScheme(target)
                        inlineDeleteScheme = null
                    },
                    onDismiss = { inlineDeleteScheme = null }
                )
            }

            if (showProfileSheet) {
                ProfileSheet(
                    profile = profile,
                    currentCategory = category,
                    language = language,
                    savedSchemes = savedSchemes,
                    myInquiries = myInquiries,
                    isAdminUser = viewModel.isAdminUser,
                    onEditProfile = { viewModel.navigateToProfileSetup() },
                    onSwitchCategory = { viewModel.navigateToCategorySelection() },
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onSubmitInquiry = { cat, q -> viewModel.submitInquiry(cat, q) },
                    onOpenAdminCentre = { viewModel.navigateToAdminCentre() },
                    onSignOut = {
                        performSignOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { onSignedOut() }
                        )
                    },
                    onDismiss = { showProfileSheet = false }
                )
            }
        }
    }
}
