package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Client
import com.example.data.Post
import com.example.data.PostStatus
import com.example.data.WorkspaceRole
import com.example.ui.components.CategoryBadge
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StageBadge
import com.example.ui.components.accentColor
import com.example.ui.components.parseClientHexColor
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.StageInReviewHex
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class QueueTimeFilter(val label: String) {
    UPCOMING("Upcoming"),
    PAST("Past"),
    ALL("All")
}

@Composable
fun HomeScreen(
    clients: List<Client>,
    posts: List<Post>,
    myRole: WorkspaceRole,
    onOpenPost: (Post) -> Unit,
    onNewPost: (String?) -> Unit,
    onBulkStatusChange: (List<Post>, PostStatus) -> Unit,
    onBulkDelete: (List<Post>) -> Unit
) {
    val ext = LocalPostNoteColors.current
    val today = remember { LocalDate.now() }
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val todayStr = remember(today) { today.format(isoFmt) }

    var currentMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDateStr by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var timeFilter by remember { mutableStateOf(QueueTimeFilter.UPCOMING) }
    var selectedClientId by remember { mutableStateOf<String?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedPostIds by remember { mutableStateOf(setOf<String>()) }

    val delayedPosts = remember(posts, todayStr) {
        posts.filter { it.date < todayStr && (it.postStatus == PostStatus.PLANNED || it.postStatus == PostStatus.IN_REVIEW) }
    }
    val todaysPosts = remember(posts, todayStr) {
        posts.filter { it.date == todayStr }
    }

    val postsByDate = remember(posts) { posts.groupBy { it.date } }

    val filteredQueue = remember(posts, selectedDateStr, searchQuery, timeFilter, selectedClientId, todayStr) {
        posts.filter { post ->
            val matchDate = selectedDateStr == null || post.date == selectedDateStr
            val matchClient = selectedClientId == null || post.clientId == selectedClientId
            val matchTime = when {
                selectedDateStr != null -> true
                timeFilter == QueueTimeFilter.UPCOMING -> post.date >= todayStr
                timeFilter == QueueTimeFilter.PAST -> post.date < todayStr
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                post.title.lowercase().contains(q) ||
                post.caption.lowercase().contains(q) ||
                post.clientName.lowercase().contains(q)
            matchDate && matchClient && matchTime && matchQuery
        }.sortedBy { it.date }
    }

    val groupedQueue = remember(filteredQueue) { filteredQueue.groupBy { it.date } }
    val clientColorMap = remember(clients) { clients.associate { it.id to it.color } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Delayed Warning Banner
        if (delayedPosts.isNotEmpty()) {
            item(key = "delayed_alert") {
                Surface(
                    color = StageInReviewHex.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StageInReviewHex.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Delayed posts alert",
                            tint = StageInReviewHex
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${delayedPosts.size} delayed post${if (delayedPosts.size == 1) "" else "s"} need attention",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Scheduled prior to today and still in Planned or In Review.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        TextButton(onClick = { timeFilter = QueueTimeFilter.PAST; selectedDateStr = null }) {
                            Text("Review")
                        }
                    }
                }
            }
        }

        // Monthly Editorial Calendar Card
        item(key = "editorial_calendar") {
            EditorialCalendarCard(
                month = currentMonth,
                today = today,
                selectedDateStr = selectedDateStr,
                postsByDate = postsByDate,
                onPrevMonth = { currentMonth = currentMonth.minusMonths(1) },
                onNextMonth = { currentMonth = currentMonth.plusMonths(1) },
                onSelectDate = { dateStr ->
                    selectedDateStr = if (selectedDateStr == dateStr) null else dateStr
                }
            )
        }

        // Today's Schedule Snapshot
        item(key = "today_schedule") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Today's Schedule", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${todaysPosts.size} post${if (todaysPosts.size == 1) "" else "s"} lined up for $todayStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        if (myRole.canEdit()) {
                            OutlinedButton(
                                onClick = { onNewPost(todayStr) },
                                shape = CircleShape,
                                modifier = Modifier.testTag("home_add_today_post")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Today")
                            }
                        }
                    }
                    if (todaysPosts.isEmpty()) {
                        Text(
                            text = "No posts scheduled for today yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    } else {
                        todaysPosts.forEach { post ->
                            Surface(
                                onClick = { onOpenPost(post) },
                                color = ext.subtleSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(parseClientHexColor(clientColorMap[post.clientId]))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(post.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${post.clientName} • ${post.platform}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                    }
                                    StageBadge(post.postStatus)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Queue Controls: Search, Time Toggle, Client Filter, Multi-select
        item(key = "queue_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedDateStr != null) "Schedule for $selectedDateStr" else "Editorial Queue",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (selectedDateStr != null) {
                            TextButton(onClick = { selectedDateStr = null }) {
                                Text("Clear day")
                            }
                        }
                        if (myRole.canEdit()) {
                            TextButton(
                                onClick = {
                                    selectionMode = !selectionMode
                                    if (!selectionMode) selectedPostIds = emptySet()
                                },
                                modifier = Modifier.testTag("home_bulk_select_toggle")
                            ) {
                                Text(if (selectionMode) "Done" else "Select")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    placeholder = { Text("Search posts, captions, or clients") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QueueTimeFilter.entries) { tf ->
                        FilterChip(
                            selected = timeFilter == tf && selectedDateStr == null,
                            onClick = {
                                selectedDateStr = null
                                timeFilter = tf
                            },
                            label = { Text(tf.label) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedClientId == null,
                            onClick = { selectedClientId = null },
                            label = { Text("All Clients") }
                        )
                    }
                    items(clients, key = { it.id }) { client ->
                        FilterChip(
                            selected = selectedClientId == client.id,
                            onClick = {
                                selectedClientId = if (selectedClientId == client.id) null else client.id
                            },
                            label = { Text(client.name) }
                        )
                    }
                }

                if (selectionMode && selectedPostIds.isNotEmpty()) {
                    val chosen = filteredQueue.filter { it.id in selectedPostIds }
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${chosen.size} selected",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    Button(
                                        onClick = {
                                            onBulkStatusChange(chosen, PostStatus.IN_REVIEW)
                                            selectionMode = false
                                            selectedPostIds = emptySet()
                                        }
                                    ) { Text("Send Review") }
                                }
                                if (myRole.canApprove()) {
                                    item {
                                        Button(
                                            onClick = {
                                                onBulkStatusChange(chosen, PostStatus.APPROVED)
                                                selectionMode = false
                                                selectedPostIds = emptySet()
                                            }
                                        ) { Text("Approve") }
                                    }
                                    item {
                                        Button(
                                            onClick = {
                                                onBulkStatusChange(chosen, PostStatus.SCHEDULED)
                                                selectionMode = false
                                                selectedPostIds = emptySet()
                                            }
                                        ) { Text("Schedule") }
                                    }
                                }
                                if (myRole.canDelete()) {
                                    item {
                                        Button(
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                            onClick = {
                                                onBulkDelete(chosen)
                                                selectionMode = false
                                                selectedPostIds = emptySet()
                                            }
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
        }

        if (groupedQueue.isEmpty()) {
            item(key = "empty_queue") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("No matching posts in this view", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Tap + Post to schedule content or adjust your filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                        if (myRole.canEdit()) {
                            Button(onClick = { onNewPost(selectedDateStr) }) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create Post")
                            }
                        }
                    }
                }
            }
        } else {
            groupedQueue.forEach { (dateKey, dayPosts) ->
                item(key = "header_$dateKey") {
                    Text(
                        text = formatFriendlyDateHeader(dateKey, todayStr),
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.terracotta,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(dayPosts, key = { it.id }) { post ->
                    EditorialPostCard(
                        post = post,
                        clientColor = parseClientHexColor(clientColorMap[post.clientId]),
                        selectionMode = selectionMode,
                        selected = post.id in selectedPostIds,
                        onToggleSelect = {
                            selectedPostIds = if (post.id in selectedPostIds) selectedPostIds - post.id else selectedPostIds + post.id
                        },
                        onClick = { onOpenPost(post) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun EditorialCalendarCard(
    month: YearMonth,
    today: LocalDate,
    selectedDateStr: String?,
    postsByDate: Map<String, List<Post>>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    val ext = LocalPostNoteColors.current
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val monthTitle = remember(month) {
        "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}"
    }
    val firstDayOffset = remember(month) { month.atDay(1).dayOfWeek.value % 7 } // Sun=0..Sat=6
    val totalDays = remember(month) { month.lengthOfMonth() }
    val totalCells = ((firstDayOffset + totalDays + 6) / 7) * 7

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(monthTitle, style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onPrevMonth, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            for (row in 0 until (totalCells / 7)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val idx = row * 7 + col
                        val dayNum = idx - firstDayOffset + 1
                        if (dayNum in 1..totalDays) {
                            val dateObj = month.atDay(dayNum)
                            val dateStr = dateObj.format(isoFmt)
                            val dayPosts = postsByDate[dateStr].orEmpty()
                            val isToday = dateObj == today
                            val isSelected = selectedDateStr == dateStr

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSelected -> ext.terracotta
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.dp, ext.terracotta, RoundedCornerShape(10.dp))
                                        } else Modifier
                                    )
                                    .clickable { onSelectDate(dateStr) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        dayPosts.take(3).forEach { p ->
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else p.postCategory.accentColor())
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(0.95f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialPostCard(
    post: Post,
    clientColor: Color,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onClick: () -> Unit
) {
    val ext = LocalPostNoteColors.current
    Card(
        onClick = { if (selectionMode) onToggleSelect() else onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (selected) ext.terracotta else ext.cardBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectionMode) {
                        Icon(
                            imageVector = if (selected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                            contentDescription = "Select post",
                            tint = if (selected) ext.terracotta else ext.mutedText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(clientColor)
                    )
                    Text(
                        text = post.clientName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PlatformBadge(post.postPlatform)
                }
                StageBadge(post.postStatus)
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(post.postCategory)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!post.campaign.isNullOrBlank()) {
                        Text(
                            text = post.campaign,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val commentsCount = post.parsedActivityLog().count { it.comment.isNotBlank() }
                    if (commentsCount > 0) {
                        Text(
                            text = "$commentsCount note${if (commentsCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.terracotta
                        )
                    }
                }
            }
        }
    }
}

private fun formatFriendlyDateHeader(dateStr: String, todayStr: String): String {
    if (dateStr == todayStr) return "TODAY • $dateStr"
    val tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
    if (dateStr == tomorrow) return "TOMORROW • $dateStr"
    return runCatching {
        val parsed = LocalDate.parse(dateStr)
        val dayName = parsed.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()
        val monthName = parsed.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()
        "$dayName, $monthName ${parsed.dayOfMonth} • $dateStr"
    }.getOrDefault(dateStr)
}
