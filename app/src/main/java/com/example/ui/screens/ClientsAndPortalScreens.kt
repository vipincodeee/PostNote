package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Campaign
import com.example.data.Client
import com.example.data.ClientSocialLink
import com.example.data.Post
import com.example.data.PostStatus
import com.example.data.SocialPlatform
import com.example.data.WorkspaceRole
import com.example.ui.components.StageBadge
import com.example.ui.components.accentColor
import com.example.ui.components.parseClientHexColor
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.StageApprovedHex
import com.example.ui.theme.StageInReviewHex
import com.example.ui.theme.StagePlannedHex
import com.example.ui.theme.StageScheduledHex

private val CLIENT_SWATCHES = listOf(
    "#C44D34", "#2563EB", "#15803D", "#9333EA", "#D97706", "#E11D48", "#0D9488", "#1E252B"
)

@Composable
fun ClientsScreen(
    clients: List<Client>,
    posts: List<Post>,
    myRole: WorkspaceRole,
    onOpenPortal: (Client) -> Unit,
    onNewPostForClient: (Client) -> Unit,
    onSaveClient: (String?, String, String, String, String, List<ClientSocialLink>) -> Unit,
    onDeleteClient: (Client) -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val ext = LocalPostNoteColors.current
    var search by remember { mutableStateOf("") }
    var isGrid by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<Client?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var shareTarget by remember { mutableStateOf<Client?>(null) }

    val filtered = remember(clients, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) clients else clients.filter {
            it.name.lowercase().contains(q) || it.handle.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Client Studios", style = MaterialTheme.typography.headlineMedium)
                    Text("${clients.size} active brand workspace${if (clients.size == 1) "" else "s"}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isGrid = !isGrid },
                        modifier = Modifier.size(48.dp).testTag("clients_view_toggle")
                    ) {
                        Icon(if (isGrid) Icons.Filled.ViewList else Icons.Filled.GridView, contentDescription = "Toggle list or grid")
                    }
                    if (myRole.canEdit()) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = CircleShape,
                            modifier = Modifier.testTag("add_client_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Client")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search brand or @handle") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("clients_search_input")
            )
        }

        if (isGrid) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(210.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { client ->
                    ClientCard(
                        client = client,
                        clientPosts = posts.filter { it.clientId == client.id },
                        myRole = myRole,
                        onOpenPortal = { onOpenPortal(client) },
                        onNewPost = { onNewPostForClient(client) },
                        onEdit = { editingClient = client },
                        onShare = { shareTarget = client }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { client ->
                    ClientCard(
                        client = client,
                        clientPosts = posts.filter { it.clientId == client.id },
                        myRole = myRole,
                        onOpenPortal = { onOpenPortal(client) },
                        onNewPost = { onNewPostForClient(client) },
                        onEdit = { editingClient = client },
                        onShare = { shareTarget = client }
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        ClientFormDialog(
            initial = null,
            canDelete = false,
            onDismiss = { showCreateDialog = false },
            onSave = { name, handle, color, notes, links ->
                onSaveClient(null, name, handle, color, notes, links)
                showCreateDialog = false
            },
            onDelete = {}
        )
    }

    editingClient?.let { current ->
        ClientFormDialog(
            initial = current,
            canDelete = myRole.canDelete(),
            onDismiss = { editingClient = null },
            onSave = { name, handle, color, notes, links ->
                onSaveClient(current.id, name, handle, color, notes, links)
                editingClient = null
            },
            onDelete = {
                onDeleteClient(current)
                editingClient = null
            }
        )
    }

    shareTarget?.let { target ->
        ClientShareDialog(
            client = target,
            onDismiss = { shareTarget = null },
            onOpenLivePortal = {
                shareTarget = null
                onOpenPortal(target)
            },
            onCopied = onCopyMessage
        )
    }
}

@Composable
private fun ClientCard(
    client: Client,
    clientPosts: List<Post>,
    myRole: WorkspaceRole,
    onOpenPortal: () -> Unit,
    onNewPost: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit
) {
    val ext = LocalPostNoteColors.current
    val uriHandler = LocalUriHandler.current
    val brandColor = parseClientHexColor(client.color)
    val total = clientPosts.size.coerceAtLeast(1)
    val planned = clientPosts.count { it.postStatus == PostStatus.PLANNED }
    val review = clientPosts.count { it.postStatus == PostStatus.IN_REVIEW }
    val approved = clientPosts.count { it.postStatus == PostStatus.APPROVED }
    val scheduled = clientPosts.count { it.postStatus == PostStatus.SCHEDULED }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().testTag("client_card_${client.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(brandColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = client.name.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = brandColor
                        )
                    }
                    Column {
                        Text(client.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (client.handle.isNotBlank()) {
                            Text(client.handle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                }
                Row {
                    IconButton(onClick = onShare, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Share, contentDescription = "Share client portal")
                    }
                    if (myRole.canEdit()) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit client")
                        }
                    }
                }
            }

            if (client.notes.isNotBlank()) {
                Text(client.notes, style = MaterialTheme.typography.bodySmall, color = ext.mutedText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }

            // 4-Stage Pipeline Segmented Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ext.subtleSurface),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (clientPosts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().background(ext.cardBorder))
                    } else {
                        if (planned > 0) Box(Modifier.weight(planned.toFloat() / total).fillMaxSize().background(StagePlannedHex))
                        if (review > 0) Box(Modifier.weight(review.toFloat() / total).fillMaxSize().background(StageInReviewHex))
                        if (approved > 0) Box(Modifier.weight(approved.toFloat() / total).fillMaxSize().background(StageApprovedHex))
                        if (scheduled > 0) Box(Modifier.weight(scheduled.toFloat() / total).fillMaxSize().background(StageScheduledHex))
                    }
                }
                Text(
                    text = "${clientPosts.size} posts • $review waiting review • $scheduled scheduled",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText
                )
            }

            val links = client.parsedSocialLinks()
            if (links.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(links) { link ->
                        Surface(
                            onClick = { runCatching { uriHandler.openUri(link.url) } },
                            color = ext.subtleSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(link.platform, style = MaterialTheme.typography.labelSmall)
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(12.dp), tint = ext.mutedText)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPortal,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("open_portal_${client.id}")
                ) {
                    Text("Client Portal")
                }
                if (myRole.canEdit()) {
                    Button(
                        onClick = onNewPost,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Post")
                    }
                }
            }
        }
    }
}

