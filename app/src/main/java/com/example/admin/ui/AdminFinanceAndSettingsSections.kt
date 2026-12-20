package com.example.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admin.AdminUiState
import com.example.admin.AdminUserItem
import com.example.admin.AdminViewModel
import com.example.admin.AdminWithdrawalItem
import com.example.data.AppSettings
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBorder
import com.example.ui.theme.AdminDanger
import com.example.ui.theme.AdminInfo
import com.example.ui.theme.AdminPrimaryBg
import com.example.ui.theme.AdminSecondaryBg
import com.example.ui.theme.AdminSecondaryBtn
import com.example.ui.theme.AdminSuccess
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.AdminTextSecondary
import com.example.ui.theme.AdminWarning
import com.example.ui.theme.parseHexColor
import com.example.util.formatFullDateTime
import com.example.util.formatTk

@Composable
fun AdminUsersSection(state: AdminUiState, vm: AdminViewModel) {
    var search by remember { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf<AdminUserItem?>(null) }

    val filtered = remember(state.users, search) {
        state.users.filter {
            search.isBlank() ||
                it.displayName.contains(search, ignoreCase = true) ||
                it.email.contains(search, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Manage Users (${state.users.size})") }
        item { AdminTextField(search, { search = it }, "Search by name or email...") }
        if (filtered.isEmpty()) {
            item { AdminEmptyState("কোনো ইউজার পাওয়া যায়নি।") }
        } else {
            items(filtered, key = { it.uid }) { u ->
                AdminCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedUser = u },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.displayName, color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(u.email, color = AdminTextSecondary, fontSize = 11.sp)
                            Text(
                                "Bal: ৳${formatTk(u.balance)}  •  Win: ৳${formatTk(u.winningCash)}",
                                color = AdminAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        AdminBadge(
                            text = u.status.uppercase(),
                            bgColor = if (u.status == "active") AdminSuccess else AdminDanger
                        )
                    }
                }
            }
        }
    }

    selectedUser?.let { u ->
        UserDetailDialog(
            user = u,
            onDismiss = { selectedUser = null },
            onAdjustBalance = { wallet, delta, note ->
                vm.adjustUserBalance(u, wallet, delta, note)
                selectedUser = null
            },
            onToggleBlock = {
                vm.toggleBlockUser(u)
                selectedUser = null
            },
            onDelete = {
                vm.deleteUser(u)
                selectedUser = null
            },
            onNotify = { title, msg, img ->
                vm.sendUserNotification(u.uid, title, msg, img)
                selectedUser = null
            }
        )
    }
}

