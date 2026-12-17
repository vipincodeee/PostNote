package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillingInterval
import com.example.data.CurrencyCode
import com.example.data.PlanTier
import com.example.data.PricingCatalog
import com.example.data.TeamMember
import com.example.data.Workspace
import com.example.data.WorkspaceRole
import com.example.ui.theme.LocalPostNoteColors

@Composable
fun TeamScreen(
    workspaces: List<Workspace>,
    activeWorkspace: Workspace?,
    members: List<TeamMember>,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onSwitchWorkspace: (String) -> Unit,
    onInviteMember: (String, String?, WorkspaceRole) -> Unit,
    onUpdateRole: (TeamMember, WorkspaceRole) -> Unit,
    onRemoveMember: (TeamMember) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var showInviteDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Team & Workspaces",
            subtitle = "Role: ${myRole.label} • ${members.size} member${if (members.size == 1) "" else "s"}",
            onBack = onBack,
            trailing = {
                if (myRole.canManageTeam()) {
                    Button(
                        onClick = { showInviteDialog = true },
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 8.dp).testTag("invite_member_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Invite")
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { Text("Your Workspaces", style = MaterialTheme.typography.titleLarge) }
            items(workspaces, key = { it.id }) { ws ->
                val isCurrent = ws.id == activeWorkspace?.id
                Card(
                    onClick = { onSwitchWorkspace(ws.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isCurrent) ext.terracotta else ext.cardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ws.name, style = MaterialTheme.typography.titleMedium)
                            Text("Owner: ${ws.ownerEmail}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        if (isCurrent) {
                            Icon(Icons.Filled.Check, contentDescription = "Active workspace", tint = ext.terracotta)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(6.dp)); Text("Workspace Members", style = MaterialTheme.typography.titleLarge) }
            items(members, key = { it.id }) { member ->
                var showRoleMenu by remember { mutableStateOf(false) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(member.avatar, style = MaterialTheme.typography.titleSmall, color = ext.terracotta)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.name, style = MaterialTheme.typography.titleMedium)
                            Text("${member.email} • ${member.status}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Box {
                            OutlinedButton(
                                enabled = myRole.canManageTeam() && member.userId != activeWorkspace?.ownerId,
                                onClick = { showRoleMenu = true },
                                shape = CircleShape
                            ) {
                                Text(member.role)
                            }
                            DropdownMenu(expanded = showRoleMenu, onDismissRequest = { showRoleMenu = false }) {
                                WorkspaceRole.entries.filter { it != WorkspaceRole.OWNER }.forEach { r ->
                                    DropdownMenuItem(
                                        text = { Text(r.label) },
                                        onClick = {
                                            showRoleMenu = false
                                            onUpdateRole(member, r)
                                        }
                                    )
                                }
                            }
                        }
                        if (myRole.canManageTeam() && member.userId != activeWorkspace?.ownerId) {
                            IconButton(onClick = { onRemoveMember(member) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove member", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showInviteDialog) {
        var email by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(WorkspaceRole.EDITOR) }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Invite Team Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Google Email *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Access Role", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(WorkspaceRole.ADMIN, WorkspaceRole.MANAGER, WorkspaceRole.EDITOR, WorkspaceRole.VIEWER)) { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = email.contains("@"),
                    onClick = {
                        onInviteMember(email.trim(), name.trim().takeIf { it.isNotBlank() }, role)
                        showInviteDialog = false
                    }
                ) { Text("Send Invite") }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsScreen(
    activeWorkspace: Workspace?,
    themeMode: String,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onSetThemeMode: (String) -> Unit,
    onUpdateWorkspaceProfile: (String, String) -> Unit,
    onOpenTeam: () -> Unit,
    onOpenBilling: () -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var studioName by remember(activeWorkspace?.name) { mutableStateOf(activeWorkspace?.name.orEmpty()) }
    var ownerName by remember(activeWorkspace?.ownerName) { mutableStateOf(activeWorkspace?.ownerName.orEmpty()) }
    val activePlan = remember(activeWorkspace?.planId) {
        PricingCatalog.planById(activeWorkspace?.planId ?: "solo")
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(title = "Studio Settings", onBack = onBack)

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
                        Text("Workspace Profile", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = studioName,
                            onValueChange = { studioName = it },
                            enabled = myRole.canManageTeam(),
                            label = { Text("Studio Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            enabled = myRole.canManageTeam(),
                            label = { Text("Lead / Owner Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (myRole.canManageTeam()) {
                            Button(
                                enabled = studioName.trim().isNotBlank() && ownerName.trim().isNotBlank(),
                                onClick = { onUpdateWorkspaceProfile(studioName.trim(), ownerName.trim()) },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Save Workspace Profile") }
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
                        Text("Appearance", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                Triple("light", "Light", Icons.Filled.LightMode),
                                Triple("dark", "Dark", Icons.Filled.DarkMode),
                                Triple("system", "Auto", Icons.Filled.SettingsBrightness)
                            ).forEach { (key, label, icon) ->
                                val selected = themeMode.equals(key, ignoreCase = true)
                                Surface(
                                    onClick = { onSetThemeMode(key) },
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.subtleSurface,
                                    border = BorderStroke(1.dp, if (selected) ext.terracotta else ext.cardBorder),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).testTag("theme_option_$key")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(icon, contentDescription = label, tint = if (selected) ext.terracotta else ext.mutedText)
                                        Text(label, style = MaterialTheme.typography.labelLarge)
                                    }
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Plan: ${activePlan.name}", style = MaterialTheme.typography.titleLarge)
                            if (activeWorkspace?.foundingMember == true) {
                                Text("Founding Lock", style = MaterialTheme.typography.labelMedium, color = ext.terracotta)
                            }
                        }
                        Text("${activePlan.clientsLimit} • ${activePlan.seatsLimit}", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onOpenTeam, modifier = Modifier.weight(1f)) { Text("Manage Team") }
                            Button(onClick = onOpenBilling, modifier = Modifier.weight(1f)) { Text("Plans & Billing") }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun BillingScreen(
    activeWorkspace: Workspace?,
    myRole: WorkspaceRole,
    onBack: () -> Unit,
    onSelectPlan: (planId: String, interval: String, currency: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalPostNoteColors.current
    var interval by remember(activeWorkspace?.billingInterval) {
        mutableStateOf(BillingInterval.fromRaw(activeWorkspace?.billingInterval))
    }
    var currency by remember(activeWorkspace?.currency) {
        mutableStateOf(CurrencyCode.fromRaw(activeWorkspace?.currency))
    }
    var checkoutPlan by remember { mutableStateOf<PlanTier?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenTopBar(
            title = "Studio Plans",
            subtitle = if (activeWorkspace?.foundingMember == true) "Founding Member Lock active" else "Transparent studio pricing",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    BillingInterval.entries.forEachIndexed { idx, item ->
                        SegmentedButton(
                            selected = interval == item,
                            onClick = { interval = item },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = BillingInterval.entries.size)
                        ) { Text(item.label, maxLines = 1) }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CurrencyCode.entries) { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur.label) }
                        )
                    }
                }
            }

            items(PricingCatalog.plans, key = { it.id }) { plan ->
                val pricing = plan.pricing[currency] ?: plan.pricing[CurrencyCode.USD]!!
                val displayPrice = if (interval == BillingInterval.ANNUAL) pricing.annualMonthly else pricing.launchMonthly
                val isCurrent = activeWorkspace?.planId == plan.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isCurrent) ext.terracotta else ext.cardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(plan.name, style = MaterialTheme.typography.headlineMedium)
                            if (plan.badge != null) {
                                Surface(color = ext.terracotta, shape = CircleShape) {
                                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                        Text(plan.badge, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                        }
                        Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (displayPrice == 0) "Free" else currency.format(displayPrice),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            if (displayPrice > 0) {
                                Text("/mo • ${plan.clientsLimit} • ${plan.seatsLimit}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            }
                        }
                        plan.highlights.forEach { hl ->
                            Text("• $hl", style = MaterialTheme.typography.bodySmall)
                        }
                        if (myRole.canManageTeam()) {
                            Button(
                                enabled = !isCurrent,
                                onClick = { checkoutPlan = plan },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isCurrent) "Current Plan" else "Select ${plan.name}")
                            }
                        }
                    }
                }
            }

            item { Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge) }
            items(PricingCatalog.faqs) { (q, a) ->
                var expanded by remember { mutableStateOf(false) }
                Card(
                    onClick = { expanded = !expanded },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(q, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                        }
                        if (expanded) {
                            Text(a, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    checkoutPlan?.let { chosen ->
        val p = chosen.pricing[currency] ?: chosen.pricing[CurrencyCode.USD]!!
        val amount = if (interval == BillingInterval.ANNUAL) p.annualMonthly else p.launchMonthly
        AlertDialog(
            onDismissRequest = { checkoutPlan = null },
            title = { Text("Confirm ${chosen.name} Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Plan: ${chosen.name} (${interval.label})\nRate: ${currency.format(amount)}/mo • Founding Member Lock",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    // TODO: Integrate Google Play Billing Library (BillingClient) for live in-app subscription purchase verification.
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Note: Live payment processing is stubbed in preview mode. Selecting Confirm updates your workspace plan tier metadata in Firestore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSelectPlan(chosen.id, interval.id, currency.code)
                    checkoutPlan = null
                }) { Text("Confirm Plan") }
            },
            dismissButton = {
                TextButton(onClick = { checkoutPlan = null }) { Text("Cancel") }
            }
        )
    }
}
