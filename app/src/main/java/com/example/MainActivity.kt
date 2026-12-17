package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.Post
import com.example.data.PostStatus
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.data.WorkspaceRepository
import com.example.firebase.configureAppCheck
import com.example.ui.StudioViewModel
import com.example.ui.ai.AiCopilotViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.components.BrandLogo
import com.example.ui.components.PostNoteBottomBar
import com.example.ui.components.PostNoteNavRail
import com.example.ui.components.StudioTopHeader
import com.example.ui.components.TopTab
import com.example.ui.screens.AiAssistantsScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ApprovalsScreen
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.ClientPortalScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.ContentOverviewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IdeasBankScreen
import com.example.ui.screens.MediaLibraryScreen
import com.example.ui.screens.MoreMenuScreen
import com.example.ui.screens.MoreSubDestination
import com.example.ui.screens.PostComposerSheet
import com.example.ui.screens.PostDetailSheet
import com.example.ui.screens.PostDraftPrefill
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.PostNoteTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object ClientsRoute
@Serializable data object ContentRoute
@Serializable data object QueueRoute
@Serializable data object MoreRoute
@Serializable data class ClientPortalRoute(val clientId: String)
@Serializable data object ApprovalsRoute
@Serializable data object IdeasRoute
@Serializable data object AnalyticsRoute
@Serializable data object MediaRoute
@Serializable data object AiCopilotRoute
@Serializable data object TeamRoute
@Serializable data object BillingRoute
@Serializable data object SettingsRoute

