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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.admin.AdminDashboardStats
import com.example.admin.AdminUiState
import com.example.admin.AdminViewModel
import com.example.data.GameItem
import com.example.data.PromotionItem
import com.example.data.TournamentItem
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBorder
import com.example.ui.theme.AdminDanger
import com.example.ui.theme.AdminDarkCard
import com.example.ui.theme.AdminInfo
import com.example.ui.theme.AdminPrimaryBg
import com.example.ui.theme.AdminSecondaryBg
import com.example.ui.theme.AdminSecondaryBtn
import com.example.ui.theme.AdminSuccess
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.AdminTextSecondary
import com.example.ui.theme.AdminWarning
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.util.formatFullDateTime
import com.example.util.formatTk

@Composable
fun AdminDashboardSection(stats: AdminDashboardStats) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AdminSectionHeader("Dashboard Overview") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile("মোট ব্যবহারকারী", "${stats.totalUsers}", AdminBlue, Modifier.weight(1f))
                AdminStatTile("সক্রিয়/আসন্ন টুর্নামেন্ট", "${stats.activeTournaments}", AdminInfo, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile("অপেক্ষমাণ উত্তোলন", "${stats.pendingWithdrawals}", AdminWarning, Modifier.weight(1f))
                AdminStatTile("সম্পন্ন উত্তোলন", "${stats.completedWithdrawals}", AdminSuccess, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile("প্রত্যাখ্যাত উত্তোলন", "${stats.rejectedWithdrawals}", AdminDarkCard, Modifier.weight(1f))
                AdminStatTile("মোট গেমস", "${stats.totalGames}", AdminSecondaryBtn, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile("মোট প্রমোশন", "${stats.totalPromotions}", AdminSecondaryBtn, Modifier.weight(1f))
                AdminStatTile("Finished Matches", "${stats.finishedTournaments}", AdminSecondaryBtn, Modifier.weight(1f))
            }
        }
        item {
            AdminCard {
                Column {
                    Text(
                        text = "New User Signups (Last 7 Days)",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = AdminTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    NewUserBarChart(data = stats.dailySignups)
                }
            }
        }
    }
}