@Composable
private fun UserDetailDialog(
    user: AdminUserItem,
    onDismiss: () -> Unit,
    onAdjustBalance: (String, Double, String) -> Unit,
    onToggleBlock: () -> Unit,
    onDelete: () -> Unit,
    onNotify: (String, String, String) -> Unit
) {
    var walletType by remember { mutableStateOf("deposit") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var notifTitle by remember { mutableStateOf("") }
    var notifMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSecondaryBg,
        title = { Text("User: ${user.displayName}", color = AdminTextPrimary, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("UID: ${user.uid}", color = AdminTextSecondary, fontSize = 10.sp)
                Text("Email: ${user.email}", color = AdminTextPrimary, fontSize = 12.sp)
                Text("Referral Code: ${user.referralCode.ifBlank { "N/A" }}", color = AdminAccent, fontSize = 12.sp)
                Text(
                    "Deposit: ৳${formatTk(user.depositBalance)} | Win: ৳${formatTk(user.winningCash)} | Bonus: ৳${formatTk(user.bonusCash)}",
                    color = AdminTextPrimary,
                    fontSize = 11.sp
                )
                HorizontalDivider(color = AdminBorder)
                Text("Adjust Balance", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("deposit", "winning", "bonus").forEach { type ->
                        val active = walletType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) AdminBlue else AdminPrimaryBg)
                                .border(1.dp, if (active) AdminBlue else AdminBorder, RoundedCornerShape(6.dp))
                                .clickable { walletType = type }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type.replaceFirstChar { it.uppercase() }, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
                AdminTextField(amount, { amount = it }, "Amount (+/- e.g. 50 or -20)", keyboardType = KeyboardType.Number)
                AdminTextField(note, { note = it }, "Note / Reason")
                AdminPrimaryButton("Update Balance", onClick = {
                    val delta = amount.toDoubleOrNull() ?: 0.0
                    if (delta != 0.0) onAdjustBalance(walletType, delta, note)
                }, bgColor = AdminBlue, modifier = Modifier.fillMaxWidth())

                HorizontalDivider(color = AdminBorder)
                Text("Send Notification", color = AdminInfo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                AdminTextField(notifTitle, { notifTitle = it }, "Notification Title")
                AdminTextField(notifMsg, { notifMsg = it }, "Message", singleLine = false, maxLines = 2)
                AdminPrimaryButton("Send to User", onClick = {
                    onNotify(notifTitle, notifMsg, "")
                }, bgColor = AdminInfo, modifier = Modifier.fillMaxWidth())

                HorizontalDivider(color = AdminBorder)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminPrimaryButton(
                        text = if (user.status == "active") "Block" else "Unblock",
                        bgColor = if (user.status == "active") AdminWarning else AdminSuccess,
                        onClick = onToggleBlock,
                        modifier = Modifier.weight(1f)
                    )
                    AdminPrimaryButton(
                        text = "Delete",
                        bgColor = AdminDanger,
                        onClick = onDelete,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = AdminAccent) }
        }
    )
}

@Composable
fun AdminAnalyticsSection(state: AdminUiState) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AdminSectionHeader("ব্যবহারকারী বিশ্লেষণ") }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top 10 Spenders", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (state.analytics.topSpenders.isEmpty()) {
                        Text("No completed deposit data.", color = AdminTextSecondary, fontSize = 12.sp)
                    } else {
                        state.analytics.topSpenders.forEach { (u, amt) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(u.displayName, color = AdminTextPrimary, fontSize = 13.sp)
                                Text("৳${formatTk(amt)}", color = AdminSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top 10 Active Players", color = AdminInfo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (state.analytics.mostActive.isEmpty()) {
                        Text("No tournament participation data.", color = AdminTextSecondary, fontSize = 12.sp)
                    } else {
                        state.analytics.mostActive.forEach { (u, cnt) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(u.displayName, color = AdminTextPrimary, fontSize = 13.sp)
                                Text("$cnt matches", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Inactive Users (> 15 days)", color = AdminWarning, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (state.analytics.inactiveUsers.isEmpty()) {
                        Text("No inactive users found.", color = AdminTextSecondary, fontSize = 12.sp)
                    } else {
                        state.analytics.inactiveUsers.forEach { u ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(u.displayName, color = AdminTextPrimary, fontSize = 13.sp)
                                Text(
                                    if (u.lastLogin > 0) formatFullDateTime(u.lastLogin) else "Never",
                                    color = AdminTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsSection(state: AdminUiState, vm: AdminViewModel) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AdminSectionHeader("Send Notifications") }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Global Notification (All Users)", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    AdminTextField(title, { title = it }, "শিরোনাম")
                    AdminTextField(message, { message = it }, "বার্তা", singleLine = false, maxLines = 3)
                    AdminTextField(imageUrl, { imageUrl = it }, "Image URL (Optional)")
                    AdminPrimaryButton("Send to All Users", bgColor = AdminBlue, onClick = {
                        vm.sendGlobalNotification(title, message, imageUrl)
                        title = ""; message = ""; imageUrl = ""
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        item {
            Text("Notification History", color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        if (state.notifications.isEmpty()) {
            item { AdminEmptyState("কোনো নোটিফিকেশন পাঠানো হয়নি।") }
        } else {
            items(state.notifications, key = { it.id }) { n ->
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(n.title, color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(n.message, color = AdminTextSecondary, fontSize = 12.sp)
                        Text(formatFullDateTime(n.timestamp), color = AdminAccent, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminWithdrawalsSection(state: AdminUiState, vm: AdminViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    val statusFilter = listOf("pending", "completed", "rejected")[tab]
    val itemsList = remember(state.withdrawals, statusFilter) {
        state.withdrawals.filter { it.status == statusFilter }
    }
    var actionTarget by remember { mutableStateOf<Pair<AdminWithdrawalItem, Boolean>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Manage Withdrawals") }
        item {
            AdminFilterTabs(
                labels = listOf("অপেক্ষমাণ (${state.stats.pendingWithdrawals})", "সম্পন্ন", "প্রত্যাখ্যাত"),
                selected = tab,
                onSelect = { tab = it }
            )
        }
        if (itemsList.isEmpty()) {
            item { AdminEmptyState("এই তালিকায় কোনো উত্তোলন নেই।") }
        } else {
            items(itemsList, key = { it.id }) { w ->
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(w.userName, color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("৳${formatTk(w.amount)}", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text("${w.method} • ${w.mobile}", color = AdminInfo, fontSize = 12.sp)
                        Text(formatFullDateTime(w.requestedAt), color = AdminTextSecondary, fontSize = 10.sp)
                        if (w.adminNote.isNotBlank()) Text("Note: ${w.adminNote}", color = AdminSuccess, fontSize = 11.sp)
                        if (w.reason.isNotBlank()) Text("Reason: ${w.reason}", color = AdminDanger, fontSize = 11.sp)
                        if (w.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AdminPrimaryButton("অনুমোদন", onClick = { actionTarget = w to true }, bgColor = AdminSuccess, modifier = Modifier.weight(1f))
                                AdminPrimaryButton("প্রত্যাখ্যান", onClick = { actionTarget = w to false }, bgColor = AdminDanger, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    actionTarget?.let { (item, approve) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            containerColor = AdminSecondaryBg,
            title = { Text(if (approve) "উত্তোলন অনুমোদন" else "উত্তোলন প্রত্যাখ্যান", color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${item.userName} • ৳${formatTk(item.amount)} (${item.method}: ${item.mobile})", color = AdminAccent, fontSize = 12.sp)
                    AdminTextField(
                        note,
                        { note = it },
                        if (approve) "Admin Note / Txn ID (optional)" else "প্রত্যাখ্যানের কারণ"
                    )
                    if (!approve) {
                        Text("প্রত্যাখ্যান করলে টাকা ইউজারের Winning Cash-এ অটো রিফান্ড হবে।", color = AdminWarning, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                AdminPrimaryButton(
                    text = if (approve) "Approve" else "Reject & Refund",
                    bgColor = if (approve) AdminSuccess else AdminDanger,
                    onClick = {
                        vm.processWithdrawal(item, approve, note)
                        actionTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { actionTarget = null }) { Text("Cancel", color = AdminTextSecondary) }
            }
        )
    }
}

@Composable
fun AdminDepositsSection(state: AdminUiState, vm: AdminViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    val statusFilter = listOf("pending", "completed", "rejected")[tab]
    val itemsList = remember(state.deposits, statusFilter) {
        state.deposits.filter { it.status == statusFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Manage Deposits") }
        item {
            AdminFilterTabs(
                labels = listOf("অপেক্ষমাণ (${state.stats.pendingDeposits})", "সম্পন্ন", "প্রত্যাখ্যাত"),
                selected = tab,
                onSelect = { tab = it }
            )
        }
        if (itemsList.isEmpty()) {
            item { AdminEmptyState("এই তালিকায় কোনো ডিপোজিট নেই।") }
        } else {
            items(itemsList, key = { it.id }) { d ->
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(d.userName, color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("৳${formatTk(d.amount)}", color = AdminSuccess, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text("${d.method} • TrxID/UTR: ${d.transactionId.ifBlank { "N/A" }}", color = AdminAccent, fontSize = 12.sp)
                        Text(formatFullDateTime(d.requestedAt), color = AdminTextSecondary, fontSize = 10.sp)
                        if (d.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AdminPrimaryButton("Complete", onClick = { vm.processDeposit(d, true) }, bgColor = AdminSuccess, modifier = Modifier.weight(1f))
                                AdminPrimaryButton("Reject", onClick = { vm.processDeposit(d, false) }, bgColor = AdminDanger, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReferralsSection(state: AdminUiState, vm: AdminViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    val statusFilter = if (tab == 0) "pending" else "credited"
    val itemsList = remember(state.referrals, statusFilter) {
        state.referrals.filter { it.status == statusFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("রেফারেল পরিচালনা") }
        item {
            AdminFilterTabs(
                labels = listOf("অপেক্ষমাণ (${state.stats.pendingReferrals})", "প্রদত্ত"),
                selected = tab,
                onSelect = { tab = it }
            )
        }
        if (itemsList.isEmpty()) {
            item { AdminEmptyState("কোনো রেফারেল রিকোয়েস্ট নেই।") }
        } else {
            items(itemsList, key = { it.id }) { r ->
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Referrer: ${r.referrerName}", color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("New User: ${r.newUserName}", color = AdminTextSecondary, fontSize = 12.sp)
                        if (r.status == "pending") {
                            AdminPrimaryButton(
                                text = "Credit ৳${formatTk(state.settings.referralBonus)} Bonus",
                                onClick = { vm.creditReferral(r) },
                                bgColor = AdminBlue,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            AdminBadge("Credited ৳${formatTk(r.bonusAmount)}", AdminSuccess)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminThemeSection(state: AdminUiState, vm: AdminViewModel) {
    val defaultTheme = remember {
        mapOf(
            "primary-bg" to "#F8FAFC",
            "secondary-bg" to "#FFFFFF",
            "card-bg" to "#FFFFFF",
            "text-primary" to "#1E293B",
            "text-secondary" to "#64748B",
            "accent-color" to "#F59E0B",
            "primary-button-bg" to "#3B82F6",
            "border-color" to "#E2E8F0",
            "success-color" to "#10B981",
            "danger-color" to "#EF4444",
            "warning-color" to "#F59E0B"
        )
    }
    val draft = remember(state.settings.theme) {
        mutableStateMapOf<String, String>().apply {
            defaultTheme.forEach { (k, v) -> put(k, state.settings.theme[k] ?: v) }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Theme Customization") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    defaultTheme.forEach { (k, v) -> draft[k] = v }
                }, modifier = Modifier.weight(1f)) {
                    Text("Light HTML", color = AdminTextPrimary, fontSize = 11.sp)
                }
                OutlinedButton(onClick = {
                    val dark = mapOf(
                        "primary-bg" to "#0F172A", "secondary-bg" to "#1E293B", "card-bg" to "#1E293B",
                        "text-primary" to "#E2E8F0", "text-secondary" to "#94A3B8", "accent-color" to "#FACC15",
                        "primary-button-bg" to "#3B82F6", "border-color" to "#334155", "success-color" to "#10B981",
                        "danger-color" to "#EF4444", "warning-color" to "#F59E0B"
                    )
                    dark.forEach { (k, v) -> draft[k] = v }
                }, modifier = Modifier.weight(1f)) {
                    Text("Dark Slate", color = AdminAccent, fontSize = 11.sp)
                }
                OutlinedButton(onClick = {
                    val red = mapOf(
                        "primary-bg" to "#111827", "secondary-bg" to "#1F2937", "card-bg" to "#1F2937",
                        "text-primary" to "#F9FAFB", "text-secondary" to "#9CA3AF", "accent-color" to "#EF4444",
                        "primary-button-bg" to "#D97706", "border-color" to "#374151", "success-color" to "#10B981",
                        "danger-color" to "#EF4444", "warning-color" to "#F59E0B"
                    )
                    red.forEach { (k, v) -> draft[k] = v }
                }, modifier = Modifier.weight(1f)) {
                    Text("Gaming Red", color = AdminDanger, fontSize = 11.sp)
                }
            }
        }
        items(defaultTheme.keys.toList()) { key ->
            val value = draft[key].orEmpty()
            AdminCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(value, AdminBorder))
                            .border(1.dp, AdminBorder, CircleShape)
                    )
                    AdminTextField(
                        value = value,
                        onValueChange = { draft[key] = it },
                        label = key,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminPrimaryButton("Reset Default", bgColor = AdminSecondaryBtn, onClick = { vm.resetTheme() }, modifier = Modifier.weight(1f))
                AdminPrimaryButton("Save Theme", bgColor = AdminSuccess, onClick = { vm.saveTheme(draft.toMap()) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun AdminSettingsSection(state: AdminUiState, vm: AdminViewModel) {
    val s = state.settings
    var appName by remember(s) { mutableStateOf(s.appName) }
    var logoUrl by remember(s) { mutableStateOf(s.logoUrl) }
    var signupBonus by remember(s) { mutableStateOf(s.signupBonus.toInt().toString()) }
    var minWithdraw by remember(s) { mutableStateOf(s.minWithdraw.toInt().toString()) }
    var referralBonus by remember(s) { mutableStateOf(s.referralBonus.toInt().toString()) }
    var supportContact by remember(s) { mutableStateOf(s.supportContact) }
    var bkashNumber by remember(s) { mutableStateOf(s.bkashNumber) }
    var nagadNumber by remember(s) { mutableStateOf(s.nagadNumber) }
    var telegramHandle by remember(s) { mutableStateOf(s.telegramHandle) }
    var telegramUrl by remember(s) { mutableStateOf(s.telegramUrl) }
    var privacy by remember(s) { mutableStateOf(s.policyPrivacy) }
    var terms by remember(s) { mutableStateOf(s.policyTerms) }
    var refund by remember(s) { mutableStateOf(s.policyRefund) }
    var fairPlay by remember(s) { mutableStateOf(s.policyFairPlay) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("App Settings") }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminTextField(appName, { appName = it }, "App Name")
                    AdminTextField(logoUrl, { logoUrl = it }, "Logo URL")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminTextField(signupBonus, { signupBonus = it }, "Signup Bonus", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                        AdminTextField(referralBonus, { referralBonus = it }, "Ref Bonus", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    }
                    AdminTextField(minWithdraw, { minWithdraw = it }, "Min Withdraw", keyboardType = KeyboardType.Number)
                    AdminTextField(supportContact, { supportContact = it }, "Support WhatsApp / Contact")
                    AdminTextField(bkashNumber, { bkashNumber = it }, "bKash Merchant/Personal Number")
                    AdminTextField(nagadNumber, { nagadNumber = it }, "Nagad Merchant/Personal Number")
                    AdminTextField(telegramHandle, { telegramHandle = it }, "Telegram Handle (without @)")
                    AdminTextField(telegramUrl, { telegramUrl = it }, "Telegram URL")
                    AdminTextField(privacy, { privacy = it }, "Privacy Policy", singleLine = false, maxLines = 3)
                    AdminTextField(terms, { terms = it }, "Terms & Conditions", singleLine = false, maxLines = 3)
                    AdminTextField(refund, { refund = it }, "Refund Policy", singleLine = false, maxLines = 3)
                    AdminTextField(fairPlay, { fairPlay = it }, "Fair Play Policy", singleLine = false, maxLines = 3)
                    AdminPrimaryButton(
                        text = "Save Settings",
                        bgColor = AdminSuccess,
                        onClick = {
                            vm.saveSettings(
                                AppSettings(
                                    appName = appName.ifBlank { "Khelo FreeFire" },
                                    logoUrl = logoUrl,
                                    signupBonus = signupBonus.toDoubleOrNull() ?: 10.0,
                                    minWithdraw = minWithdraw.toDoubleOrNull() ?: 100.0,
                                    referralBonus = referralBonus.toDoubleOrNull() ?: 5.0,
                                    supportContact = supportContact,
                                    bkashNumber = bkashNumber,
                                    nagadNumber = nagadNumber,
                                    upiDetails = bkashNumber,
                                    telegramHandle = telegramHandle,
                                    telegramUrl = telegramUrl,
                                    policyPrivacy = privacy,
                                    policyTerms = terms,
                                    policyRefund = refund,
                                    policyFairPlay = fairPlay,
                                    theme = s.theme
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminFilterTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AdminSecondaryBg)
            .border(1.dp, AdminBorder, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            val active = idx == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (active) AdminBlue else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) Color.White else AdminTextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