@Composable
fun ClientFormDialog(
    initial: Client?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, List<ClientSocialLink>) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var handle by remember { mutableStateOf(initial?.handle.orEmpty()) }
    var color by remember { mutableStateOf(initial?.color ?: "#C44D34") }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    val links = remember {
        mutableStateListOf<ClientSocialLink>().apply {
            addAll(initial?.parsedSocialLinks().orEmpty())
        }
    }
    var newLinkPlatform by remember { mutableStateOf("Instagram") }
    var newLinkUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Client Brand" else "Edit ${initial.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Brand Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_name_input")
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Primary Handle (e.g. @cordori)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Brand Color", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CLIENT_SWATCHES) { swatch ->
                        val parsed = parseClientHexColor(swatch)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parsed)
                                .then(
                                    if (color.equals(swatch, ignoreCase = true)) {
                                        Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else Modifier
                                )
                                .clickable { color = swatch }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Editorial Brief & Tone") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Social Accounts", style = MaterialTheme.typography.labelMedium)
                links.forEachIndexed { idx, link ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${link.platform}: ${link.url}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { links.removeAt(idx) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove link", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SocialPlatform.entries) { pf ->
                        FilterChip(
                            selected = newLinkPlatform == pf.label,
                            onClick = { newLinkPlatform = pf.label },
                            label = { Text(pf.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newLinkUrl,
                        onValueChange = { newLinkUrl = it },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val trimmed = newLinkUrl.trim()
                            if (trimmed.isNotBlank()) {
                                links.add(ClientSocialLink(newLinkPlatform, trimmed, handle))
                                newLinkUrl = ""
                            }
                        }
                    ) { Text("Add") }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotBlank(),
                onClick = { onSave(name.trim(), handle.trim(), color, notes.trim(), links.toList()) },
                modifier = Modifier.testTag("save_client_button")
            ) {
                Text(if (initial == null) "Save Client" else "Update")
            }
        },
        dismissButton = {
            Row {
                if (canDelete && initial != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
private fun ClientShareDialog(
    client: Client,
    onDismiss: () -> Unit,
    onOpenLivePortal: () -> Unit,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val portalUrl = "https://postnote.studio/?portal=client&clientId=${client.id}"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share ${client.name} Portal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Clients review posts, leave timestamped feedback, and approve upcoming batches inside a dedicated brand view.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(portalUrl, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("PostNote Portal", portalUrl))
                            onCopied("Copied client portal link")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy portal URL")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onOpenLivePortal) {
                Text("Preview Live Portal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientPortalScreen(
    client: Client,
    posts: List<Post>,
    campaigns: List<Campaign>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onOpenPost: (Post) -> Unit,
    onApproveAll: (List<Post>) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    val brandColor = parseClientHexColor(client.color)
    val clientPosts = remember(posts, client.id) { posts.filter { it.clientId == client.id }.sortedBy { it.date } }
    val clientCampaigns = remember(campaigns, client.id) { campaigns.filter { it.clientId == client.id } }
    val inReviewPosts = remember(clientPosts) { clientPosts.filter { it.postStatus == PostStatus.IN_REVIEW } }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Campaigns", "Calendar", "Monthly", "Analytics")

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("client_portal_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                        }
                        Box(
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(brandColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(client.name.take(2).uppercase(), style = MaterialTheme.typography.titleMedium, color = brandColor)
                        }
                        Column {
                            Text("${client.name} Portal", style = MaterialTheme.typography.headlineMedium)
                            Text(client.handle.ifBlank { "Isolated Client Space" }, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                    if (inReviewPosts.isNotEmpty() && myRole.canApprove()) {
                        Button(onClick = { onApproveAll(inReviewPosts) }, shape = CircleShape) {
                            Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Approve ${inReviewPosts.size}")
                        }
                    }
                }

                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> { // Overview
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Waiting Client Review (${inReviewPosts.size})", style = MaterialTheme.typography.titleLarge)
                                if (inReviewPosts.isEmpty()) {
                                    Text("All posts are reviewed or scheduled.", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                                }
                            }
                        }
                    }
                    items(clientPosts, key = { it.id }) { post ->
                        EditorialPostCard(post = post, clientColor = brandColor, onClick = { onOpenPost(post) })
                    }
                }
                1 -> { // Campaigns
                    if (clientCampaigns.isEmpty()) {
                        item {
                            Text("No campaigns linked to ${client.name} yet.", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                        }
                    } else {
                        items(clientCampaigns, key = { it.id }) { camp ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(camp.name, style = MaterialTheme.typography.titleLarge)
                                    Text(camp.description, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                                    if (!camp.startDate.isNullOrBlank()) {
                                        Text("${camp.startDate} → ${camp.endDate ?: "Ongoing"}", style = MaterialTheme.typography.labelSmall, color = ext.terracotta)
                                    }
                                }
                            }
                        }
                    }
                }
                2, 3 -> { // Calendar / Monthly grouped
                    val byDate = clientPosts.groupBy { it.date }
                    byDate.forEach { (date, itemsOnDay) ->
                        item(key = "portal_date_$date") {
                            Text(date, style = MaterialTheme.typography.labelLarge, color = ext.terracotta)
                        }
                        items(itemsOnDay, key = { it.id }) { post ->
                            EditorialPostCard(post = post, clientColor = brandColor, onClick = { onOpenPost(post) })
                        }
                    }
                }
                4 -> { // Analytics
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, ext.cardBorder),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Pipeline Distribution", style = MaterialTheme.typography.titleLarge)
                                PostStatus.entries.forEach { st ->
                                    val count = clientPosts.count { it.postStatus == st }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StageBadge(st)
                                        Text("$count post${if (count == 1) "" else "s"}", style = MaterialTheme.typography.titleMedium)
                                    }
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
