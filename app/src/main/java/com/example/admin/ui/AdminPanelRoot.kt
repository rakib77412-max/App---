package com.example.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.ImagesearchRoller
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.admin.AdminSection
import com.example.admin.AdminViewModel
import com.example.data.AuthSession
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBorder
import com.example.ui.theme.AdminDanger
import com.example.ui.theme.AdminInfo
import com.example.ui.theme.AdminPrimaryBg
import com.example.ui.theme.AdminSecondaryBg
import com.example.ui.theme.AdminSidebarBg
import com.example.ui.theme.AdminSuccess
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.AdminTextSecondary
import com.example.ui.theme.AdminWarning
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.PoppinsFontFamily
import kotlinx.coroutines.launch

@Composable
fun AdminPanelRoot(
    onBackToUserApp: () -> Unit,
    initialUserSession: AuthSession? = null,
    vm: AdminViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(initialUserSession?.uid) {
        if (initialUserSession != null) {
            vm.attachUserSessionIfAuthorized(initialUserSession)
        }
    }

    if (state.checkingConfig) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminPrimaryBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AdminAccent)
        }
        return
    }

    if (!state.isAuthenticated) {
        AdminAuthScreen(
            setupComplete = state.adminConfig.setupComplete,
            loading = state.authLoading,
            error = state.authError,
            onLogin = { e, p -> vm.loginAdmin(e, p) },
            onSetup = { e, p -> vm.setupAdmin(e, p) },
            onBackToUserApp = onBackToUserApp
        )
        return
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = AdminSidebarBg,
                modifier = Modifier.width(275.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "এডমিন মেনু",
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AdminTextPrimary
                        )
                    }
                    HorizontalDivider(color = AdminBorder)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        DrawerItem(AdminSection.DASHBOARD, Icons.Filled.Speed, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.DASHBOARD); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.GAMES, Icons.Filled.SportsEsports, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.GAMES); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.PROMOTIONS, Icons.Filled.ImagesearchRoller, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.PROMOTIONS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.TOURNAMENTS, Icons.Filled.EmojiEvents, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.TOURNAMENTS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.TOURNAMENT_MGT, Icons.Filled.Star, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.TOURNAMENT_MGT); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.LEADERBOARD_MGT, Icons.Filled.BarChart, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.LEADERBOARD_MGT); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.USERS, Icons.Filled.People, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.USERS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.ANALYTICS, Icons.AutoMirrored.Filled.ShowChart, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.ANALYTICS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.NOTIFICATIONS, Icons.Filled.Notifications, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.NOTIFICATIONS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.WITHDRAWALS, Icons.Filled.AccountBalanceWallet, state.currentSection, state.stats.pendingWithdrawals, AdminDanger) {
                            vm.selectSection(AdminSection.WITHDRAWALS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.DEPOSITS, Icons.Filled.AccountBalanceWallet, state.currentSection, state.stats.pendingDeposits, AdminWarning) {
                            vm.selectSection(AdminSection.DEPOSITS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.REFERRALS, Icons.Filled.GroupAdd, state.currentSection, state.stats.pendingReferrals, AdminInfo) {
                            vm.selectSection(AdminSection.REFERRALS); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.THEME, Icons.Filled.Palette, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.THEME); scope.launch { drawerState.close() }
                        }
                        DrawerItem(AdminSection.SETTINGS, Icons.Filled.Settings, state.currentSection, 0, null) {
                            vm.selectSection(AdminSection.SETTINGS); scope.launch { drawerState.close() }
                        }
                    }

                    HorizontalDivider(color = AdminBorder)
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { vm.addDemoData(); scope.launch { drawerState.close() } },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminWarning, contentColor = Color(0xFF0F172A)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Dataset, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Demo Data", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch { drawerState.close() }
                                onBackToUserApp()
                            },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to User App", color = AdminAccent, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = AdminPrimaryBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Surface(color = AdminSecondaryBg, shadowElevation = 4.dp) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .height(60.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.testTag("admin_menu_button")) {
                                Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = AdminTextPrimary)
                            }
                            if (state.settings.logoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = state.settings.logoUrl,
                                    contentDescription = "Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, AdminAccent, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = state.currentSection.bnTitle,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = AdminTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { vm.refreshAll() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = AdminAccent)
                            }
                            IconButton(onClick = { vm.logout() }) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = AdminDanger)
                            }
                        }
                        HorizontalDivider(color = AdminBorder)
                    }
                }
            }
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (!state.statusMessage.isNullOrBlank()) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            AdminStatusBanner(state.statusMessage.orEmpty(), state.statusIsError)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        when (state.currentSection) {
                            AdminSection.DASHBOARD -> AdminDashboardSection(state.stats)
                            AdminSection.GAMES -> AdminGamesSection(state, vm)
                            AdminSection.PROMOTIONS -> AdminPromotionsSection(state, vm)
                            AdminSection.TOURNAMENTS -> AdminTournamentsSection(state, vm)
                            AdminSection.TOURNAMENT_MGT -> AdminTournamentMgtSection(state, vm)
                            AdminSection.LEADERBOARD_MGT -> AdminLeaderboardMgtSection(state, vm)
                            AdminSection.USERS -> AdminUsersSection(state, vm)
                            AdminSection.ANALYTICS -> AdminAnalyticsSection(state)
                            AdminSection.NOTIFICATIONS -> AdminNotificationsSection(state, vm)
                            AdminSection.WITHDRAWALS -> AdminWithdrawalsSection(state, vm)
                            AdminSection.DEPOSITS -> AdminDepositsSection(state, vm)
                            AdminSection.REFERRALS -> AdminReferralsSection(state, vm)
                            AdminSection.THEME -> AdminThemeSection(state, vm)
                            AdminSection.SETTINGS -> AdminSettingsSection(state, vm)
                        }
                    }
                }

                if (state.isBusy) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AdminAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerItem(
    section: AdminSection,
    icon: ImageVector,
    current: AdminSection,
    badgeCount: Int,
    badgeColor: Color?,
    onClick: () -> Unit
) {
    val active = current == section
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) Color.White.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(22.dp)
                .background(if (active) AdminAccent else Color.Transparent)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Icon(
            imageVector = icon,
            contentDescription = section.title,
            tint = if (active) AdminAccent else Color(0xFF9CA3AF),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = section.title,
            fontFamily = PoppinsFontFamily,
            fontSize = 14.sp,
            color = if (active) Color.White else Color(0xFF9CA3AF),
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0 && badgeColor != null) {
            Box(modifier = Modifier.padding(end = 14.dp)) {
                AdminBadge("$badgeCount", badgeColor)
            }
        }
    }
}

