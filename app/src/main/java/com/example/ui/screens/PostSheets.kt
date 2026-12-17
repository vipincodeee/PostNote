package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Campaign
import com.example.data.Client
import com.example.data.Post
import com.example.data.PostActivityEntry
import com.example.data.PostCategory
import com.example.data.PostMediaAttachment
import com.example.data.PostStatus
import com.example.data.SocialPlatform
import com.example.data.WorkspaceRole
import com.example.ui.components.CategoryBadge
import com.example.ui.components.MediaCarousel
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StageBadge
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.StageApprovedHex
import com.example.ui.theme.StageInReviewHex
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class PostDraftPrefill(
    val postId: String? = null,
    val clientId: String? = null,
    val date: String? = null,
    val title: String = "",
    val caption: String = "",
    val category: PostCategory = PostCategory.POST,
    val platform: SocialPlatform = SocialPlatform.INSTAGRAM,
    val media: List<PostMediaAttachment> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailSheet(
    post: Post,
    myRole: WorkspaceRole,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onUpdateStatus: (PostStatus, String) -> Unit,
    onAddComment: (String) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val ext = LocalPostNoteColors.current
    var commentText by remember { mutableStateOf("") }
    var showRequestChangesDialog by remember { mutableStateOf(false) }
    var revisionNote by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StageBadge(post.postStatus)
                    PlatformBadge(post.postPlatform)
                }
                Row {
                    if (myRole.canEdit()) {
                        IconButton(onClick = onEdit, modifier = Modifier.testTag("post_detail_edit_button")) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit post")
                        }
                    }
                    if (myRole.canDelete()) {
                        IconButton(onClick = onDelete, modifier = Modifier.testTag("post_detail_delete_button")) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete post", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${post.clientName} • ${post.date}", style = MaterialTheme.typography.labelLarge, color = ext.terracotta)
                Text(post.title, style = MaterialTheme.typography.headlineMedium)
                CategoryBadge(post.postCategory)
            }

            val attachments = post.parsedMedia()
            if (attachments.isNotEmpty()) {
                MediaCarousel(media = attachments, heightDp = 210)
            }

            if (post.caption.isNotBlank()) {
                Surface(
                    color = ext.subtleSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Status Approval Bar
            if (myRole.canEdit()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (post.postStatus == PostStatus.PLANNED) {
                        Button(
                            onClick = { onUpdateStatus(PostStatus.IN_REVIEW, "") },
                            modifier = Modifier.weight(1f).testTag("submit_for_review_button")
                        ) {
                            Text("Submit for Review")
                        }
                    }
                    if (post.postStatus == PostStatus.IN_REVIEW && myRole.canApprove()) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = StageApprovedHex),
                            onClick = { onUpdateStatus(PostStatus.APPROVED, "") },
                            modifier = Modifier.weight(1f).testTag("approve_post_button")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Approve")
                        }
                        OutlinedButton(
                            onClick = { showRequestChangesDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Feedback, contentDescription = null, modifier = Modifier.size(16.dp), tint = StageInReviewHex)
                            Spacer(Modifier.width(6.dp))
                            Text("Changes")
                        }
                    }
                    if (post.postStatus == PostStatus.APPROVED && myRole.canApprove()) {
                        Button(
                            onClick = { onUpdateStatus(PostStatus.SCHEDULED, "") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mark Scheduled")
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.cardBorder)

            Text("Activity & Feedback", style = MaterialTheme.typography.titleMedium)
            val entries = post.parsedActivityLog()
            if (entries.isEmpty()) {
                Text("No comments or review history yet.", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
            } else {
                entries.forEach { entry ->
                    Surface(
                        color = ext.subtleSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${entry.actorName} (${entry.actorRole.ifBlank { "Member" }})", style = MaterialTheme.typography.labelMedium)
                                Text(entry.timestamp, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                            }
                            if (entry.details.isNotBlank()) {
                                Text(entry.details, style = MaterialTheme.typography.bodySmall, color = ext.terracotta)
                            }
                            if (entry.comment.isNotBlank()) {
                                Text(entry.comment, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add review note or feedback...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("post_comment_input")
                )
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onAddComment(commentText)
                            commentText = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).testTag("post_comment_send")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment", tint = ext.terracotta)
                }
            }
        }
    }

    if (showRequestChangesDialog) {
        AlertDialog(
            onDismissRequest = { showRequestChangesDialog = false },
            title = { Text("Request Revisions") },
            text = {
                OutlinedTextField(
                    value = revisionNote,
                    onValueChange = { revisionNote = it },
                    label = { Text("What should be updated?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateStatus(PostStatus.PLANNED, revisionNote)
                    revisionNote = ""
                    showRequestChangesDialog = false
                }) { Text("Return to Planned") }
            },
            dismissButton = {
                TextButton(onClick = { showRequestChangesDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostComposerSheet(
    editingPost: Post?,
    prefill: PostDraftPrefill?,
    clients: List<Client>,
    campaigns: List<Campaign>,
    myRole: WorkspaceRole,
    onDismiss: () -> Unit,
    onQuickAddClient: (String, onCreated: (String) -> Unit) -> Unit,
    onAttachPickedMedia: (Uri, Client?, (PostMediaAttachment) -> Unit) -> Unit,
    onSave: (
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
        existingActivity: List<PostActivityEntry>
    ) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val ext = LocalPostNoteColors.current
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }

    var selectedClientId by remember {
        mutableStateOf(
            editingPost?.clientId ?: prefill?.clientId ?: clients.firstOrNull()?.id.orEmpty()
        )
    }
    var selectedCampaign by remember {
        mutableStateOf(campaigns.firstOrNull { it.id == editingPost?.campaignId })
    }
    var date by remember { mutableStateOf(editingPost?.date ?: prefill?.date ?: todayStr) }
    var status by remember { mutableStateOf(editingPost?.postStatus ?: PostStatus.PLANNED) }
    var category by remember { mutableStateOf(editingPost?.postCategory ?: prefill?.category ?: PostCategory.POST) }
    var platform by remember { mutableStateOf(editingPost?.postPlatform ?: prefill?.platform ?: SocialPlatform.INSTAGRAM) }
    var title by remember { mutableStateOf(editingPost?.title ?: prefill?.title.orEmpty()) }
    var caption by remember { mutableStateOf(editingPost?.caption ?: prefill?.caption.orEmpty()) }
    val mediaList = remember {
        mutableStateListOf<PostMediaAttachment>().apply {
            addAll(editingPost?.parsedMedia() ?: prefill?.media.orEmpty())
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showInlineClientAdd by remember { mutableStateOf(false) }
    var inlineClientName by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }
    var showUrlBox by remember { mutableStateOf(false) }

    val selectedClient = clients.firstOrNull { it.id == selectedClientId } ?: clients.firstOrNull()

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachPickedMedia(uri, selectedClient) { attached ->
                mediaList.add(attached)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingPost == null) "Schedule Post" else "Edit Post",
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            // Client selector + Inline Quick Add
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Client Brand", style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = { showInlineClientAdd = !showInlineClientAdd }) {
                    Text(if (showInlineClientAdd) "Cancel" else "+ New Client")
                }
            }

            if (showInlineClientAdd) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = inlineClientName,
                        onValueChange = { inlineClientName = it },
                        placeholder = { Text("Client brand name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = inlineClientName.isNotBlank(),
                        onClick = {
                            onQuickAddClient(inlineClientName.trim()) { newId ->
                                selectedClientId = newId
                                inlineClientName = ""
                                showInlineClientAdd = false
                            }
                        }
                    ) { Text("Add") }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(clients, key = { it.id }) { client ->
                    FilterChip(
                        selected = selectedClient?.id == client.id,
                        onClick = { selectedClientId = client.id },
                        label = { Text(client.name) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Post Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("post_title_input")
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Caption / Script") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("post_caption_input")
            )

            // Date selector button
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Publish Date: $date")
            }

            Text("Pipeline Stage", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val allowedStatuses = if (myRole.canApprove()) PostStatus.entries else listOf(PostStatus.PLANNED, PostStatus.IN_REVIEW)
                items(allowedStatuses) { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) }
                    )
                }
            }

            Text("Platform", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SocialPlatform.entries) { pf ->
                    FilterChip(
                        selected = platform == pf,
                        onClick = { platform = pf },
                        label = { Text(pf.label) }
                    )
                }
            }

            Text("Content Pillar", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(PostCategory.entries) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            val clientCampaigns = campaigns.filter { it.clientId == null || it.clientId == selectedClient?.id }
            if (clientCampaigns.isNotEmpty()) {
                Text("Campaign (Optional)", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCampaign == null,
                            onClick = { selectedCampaign = null },
                            label = { Text("None") }
                        )
                    }
                    items(clientCampaigns, key = { it.id }) { camp ->
                        FilterChip(
                            selected = selectedCampaign?.id == camp.id,
                            onClick = { selectedCampaign = camp },
                            label = { Text(camp.name) }
                        )
                    }
                }
            }

            // Visual Media Attachments
            Text("Media Attachments (${mediaList.size})", style = MaterialTheme.typography.labelMedium)
            if (mediaList.isNotEmpty()) {
                MediaCarousel(media = mediaList, heightDp = 140)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("pick_gallery_media_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
                OutlinedButton(
                    onClick = { showUrlBox = !showUrlBox },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add URL")
                }
            }
            if (showUrlBox) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = { Text("https://images.unsplash.com/...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = urlInput.isNotBlank(),
                        onClick = {
                            val clean = urlInput.trim()
                            mediaList.add(
                                PostMediaAttachment(
                                    id = "url_${System.currentTimeMillis()}",
                                    title = title.ifBlank { "Attached Visual" },
                                    type = "image",
                                    url = clean,
                                    thumbnailUrl = clean
                                )
                            )
                            urlInput = ""
                            showUrlBox = false
                        }
                    ) { Text("Attach") }
                }
            }

            Spacer(Modifier.height(6.dp))
            Button(
                enabled = title.trim().isNotBlank() && selectedClient != null,
                onClick = {
                    val client = selectedClient ?: return@Button
                    onSave(
                        editingPost?.id,
                        client,
                        selectedCampaign,
                        date,
                        status,
                        category,
                        platform,
                        title.trim(),
                        caption.trim(),
                        mediaList.toList(),
                        editingPost?.parsedActivityLog().orEmpty()
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_post_button")
            ) {
                Text(if (editingPost == null) "Save Post to Calendar" else "Update Post")
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = runCatching {
            LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrElse { System.currentTimeMillis() }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
