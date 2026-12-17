package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PostCategory
import com.example.data.PostMediaAttachment
import com.example.data.PostStatus
import com.example.data.SocialPlatform
import com.example.data.StudioNotification
import com.example.data.Workspace
import com.example.ui.theme.CatBts
import com.example.ui.theme.CatEducate
import com.example.ui.theme.CatEngage
import com.example.ui.theme.CatPost
import com.example.ui.theme.CatQuote
import com.example.ui.theme.CatRelax
import com.example.ui.theme.CatTips
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalPostNoteColors
import com.example.ui.theme.StageApprovedBgDark
import com.example.ui.theme.StageApprovedBgLight
import com.example.ui.theme.StageApprovedHex
import com.example.ui.theme.StageInReviewBgDark
import com.example.ui.theme.StageInReviewBgLight
import com.example.ui.theme.StageInReviewHex
import com.example.ui.theme.StagePlannedBgDark
import com.example.ui.theme.StagePlannedBgLight
import com.example.ui.theme.StagePlannedHex
import com.example.ui.theme.StageScheduledBgDark
import com.example.ui.theme.StageScheduledBgLight
import com.example.ui.theme.StageScheduledHex
import com.example.ui.theme.Terracotta

enum class TopTab(val label: String) {
    HOME("Home"),
    CLIENTS("Clients"),
    CONTENT("Content"),
    QUEUE("Queue"),
    MORE("More")
}

