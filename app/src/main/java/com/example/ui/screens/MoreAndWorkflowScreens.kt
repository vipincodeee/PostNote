package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Client
import com.example.data.Idea
import com.example.data.MediaAsset
import com.example.data.Post
import com.example.data.PostCategory
import com.example.data.PostMediaAttachment
import com.example.data.PostStatus
import com.example.data.SocialPlatform
import com.example.data.WorkspaceRole
import com.example.ui.components.CategoryBadge
import com.example.ui.components.StageBadge
import com.example.ui.components.accentColor
import com.example.ui.components.parseClientHexColor
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.StageApprovedHex

enum class MoreSubDestination(val title: String) {
    APPROVALS("Approvals"),
    IDEAS("Ideas Bank"),
    ANALYTICS("Analytics"),
    MEDIA("Media Library"),
    AI_COPILOT("AI Copilot"),
    TEAM("Team & Workspaces"),
    BILLING("Plans & Billing"),
    SETTINGS("Studio Settings")
}

@Composable
fun MoreMenuScreen(
    waitingApprovalsCount: Int,
    ideasCount: Int,
    mediaCount: Int,
    teamCount: Int,
    onNavigate: (MoreSubDestination) -> Unit
) {
    val ext = LocalPostNoteColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Studio Hub", style = MaterialTheme.typography.headlineMedium)
                Text("Approvals, planning tools, analytics, and team settings", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
            }
        }

        item {
            Card(
                onClick = { onNavigate(MoreSubDestination.AI_COPILOT) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, ext.terracotta.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("hub_ai_copilot_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = ext.terracotta, modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PostNote AI Copilot", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Generate captions, audit queue gaps, and draft campaigns with Gemini.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        val itemsList = listOf(
            Triple(MoreSubDestination.APPROVALS, Icons.Filled.VerifiedUser, waitingApprovalsCount.takeIf { it > 0 }?.let { "$it waiting" } ?: "All caught up"),
            Triple(MoreSubDestination.IDEAS, Icons.Filled.Lightbulb, "$ideasCount concepts"),
            Triple(MoreSubDestination.ANALYTICS, Icons.Filled.BarChart, "Pipeline insights"),
            Triple(MoreSubDestination.MEDIA, Icons.Filled.PermMedia, "$mediaCount assets"),
            Triple(MoreSubDestination.TEAM, Icons.Filled.Group, "$teamCount members"),
            Triple(MoreSubDestination.BILLING, Icons.Filled.CreditCard, "Plans & currencies"),
            Triple(MoreSubDestination.SETTINGS, Icons.Filled.Settings, "Profile, studio & theme")
        )

        items(itemsList, key = { it.first.name }) { (dest, icon, subtitle) ->
            Card(
                onClick = { onNavigate(dest) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("hub_item_${dest.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = ext.subtleSurface, modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = ext.terracotta)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dest.title, style = MaterialTheme.typography.titleMedium)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                    if (dest == MoreSubDestination.APPROVALS && waitingApprovalsCount > 0) {
                        Badge(containerColor = ext.terracotta) {
                            Text(waitingApprovalsCount.toString(), color = Color.White)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ext.mutedText)
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun SubScreenTopBar(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    val ext = LocalPostNoteColors.current
    Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, ext.cardBorder)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("subscreen_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                }
            }
            trailing()
        }
    }
}

@Composable
fun ApprovalsScreen(
    clients: List<Client>,
    posts: List<Post>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onOpenPost: (Post) -> Unit,
    onApprovePost: (Post) -> Unit,
    onApproveAllForClient: (List<Post>) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    val waiting = remember(posts) { posts.filter { it.postStatus == PostStatus.IN_REVIEW }.sortedBy { it.date } }
    val grouped = remember(waiting) { waiting.groupBy { it.clientId } }
    val clientMap = remember(clients) { clients.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Approvals Queue",
            subtitle = "${waiting.size} post${if (waiting.size == 1) "" else "s"} waiting sign-off",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (waiting.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("All posts reviewed", style = MaterialTheme.typography.titleLarge)
                            Text("No posts are currently waiting in review.", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                        }
                    }
                }
            } else {
                grouped.forEach { (clientId, clientPosts) ->
                    val client = clientMap[clientId]
                    item(key = "app_grp_$clientId") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${client?.name ?: clientPosts.first().clientName} (${clientPosts.size})",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (myRole.canApprove()) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = StageApprovedHex),
                                    onClick = { onApproveAllForClient(clientPosts) },
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve All")
                                }
                            }
                        }
                    }
                    items(clientPosts, key = { it.id }) { post ->
                        val brandColor = parseClientHexColor(client?.color)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            EditorialPostCard(post = post, clientColor = brandColor, onClick = { onOpenPost(post) })
                            if (myRole.canApprove()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        colors = ButtonDefaults.buttonColors(containerColor = StageApprovedHex),
                                        onClick = { onApprovePost(post) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Approve") }
                                    OutlinedButton(
                                        onClick = { onOpenPost(post) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Review & Comment") }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun IdeasBankScreen(
    clients: List<Client>,
    ideas: List<Idea>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onSaveIdea: (String?, String, String, Client, PostCategory) -> Unit,
    onDeleteIdea: (Idea) -> Unit,
    onConvertToPost: (Idea) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var showDialog by remember { mutableStateOf(false) }
    var editingIdea by remember { mutableStateOf<Idea?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Ideas Bank",
            subtitle = "${ideas.size} saved concept${if (ideas.size == 1) "" else "s"}",
            onBack = onBack,
            trailing = {
                if (myRole.canEdit()) {
                    Button(
                        onClick = { editingIdea = null; showDialog = true },
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 8.dp).testTag("add_idea_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Idea")
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ideas, key = { it.id }) { idea ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(idea.clientName, style = MaterialTheme.typography.labelLarge, color = ext.terracotta)
                            CategoryBadge(idea.postCategory)
                        }
                        Text(idea.title, style = MaterialTheme.typography.titleLarge)
                        if (idea.description.isNotBlank()) {
                            Text(idea.description, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                        }
                        if (myRole.canEdit()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onConvertToPost(idea) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Schedule as Post") }
                                OutlinedButton(
                                    onClick = { editingIdea = idea; showDialog = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Edit") }
                                IconButton(onClick = { onDeleteIdea(idea) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete idea", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showDialog && clients.isNotEmpty()) {
        var title by remember(editingIdea) { mutableStateOf(editingIdea?.title.orEmpty()) }
        var desc by remember(editingIdea) { mutableStateOf(editingIdea?.description.orEmpty()) }
        var cat by remember(editingIdea) { mutableStateOf(editingIdea?.postCategory ?: PostCategory.POST) }
        var client by remember(editingIdea) { mutableStateOf(clients.firstOrNull { it.id == editingIdea?.clientId } ?: clients.first()) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingIdea == null) "New Concept" else "Edit Concept") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Idea Hook *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Creative Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Text("Client", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(clients, key = { it.id }) { c ->
                            FilterChip(selected = client.id == c.id, onClick = { client = c }, label = { Text(c.name) })
                        }
                    }
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PostCategory.entries) { pc ->
                            FilterChip(selected = cat == pc, onClick = { cat = pc }, label = { Text(pc.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.trim().isNotBlank(),
                    onClick = {
                        onSaveIdea(editingIdea?.id, title.trim(), desc.trim(), client, cat)
                        showDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AnalyticsScreen(
    clients: List<Client>,
    posts: List<Post>,
    onBack: () -> Unit,
    onOpenPost: (Post) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var selectedStage by remember { mutableStateOf<PostStatus?>(null) }
    val clientColorMap = remember(clients) { clients.associate { it.id to it.color } }
    val total = posts.size.coerceAtLeast(1)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Studio Analytics",
            subtitle = "${posts.size} total posts across ${clients.size} clients",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("4-Stage Pipeline Health (Tap stage to filter)", style = MaterialTheme.typography.titleLarge)
                        PostStatus.entries.forEach { st ->
                            val count = posts.count { it.postStatus == st }
                            val ratio = count.toFloat() / total
                            Surface(
                                onClick = { selectedStage = if (selectedStage == st) null else st },
                                color = if (selectedStage == st) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        StageBadge(st)
                                        Text("$count (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.titleMedium)
                                    }
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        color = st.accentColor(),
                                        trackColor = ext.subtleSurface,
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Channel Breakdown", style = MaterialTheme.typography.titleLarge)
                        SocialPlatform.entries.forEach { pf ->
                            val count = posts.count { it.postPlatform == pf }
                            if (count > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pf.label, style = MaterialTheme.typography.bodyMedium)
                                    Text("$count posts", style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }

            val drilldown = if (selectedStage != null) posts.filter { it.postStatus == selectedStage } else posts.take(8)
            item {
                Text(
                    text = if (selectedStage != null) "${selectedStage!!.label} Posts (${drilldown.size})" else "Recent Pipeline Drilldown",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(drilldown, key = { it.id }) { post ->
                EditorialPostCard(
                    post = post,
                    clientColor = parseClientHexColor(clientColorMap[post.clientId]),
                    onClick = { onOpenPost(post) }
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun MediaLibraryScreen(
    clients: List<Client>,
    mediaAssets: List<MediaAsset>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onUploadPickedMedia: (Uri, Client?, String?) -> Unit,
    onAddMediaUrl: (String, String, String, Client?) -> Unit,
    onUseInPost: (PostMediaAttachment) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var typeFilter by remember { mutableStateOf("all") }
    var showUrlDialog by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadPickedMedia(uri, clients.firstOrNull(), null)
    }

    val filtered = remember(mediaAssets, typeFilter) {
        if (typeFilter == "all") mediaAssets else mediaAssets.filter { it.type == typeFilter }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Media Library",
            subtitle = "${filtered.size} studio assets",
            onBack = onBack,
            trailing = {
                if (myRole.canEdit()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { showUrlDialog = true }) {
                            Icon(Icons.Filled.Link, contentDescription = "Add image URL")
                        }
                        Button(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Upload")
                        }
                    }
                }
            }
        )

        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "All", "image" to "Images", "video" to "Videos").forEach { (key, label) ->
                FilterChip(selected = typeFilter == key, onClick = { typeFilter = key }, label = { Text(label) })
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { asset ->
                Card(
                    onClick = {
                        val url = asset.url ?: asset.thumbnailUrl.orEmpty()
                        if (url.isNotBlank() && myRole.canEdit()) {
                            onUseInPost(
                                PostMediaAttachment(
                                    id = asset.id,
                                    title = asset.title,
                                    type = asset.type,
                                    url = url,
                                    thumbnailUrl = asset.thumbnailUrl ?: url
                                )
                            )
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.25f).background(ext.subtleSurface)) {
                            AsyncImage(
                                model = asset.thumbnailUrl ?: asset.url,
                                contentDescription = asset.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (asset.type == "video") {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.6f),
                                    shape = CircleShape,
                                    modifier = Modifier.align(Alignment.Center).size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Video", tint = Color.White)
                                    }
                                }
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(asset.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(asset.clientName ?: "Shared Asset", style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                        }
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var client by remember { mutableStateOf(clients.firstOrNull()) }
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = { Text("Add Media by URL") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Asset Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Image or Video URL *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(clients, key = { it.id }) { c ->
                            FilterChip(selected = client?.id == c.id, onClick = { client = c }, label = { Text(c.name) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = url.trim().isNotBlank(),
                    onClick = {
                        onAddMediaUrl(title.trim(), url.trim(), "image", client)
                        showUrlDialog = false
                    }
                ) { Text("Save Asset") }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) { Text("Cancel") }
            }
        )
    }
}