@Composable
private fun AdminAuthScreen(
    setupComplete: Boolean,
    loading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onSetup: (String, String) -> Unit,
    onBackToUserApp: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPrimaryBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AdminCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (setupComplete) "এডমিন লগইন" else "এডমিন অ্যাকাউন্ট সেটআপ",
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = AdminTextPrimary
                )
                Text(
                    text = if (setupComplete) {
                        "টুর্নামেন্ট অ্যাডমিন প্যানেলে প্রবেশ করতে লগইন করুন।"
                    } else {
                        "প্রধান এডমিন অ্যাকাউন্ট তৈরি করুন (কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড)।"
                    },
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = AdminTextSecondary
                )
                if (!error.isNullOrBlank()) {
                    AdminStatusBanner(error, isError = true)
                }
                AdminTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "এডমিন ইমেইল",
                    keyboardType = KeyboardType.Email
                )
                AdminTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "এডমিন পাসওয়ার্ড",
                    keyboardType = KeyboardType.Password
                )
                Button(
                    onClick = {
                        if (setupComplete) onLogin(email, password) else onSetup(email, password)
                    },
                    enabled = !loading,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (setupComplete) AdminBlue else AdminSuccess,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = if (setupComplete) "লগইন" else "এডমিন অ্যাকাউন্ট তৈরি করুন",
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                OutlinedButton(
                    onClick = onBackToUserApp,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Back to User App", color = AdminAccent)
                }
            }
        }
    }
}
