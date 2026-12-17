package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Campaign
import com.example.data.CampaignExternalLink
import com.example.data.Client
import com.example.data.ClientSocialLink
import com.example.data.Idea
import com.example.data.MediaAsset
import com.example.data.Post
import com.example.data.PostActivityEntry
import com.example.data.PostCategory
import com.example.data.PostMediaAttachment
import com.example.data.PostStatus
import com.example.data.SocialPlatform
import com.example.data.StudioNotification
import com.example.data.TeamMember
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.data.Workspace
import com.example.data.WorkspaceRepository
import com.example.data.WorkspaceRole
import com.example.firebase.toUserMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
    private val appContext: Context,
    private val repository: WorkspaceRepository,
    private val prefs: ThemePreferences,
    val currentUserId: String
) : ViewModel() {

    private val _selectedWorkspaceId = MutableStateFlow<String?>(null)
    val selectedWorkspaceId: StateFlow<String?> = _selectedWorkspaceId.asStateFlow()

    private val _isOnline = MutableStateFlow(checkCurrentlyOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val themeMode: StateFlow<String> = prefs.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "system")

    val workspacesState: StateFlow<UiState<List<Workspace>>> = repository.observeWorkspaces()
        .map<List<Workspace>, UiState<List<Workspace>>> { UiState.Success(it) }
        .catch { err ->
            val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && err is CancellationException) throw err
            emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Unable to load workspaces."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val activeWorkspaceId: StateFlow<String?> = combine(
        _selectedWorkspaceId,
        prefs.activeWorkspaceIdFlow,
        workspacesState
    ) { explicitId, savedId, wsState ->
        val available = (wsState as? UiState.Success)?.data.orEmpty()
        when {
            explicitId != null && available.any { it.id == explicitId } -> explicitId
            savedId != null && available.any { it.id == savedId } -> savedId
            else -> available.firstOrNull()?.id ?: explicitId
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val activeWorkspace: StateFlow<Workspace?> = combine(
        activeWorkspaceId,
        workspacesState
    ) { activeId, wsState ->
        val list = (wsState as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val clientsState: StateFlow<UiState<List<Client>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeClients(wsId)
                .map<List<Client>, UiState<List<Client>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load clients."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val postsState: StateFlow<UiState<List<Post>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observePosts(wsId)
                .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load posts."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val campaignsState: StateFlow<UiState<List<Campaign>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeCampaigns(wsId)
                .map<List<Campaign>, UiState<List<Campaign>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load campaigns."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val ideasState: StateFlow<UiState<List<Idea>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeIdeas(wsId)
                .map<List<Idea>, UiState<List<Idea>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load ideas."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val mediaState: StateFlow<UiState<List<MediaAsset>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeMedia(wsId)
                .map<List<MediaAsset>, UiState<List<MediaAsset>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load media library."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val membersState: StateFlow<UiState<List<TeamMember>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeMembers(wsId)
                .map<List<TeamMember>, UiState<List<TeamMember>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load members."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<StudioNotification>>> = activeWorkspaceId
        .flatMapLatest { wsId ->
            if (wsId.isNullOrBlank()) flowOf(UiState.Loading)
            else repository.observeNotifications(wsId)
                .map<List<StudioNotification>, UiState<List<StudioNotification>>> { UiState.Success(it) }
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    emit(UiState.Error(fsErr?.toUserMessage() ?: err.message ?: "Failed to load notifications."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val myRole: StateFlow<WorkspaceRole> = combine(activeWorkspace, membersState) { ws, mState ->
        if (ws?.ownerId == currentUserId) return@combine WorkspaceRole.OWNER
        val members = (mState as? UiState.Success)?.data.orEmpty()
        members.firstOrNull { it.userId == currentUserId && it.status == "active" }?.workspaceRole
            ?: WorkspaceRole.EDITOR
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkspaceRole.OWNER)

    val waitingApprovalsCount: StateFlow<Int> = postsState
        .map { state -> (state as? UiState.Success)?.data?.count { it.postStatus == PostStatus.IN_REVIEW } ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val unreadNotificationsCount: StateFlow<Int> = notificationsState
        .map { state -> (state as? UiState.Success)?.data?.count { !it.read } ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentlyOnline()
        }
    }

    init {
        registerNetworkObserver()
        bootstrapWorkspace()
    }

    private fun checkCurrentlyOnline(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun registerNetworkObserver() {
        try {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager?.registerNetworkCallback(req, networkCallback)
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }

    private fun bootstrapWorkspace() {
        viewModelScope.launch {
            _isBootstrapping.value = true
            val res = repository.ensurePersonalWorkspaceAndClaimInvites()
            res.onSuccess { personalId ->
                if (_selectedWorkspaceId.value == null) {
                    _selectedWorkspaceId.value = personalId
                }
            }.onFailure { err ->
                notifyToast(err.message ?: "Unable to initialize workspace.")
            }
            _isBootstrapping.value = false
        }
    }

    fun retryBootstrap() = bootstrapWorkspace()

    fun switchWorkspace(workspaceId: String) {
        viewModelScope.launch {
            _selectedWorkspaceId.value = workspaceId
            prefs.setActiveWorkspaceId(workspaceId)
            notifyToast("Switched studio workspace")
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
        }
    }

    fun updateWorkspaceProfile(name: String, ownerName: String) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.updateWorkspaceSettings(
                workspaceId = ws.id,
                name = name,
                ownerName = ownerName
            ).onSuccess {
                notifyToast("Studio settings updated")
            }.onFailure {
                notifyToast(it.message ?: "Failed to update settings")
            }
        }
    }

    fun updateSubscription(planId: String, interval: String, currency: String) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.updateWorkspaceSettings(
                workspaceId = ws.id,
                planId = planId,
                billingInterval = interval,
                currency = currency
            ).onSuccess {
                notifyToast("Updated workspace billing preferences")
            }.onFailure {
                notifyToast(it.message ?: "Unable to update billing plan")
            }
        }
    }

    fun saveClient(
        clientId: String?,
        name: String,
        handle: String,
        color: String,
        notes: String,
        socialLinks: List<ClientSocialLink>,
        onSaved: (String) -> Unit = {}
    ) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            val primaryUrl = socialLinks.firstOrNull { it.url.isNotBlank() }?.url
            repository.saveClient(
                workspace = ws,
                clientId = clientId,
                name = name,
                handle = handle,
                color = color,
                notes = notes,
                socialUrl = primaryUrl,
                socialLinks = socialLinks
            ).onSuccess { savedId ->
                notifyToast(if (clientId == null) "Added $name to studio" else "Updated $name")
                onSaved(savedId)
            }.onFailure {
                notifyToast(it.message ?: "Could not save client")
            }
        }
    }

    fun deleteClient(client: Client) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.deleteClient(ws.id, client.id)
                .onSuccess { notifyToast("Removed ${client.name}") }
                .onFailure { notifyToast(it.message ?: "Only Owner or Admin can remove clients") }
        }
    }

    fun savePost(
        postId: String?,
        client: Client,
        campaign: Campaign?,
        date: String,
        status: PostStatus,
        category: PostCategory,
        platform: SocialPlatform,
        title: String,
        caption: String,
        media: List<PostMediaAttachment>,
        existingActivity: List<PostActivityEntry>,
        onSuccess: () -> Unit = {}
    ) {
        val ws = activeWorkspace.value ?: return
        val role = myRole.value
        val user = Firebase.auth.currentUser
        val actorName = user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email?.substringBefore("@") ?: "Studio Team"
        val actorEmail = user?.email.orEmpty()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        val nextActivity = if (postId == null) {
            listOf(
                PostActivityEntry(
                    id = "act_${UUID.randomUUID().toString().take(8)}",
                    type = if (status == PostStatus.IN_REVIEW) "submitted_for_review" else "created",
                    actorName = actorName,
                    actorEmail = actorEmail,
                    actorRole = role.label,
                    timestamp = today,
                    details = if (status == PostStatus.IN_REVIEW) "Created & submitted for review" else "Created draft post"
                )
            )
        } else {
            existingActivity + PostActivityEntry(
                id = "act_${UUID.randomUUID().toString().take(8)}",
                type = "edited",
                actorName = actorName,
                actorEmail = actorEmail,
                actorRole = role.label,
                timestamp = today,
                details = "Updated post details (${status.label})"
            )
        }

        viewModelScope.launch {
            repository.savePost(
                workspace = ws,
                postId = postId,
                client = client,
                campaignId = campaign?.id,
                campaignName = campaign?.name,
                date = date,
                status = status,
                category = category,
                platform = platform,
                title = title,
                caption = caption,
                media = media,
                activityLog = nextActivity,
                actorRole = role
            ).onSuccess { savedId ->
                if (status == PostStatus.IN_REVIEW) {
                    repository.pushNotification(
                        workspace = ws,
                        postId = savedId,
                        postTitle = title,
                        clientName = client.name,
                        type = "submitted_for_review",
                        message = "$actorName submitted \"$title\" for review",
                        comment = null,
                        targetSummary = "${platform.label} • $date"
                    )
                }
                notifyToast(if (postId == null) "Post added to calendar" else "Post updated")
                onSuccess()
            }.onFailure {
                notifyToast(it.message ?: "Unable to save post")
            }
        }
    }

    fun updatePostStatus(post: Post, newStatus: PostStatus, comment: String = "") {
        val ws = activeWorkspace.value ?: return
        val role = myRole.value
        if ((newStatus == PostStatus.APPROVED || newStatus == PostStatus.SCHEDULED) && !role.canApprove()) {
            notifyToast("Only Owner, Admin, or Manager can approve or schedule posts.")
            return
        }
        val user = Firebase.auth.currentUser
        val actorName = user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email?.substringBefore("@") ?: "Studio Member"
        val actorEmail = user?.email.orEmpty()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        val actionType = when {
            newStatus == PostStatus.APPROVED -> "approved"
            newStatus == PostStatus.PLANNED && post.postStatus == PostStatus.IN_REVIEW -> "changes_requested"
            newStatus == PostStatus.IN_REVIEW -> "submitted_for_review"
            else -> "status_changed"
        }

        val entry = PostActivityEntry(
            id = "act_${UUID.randomUUID().toString().take(8)}",
            type = actionType,
            actorName = actorName,
            actorEmail = actorEmail,
            actorRole = role.label,
            timestamp = today,
            comment = comment.trim(),
            details = "Moved ${post.postStatus.label} → ${newStatus.label}"
        )

        viewModelScope.launch {
            repository.updatePostStatusAndActivity(
                workspaceId = ws.id,
                postId = post.id,
                newStatus = newStatus,
                updatedActivity = post.parsedActivityLog() + entry
            ).onSuccess {
                val notifType = when (actionType) {
                    "approved" -> "approved"
                    "changes_requested" -> "changes_requested"
                    "submitted_for_review" -> "submitted_for_review"
                    else -> null
                }
                if (notifType != null) {
                    repository.pushNotification(
                        workspace = ws,
                        postId = post.id,
                        postTitle = post.title,
                        clientName = post.clientName,
                        type = notifType,
                        message = when (notifType) {
                            "approved" -> "$actorName approved \"${post.title}\""
                            "changes_requested" -> "$actorName requested changes on \"${post.title}\""
                            else -> "$actorName submitted \"${post.title}\" for review"
                        },
                        comment = comment.trim().takeIf { it.isNotBlank() },
                        targetSummary = "${post.platform} • ${post.date}"
                    )
                }
                notifyToast("Marked ${newStatus.label}")
            }.onFailure {
                notifyToast(it.message ?: "Failed to update post status")
            }
        }
    }

    fun approveAllForClient(posts: List<Post>) {
        if (!myRole.value.canApprove()) {
            notifyToast("Only Owner, Admin, or Manager can bulk approve.")
            return
        }
        viewModelScope.launch {
            posts.filter { it.postStatus == PostStatus.IN_REVIEW }.forEach { post ->
                updatePostStatus(post, PostStatus.APPROVED, "Batch approved in review queue")
            }
        }
    }

    fun bulkUpdateStatus(posts: List<Post>, targetStatus: PostStatus) {
        if ((targetStatus == PostStatus.APPROVED || targetStatus == PostStatus.SCHEDULED) && !myRole.value.canApprove()) {
            notifyToast("Manager, Admin, or Owner role required for ${targetStatus.label}.")
            return
        }
        posts.forEach { post ->
            updatePostStatus(post, targetStatus)
        }
    }

    fun bulkDeletePosts(posts: List<Post>) {
        val ws = activeWorkspace.value ?: return
        if (!myRole.value.canDelete()) {
            notifyToast("Only Owner or Admin can delete posts.")
            return
        }
        viewModelScope.launch {
            var deleted = 0
            posts.forEach { post ->
                if (repository.deletePost(ws.id, post.id).isSuccess) deleted++
            }
            notifyToast("Deleted $deleted post${if (deleted == 1) "" else "s"}")
        }
    }

    fun deletePost(post: Post, onSuccess: () -> Unit = {}) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.deletePost(ws.id, post.id)
                .onSuccess {
                    notifyToast("Deleted post")
                    onSuccess()
                }
                .onFailure {
                    notifyToast(it.message ?: "Only Owner or Admin can delete posts")
                }
        }
    }

    fun addPostComment(post: Post, comment: String, isClientPortal: Boolean = false) {
        val ws = activeWorkspace.value ?: return
        val clean = comment.trim()
        if (clean.isBlank()) return
        val user = Firebase.auth.currentUser
        val actorName = user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email?.substringBefore("@") ?: "Studio Team"
        val actorEmail = user?.email.orEmpty()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        val entry = PostActivityEntry(
            id = "act_${UUID.randomUUID().toString().take(8)}",
            type = if (isClientPortal) "client_feedback" else "comment",
            actorName = actorName,
            actorEmail = actorEmail,
            actorRole = myRole.value.label,
            timestamp = today,
            comment = clean,
            details = if (isClientPortal) "Client portal note" else "Added comment"
        )

        viewModelScope.launch {
            repository.appendPostActivity(ws.id, post.id, post.parsedActivityLog() + entry)
                .onSuccess {
                    repository.pushNotification(
                        workspace = ws,
                        postId = post.id,
                        postTitle = post.title,
                        clientName = post.clientName,
                        type = if (isClientPortal) "client_feedback" else "comment",
                        message = "$actorName commented on \"${post.title}\"",
                        comment = clean,
                        targetSummary = post.clientName
                    )
                    notifyToast("Comment posted")
                }
                .onFailure {
                    notifyToast(it.message ?: "Failed to post comment")
                }
        }
    }

    fun saveCampaign(
        campaignId: String?,
        name: String,
        client: Client?,
        description: String,
        startDate: String?,
        endDate: String?,
        metaAdLink: String?,
        externalLinks: List<CampaignExternalLink>,
        onSuccess: () -> Unit = {}
    ) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.saveCampaign(
                workspace = ws,
                campaignId = campaignId,
                name = name,
                client = client,
                description = description,
                startDate = startDate,
                endDate = endDate,
                metaAdLink = metaAdLink,
                externalLinks = externalLinks
            ).onSuccess {
                notifyToast(if (campaignId == null) "Campaign created" else "Campaign updated")
                onSuccess()
            }.onFailure {
                notifyToast(it.message ?: "Unable to save campaign")
            }
        }
    }

    fun saveIdea(
        ideaId: String?,
        title: String,
        description: String,
        client: Client,
        category: PostCategory,
        onSuccess: () -> Unit = {}
    ) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.saveIdea(ws, ideaId, title, description, client, category)
                .onSuccess {
                    notifyToast(if (ideaId == null) "Saved to Ideas Bank" else "Updated idea")
                    onSuccess()
                }
                .onFailure { notifyToast(it.message ?: "Failed to save idea") }
        }
    }

    fun deleteIdea(idea: Idea) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.deleteIdea(ws.id, idea.id)
                .onSuccess { notifyToast("Removed idea") }
                .onFailure { notifyToast(it.message ?: "Could not remove idea") }
        }
    }

    fun addMediaFromPicker(uri: Uri, client: Client?, titleOverride: String? = null, onAttached: (PostMediaAttachment) -> Unit = {}) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            val copyRes = repository.copyPickedMediaToInternalStorage(appContext, uri)
            copyRes.onSuccess { (localUrl, type) ->
                val title = titleOverride?.takeIf { it.isNotBlank() } ?: "Studio Upload ${LocalDate.now()}"
                repository.saveMediaAsset(ws, title, type, localUrl, client)
                onAttached(
                    PostMediaAttachment(
                        id = "media_${System.currentTimeMillis()}",
                        title = title,
                        type = type,
                        url = localUrl,
                        thumbnailUrl = localUrl
                    )
                )
                notifyToast("Media saved to studio library")
            }.onFailure {
                notifyToast(it.message ?: "Could not import selected media")
            }
        }
    }

    fun addMediaFromUrl(title: String, url: String, type: String, client: Client?, onAttached: (PostMediaAttachment) -> Unit = {}) {
        val ws = activeWorkspace.value ?: return
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Linked Media" }
            repository.saveMediaAsset(ws, cleanTitle, type, cleanUrl, client)
                .onSuccess { id ->
                    onAttached(
                        PostMediaAttachment(
                            id = id,
                            title = cleanTitle,
                            type = type,
                            url = cleanUrl,
                            thumbnailUrl = cleanUrl
                        )
                    )
                    notifyToast("Media link saved")
                }
                .onFailure { notifyToast(it.message ?: "Unable to save media link") }
        }
    }

    fun inviteMember(email: String, name: String?, role: WorkspaceRole, onSuccess: () -> Unit = {}) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.inviteMember(ws, email, name, role)
                .onSuccess {
                    notifyToast("Invited $email as ${role.label}")
                    onSuccess()
                }
                .onFailure { notifyToast(it.message ?: "Invite failed") }
        }
    }

    fun updateMemberRole(member: TeamMember, newRole: WorkspaceRole) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.updateMemberRole(ws.id, member.id, newRole)
                .onSuccess { notifyToast("${member.name} updated to ${newRole.label}") }
                .onFailure { notifyToast(it.message ?: "Unable to change role") }
        }
    }

    fun removeMember(member: TeamMember) {
        val ws = activeWorkspace.value ?: return
        viewModelScope.launch {
            repository.removeMember(ws.id, member.id)
                .onSuccess { notifyToast("Removed ${member.name}") }
                .onFailure { notifyToast(it.message ?: "Only Owner or Admin can remove members") }
        }
    }

    fun markAllNotificationsRead() {
        val ws = activeWorkspace.value ?: return
        val list = (notificationsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.markAllNotificationsRead(ws.id, list)
        }
    }

    fun signOutSafely(onComplete: () -> Unit) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {
                }
            }
            onComplete()
        }
    }

    fun notifyToast(message: String) {
        _toastEvents.tryEmit(message)
    }
}