private fun FirebaseAuth.authUserFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // STEP 1: Configure App Check with launch intent before any UI, ViewModel, or Firebase operations
        configureAppCheck(this, intent)

        setContent {
            val appContext = applicationContext
            val prefs = remember { ThemePreferences(appContext) }
            val themeMode by prefs.themeModeFlow.collectAsStateWithLifecycle(initialValue = "system")
            val windowSizeClass = calculateWindowSizeClass(this)
            val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

            val authFlow = remember { Firebase.auth.authUserFlow() }
            val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            PostNoteTheme(themeMode = themeMode) {
                val user = currentUser
                if (user == null) {
                    AuthScreen()
                } else {
                    key(user.uid) {
                        val repository = remember(user.uid) { WorkspaceRepository(appContext) }
                        val studioViewModel: StudioViewModel = viewModel(
                            key = user.uid,
                            factory = object : ViewModelProvider.Factory {
                                @Suppress("UNCHECKED_CAST")
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return StudioViewModel(appContext, repository, prefs, user.uid) as T
                                }
                            }
                        )
                        val aiViewModel: AiCopilotViewModel = viewModel(key = "ai_${user.uid}")

                        PostNoteStudioShell(
                            studioViewModel = studioViewModel,
                            aiViewModel = aiViewModel,
                            isExpanded = isExpanded,
                            onSignOutComplete = {
                                // Auth state listener transitions back to AuthScreen cleanly
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostNoteStudioShell(
    studioViewModel: StudioViewModel,
    aiViewModel: AiCopilotViewModel,
    isExpanded: Boolean,
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val workspacesState by studioViewModel.workspacesState.collectAsStateWithLifecycle()
    val activeWorkspace by studioViewModel.activeWorkspace.collectAsStateWithLifecycle()
    val clientsState by studioViewModel.clientsState.collectAsStateWithLifecycle()
    val postsState by studioViewModel.postsState.collectAsStateWithLifecycle()
    val campaignsState by studioViewModel.campaignsState.collectAsStateWithLifecycle()
    val ideasState by studioViewModel.ideasState.collectAsStateWithLifecycle()
    val mediaState by studioViewModel.mediaState.collectAsStateWithLifecycle()
    val membersState by studioViewModel.membersState.collectAsStateWithLifecycle()
    val notificationsState by studioViewModel.notificationsState.collectAsStateWithLifecycle()

    val myRole by studioViewModel.myRole.collectAsStateWithLifecycle()
    val isOnline by studioViewModel.isOnline.collectAsStateWithLifecycle()
    val isBootstrapping by studioViewModel.isBootstrapping.collectAsStateWithLifecycle()
    val themeMode by studioViewModel.themeMode.collectAsStateWithLifecycle()
    val waitingApprovals by studioViewModel.waitingApprovalsCount.collectAsStateWithLifecycle()
    val unreadNotifs by studioViewModel.unreadNotificationsCount.collectAsStateWithLifecycle()

    LaunchedEffect(studioViewModel) {
        studioViewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val workspaces = (workspacesState as? UiState.Success)?.data.orEmpty()
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val campaigns = (campaignsState as? UiState.Success)?.data.orEmpty()
    val ideas = (ideasState as? UiState.Success)?.data.orEmpty()
    val mediaAssets = (mediaState as? UiState.Success)?.data.orEmpty()
    val members = (membersState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()

    var inspectingPostId by remember { mutableStateOf<String?>(null) }
    var showComposer by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<Post?>(null) }
    var composerPrefill by remember { mutableStateOf<PostDraftPrefill?>(null) }

    val inspectingPost = remember(inspectingPostId, posts) {
        inspectingPostId?.let { id -> posts.firstOrNull { it.id == id } }
    }

    fun navigateTopTab(tab: TopTab) {
        val route: Any = when (tab) {
            TopTab.HOME -> HomeRoute
            TopTab.CLIENTS -> ClientsRoute
            TopTab.CONTENT -> ContentRoute
            TopTab.QUEUE -> QueueRoute
            TopTab.MORE -> MoreRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateMoreDestination(dest: MoreSubDestination) {
        val route: Any = when (dest) {
            MoreSubDestination.APPROVALS -> ApprovalsRoute
            MoreSubDestination.IDEAS -> IdeasRoute
            MoreSubDestination.ANALYTICS -> AnalyticsRoute
            MoreSubDestination.MEDIA -> MediaRoute
            MoreSubDestination.AI_COPILOT -> AiCopilotRoute
            MoreSubDestination.TEAM -> TeamRoute
            MoreSubDestination.BILLING -> BillingRoute
            MoreSubDestination.SETTINGS -> SettingsRoute
        }
        navController.navigate(route) { launchSingleTop = true }
    }

    val currentTopTab = when {
        currentRoute?.contains("ClientsRoute") == true -> TopTab.CLIENTS
        currentRoute?.contains("ContentRoute") == true -> TopTab.CONTENT
        currentRoute?.contains("QueueRoute") == true -> TopTab.QUEUE
        currentRoute?.contains("MoreRoute") == true -> TopTab.MORE
        else -> TopTab.HOME
    }

    val isMainTopLevel = currentRoute?.let { r ->
        r.contains("HomeRoute") || r.contains("ClientsRoute") ||
            r.contains("ContentRoute") || r.contains("QueueRoute") || r.contains("MoreRoute")
    } ?: true

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isMainTopLevel && !isExpanded,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(290.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrandLogo(large = false)
                    Text(
                        activeWorkspace?.name ?: "Studio",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalPostNoteColors.current.mutedText
                    )
                }
                HorizontalDivider(color = LocalPostNoteColors.current.cardBorder)
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Home Calendar") },
                    selected = currentTopTab == TopTab.HOME && isMainTopLevel,
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTopTab(TopTab.HOME)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("AI Copilot") },
                    selected = currentRoute?.contains("AiCopilotRoute") == true,
                    icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.AI_COPILOT)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Approvals ($waitingApprovals)") },
                    selected = currentRoute?.contains("ApprovalsRoute") == true,
                    icon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.APPROVALS)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Ideas Bank") },
                    selected = currentRoute?.contains("IdeasRoute") == true,
                    icon = { Icon(Icons.Filled.Lightbulb, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.IDEAS)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Analytics") },
                    selected = currentRoute?.contains("AnalyticsRoute") == true,
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.ANALYTICS)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Media Library") },
                    selected = currentRoute?.contains("MediaRoute") == true,
                    icon = { Icon(Icons.Filled.PermMedia, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.MEDIA)
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LocalPostNoteColors.current.cardBorder)
                NavigationDrawerItem(
                    label = { Text("Team & Workspaces") },
                    selected = currentRoute?.contains("TeamRoute") == true,
                    icon = { Icon(Icons.Filled.Group, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.TEAM)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Plans & Billing") },
                    selected = currentRoute?.contains("BillingRoute") == true,
                    icon = { Icon(Icons.Filled.CreditCard, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.BILLING)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Studio Settings") },
                    selected = currentRoute?.contains("SettingsRoute") == true,
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateMoreDestination(MoreSubDestination.SETTINGS)
                    }
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isMainTopLevel) {
                    StudioTopHeader(
                        workspaces = workspaces,
                        activeWorkspace = activeWorkspace,
                        isOnline = isOnline,
                        unreadNotifications = unreadNotifs,
                        notifications = notifications,
                        canEdit = myRole.canEdit(),
                        showDrawerButton = !isExpanded,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onSwitchWorkspace = studioViewModel::switchWorkspace,
                        onMarkAllRead = studioViewModel::markAllNotificationsRead,
                        onNotificationClick = { notif ->
                            inspectingPostId = notif.postId
                        },
                        onNewPostClick = {
                            editingPost = null
                            composerPrefill = PostDraftPrefill()
                            showComposer = true
                        }
                    )
                }
            },
            bottomBar = {
                if (isMainTopLevel && !isExpanded) {
                    PostNoteBottomBar(
                        currentTab = currentTopTab,
                        onSelectTab = ::navigateTopTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && isMainTopLevel) {
                    PostNoteNavRail(
                        currentTab = currentTopTab,
                        waitingApprovals = waitingApprovals,
                        onSelectTab = ::navigateTopTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        isBootstrapping && workspaces.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text("Setting up your PostNote studio...", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        workspacesState is UiState.Error -> {
                            val errMsg = (workspacesState as UiState.Error).message
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Couldn't connect to workspace", style = MaterialTheme.typography.titleLarge)
                                    Text(errMsg, style = MaterialTheme.typography.bodyMedium, color = LocalPostNoteColors.current.mutedText)
                                    Button(onClick = studioViewModel::retryBootstrap) { Text("Retry") }
                                }
                            }
                        }
                        else -> {
                            NavHost(
                                navController = navController,
                                startDestination = HomeRoute,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable<HomeRoute> {
                                    HomeScreen(
                                        clients = clients,
                                        posts = posts,
                                        myRole = myRole,
                                        onOpenPost = { post -> inspectingPostId = post.id },
                                        onNewPost = { dateStr ->
                                            editingPost = null
                                            composerPrefill = PostDraftPrefill(date = dateStr)
                                            showComposer = true
                                        },
                                        onBulkStatusChange = studioViewModel::bulkUpdateStatus,
                                        onBulkDelete = studioViewModel::bulkDeletePosts
                                    )
                                }
                                composable<ClientsRoute> {
                                    ClientsScreen(
                                        clients = clients,
                                        posts = posts,
                                        myRole = myRole,
                                        onOpenPortal = { client ->
                                            navController.navigate(ClientPortalRoute(client.id)) { launchSingleTop = true }
                                        },
                                        onNewPostForClient = { client ->
                                            editingPost = null
                                            composerPrefill = PostDraftPrefill(clientId = client.id)
                                            showComposer = true
                                        },
                                        onSaveClient = { id, name, handle, color, notes, links ->
                                            studioViewModel.saveClient(id, name, handle, color, notes, links)
                                        },
                                        onDeleteClient = studioViewModel::deleteClient,
                                        onCopyMessage = studioViewModel::notifyToast
                                    )
                                }
                                composable<ContentRoute> {
                                    ContentOverviewScreen(
                                        clients = clients,
                                        campaigns = campaigns,
                                        posts = posts,
                                        myRole = myRole,
                                        onOpenPost = { post -> inspectingPostId = post.id },
                                        onSaveCampaign = { id, name, client, desc, s, e, meta, links ->
                                            studioViewModel.saveCampaign(id, name, client, desc, s, e, meta, links)
                                        }
                                    )
                                }
                                composable<QueueRoute> {
                                    QueueScreen(
                                        clients = clients,
                                        posts = posts,
                                        myRole = myRole,
                                        onOpenPost = { post -> inspectingPostId = post.id },
                                        onBulkStatusChange = studioViewModel::bulkUpdateStatus,
                                        onBulkDelete = studioViewModel::bulkDeletePosts
                                    )
                                }
                                composable<MoreRoute> {
                                    MoreMenuScreen(
                                        waitingApprovalsCount = waitingApprovals,
                                        ideasCount = ideas.size,
                                        mediaCount = mediaAssets.size,
                                        teamCount = members.size,
                                        onNavigate = ::navigateMoreDestination
                                    )
                                }
                                composable<ClientPortalRoute> { entry ->
                                    val args = entry.toRoute<ClientPortalRoute>()
                                    val client = clients.firstOrNull { it.id == args.clientId }
                                    if (client == null) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text("Client portal unavailable")
                                        }
                                    } else {
                                        ClientPortalScreen(
                                            client = client,
                                            posts = posts,
                                            campaigns = campaigns,
                                            myRole = myRole,
                                            onBack = { navController.popBackStack() },
                                            onOpenPost = { post -> inspectingPostId = post.id },
                                            onApproveAll = studioViewModel::approveAllForClient
                                        )
                                    }
                                }
                                composable<ApprovalsRoute> {
                                    ApprovalsScreen(
                                        clients = clients,
                                        posts = posts,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onOpenPost = { post -> inspectingPostId = post.id },
                                        onApprovePost = { post -> studioViewModel.updatePostStatus(post, PostStatus.APPROVED) },
                                        onApproveAllForClient = studioViewModel::approveAllForClient
                                    )
                                }
                                composable<IdeasRoute> {
                                    IdeasBankScreen(
                                        clients = clients,
                                        ideas = ideas,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onSaveIdea = { id, title, desc, client, cat ->
                                            studioViewModel.saveIdea(id, title, desc, client, cat)
                                        },
                                        onDeleteIdea = studioViewModel::deleteIdea,
                                        onConvertToPost = { idea ->
                                            editingPost = null
                                            composerPrefill = PostDraftPrefill(
                                                clientId = idea.clientId,
                                                title = idea.title,
                                                caption = idea.description,
                                                category = idea.postCategory
                                            )
                                            showComposer = true
                                        }
                                    )
                                }
                                composable<AnalyticsRoute> {
                                    AnalyticsScreen(
                                        clients = clients,
                                        posts = posts,
                                        onBack = { navController.popBackStack() },
                                        onOpenPost = { post -> inspectingPostId = post.id }
                                    )
                                }
                                composable<MediaRoute> {
                                    MediaLibraryScreen(
                                        clients = clients,
                                        mediaAssets = mediaAssets,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onUploadPickedMedia = { uri, client, title ->
                                            studioViewModel.addMediaFromPicker(uri, client, title)
                                        },
                                        onAddMediaUrl = { title, url, type, client ->
                                            studioViewModel.addMediaFromUrl(title, url, type, client)
                                        },
                                        onUseInPost = { attachment ->
                                            editingPost = null
                                            composerPrefill = PostDraftPrefill(
                                                title = attachment.title,
                                                media = listOf(attachment)
                                            )
                                            showComposer = true
                                        }
                                    )
                                }
                                composable<AiCopilotRoute> {
                                    AiAssistantsScreen(
                                        aiViewModel = aiViewModel,
                                        clients = clients,
                                        posts = posts,
                                        campaigns = campaigns,
                                        ideas = ideas,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onCreatePostFromDraft = { title, caption ->
                                            editingPost = null
                                            composerPrefill = PostDraftPrefill(title = title, caption = caption)
                                            showComposer = true
                                        },
                                        onToast = studioViewModel::notifyToast
                                    )
                                }
                                composable<TeamRoute> {
                                    TeamScreen(
                                        workspaces = workspaces,
                                        activeWorkspace = activeWorkspace,
                                        members = members,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onSwitchWorkspace = studioViewModel::switchWorkspace,
                                        onInviteMember = { email, name, role ->
                                            studioViewModel.inviteMember(email, name, role)
                                        },
                                        onUpdateRole = studioViewModel::updateMemberRole,
                                        onRemoveMember = studioViewModel::removeMember
                                    )
                                }
                                composable<BillingRoute> {
                                    BillingScreen(
                                        activeWorkspace = activeWorkspace,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onSelectPlan = { planId, interval, currency ->
                                            studioViewModel.updateSubscription(planId, interval, currency)
                                        }
                                    )
                                }
                                composable<SettingsRoute> {
                                    SettingsScreen(
                                        activeWorkspace = activeWorkspace,
                                        themeMode = themeMode,
                                        myRole = myRole,
                                        onBack = { navController.popBackStack() },
                                        onSetThemeMode = studioViewModel::setThemeMode,
                                        onUpdateWorkspaceProfile = studioViewModel::updateWorkspaceProfile,
                                        onOpenTeam = { navigateMoreDestination(MoreSubDestination.TEAM) },
                                        onOpenBilling = { navigateMoreDestination(MoreSubDestination.BILLING) },
                                        onSignOut = {
                                            scope.launch {
                                                runCatching {
                                                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                                                }
                                                studioViewModel.signOutSafely(onSignOutComplete)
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

    inspectingPost?.let { post ->
        PostDetailSheet(
            post = post,
            myRole = myRole,
            onDismiss = { inspectingPostId = null },
            onEdit = {
                editingPost = post
                composerPrefill = null
                inspectingPostId = null
                showComposer = true
            },
            onUpdateStatus = { newStatus, comment ->
                studioViewModel.updatePostStatus(post, newStatus, comment)
            },
            onAddComment = { comment ->
                studioViewModel.addPostComment(post, comment, isClientPortal = currentRoute?.contains("ClientPortalRoute") == true)
            },
            onDelete = {
                studioViewModel.deletePost(post) { inspectingPostId = null }
            }
        )
    }

    if (showComposer) {
        PostComposerSheet(
            editingPost = editingPost,
            prefill = composerPrefill,
            clients = clients,
            campaigns = campaigns,
            myRole = myRole,
            onDismiss = {
                showComposer = false
                editingPost = null
                composerPrefill = null
            },
            onQuickAddClient = { name, onCreated ->
                studioViewModel.saveClient(
                    clientId = null,
                    name = name,
                    handle = "@${name.lowercase().replace(" ", "")}",
                    color = "#C44D34",
                    notes = "",
                    socialLinks = emptyList(),
                    onSaved = onCreated
                )
            },
            onAttachPickedMedia = { uri, client, onAttached ->
                studioViewModel.addMediaFromPicker(uri, client, null, onAttached)
            },
            onSave = { postId, client, campaign, date, status, category, platform, title, caption, media, activity ->
                studioViewModel.savePost(
                    postId = postId,
                    client = client,
                    campaign = campaign,
                    date = date,
                    status = status,
                    category = category,
                    platform = platform,
                    title = title,
                    caption = caption,
                    media = media,
                    existingActivity = activity,
                    onSuccess = {
                        showComposer = false
                        editingPost = null
                        composerPrefill = null
                    }
                )
            }
        )
    }
}
