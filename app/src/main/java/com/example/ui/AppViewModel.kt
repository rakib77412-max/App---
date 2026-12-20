package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.AuthSession
import com.example.data.ChatMessage
import com.example.data.ChatReplyTo
import com.example.data.FirebaseRepository
import com.example.data.GameItem
import com.example.data.LeaderboardEntry
import com.example.data.MatchHistoryItem
import com.example.data.NotificationItem
import com.example.data.PromotionItem
import com.example.data.SessionStore
import com.example.data.TournamentItem
import com.example.data.TransactionItem
import com.example.data.UserProfile
import com.example.util.AppNotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppScreen {
    LOGIN,
    HOME,
    MY_MATCHES,
    TOURNAMENTS,
    WALLET,
    EARNINGS,
    LEADERBOARD,
    PROFILE,
    RECHARGE,
    WITHDRAW,
    JOIN
}

enum class ActiveModal {
    NONE,
    MATCH_DETAILS,
    ROOM_ID_PASS,
    NOTIFICATIONS,
    MATCH_HISTORY,
    TOURNAMENT_CHAT,
    EDIT_NAME,
    POLICY,
    REFER
}

data class MainUiState(
    val initializing: Boolean = true,
    val isLoading: Boolean = false,
    val currentScreen: AppScreen = AppScreen.LOGIN,
    val backTarget: AppScreen = AppScreen.HOME,
    val session: AuthSession? = null,
    val rememberedEmail: String = "",
    val settings: AppSettings = AppSettings(),
    val userProfile: UserProfile? = null,

    // Auth UI feedback
    val authError: String? = null,
    val authSuccess: String? = null,

    // Admin access control (only first/configured admin ID sees Admin Panel)
    val adminConfigLoaded: Boolean = false,
    val adminSetupComplete: Boolean = false,
    val adminUid: String = "",

    // Home & Tournaments
    val promotions: List<PromotionItem> = emptyList(),
    val games: List<GameItem> = emptyList(),
    val allTournaments: List<TournamentItem> = emptyList(),
    val selectedGameId: String? = null,
    val selectedGameName: String = "",
    val selectedTournamentStatus: String = "upcoming",
    val isLoadingHome: Boolean = false,

    // Join flow
    val joinTournament: TournamentItem? = null,
    val joinStatusError: String? = null,
    val joinStatusSuccess: String? = null,

    // Wallet / Deposit / Withdraw
    val transactions: List<TransactionItem> = emptyList(),
    val isLoadingTransactions: Boolean = false,
    val depositError: String? = null,
    val depositSuccess: String? = null,
    val withdrawError: String? = null,
    val withdrawSuccess: String? = null,

    // Leaderboard
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val isLoadingLeaderboard: Boolean = false,
    val leaderboardError: String? = null,

    // Notifications
    val notifications: List<NotificationItem> = emptyList(),
    val unreadNotifications: Int = 0,

    // Modals
    val activeModal: ActiveModal = ActiveModal.NONE,
    val modalTournament: TournamentItem? = null,
    val modalPolicyTitle: String = "",
    val modalPolicyBody: String = "",
    val editNameError: String? = null,

    // Match history
    val matchHistory: List<MatchHistoryItem> = emptyList(),
    val isLoadingHistory: Boolean = false,

    // Chat
    val chatTournament: TournamentItem? = null,
    val chatMessages: List<ChatMessage> = emptyList(),
    val chatReplyTo: ChatReplyTo? = null,
    val isLoadingChat: Boolean = false,

    // Global toast/banner message
    val toastMessage: String? = null,
    val toastIsError: Boolean = false
) {
    val showAdminOnLogin: Boolean
        get() = adminConfigLoaded && !adminSetupComplete

    val canAccessAdmin: Boolean
        get() {
            if (!adminConfigLoaded) return false
            if (!adminSetupComplete || adminUid.isBlank()) return true
            val currentUid = session?.uid.orEmpty()
            return currentUid.isNotBlank() && currentUid == adminUid
        }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = FirebaseRepository()
    private val sessionStore = SessionStore(application.applicationContext)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var chatPollingJob: Job? = null
    private var notificationPollingJob: Job? = null

    init {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val remembered = sessionStore.loadRememberedEmail()
            val settings = runCatching { repo.fetchSettings() }.getOrDefault(AppSettings())
            val (setupComplete, adminUid) = repo.fetchAdminConfig()
            _uiState.update {
                it.copy(
                    settings = settings,
                    rememberedEmail = remembered,
                    adminConfigLoaded = true,
                    adminSetupComplete = setupComplete,
                    adminUid = adminUid
                )
            }

            val stored = sessionStore.loadSession()
            if (stored != null) {
                val activeSession = runCatching { repo.refreshSession(stored) }.getOrElse { stored }
                repo.setAuthToken(activeSession.idToken)
                val profile = runCatching {
                    repo.fetchUserProfile(activeSession.uid, activeSession.email)
                }.getOrNull()

                if (profile != null) {
                    sessionStore.saveSession(activeSession, remembered.isNotBlank())
                    _uiState.update {
                        it.copy(
                            initializing = false,
                            session = activeSession,
                            userProfile = profile,
                            currentScreen = AppScreen.HOME
                        )
                    }
                    loadHomeData()
                    loadNotifications(notifySystem = true)
                    startNotificationPolling()
                    return@launch
                } else {
                    sessionStore.clearSession()
                    repo.setAuthToken(null)
                }
            }
            _uiState.update {
                it.copy(
                    initializing = false,
                    currentScreen = AppScreen.LOGIN
                )
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(msg: String, isError: Boolean = false) {
        _uiState.update { it.copy(toastMessage = msg, toastIsError = isError) }
    }

    fun clearAuthMessages() {
        _uiState.update { it.copy(authError = null, authSuccess = null) }
    }

    fun setAuthError(message: String) {
        _uiState.update { it.copy(isLoading = false, authError = message, authSuccess = null) }
    }

    fun refreshAdminConfig() {
        viewModelScope.launch {
            val (setupComplete, adminUid) = repo.fetchAdminConfig()
            _uiState.update {
                it.copy(
                    adminConfigLoaded = true,
                    adminSetupComplete = setupComplete,
                    adminUid = adminUid
                )
            }
        }
    }

    // ==================== NAVIGATION ====================

    fun navigateTo(screen: AppScreen, backTo: AppScreen? = null) {
        val current = _uiState.value
        val isLoggedIn = current.session != null && current.userProfile != null
        if (screen != AppScreen.LOGIN && !isLoggedIn) {
            _uiState.update { it.copy(currentScreen = AppScreen.LOGIN) }
            return
        }
        val computedBack = backTo ?: when (screen) {
            AppScreen.TOURNAMENTS -> AppScreen.HOME
            AppScreen.JOIN -> AppScreen.TOURNAMENTS
            AppScreen.RECHARGE, AppScreen.WITHDRAW, AppScreen.EARNINGS -> AppScreen.WALLET
            else -> AppScreen.HOME
        }
        _uiState.update {
            it.copy(
                currentScreen = screen,
                backTarget = computedBack,
                depositError = if (screen == AppScreen.RECHARGE) null else it.depositError,
                depositSuccess = if (screen == AppScreen.RECHARGE) null else it.depositSuccess,
                withdrawError = if (screen == AppScreen.WITHDRAW) null else it.withdrawError,
                withdrawSuccess = if (screen == AppScreen.WITHDRAW) null else it.withdrawSuccess,
                joinStatusError = if (screen == AppScreen.JOIN) null else it.joinStatusError,
                joinStatusSuccess = if (screen == AppScreen.JOIN) null else it.joinStatusSuccess
            )
        }
        when (screen) {
            AppScreen.HOME, AppScreen.MY_MATCHES -> loadHomeData()
            AppScreen.WALLET, AppScreen.EARNINGS -> {
                refreshUserProfile()
                loadTransactions()
            }
            AppScreen.PROFILE -> refreshUserProfile()
            AppScreen.LEADERBOARD -> loadLeaderboard()
            else -> Unit
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        if (state.activeModal != ActiveModal.NONE) {
            dismissModal()
            return
        }
        when (state.currentScreen) {
            AppScreen.TOURNAMENTS -> navigateTo(AppScreen.HOME)
            AppScreen.JOIN -> navigateTo(AppScreen.TOURNAMENTS)
            AppScreen.RECHARGE, AppScreen.WITHDRAW, AppScreen.EARNINGS -> navigateTo(AppScreen.WALLET)
            AppScreen.WALLET, AppScreen.LEADERBOARD, AppScreen.PROFILE -> navigateTo(AppScreen.HOME)
            else -> Unit
        }
    }

    // ==================== AUTH ====================

    fun signIn(email: String, password: String, rememberMe: Boolean) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Enter email and password.", authSuccess = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null, authSuccess = null) }
            runCatching {
                val session = repo.signIn(email.trim(), password)
                sessionStore.saveSession(session, rememberMe)
                val settings = runCatching { repo.fetchSettings() }.getOrDefault(_uiState.value.settings)
                val profile = repo.fetchUserProfile(session.uid, session.email)
                val adminCfg = repo.fetchAdminConfig()
                Pair(Triple(session, settings, profile), adminCfg)
            }.onSuccess { (triple, adminCfg) ->
                val (session, settings, profile) = triple
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        session = session,
                        settings = settings,
                        userProfile = profile,
                        adminConfigLoaded = true,
                        adminSetupComplete = adminCfg.first,
                        adminUid = adminCfg.second,
                        rememberedEmail = if (rememberMe) email.trim() else it.rememberedEmail,
                        currentScreen = AppScreen.HOME
                    )
                }
                loadHomeData()
                loadNotifications(notifySystem = true)
                startNotificationPolling()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, authError = err.message ?: "Login failed.") }
            }
        }
    }

    fun signInWithGoogle(googleIdToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null, authSuccess = null) }
            runCatching {
                val bonus = _uiState.value.settings.signupBonus
                val session = repo.signInWithGoogleIdToken(googleIdToken, bonus)
                sessionStore.saveSession(session, true)
                val settings = runCatching { repo.fetchSettings() }.getOrDefault(_uiState.value.settings)
                val profile = repo.fetchUserProfile(session.uid, session.email)
                val adminCfg = repo.fetchAdminConfig()
                Pair(Triple(session, settings, profile), adminCfg)
            }.onSuccess { (triple, adminCfg) ->
                val (session, settings, profile) = triple
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        session = session,
                        settings = settings,
                        userProfile = profile,
                        adminConfigLoaded = true,
                        adminSetupComplete = adminCfg.first,
                        adminUid = adminCfg.second,
                        currentScreen = AppScreen.HOME
                    )
                }
                loadHomeData()
                loadNotifications(notifySystem = true)
                startNotificationPolling()
                showToast("Signed in with Google!")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "Google Sign-In failed."
                    )
                }
            }
        }
    }

    fun signInWithFirebaseGoogleSession(
        session: AuthSession,
        displayName: String,
        photoUrl: String,
        isNewUser: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null, authSuccess = null) }
            runCatching {
                val bonus = _uiState.value.settings.signupBonus
                val active = repo.registerExternalFirebaseSession(session, displayName, photoUrl, isNewUser, bonus)
                sessionStore.saveSession(active, true)
                val settings = runCatching { repo.fetchSettings() }.getOrDefault(_uiState.value.settings)
                val profile = repo.fetchUserProfile(active.uid, active.email)
                val adminCfg = repo.fetchAdminConfig()
                Pair(Triple(active, settings, profile), adminCfg)
            }.onSuccess { (triple, adminCfg) ->
                val (active, settings, profile) = triple
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        session = active,
                        settings = settings,
                        userProfile = profile,
                        adminConfigLoaded = true,
                        adminSetupComplete = adminCfg.first,
                        adminUid = adminCfg.second,
                        currentScreen = AppScreen.HOME
                    )
                }
                loadHomeData()
                loadNotifications(notifySystem = true)
                startNotificationPolling()
                showToast("Signed in with Google!")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "Google Sign-In failed."
                    )
                }
            }
        }
    }

    fun signUp(name: String, email: String, mobile: String, password: String, agreed: Boolean) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Name, Email and Password are required.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
            return
        }
        if (!agreed) {
            _uiState.update { it.copy(authError = "Please agree to the Terms and Conditions.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null, authSuccess = null) }
            runCatching {
                val bonus = _uiState.value.settings.signupBonus
                val session = repo.signUp(
                    name = name.trim(),
                    email = email.trim(),
                    mobile = mobile.trim(),
                    password = password,
                    referralCode = "",
                    signupBonus = bonus
                )
                sessionStore.saveSession(session, true)
                val profile = repo.fetchUserProfile(session.uid, session.email)
                val adminCfg = repo.fetchAdminConfig()
                Triple(session, profile, adminCfg)
            }.onSuccess { (session, profile, adminCfg) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        session = session,
                        userProfile = profile,
                        adminConfigLoaded = true,
                        adminSetupComplete = adminCfg.first,
                        adminUid = adminCfg.second,
                        currentScreen = AppScreen.HOME
                    )
                }
                loadHomeData()
                loadNotifications(notifySystem = true)
                startNotificationPolling()
                showToast("Account created successfully!")
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, authError = err.message ?: "Signup failed.") }
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(authError = "Enter your email address for password reset.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null, authSuccess = null) }
            runCatching {
                repo.sendPasswordReset(email.trim())
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authSuccess = "Password reset email sent! Check your inbox/spam."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "Failed to send reset email."
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            stopChatPolling()
            stopNotificationPolling()
            sessionStore.clearSession()
            repo.setAuthToken(null)
            _uiState.update {
                MainUiState(
                    initializing = false,
                    settings = it.settings,
                    rememberedEmail = it.rememberedEmail,
                    adminConfigLoaded = it.adminConfigLoaded,
                    adminSetupComplete = it.adminSetupComplete,
                    adminUid = it.adminUid,
                    currentScreen = AppScreen.LOGIN
                )
            }
        }
    }

    // ==================== DATA LOADING ====================

    fun refreshUserProfile() {
        val uid = _uiState.value.session?.uid ?: return
        val email = _uiState.value.session?.email.orEmpty()
        viewModelScope.launch {
            runCatching { repo.fetchUserProfile(uid, email) }.onSuccess { profile ->
                _uiState.update { it.copy(userProfile = profile) }
            }
        }
    }

    fun loadHomeData() {
        val uid = _uiState.value.session?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true) }
            runCatching { repo.fetchSettings() }.onSuccess { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
            runCatching { repo.fetchPromotions() }.onSuccess { promos ->
                _uiState.update { it.copy(promotions = promos) }
            }
            runCatching { repo.fetchGamesAndTournaments() }.onSuccess { (games, tournaments) ->
                _uiState.update {
                    it.copy(
                        games = games,
                        allTournaments = tournaments,
                        isLoadingHome = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoadingHome = false) }
            }
            runCatching { repo.fetchUserProfile(uid) }.onSuccess { profile ->
                _uiState.update { it.copy(userProfile = profile) }
            }
        }
    }

    fun openGameTournaments(game: GameItem) {
        _uiState.update {
            it.copy(
                selectedGameId = game.id,
                selectedGameName = game.name,
                selectedTournamentStatus = "upcoming",
                currentScreen = AppScreen.TOURNAMENTS,
                backTarget = AppScreen.HOME
            )
        }
        viewModelScope.launch {
            runCatching { repo.fetchAllTournaments() }.onSuccess { list ->
                _uiState.update { it.copy(allTournaments = list) }
            }
        }
    }

    fun selectTournamentTab(status: String) {
        _uiState.update { it.copy(selectedTournamentStatus = status) }
        viewModelScope.launch {
            runCatching { repo.fetchAllTournaments() }.onSuccess { list ->
                _uiState.update { it.copy(allTournaments = list) }
            }
        }
    }

    fun loadTransactions() {
        val uid = _uiState.value.session?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTransactions = true) }
            runCatching { repo.fetchTransactions(uid) }.onSuccess { txs ->
                _uiState.update { it.copy(transactions = txs, isLoadingTransactions = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingTransactions = false) }
            }
        }
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLeaderboard = true, leaderboardError = null) }
            runCatching { repo.fetchLeaderboard() }.onSuccess { entries ->
                _uiState.update { it.copy(leaderboard = entries, isLoadingLeaderboard = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingLeaderboard = false,
                        leaderboardError = err.message ?: "Could not load leaderboard."
                    )
                }
            }
        }
    }

    fun loadNotifications(notifySystem: Boolean = false) {
        val profile = _uiState.value.userProfile ?: return
        viewModelScope.launch {
            runCatching {
                repo.fetchNotifications(
                    uid = profile.uid,
                    lastChecked = profile.lastCheckedNotifications,
                    joinedTournamentIds = profile.joinedTournaments
                )
            }.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        notifications = list,
                        unreadNotifications = list.count { n -> n.isUnread }
                    )
                }
                if (notifySystem) {
                    val alreadyNotified = sessionStore.loadNotifiedIds()
                    val fresh = list.filter { n ->
                        n.isUnread && n.id !in alreadyNotified
                    }
                    if (fresh.isNotEmpty()) {
                        val ctx = getApplication<Application>().applicationContext
                        fresh.take(5).forEach { n ->
                            AppNotificationHelper.showNotification(
                                context = ctx,
                                notificationKey = n.id,
                                title = n.title.ifBlank { "Khelo FreeFire Update" },
                                body = n.message
                            )
                        }
                        sessionStore.markNotifiedIds(fresh.map { it.id }.toSet())
                    }
                }
            }
        }
    }

    private fun startNotificationPolling() {
        notificationPollingJob?.cancel()
        notificationPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                if (_uiState.value.session != null && _uiState.value.userProfile != null) {
                    loadNotifications(notifySystem = true)
                }
            }
        }
    }

    private fun stopNotificationPolling() {
        notificationPollingJob?.cancel()
        notificationPollingJob = null
    }

    // ==================== JOIN TOURNAMENT ====================

    fun openJoinScreen(tournament: TournamentItem) {
        _uiState.update {
            it.copy(
                joinTournament = tournament,
                joinStatusError = null,
                joinStatusSuccess = null,
                currentScreen = AppScreen.JOIN,
                backTarget = if (it.currentScreen == AppScreen.HOME) AppScreen.HOME else AppScreen.TOURNAMENTS
            )
        }
    }

    fun confirmJoin(mode: String, players: List<String>) {
        val state = _uiState.value
        val uid = state.session?.uid ?: return
        val tournament = state.joinTournament ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, joinStatusError = null, joinStatusSuccess = null) }
            runCatching {
                repo.joinTournament(uid, tournament, mode, players)
            }.onSuccess { updatedProfile ->
                val freshTournaments = runCatching { repo.fetchAllTournaments() }
                    .getOrDefault(state.allTournaments)
                val mult = when (mode) { "Squad" -> 4; "Duo" -> 2; else -> 1 }
                val totalFee = tournament.entryFee * mult
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userProfile = updatedProfile,
                        allTournaments = freshTournaments,
                        joinStatusSuccess = "সফলভাবে জয়েন হয়েছেন! ৳${totalFee.toInt()} কাটা হয়েছে।"
                    )
                }
                showToast("সফলভাবে টুর্নামেন্টে জয়েন হয়েছেন!")
                delay(1400)
                navigateTo(state.backTarget)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        joinStatusError = err.message ?: "জয়েন ব্যর্থ হয়েছে।"
                    )
                }
            }
        }
    }

    // ==================== DEPOSIT & WITHDRAW ====================

    fun submitDeposit(amount: Double, method: String, targetNumber: String, transactionId: String) {
        val profile = _uiState.value.userProfile ?: return
        if (transactionId.isBlank()) {
            _uiState.update { it.copy(depositError = "অনুগ্রহ করে ট্রানজেকশন আইডি দিন।") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, depositError = null, depositSuccess = null) }
            runCatching {
                repo.submitDepositRequest(profile, amount, method, targetNumber, transactionId.trim())
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        depositSuccess = "Deposit request submitted! অ্যাডমিন যাচাই করে ব্যালেন্স যোগ করবে।"
                    )
                }
                showToast("Deposit request submitted successfully!")
                delay(1500)
                navigateTo(AppScreen.WALLET)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        depositError = err.message ?: "অনুরোধ জমা ব্যর্থ হয়েছে।"
                    )
                }
            }
        }
    }

    fun submitWithdraw(amount: Double, method: String, mobile: String) {
        val state = _uiState.value
        val profile = state.userProfile ?: return
        val minW = state.settings.minWithdraw
        if (amount <= 0) {
            _uiState.update { it.copy(withdrawError = "সঠিক পরিমাণ লিখুন।") }
            return
        }
        if (amount < minW) {
            _uiState.update { it.copy(withdrawError = "সর্বনিম্ন উত্তোলন ৳${minW.toInt()}।") }
            return
        }
        if (amount > profile.winningCash) {
            _uiState.update { it.copy(withdrawError = "উইনিং ব্যালেন্স অপর্যাপ্ত।") }
            return
        }
        if (mobile.isBlank()) {
            _uiState.update { it.copy(withdrawError = "মোবাইল নম্বর দিন।") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, withdrawError = null, withdrawSuccess = null) }
            runCatching {
                repo.submitWithdrawRequest(profile, amount, method, mobile.trim(), minW)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userProfile = updated,
                        withdrawSuccess = "উত্তোলন অনুরোধ সফলভাবে জমা হয়েছে!"
                    )
                }
                showToast("Withdrawal request submitted!")
                loadTransactions()
                delay(1500)
                navigateTo(AppScreen.WALLET)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        withdrawError = err.message ?: "ত্রুটি হয়েছে।"
                    )
                }
            }
        }
    }

    // ==================== MODALS ====================

    fun openMatchDetails(tournament: TournamentItem) {
        _uiState.update { it.copy(activeModal = ActiveModal.MATCH_DETAILS, modalTournament = tournament) }
    }

    fun openRoomIdPass(tournament: TournamentItem) {
        val isJoined = tournament.id in (_uiState.value.userProfile?.joinedTournaments ?: emptySet())
        if (!isJoined) {
            showToast("শুধুমাত্র এই ম্যাচে জয়েন করা প্লেয়াররাই Room ID ও Password দেখতে পারবে।", isError = true)
            return
        }
        _uiState.update { it.copy(activeModal = ActiveModal.ROOM_ID_PASS, modalTournament = tournament) }
        viewModelScope.launch {
            runCatching { repo.fetchTournament(tournament.id) }.onSuccess { fresh ->
                if (fresh != null) {
                    _uiState.update { it.copy(modalTournament = fresh) }
                }
            }
        }
    }

    fun openNotifications() {
        _uiState.update { it.copy(activeModal = ActiveModal.NOTIFICATIONS) }
        val uid = _uiState.value.session?.uid ?: return
        viewModelScope.launch {
            val readTs = runCatching { repo.markNotificationsRead(uid) }.getOrNull()
            _uiState.update { state ->
                state.copy(
                    unreadNotifications = 0,
                    userProfile = if (readTs != null) state.userProfile?.copy(lastCheckedNotifications = readTs) else state.userProfile,
                    notifications = state.notifications.map { it.copy(isUnread = false) }
                )
            }
        }
    }

    fun openMatchHistory() {
        val uid = _uiState.value.session?.uid ?: return
        _uiState.update { it.copy(activeModal = ActiveModal.MATCH_HISTORY, isLoadingHistory = true) }
        viewModelScope.launch {
            runCatching { repo.fetchMatchHistory(uid) }.onSuccess { list ->
                _uiState.update { it.copy(matchHistory = list, isLoadingHistory = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingHistory = false) }
            }
        }
    }

    fun openTournamentChat(tournament: TournamentItem) {
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.TOURNAMENT_CHAT,
                chatTournament = tournament,
                chatMessages = emptyList(),
                chatReplyTo = null,
                isLoadingChat = true
            )
        }
        startChatPolling(tournament.id)
    }

    private fun startChatPolling(tournamentId: String) {
        stopChatPolling()
        chatPollingJob = viewModelScope.launch {
            while (isActive) {
                runCatching { repo.fetchChatMessages(tournamentId) }.onSuccess { msgs ->
                    _uiState.update { it.copy(chatMessages = msgs, isLoadingChat = false) }
                }.onFailure {
                    _uiState.update { it.copy(isLoadingChat = false) }
                }
                delay(4000)
            }
        }
    }

    private fun stopChatPolling() {
        chatPollingJob?.cancel()
        chatPollingJob = null
    }

    fun setReplyTarget(replyTo: ChatReplyTo?) {
        _uiState.update { it.copy(chatReplyTo = replyTo) }
    }

    fun sendChatMessage(text: String) {
        val state = _uiState.value
        val profile = state.userProfile ?: return
        val tournament = state.chatTournament ?: return
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        val reply = state.chatReplyTo
        _uiState.update { it.copy(chatReplyTo = null) }
        viewModelScope.launch {
            runCatching {
                repo.sendChatMessage(tournament.id, profile, trimmed, reply)
                repo.fetchChatMessages(tournament.id)
            }.onSuccess { msgs ->
                _uiState.update { it.copy(chatMessages = msgs) }
            }.onFailure { err ->
                showToast(err.message ?: "Could not send message", isError = true)
            }
        }
    }

    fun openEditName() {
        _uiState.update { it.copy(activeModal = ActiveModal.EDIT_NAME, editNameError = null) }
    }

    fun saveDisplayName(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(editNameError = "Name cannot be empty.") }
            return
        }
        val uid = _uiState.value.session?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, editNameError = null) }
            runCatching { repo.updateDisplayName(uid, trimmed) }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        userProfile = state.userProfile?.copy(displayName = trimmed),
                        activeModal = ActiveModal.NONE
                    )
                }
                showToast("Profile name updated!")
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, editNameError = err.message ?: "Update failed.") }
            }
        }
    }

    fun openPolicy(type: String) {
        val s = _uiState.value.settings
        val (title, body) = when (type) {
            "privacy" -> "Privacy Policy" to s.policyPrivacy
            "terms" -> "নিয়মাবলী (Terms)" to s.policyTerms
            "refund" -> "Refund Policy" to s.policyRefund
            "fairPlay" -> "Fair Play Policy" to s.policyFairPlay
            else -> "Information" to "Content unavailable."
        }
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.POLICY,
                modalPolicyTitle = title,
                modalPolicyBody = body
            )
        }
    }

    fun openReferModal() {
        _uiState.update { it.copy(activeModal = ActiveModal.REFER) }
    }

    fun dismissModal() {
        stopChatPolling()
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.NONE,
                chatReplyTo = null,
                editNameError = null
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopChatPolling()
    }
}
