package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.admin.ui.AdminPanelRoot
import com.example.data.UserProfile
import com.example.ui.ActiveModal
import com.example.ui.AppScreen
import com.example.ui.AppViewModel
import com.example.ui.components.AppTopHeader
import com.example.ui.components.EditNameModal
import com.example.ui.components.GlobalLoadingOverlay
import com.example.ui.components.KheloBottomNav
import com.example.ui.components.MatchDetailsModal
import com.example.ui.components.MatchHistoryModal
import com.example.ui.components.NotificationsModal
import com.example.ui.components.PolicyModal
import com.example.ui.components.ReferModal
import com.example.ui.components.RoomIdPassModal
import com.example.ui.components.SageMistBackground
import com.example.ui.components.TournamentChatModal
import com.example.ui.screens.EarningsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoinTournamentScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.KheloFreeFireTheme
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.buildDynamicThemeFromMap
import com.example.util.AppNotificationHelper
import com.example.util.GoogleSignInHelper
import com.example.util.GoogleSignInResult
import com.example.util.SafeImageLoaderInstaller
import com.example.util.formatTk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SafeImageLoaderInstaller.install(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val vm: AppViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val dynamicTheme = remember(state.settings.theme) {
                buildDynamicThemeFromMap(state.settings.theme)
            }

            KheloFreeFireTheme(dynamicTheme = dynamicTheme) {
                KheloFreeFireApp(vm = vm)
            }
        }
    }
}