@Composable
fun BrandLogo(large: Boolean = false, modifier: Modifier = Modifier) {
    val ext = LocalPostNoteColors.current
    Text(
        text = buildAnnotatedString {
            append("PostNote")
            withStyle(SpanStyle(color = ext.terracottaDeep)) {
                append(".")
            }
        },
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.Bold,
        style = if (large) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

fun PostCategory.accentColor(): Color = when (this) {
    PostCategory.POST -> CatPost
    PostCategory.TIPS -> CatTips
    PostCategory.BEHIND_THE_SCENES -> CatBts
    PostCategory.QUOTE -> CatQuote
    PostCategory.EDUCATE -> CatEducate
    PostCategory.ENGAGE -> CatEngage
    PostCategory.RELAX -> CatRelax
}

fun PostStatus.accentColor(): Color = when (this) {
    PostStatus.PLANNED -> StagePlannedHex
    PostStatus.IN_REVIEW -> StageInReviewHex
    PostStatus.APPROVED -> StageApprovedHex
    PostStatus.SCHEDULED -> StageScheduledHex
}

@Composable
fun StageBadge(status: PostStatus, modifier: Modifier = Modifier) {
    val isDark = LocalPostNoteColors.current.isDark
    val (bg, fg, icon) = when (status) {
        PostStatus.PLANNED -> Triple(
            if (isDark) StagePlannedBgDark else StagePlannedBgLight,
            StagePlannedHex,
            Icons.Outlined.EditNote
        )
        PostStatus.IN_REVIEW -> Triple(
            if (isDark) StageInReviewBgDark else StageInReviewBgLight,
            StageInReviewHex,
            Icons.Outlined.HourglassTop
        )
        PostStatus.APPROVED -> Triple(
            if (isDark) StageApprovedBgDark else StageApprovedBgLight,
            StageApprovedHex,
            Icons.Filled.CheckCircle
        )
        PostStatus.SCHEDULED -> Triple(
            if (isDark) StageScheduledBgDark else StageScheduledBgLight,
            StageScheduledHex,
            Icons.Filled.Schedule
        )
    }

    Surface(
        color = bg,
        shape = CircleShape,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryBadge(category: PostCategory, modifier: Modifier = Modifier) {
    val color = category.accentColor()
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PlatformBadge(platform: SocialPlatform, modifier: Modifier = Modifier) {
    val tint = when (platform) {
        SocialPlatform.INSTAGRAM -> Color(0xFFE1306C)
        SocialPlatform.FACEBOOK -> Color(0xFF1877F2)
        SocialPlatform.LINKEDIN -> Color(0xFF0A66C2)
        SocialPlatform.TWITTER -> MaterialTheme.colorScheme.onSurface
        SocialPlatform.TIKTOK -> Color(0xFF0D9488)
        SocialPlatform.YOUTUBE -> Color(0xFFDC2626)
        SocialPlatform.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = tint.copy(alpha = 0.1f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = platform.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun parseClientHexColor(hex: String?): Color {
    return remember(hex) {
        runCatching {
            Color(android.graphics.Color.parseColor(hex ?: "#C44D34"))
        }.getOrElse { Terracotta }
    }
}

@Composable
fun MediaCarousel(
    media: List<PostMediaAttachment>,
    modifier: Modifier = Modifier,
    heightDp: Int = 180
) {
    if (media.isEmpty()) return
    var enlargedItem by remember { mutableStateOf<PostMediaAttachment?>(null) }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(media, key = { it.id + it.url }) { item ->
            val previewUrl = item.thumbnailUrl.ifBlank { item.url }
            Box(
                modifier = Modifier
                    .height(heightDp.dp)
                    .aspectRatio(if (media.size == 1) 1.55f else 1.15f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { enlargedItem = item }
            ) {
                AsyncImage(
                    model = previewUrl,
                    contentDescription = item.title.ifBlank { stringResource(R.string.cd_media_preview) },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.type == "video") {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                if (media.size > 1) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${media.indexOf(item) + 1}/${media.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }

    enlargedItem?.let { current ->
        Dialog(
            onDismissRequest = { enlargedItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { enlargedItem = null }
                    .padding(20.dp)
            ) {
                IconButton(
                    onClick = { enlargedItem = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = Color.White
                    )
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = current.url.ifBlank { current.thumbnailUrl },
                        contentDescription = current.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    if (current.title.isNotBlank()) {
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioTopHeader(
    workspaces: List<Workspace>,
    activeWorkspace: Workspace?,
    isOnline: Boolean,
    unreadNotifications: Int,
    notifications: List<StudioNotification>,
    canEdit: Boolean,
    showDrawerButton: Boolean,
    onOpenDrawer: () -> Unit,
    onSwitchWorkspace: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (StudioNotification) -> Unit,
    onNewPostClick: () -> Unit
) {
    val ext = LocalPostNoteColors.current
    var showWsMenu by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showDrawerButton) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(R.string.cd_open_drawer)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { showWsMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.testTag("workspace_switcher_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = activeWorkspace?.name?.ifBlank { "Studio" } ?: "PostNote",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 148.dp)
                                )
                                Icon(
                                    imageVector = Icons.Filled.ExpandMore,
                                    contentDescription = "Switch workspace",
                                    modifier = Modifier.size(16.dp),
                                    tint = ext.mutedText
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showWsMenu,
                            onDismissRequest = { showWsMenu = false }
                        ) {
                            workspaces.forEach { ws ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(ws.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                ws.ownerEmail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.mutedText
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (ws.id == activeWorkspace?.id) {
                                            Icon(Icons.Filled.Check, contentDescription = "Active", tint = ext.terracotta)
                                        }
                                    },
                                    onClick = {
                                        showWsMenu = false
                                        onSwitchWorkspace(ws.id)
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = if (isOnline) EmeraldOnline.copy(alpha = 0.12f) else StageInReviewHex.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = if (isOnline) "Online synced" else "Offline",
                                tint = if (isOnline) EmeraldOnline else StageInReviewHex,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isOnline) "Synced" else "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOnline) EmeraldOnline else StageInReviewHex
                            )
                        }
                    }

                    IconButton(
                        onClick = { showNotifSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge(containerColor = ext.terracotta) {
                                        Text(
                                            text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications)
                            )
                        }
                    }

                    if (canEdit) {
                        Button(
                            onClick = onNewPostClick,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("header_new_post_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Post", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            HorizontalDivider(color = ext.cardBorder)
        }
    }

    if (showNotifSheet) {
        ModalBottomSheet(onDismissRequest = { showNotifSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Studio Activity", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "$unreadNotifications unread notifications",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("mark_all_notifications_read")
                    ) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mark all read")
                    }
                }

                if (notifications.isEmpty()) {
                    Surface(
                        color = ext.subtleSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No review alerts or comments yet. Approval actions and client feedback appear here in real time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(notifications, key = { it.id }) { item ->
                            Surface(
                                onClick = {
                                    showNotifSheet = false
                                    onNotificationClick(item)
                                },
                                color = if (item.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.clientName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.terracotta
                                        )
                                        Text(
                                            text = item.targetSummary ?: item.type,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.mutedText
                                        )
                                    }
                                    Text(
                                        text = item.message,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (!item.comment.isNullOrBlank()) {
                                        Text(
                                            text = "\"${item.comment}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PostNoteBottomBar(
    currentTab: TopTab,
    onSelectTab: (TopTab) -> Unit
) {
    val ext = LocalPostNoteColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            TopTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val (filledIcon, outlineIcon) = when (tab) {
                    TopTab.HOME -> Icons.Filled.Home to Icons.Outlined.Home
                    TopTab.CLIENTS -> Icons.Filled.Groups to Icons.Outlined.Groups
                    TopTab.CONTENT -> Icons.Filled.CalendarMonth to Icons.AutoMirrored.Outlined.LibraryBooks
                    TopTab.QUEUE -> Icons.Filled.CalendarMonth to Icons.Outlined.ListAlt
                    TopTab.MORE -> Icons.Filled.Apps to Icons.Outlined.Apps
                }
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) filledIcon else outlineIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ext.terracotta,
                        selectedTextColor = ext.terracotta,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = ext.mutedText,
                        unselectedTextColor = ext.mutedText
                    ),
                    modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun PostNoteNavRail(
    currentTab: TopTab,
    waitingApprovals: Int,
    onSelectTab: (TopTab) -> Unit
) {
    val ext = LocalPostNoteColors.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.statusBarsPadding()
    ) {
        Spacer(Modifier.height(12.dp))
        TopTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val (filledIcon, outlineIcon) = when (tab) {
                TopTab.HOME -> Icons.Filled.Home to Icons.Outlined.Home
                TopTab.CLIENTS -> Icons.Filled.Groups to Icons.Outlined.Groups
                TopTab.CONTENT -> Icons.Filled.CalendarMonth to Icons.AutoMirrored.Outlined.LibraryBooks
                TopTab.QUEUE -> Icons.Filled.CalendarMonth to Icons.Outlined.ListAlt
                TopTab.MORE -> Icons.Filled.Apps to Icons.Outlined.Apps
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == TopTab.MORE && waitingApprovals > 0) {
                        BadgedBox(badge = { Badge { Text(waitingApprovals.toString()) } }) {
                            Icon(if (selected) filledIcon else outlineIcon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(if (selected) filledIcon else outlineIcon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
