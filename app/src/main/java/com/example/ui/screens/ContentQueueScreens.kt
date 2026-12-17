package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Campaign
import com.example.data.CampaignExternalLink
import com.example.data.Client
import com.example.data.Post
import com.example.data.PostStatus
import com.example.data.WorkspaceRole
import com.example.ui.components.MediaCarousel
import com.example.ui.components.parseClientHexColor
import com.example.ui.theme.LocalPostNoteColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ContentOverviewScreen(
    clients: List<Client>,
    campaigns: List<Campaign>,
    posts: List<Post>,
    myRole: WorkspaceRole,
    onOpenPost: (Post) -> Unit,
    onSaveCampaign: (String?, String, Client?, String, String?, String?, String?, List<CampaignExternalLink>) -> Unit
) {
    val ext = LocalPostNoteColors.current
    val uriHandler = LocalUriHandler.current
    var mode by remember { mutableIntStateOf(0) } // 0 = Campaigns, 1 = Content Feed
    var showCampaignDialog by remember { mutableStateOf(false) }
    var editingCampaign by remember { mutableStateOf<Campaign?>(null) }
    var selectedClientFilter by remember { mutableStateOf<String?>(null) }
    val clientColorMap = remember(clients) { clients.associate { it.id to it.color } }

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
                Text("Content & Campaigns", style = MaterialTheme.typography.headlineMedium)
                if (myRole.canEdit() && mode == 0) {
                    Button(
                        onClick = { showCampaignDialog = true },
                        shape = CircleShape,
                        modifier = Modifier.testTag("add_campaign_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Campaign")
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Campaigns (${campaigns.size})", "All Content (${posts.size})").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = mode == idx,
                        onClick = { mode = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedClientFilter == null,
                        onClick = { selectedClientFilter = null },
                        label = { Text("All Clients") }
                    )
                }
                items(clients, key = { it.id }) { client ->
                    FilterChip(
                        selected = selectedClientFilter == client.id,
                        onClick = {
                            selectedClientFilter = if (selectedClientFilter == client.id) null else client.id
                        },
                        label = { Text(client.name) }
                    )
                }
            }
        }

        if (mode == 0) {
            val filteredCampaigns = campaigns.filter { selectedClientFilter == null || it.clientId == selectedClientFilter }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredCampaigns.isEmpty()) {
                    item {
                        Text("No campaigns yet. Group client posts & ad briefs here.", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                    }
                } else {
                    items(filteredCampaigns, key = { it.id }) { camp ->
                        val linkedPosts = posts.filter { it.campaignId == camp.id || it.campaign == camp.name }
                        Card(
                            onClick = { if (myRole.canEdit()) editingCampaign = camp },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, ext.cardBorder),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(camp.clientName ?: "Studio Campaign", style = MaterialTheme.typography.labelMedium, color = ext.terracotta)
                                    Text("${linkedPosts.size} posts", style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                }
                                Text(camp.name, style = MaterialTheme.typography.titleLarge)
                                if (camp.description.isNotBlank()) {
                                    Text(camp.description, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                                }
                                if (!camp.startDate.isNullOrBlank()) {
                                    Text("Window: ${camp.startDate} → ${camp.endDate ?: "Ongoing"}", style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                }
                                if (!camp.metaAdLink.isNullOrBlank() || camp.parsedExternalLinks().isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!camp.metaAdLink.isNullOrBlank()) {
                                            item {
                                                OutlinedButton(
                                                    onClick = { runCatching { uriHandler.openUri(camp.metaAdLink) } },
                                                    shape = CircleShape
                                                ) {
                                                    Text("Meta Ads Manager")
                                                    Spacer(Modifier.width(4.dp))
                                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                        items(camp.parsedExternalLinks()) { extLink ->
                                            OutlinedButton(
                                                onClick = { runCatching { uriHandler.openUri(extLink.url) } },
                                                shape = CircleShape
                                            ) {
                                                Text(extLink.label)
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        } else {
            val filteredPosts = posts.filter { selectedClientFilter == null || it.clientId == selectedClientFilter }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val attachments = post.parsedMedia()
                        if (attachments.isNotEmpty()) {
                            MediaCarousel(media = attachments, heightDp = 160)
                        }
                        EditorialPostCard(
                            post = post,
                            clientColor = parseClientHexColor(clientColorMap[post.clientId]),
                            onClick = { onOpenPost(post) }
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCampaignDialog) {
        CampaignFormDialog(
            initial = null,
            clients = clients,
            onDismiss = { showCampaignDialog = false },
            onSave = { name, client, desc, start, end, meta ->
                onSaveCampaign(null, name, client, desc, start, end, meta, emptyList())
                showCampaignDialog = false
            }
        )
    }

    editingCampaign?.let { current ->
        CampaignFormDialog(
            initial = current,
            clients = clients,
            onDismiss = { editingCampaign = null },
            onSave = { name, client, desc, start, end, meta ->
                onSaveCampaign(current.id, name, client, desc, start, end, meta, current.parsedExternalLinks())
                editingCampaign = null
            }
        )
    }
}

@Composable
private fun CampaignFormDialog(
    initial: Campaign?,
    clients: List<Client>,
    onDismiss: () -> Unit,
    onSave: (String, Client?, String, String?, String?, String?) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var startDate by remember { mutableStateOf(initial?.startDate ?: todayStr) }
    var endDate by remember { mutableStateOf(initial?.endDate ?: LocalDate.now().plusDays(14).format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var metaLink by remember { mutableStateOf(initial?.metaAdLink.orEmpty()) }
    var selectedClient by remember { mutableStateOf(clients.firstOrNull { it.id == initial?.clientId } ?: clients.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Campaign" else "Edit Campaign") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Campaign Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Brand", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(clients, key = { it.id }) { c ->
                        FilterChip(
                            selected = selectedClient?.id == c.id,
                            onClick = { selectedClient = c },
                            label = { Text(c.name) }
                        )
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Goal & Deliverables") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = metaLink, onValueChange = { metaLink = it }, label = { Text("Meta Ads URL (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotBlank(),
                onClick = {
                    onSave(
                        name.trim(),
                        selectedClient,
                        description.trim(),
                        startDate.trim().takeIf { it.length == 10 },
                        endDate.trim().takeIf { it.length == 10 },
                        metaLink.trim().takeIf { it.isNotBlank() }
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun QueueScreen(
    clients: List<Client>,
    posts: List<Post>,
    myRole: WorkspaceRole,
    onOpenPost: (Post) -> Unit,
    onBulkStatusChange: (List<Post>, PostStatus) -> Unit,
    onBulkDelete: (List<Post>) -> Unit
) {
    val ext = LocalPostNoteColors.current
    var statusFilter by remember { mutableStateOf<PostStatus?>(null) }
    var clientFilter by remember { mutableStateOf<String?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val clientColorMap = remember(clients) { clients.associate { it.id to it.color } }

    val filtered = remember(posts, statusFilter, clientFilter) {
        posts.filter { p ->
            (statusFilter == null || p.postStatus == statusFilter) &&
                (clientFilter == null || p.clientId == clientFilter)
        }.sortedBy { it.date }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Production Queue", style = MaterialTheme.typography.headlineMedium)
                    Text("${filtered.size} post${if (filtered.size == 1) "" else "s"} across workflow", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                }
                if (myRole.canEdit()) {
                    TextButton(onClick = {
                        selectionMode = !selectionMode
                        if (!selectionMode) selectedIds = emptySet()
                    }) {
                        Text(if (selectionMode) "Done" else "Select")
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("All (${posts.size})") }
                    )
                }
                items(PostStatus.entries) { st ->
                    val count = posts.count { it.postStatus == st }
                    FilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = if (statusFilter == st) null else st },
                        label = { Text("${st.label} ($count)") }
                    )
                }
            }
        }

        if (selectionMode && selectedIds.isNotEmpty()) {
            val chosen = filtered.filter { it.id in selectedIds }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${chosen.size} posts selected", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (myRole.canApprove()) {
                                item { Button(onClick = { onBulkStatusChange(chosen, PostStatus.APPROVED); selectedIds = emptySet(); selectionMode = false }) { Text("Approve") } }
                                item { Button(onClick = { onBulkStatusChange(chosen, PostStatus.SCHEDULED); selectedIds = emptySet(); selectionMode = false }) { Text("Schedule") } }
                            }
                            if (myRole.canDelete()) {
                                item {
                                    Button(
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        onClick = { onBulkDelete(chosen); selectedIds = emptySet(); selectionMode = false }
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { post ->
            EditorialPostCard(
                post = post,
                clientColor = parseClientHexColor(clientColorMap[post.clientId]),
                selectionMode = selectionMode,
                selected = post.id in selectedIds,
                onToggleSelect = {
                    selectedIds = if (post.id in selectedIds) selectedIds - post.id else selectedIds + post.id
                },
                onClick = { onOpenPost(post) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