@Composable
private fun KheloFreeFireApp(vm: AppViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    // Ensure Android notification channel exists and request POST_NOTIFICATIONS permission on launch
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        AppNotificationHelper.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val canOpenAdmin = state.canAccessAdmin || state.showAdminOnLogin
    LaunchedEffect(canOpenAdmin, showAdminPanel, state.adminConfigLoaded) {
        if (showAdminPanel && state.adminConfigLoaded && !canOpenAdmin) {
            showAdminPanel = false
        }
    }

    // Adjust status/navigation bar icon brightness without re-invoking enableEdgeToEdge()
    val useDarkStatusBar = showAdminPanel || state.currentScreen == AppScreen.LOGIN || state.currentScreen == AppScreen.WALLET
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDarkStatusBar
            controller.isAppearanceLightNavigationBars = !showAdminPanel
        }
    }

    if (showAdminPanel && canOpenAdmin) {
        BackHandler {
            showAdminPanel = false
            vm.refreshAdminConfig()
        }
        AdminPanelRoot(
            onBackToUserApp = {
                showAdminPanel = false
                vm.refreshAdminConfig()
                vm.loadHomeData()
            },
            initialUserSession = state.session
        )
        return
    }

    // 1-second tick for live countdown timers on TournamentCards
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    // Show toast/banner messages via Snackbar
    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    // Handle Android back button
    BackHandler(
        enabled = state.activeModal != ActiveModal.NONE ||
            (state.currentScreen != AppScreen.HOME && state.currentScreen != AppScreen.LOGIN)
    ) {
        vm.navigateBack()
    }

    if (state.initializing) {
        SplashScreen(appName = state.settings.appName, logoUrl = state.settings.logoUrl)
        return
    }

    val showHeader = state.currentScreen != AppScreen.LOGIN &&
        state.currentScreen != AppScreen.HOME &&
        state.currentScreen != AppScreen.PROFILE

    val showBottomNav = state.currentScreen in setOf(
        AppScreen.HOME,
        AppScreen.MY_MATCHES,
        AppScreen.TOURNAMENTS,
        AppScreen.WALLET,
        AppScreen.EARNINGS,
        AppScreen.LEADERBOARD,
        AppScreen.PROFILE
    )

    val (headerTitle, headerSubtitle, showBack) = when (state.currentScreen) {
        AppScreen.MY_MATCHES -> Triple("My Matches", "Your joined tournaments", false)
        AppScreen.TOURNAMENTS -> Triple(state.selectedGameName.ifBlank { "Tournaments" }, "Select a match", true)
        AppScreen.JOIN -> Triple("Join Match", state.joinTournament?.name.orEmpty(), true)
        AppScreen.WALLET -> Triple("My Wallet", "Manage your balance", false)
        AppScreen.RECHARGE -> Triple("Add Money", "bKash / Nagad Deposit", true)
        AppScreen.WITHDRAW -> Triple("Withdraw", "Cash out winnings", true)
        AppScreen.EARNINGS -> Triple("Transactions", "Earnings & history", true)
        AppScreen.LEADERBOARD -> Triple("Top Players", "Leaderboard", false)
        else -> Triple(state.settings.appName, null, false)
    }

    val profile = state.userProfile ?: UserProfile()
    val balanceText = formatTk(profile.spendableBalance)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (showBottomNav) 84.dp else 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (state.toastIsError) DangerRed else SuccessGreen,
                        contentColor = Color.White
                    )
                }
            },
            topBar = {
                if (showHeader) {
                    AppTopHeader(
                        title = headerTitle,
                        subtitle = headerSubtitle,
                        showBack = showBack,
                        logoUrl = state.settings.logoUrl,
                        balanceText = balanceText,
                        unreadCount = state.unreadNotifications,
                        onBackClick = { vm.navigateBack() },
                        onNotificationsClick = { vm.openNotifications() },
                        onWalletClick = { vm.navigateTo(AppScreen.WALLET) }
                    )
                }
            }
        ) { innerPadding ->
            val needsBottomInset = !showBottomNav && state.currentScreen != AppScreen.LOGIN
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
                    .then(
                        if (needsBottomInset) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        else Modifier
                    )
            ) {
                when (state.currentScreen) {
                    AppScreen.LOGIN -> {
                        LoginScreen(
                            rememberedEmail = state.rememberedEmail,
                            errorMessage = state.authError,
                            successMessage = state.authSuccess,
                            onClearMessages = { vm.clearAuthMessages() },
                            onSignIn = { email, pass, rem -> vm.signIn(email, pass, rem) },
                            onSignUp = { name, email, mobile, pass, agreed ->
                                vm.signUp(name, email, mobile, pass, agreed)
                            },
                            onForgotPassword = { email -> vm.resetPassword(email) },
                            onGoogleSignIn = {
                                scope.launch {
                                    vm.clearAuthMessages()
                                    when (val res = GoogleSignInHelper.signIn(context)) {
                                        is GoogleSignInResult.IdToken -> vm.signInWithGoogle(res.token)
                                        is GoogleSignInResult.FirebaseSession -> {
                                            vm.signInWithFirebaseGoogleSession(
                                                session = res.session,
                                                displayName = res.displayName,
                                                photoUrl = res.photoUrl,
                                                isNewUser = res.isNewUser
                                            )
                                        }
                                        is GoogleSignInResult.Cancelled -> Unit
                                        is GoogleSignInResult.Error -> vm.setAuthError(res.message)
                                    }
                                }
                            },
                            showAdminPanelButton = state.showAdminOnLogin,
                            onOpenAdminPanel = { showAdminPanel = true }
                        )
                    }

                    AppScreen.HOME -> {
                        HomeScreen(
                            appName = state.settings.appName,
                            telegramHandle = state.settings.telegramHandle,
                            promotions = state.promotions,
                            games = state.games,
                            isLoading = state.isLoadingHome,
                            onGameClick = { game -> vm.openGameTournaments(game) }
                        )
                    }

                    AppScreen.MY_MATCHES -> {
                        val joinedMatches = remember(state.allTournaments, profile.joinedTournaments) {
                            state.allTournaments.filter { it.id in profile.joinedTournaments }
                        }
                        MyMatchesScreen(
                            joinedMatches = joinedMatches,
                            nowMs = nowMs,
                            onJoinClick = { t -> vm.openJoinScreen(t) },
                            onDetailsClick = { t -> vm.openMatchDetails(t) },
                            onIdPassClick = { t -> vm.openRoomIdPass(t) },
                            onChatClick = { t -> vm.openTournamentChat(t) }
                        )
                    }

                    AppScreen.TOURNAMENTS -> {
                        val filtered = remember(
                            state.allTournaments,
                            state.selectedGameId,
                            state.selectedTournamentStatus
                        ) {
                            state.allTournaments.filter { t ->
                                val gameMatch = state.selectedGameId.isNullOrBlank() || t.gameId == state.selectedGameId
                                gameMatch && t.status.equals(state.selectedTournamentStatus, ignoreCase = true)
                            }
                        }
                        TournamentsScreen(
                            selectedStatus = state.selectedTournamentStatus,
                            tournaments = filtered,
                            joinedIds = profile.joinedTournaments,
                            nowMs = nowMs,
                            onSelectTab = { status -> vm.selectTournamentTab(status) },
                            onJoinClick = { t -> vm.openJoinScreen(t) },
                            onDetailsClick = { t -> vm.openMatchDetails(t) },
                            onIdPassClick = { t -> vm.openRoomIdPass(t) },
                            onChatClick = { t -> vm.openTournamentChat(t) }
                        )
                    }

                    AppScreen.JOIN -> {
                        val tournament = state.joinTournament
                        if (tournament != null) {
                            JoinTournamentScreen(
                                tournament = tournament,
                                defaultPlayerName = profile.displayName,
                                errorMessage = state.joinStatusError,
                                successMessage = state.joinStatusSuccess,
                                onConfirmAndPay = { mode, players -> vm.confirmJoin(mode, players) }
                            )
                        } else {
                            LaunchedEffect(Unit) { vm.navigateBack() }
                        }
                    }

                    AppScreen.WALLET -> {
                        WalletScreen(
                            profile = profile,
                            onAddMoneyClick = { vm.navigateTo(AppScreen.RECHARGE, AppScreen.WALLET) },
                            onWithdrawClick = { vm.navigateTo(AppScreen.WITHDRAW, AppScreen.WALLET) },
                            onTransactionsClick = { vm.navigateTo(AppScreen.EARNINGS, AppScreen.WALLET) },
                            onHowToAddClick = { vm.openPolicy("terms") },
                            onHowToJoinClick = { vm.openPolicy("fairPlay") },
                            onSupportClick = {
                                openWhatsAppSupport(
                                    context = context,
                                    phone = state.settings.supportContact,
                                    message = "Hi, I need support with ${state.settings.appName} (User: ${profile.displayName})."
                                )
                            }
                        )
                    }

                    AppScreen.RECHARGE -> {
                        RechargeScreen(
                            depositBalance = profile.depositBalance,
                            settings = state.settings,
                            errorMessage = state.depositError,
                            successMessage = state.depositSuccess,
                            onSubmitDeposit = { amount, method, targetNumber, txnId ->
                                vm.submitDeposit(amount, method, targetNumber, txnId)
                            }
                        )
                    }

                    AppScreen.WITHDRAW -> {
                        WithdrawScreen(
                            winningBalance = profile.winningCash,
                            minWithdraw = state.settings.minWithdraw,
                            errorMessage = state.withdrawError,
                            successMessage = state.withdrawSuccess,
                            onSubmitWithdraw = { amount, method, mobile ->
                                vm.submitWithdraw(amount, method, mobile)
                            }
                        )
                    }

                    AppScreen.EARNINGS -> {
                        EarningsScreen(
                            profile = profile,
                            transactions = state.transactions,
                            isLoading = state.isLoadingTransactions
                        )
                    }

                    AppScreen.LEADERBOARD -> {
                        LeaderboardScreen(
                            entries = state.leaderboard,
                            isLoading = state.isLoadingLeaderboard,
                            error = state.leaderboardError,
                            currentUid = profile.uid,
                            onRetry = { vm.loadLeaderboard() }
                        )
                    }

                    AppScreen.PROFILE -> {
                        ProfileScreen(
                            userProfile = state.userProfile,
                            onWalletClick = { vm.navigateTo(AppScreen.WALLET) },
                            onWithdrawClick = { vm.navigateTo(AppScreen.WITHDRAW, AppScreen.PROFILE) },
                            onEditProfileClick = { vm.openEditName() },
                            onLeaderboardClick = { vm.navigateTo(AppScreen.LEADERBOARD) },
                            onMatchHistoryClick = { vm.openMatchHistory() },
                            onReferClick = { vm.openReferModal() },
                            onRulesClick = { vm.openPolicy("terms") },
                            onDeveloperClick = {
                                openWhatsAppSupport(
                                    context = context,
                                    phone = state.settings.supportContact,
                                    message = "Hello Developer! Contacting from ${state.settings.appName} app."
                                )
                            },
                            showAdminPanel = state.canAccessAdmin,
                            isAdminSetupPending = !state.adminSetupComplete,
                            onAdminPanelClick = { showAdminPanel = true },
                            onLogoutClick = { vm.logout() }
                        )
                    }
                }
            }
        }

        // Floating glass bottom navigation overlaid so lists scroll smoothly behind it
        if (showBottomNav) {
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                KheloBottomNav(
                    currentScreen = state.currentScreen,
                    onSelect = { screen -> vm.navigateTo(screen) }
                )
            }
        }

        // Active Modals
        when (state.activeModal) {
            ActiveModal.MATCH_DETAILS -> {
                state.modalTournament?.let { t ->
                    MatchDetailsModal(tournament = t, onDismiss = { vm.dismissModal() })
                }
            }
            ActiveModal.ROOM_ID_PASS -> {
                state.modalTournament?.let { t ->
                    RoomIdPassModal(
                        tournament = t,
                        isJoined = t.id in profile.joinedTournaments,
                        onDismiss = { vm.dismissModal() }
                    )
                }
            }
            ActiveModal.NOTIFICATIONS -> {
                NotificationsModal(
                    notifications = state.notifications,
                    onDismiss = { vm.dismissModal() }
                )
            }
            ActiveModal.MATCH_HISTORY -> {
                MatchHistoryModal(
                    history = state.matchHistory,
                    isLoading = state.isLoadingHistory,
                    onDismiss = { vm.dismissModal() }
                )
            }
            ActiveModal.TOURNAMENT_CHAT -> {
                state.chatTournament?.let { t ->
                    TournamentChatModal(
                        tournament = t,
                        messages = state.chatMessages,
                        currentUid = profile.uid,
                        isLoading = state.isLoadingChat,
                        replyTo = state.chatReplyTo,
                        onSelectReply = { vm.setReplyTarget(it) },
                        onSendMessage = { vm.sendChatMessage(it) },
                        onDismiss = { vm.dismissModal() }
                    )
                }
            }
            ActiveModal.EDIT_NAME -> {
                EditNameModal(
                    currentName = profile.displayName,
                    error = state.editNameError,
                    onSave = { vm.saveDisplayName(it) },
                    onDismiss = { vm.dismissModal() }
                )
            }
            ActiveModal.POLICY -> {
                PolicyModal(
                    title = state.modalPolicyTitle,
                    body = state.modalPolicyBody,
                    onDismiss = { vm.dismissModal() }
                )
            }
            ActiveModal.REFER -> {
                ReferModal(
                    referralCode = profile.referralCode,
                    settings = state.settings,
                    onDismiss = { vm.dismissModal() }
                )
            }
            ActiveModal.NONE -> Unit
        }

        if (state.isLoading) {
            GlobalLoadingOverlay()
        }
    }
}

@Composable
private fun SplashScreen(appName: String, logoUrl: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        SageMistBackground()

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = logoUrl.ifBlank { R.drawable.ic_app_icon_fg },
                placeholder = painterResource(R.drawable.ic_app_icon_fg),
                error = painterResource(R.drawable.ic_app_icon_fg),
                contentDescription = appName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(108.dp)
                    .shadow(12.dp, CircleShape, ambientColor = PrimaryBg)
                    .clip(CircleShape)
                    .border(3.dp, BorderLight, CircleShape)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = appName.ifBlank { "Khelo FreeFire" },
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "TOURNAMENT ARENA",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TextSecondary,
                letterSpacing = 2.4.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            CircularProgressIndicator(
                color = AccentAmber,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

private fun openWhatsAppSupport(context: Context, phone: String, message: String) {
    val cleanDigits = phone.filter { it.isDigit() }
    val encodedMsg = runCatching { URLEncoder.encode(message, "UTF-8") }.getOrDefault("")
    val uri = Uri.parse("https://wa.me/$cleanDigits?text=$encodedMsg")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    runCatching { context.startActivity(intent) }
}