@Composable
fun AdminGamesSection(state: AdminUiState, vm: AdminViewModel) {
    var editingGame by remember { mutableStateOf<GameItem?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("গেমস পরিচালনা") {
                AdminPrimaryButton("Add Game", onClick = {
                    editingGame = null
                    showForm = true
                })
            }
        }
        if (state.games.isEmpty()) {
            item { AdminEmptyState("কোনো গেম যোগ করা হয়নি।") }
        } else {
            items(state.games, key = { it.id }) { g ->
                AdminCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = g.imageUrl,
                            contentDescription = g.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp, 42.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(AdminPrimaryBg)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.name, color = AdminTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("ID: ${g.id}", color = AdminTextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { editingGame = g; showForm = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = AdminAccent)
                        }
                        IconButton(onClick = { vm.deleteGame(g.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = AdminDanger)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var name by remember(editingGame) { mutableStateOf(editingGame?.name.orEmpty()) }
        var imageUrl by remember(editingGame) { mutableStateOf(editingGame?.imageUrl.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            containerColor = AdminSecondaryBg,
            title = { Text(if (editingGame == null) "Add New Game" else "Edit Game", color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminTextField(name, { name = it }, "Game Name")
                    AdminTextField(imageUrl, { imageUrl = it }, "Image URL")
                }
            },
            confirmButton = {
                AdminPrimaryButton("Save", onClick = {
                    vm.saveGame(editingGame?.id, name, imageUrl)
                    showForm = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Cancel", color = AdminTextSecondary) }
            }
        )
    }
}

@Composable
fun AdminPromotionsSection(state: AdminUiState, vm: AdminViewModel) {
    var editing by remember { mutableStateOf<PromotionItem?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("Manage Promotions") {
                AdminPrimaryButton("Add Promotion", onClick = {
                    editing = null
                    showForm = true
                })
            }
        }
        if (state.promotions.isEmpty()) {
            item { AdminEmptyState("কোনো প্রমোশন ব্যানার নেই।") }
        } else {
            items(state.promotions, key = { it.id }) { p ->
                AdminCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = p.imageUrl,
                            contentDescription = "Promotion",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp, 46.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(AdminPrimaryBg)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.link.ifBlank { "No link" },
                                color = AdminTextPrimary,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { editing = p; showForm = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = AdminAccent)
                        }
                        IconButton(onClick = { vm.deletePromotion(p.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = AdminDanger)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var imageUrl by remember(editing) { mutableStateOf(editing?.imageUrl.orEmpty()) }
        var link by remember(editing) { mutableStateOf(editing?.link.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            containerColor = AdminSecondaryBg,
            title = { Text(if (editing == null) "Add Promotion" else "Edit Promotion", color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminTextField(imageUrl, { imageUrl = it }, "Image URL")
                    AdminTextField(link, { link = it }, "Link URL (optional)")
                }
            },
            confirmButton = {
                AdminPrimaryButton("Save", onClick = {
                    vm.savePromotion(editing?.id, imageUrl, link)
                    showForm = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Cancel", color = AdminTextSecondary) }
            }
        )
    }
}

@Composable
fun AdminTournamentsSection(state: AdminUiState, vm: AdminViewModel) {
    var editing by remember { mutableStateOf<TournamentItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val gameMap = remember(state.games) { state.games.associateBy({ it.id }, { it.name }) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("Manage Tournaments") {
                AdminPrimaryButton("Add Match", onClick = {
                    editing = null
                    showForm = true
                })
            }
        }
        if (state.tournaments.isEmpty()) {
            item { AdminEmptyState("কোনো টুর্নামেন্ট নেই।") }
        } else {
            items(state.tournaments, key = { it.id }) { t ->
                val statusColor = when (t.status.lowercase()) {
                    "ongoing" -> AdminDanger
                    "result", "completed" -> AdminSuccess
                    else -> AdminBlue
                }
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AdminTextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            AdminBadge(t.status.uppercase(), statusColor)
                        }
                        Text(
                            text = "${gameMap[t.gameId] ?: "Game"} • ${t.mode} • Fee ৳${formatTk(t.entryFee)} • Prize ৳${formatTk(t.prizePool)} • ${t.registeredCount}/${t.maxPlayers}",
                            fontSize = 11.sp,
                            color = AdminTextSecondary
                        )
                        if (t.startTime > 0L) {
                            Text(
                                text = "Start: ${formatFullDateTime(t.startTime)}",
                                fontSize = 11.sp,
                                color = AdminTextSecondary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { vm.openRegisteredPlayers(t) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.People, contentDescription = null, tint = AdminInfo, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Players (${t.registeredCount})", fontSize = 11.sp, color = AdminInfo)
                            }
                            OutlinedButton(
                                onClick = { editing = t; showForm = true },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = AdminAccent, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit", fontSize = 11.sp, color = AdminAccent)
                            }
                            OutlinedButton(
                                onClick = { vm.deleteTournament(t.id) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = AdminDanger, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        TournamentFormDialog(
            initial = editing,
            games = state.games,
            onDismiss = { showForm = false },
            onSave = { item, tags ->
                vm.saveTournament(item, tags)
                showForm = false
            }
        )
    }

    if (state.showRegisteredPlayersModal) {
        AlertDialog(
            onDismissRequest = { vm.dismissRegisteredPlayers() },
            containerColor = AdminSecondaryBg,
            title = { Text("Players: ${state.registeredPlayersTitle} (${state.registeredPlayers.size})", color = AdminTextPrimary, fontSize = 15.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.registeredPlayers.isEmpty()) {
                        Text("No players registered.", color = AdminTextSecondary, fontSize = 13.sp)
                    } else {
                        state.registeredPlayers.forEach { p ->
                            Surface(
                                color = AdminPrimaryBg,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${p.displayName} (${p.email})", color = AdminTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("P1: ${p.username.ifBlank { "N/A" }} | UID: ${p.gameUid.ifBlank { "N/A" }}", color = AdminAccent, fontSize = 11.sp)
                                    if (p.teammateUsername.isNotBlank() || p.teammateGameUid.isNotBlank()) {
                                        Text("P2: ${p.teammateUsername} | UID: ${p.teammateGameUid}", color = AdminTextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.dismissRegisteredPlayers() }) {
                    Text("Close", color = AdminAccent)
                }
            }
        )
    }
}

@Composable
private fun TournamentFormDialog(
    initial: TournamentItem?,
    games: List<GameItem>,
    onDismiss: () -> Unit,
    onSave: (TournamentItem, String) -> Unit
) {
    var gameId by remember(initial) { mutableStateOf(initial?.gameId ?: games.firstOrNull()?.id.orEmpty()) }
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var bannerUrl by remember(initial) { mutableStateOf(initial?.bannerUrl.orEmpty()) }
    var entryFee by remember(initial) { mutableStateOf((initial?.entryFee ?: 10.0).toInt().toString()) }
    var prizePool by remember(initial) { mutableStateOf((initial?.prizePool ?: 100.0).toInt().toString()) }
    var perKill by remember(initial) { mutableStateOf((initial?.perKillPrize ?: 5.0).toInt().toString()) }
    var maxPlayers by remember(initial) { mutableStateOf((initial?.maxPlayers ?: 48).toString()) }
    var status by remember(initial) { mutableStateOf(initial?.status ?: "upcoming") }
    var mode by remember(initial) { mutableStateOf(initial?.mode ?: "Solo") }
    var map by remember(initial) { mutableStateOf(initial?.map ?: "Bermuda") }
    var tags by remember(initial) { mutableStateOf(initial?.tags?.joinToString(", ").orEmpty()) }
    var desc by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var roomId by remember(initial) { mutableStateOf(initial?.roomId.orEmpty()) }
    var roomPass by remember(initial) { mutableStateOf(initial?.roomPassword.orEmpty()) }
    var showIdPass by remember(initial) { mutableStateOf(initial?.showIdPass ?: false) }

    var gameMenu by remember { mutableStateOf(false) }
    var statusMenu by remember { mutableStateOf(false) }
    var modeMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSecondaryBg,
        title = { Text(if (initial == null) "Add Tournament" else "Edit Tournament", color = AdminTextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(onClick = { gameMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(games.find { it.id == gameId }?.name ?: "Select Game", color = AdminTextPrimary)
                    }
                    DropdownMenu(expanded = gameMenu, onDismissRequest = { gameMenu = false }) {
                        games.forEach { g ->
                            DropdownMenuItem(text = { Text(g.name) }, onClick = { gameId = g.id; gameMenu = false })
                        }
                    }
                }
                AdminTextField(name, { name = it }, "Tournament Name")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { statusMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(status.uppercase(), color = AdminAccent, fontSize = 12.sp)
                        }
                        DropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                            listOf("upcoming", "ongoing", "result", "completed").forEach { s ->
                                DropdownMenuItem(text = { Text(s.uppercase()) }, onClick = { status = s; statusMenu = false })
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { modeMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(mode, color = AdminInfo, fontSize = 12.sp)
                        }
                        DropdownMenu(expanded = modeMenu, onDismissRequest = { modeMenu = false }) {
                            listOf("Solo", "Duo", "Squad").forEach { m ->
                                DropdownMenuItem(text = { Text(m) }, onClick = { mode = m; modeMenu = false })
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(entryFee, { entryFee = it }, "Entry Fee", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    AdminTextField(prizePool, { prizePool = it }, "Prize Pool", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(perKill, { perKill = it }, "Per Kill", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    AdminTextField(maxPlayers, { maxPlayers = it }, "Max Players", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                AdminTextField(map, { map = it }, "Map (e.g. Bermuda)")
                AdminTextField(tags, { tags = it }, "Tags (comma separated)")
                AdminTextField(bannerUrl, { bannerUrl = it }, "Banner Image URL (Optional)")
                AdminTextField(desc, { desc = it }, "Description / Rules", singleLine = false, maxLines = 3)
                HorizontalDivider(color = AdminBorder)
                Text("Room Credentials", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(roomId, { roomId = it }, "Room ID", Modifier.weight(1f))
                    AdminTextField(roomPass, { roomPass = it }, "Password", Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showIdPass = !showIdPass }) {
                    Checkbox(
                        checked = showIdPass,
                        onCheckedChange = { showIdPass = it },
                        colors = CheckboxDefaults.colors(checkedColor = AdminAccent)
                    )
                    Text("Show ID & Password to joined users", color = AdminTextPrimary, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            AdminPrimaryButton("Save", onClick = {
                onSave(
                    TournamentItem(
                        id = initial?.id.orEmpty(),
                        gameId = gameId,
                        name = name,
                        bannerUrl = bannerUrl,
                        entryFee = entryFee.toDoubleOrNull() ?: 0.0,
                        prizePool = prizePool.toDoubleOrNull() ?: 0.0,
                        perKillPrize = perKill.toDoubleOrNull() ?: 0.0,
                        startTime = initial?.startTime ?: (System.currentTimeMillis() + 86_400_000L),
                        status = status,
                        maxPlayers = maxPlayers.toIntOrNull() ?: 48,
                        mode = mode,
                        map = map,
                        description = desc,
                        roomId = roomId,
                        roomPassword = roomPass,
                        showIdPass = showIdPass
                    ),
                    tags
                )
            })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AdminTextSecondary) }
        }
    )
}

@Composable
fun AdminTournamentMgtSection(state: AdminUiState, vm: AdminViewModel) {
    var menuExpanded by remember { mutableStateOf(false) }
    val eligible = remember(state.tournaments) {
        state.tournaments.filter { it.status in listOf("ongoing", "completed", "result") }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("টুর্নামেন্ট পুরস্কার ব্যবস্থাপনা") }
        item {
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("টুর্নামেন্ট নির্বাচন করুন", color = AdminTextSecondary, fontSize = 12.sp)
                    Box {
                        OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = state.payoutTournament?.name ?: "-- Select Tournament --",
                                color = AdminTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            if (eligible.isEmpty()) {
                                DropdownMenuItem(text = { Text("No ongoing/finished matches") }, onClick = { menuExpanded = false })
                            } else {
                                eligible.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text("${t.name} (${t.status})") },
                                        onClick = {
                                            menuExpanded = false
                                            vm.selectPayoutTournament(t)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (state.payoutTournament != null && state.payoutWinningsCredited) {
                        AdminStatusBanner("Winnings for this tournament have already been credited.", isError = false)
                    }
                }
            }
        }

        val t = state.payoutTournament
        if (t != null && state.payoutDrafts.isNotEmpty()) {
            items(state.payoutDrafts, key = { it.uid }) { d ->
                val calcPrize = (d.kills * t.perKillPrize) + d.extraAmount
                AdminCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(d.displayName, color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Game UID: ${d.gameUid} • Per Kill: ৳${formatTk(t.perKillPrize)}", color = AdminTextSecondary, fontSize = 11.sp)
                            }
                            Text("৳${formatTk(calcPrize)}", color = AdminAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminTextField(
                                value = d.kills.toString(),
                                onValueChange = { vm.updatePayoutDraft(d.uid, it.toIntOrNull() ?: 0, d.extraAmount, d.rank) },
                                label = "কিল",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Number,
                                enabled = !state.payoutWinningsCredited
                            )
                            AdminTextField(
                                value = if (d.extraAmount == 0.0) "0" else d.extraAmount.toInt().toString(),
                                onValueChange = { vm.updatePayoutDraft(d.uid, d.kills, it.toDoubleOrNull() ?: 0.0, d.rank) },
                                label = "Extra",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Number,
                                enabled = !state.payoutWinningsCredited
                            )
                            AdminTextField(
                                value = if (d.rank == 0) "" else d.rank.toString(),
                                onValueChange = { vm.updatePayoutDraft(d.uid, d.kills, d.extraAmount, it.toIntOrNull() ?: 0) },
                                label = "র‍্যাংক",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Number,
                                enabled = !state.payoutWinningsCredited
                            )
                        }
                    }
                }
            }
            item {
                AdminPrimaryButton(
                    text = if (state.payoutWinningsCredited) "Winnings Credited" else "Credit All Winnings",
                    onClick = { vm.creditAllWinnings() },
                    enabled = !state.payoutWinningsCredited,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )
            }
        } else if (t != null) {
            item { AdminEmptyState("এই টুর্নামেন্টে কোনো প্লেয়ার জয়েন করেনি।") }
        }
    }
}

@Composable
fun AdminLeaderboardMgtSection(state: AdminUiState, vm: AdminViewModel) {
    var search by remember { mutableStateOf("") }
    val rankDrafts = remember(state.users) {
        mutableStateMapOf<String, String>().apply {
            state.users.forEach { put(it.uid, it.leaderboardRank?.toString().orEmpty()) }
        }
    }
    val earnDrafts = remember(state.users) {
        mutableStateMapOf<String, String>().apply {
            state.users.forEach { put(it.uid, it.leaderboardDisplayEarnings?.toInt()?.toString().orEmpty()) }
        }
    }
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
        item {
            AdminSectionHeader("লিডারবোর্ড ব্যবস্থাপনা") {
                AdminPrimaryButton(
                    text = "Save",
                    bgColor = AdminBlue,
                    onClick = {
                        val payload = state.users.map { u ->
                            Triple(
                                u.uid,
                                rankDrafts[u.uid]?.toIntOrNull()?.takeIf { it > 0 },
                                earnDrafts[u.uid]?.toDoubleOrNull()?.takeIf { it >= 0 }
                            )
                        }
                        vm.saveLeaderboard(payload)
                    }
                )
            }
        }
        item { AdminTextField(search, { search = it }, "Search user...") }
        items(filtered, key = { it.uid }) { u ->
            AdminCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${u.displayName} (${u.email})", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminTextField(
                            value = rankDrafts[u.uid].orEmpty(),
                            onValueChange = { rankDrafts[u.uid] = it },
                            label = "Rank (1=Top)",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number
                        )
                        AdminTextField(
                            value = earnDrafts[u.uid].orEmpty(),
                            onValueChange = { earnDrafts[u.uid] = it },
                            label = "Display Earnings",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
            }
        }
    }
}
