package com.example.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.AuthSession
import com.example.data.TournamentItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AdminRepository()
    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    init {
        checkConfig()
    }

    fun checkConfig() {
        viewModelScope.launch {
            _state.update { it.copy(checkingConfig = true, authError = null) }
            runCatching { repo.checkAdminConfig() }
                .onSuccess { cfg ->
                    _state.update { it.copy(checkingConfig = false, adminConfig = cfg) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            checkingConfig = false,
                            authError = "Config error: ${e.message}"
                        )
                    }
                }
        }
    }

    /**
     * When the first ID (or verified admin ID) opens the Admin Panel from the User App,
     * reuse their active session automatically — and if setup is incomplete, lock adminConfig
     * to that first ID right away.
     */
    fun attachUserSessionIfAuthorized(session: AuthSession?) {
        if (session == null || _state.value.isAuthenticated) return
        viewModelScope.launch {
            _state.update { it.copy(checkingConfig = true, authError = null) }
            try {
                val cfg = repo.checkAdminConfig()
                if (!cfg.setupComplete || cfg.adminUid.isBlank()) {
                    repo.claimFirstAdminSession(session)
                    _state.update {
                        it.copy(
                            checkingConfig = false,
                            isAuthenticated = true,
                            adminEmail = session.email,
                            adminUid = session.uid,
                            adminConfig = AdminConfig(setupComplete = true, adminUid = session.uid)
                        )
                    }
                    refreshAll()
                } else if (session.uid == cfg.adminUid) {
                    repo.setAuthToken(session.idToken)
                    _state.update {
                        it.copy(
                            checkingConfig = false,
                            isAuthenticated = true,
                            adminEmail = session.email,
                            adminUid = session.uid,
                            adminConfig = cfg
                        )
                    }
                    refreshAll()
                } else {
                    repo.setAuthToken(null)
                    _state.update {
                        it.copy(
                            checkingConfig = false,
                            isAuthenticated = false,
                            adminConfig = cfg,
                            authError = "Access Denied: শুধুমাত্র নির্ধারিত প্রথম Admin আইডি প্রবেশ করতে পারবে।"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        checkingConfig = false,
                        authError = e.message ?: "Admin verification failed"
                    )
                }
            }
        }
    }

    fun loginAdmin(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(authError = "Email এবং Password দিন।") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(authLoading = true, authError = null) }
            try {
                val cfg = repo.checkAdminConfig()
                val session = repo.signInAdmin(email, password)
                if (cfg.setupComplete && cfg.adminUid.isNotBlank() && session.uid != cfg.adminUid) {
                    repo.setAuthToken(null)
                    _state.update {
                        it.copy(
                            authLoading = false,
                            authError = "Access Denied: ${session.email} নির্ধারিত Admin নয়।"
                        )
                    }
                    return@launch
                }
                _state.update {
                    it.copy(
                        authLoading = false,
                        isAuthenticated = true,
                        adminEmail = session.email,
                        adminUid = session.uid,
                        adminConfig = cfg
                    )
                }
                refreshAll()
            } catch (e: Exception) {
                _state.update {
                    it.copy(authLoading = false, authError = e.message ?: "Login failed")
                }
            }
        }
    }

    fun setupAdmin(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _state.update { it.copy(authError = "সঠিক ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন।") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(authLoading = true, authError = null) }
            try {
                val session = repo.setupAdmin(email, password)
                _state.update {
                    it.copy(
                        authLoading = false,
                        isAuthenticated = true,
                        adminEmail = session.email,
                        adminUid = session.uid,
                        adminConfig = AdminConfig(setupComplete = true, adminUid = session.uid)
                    )
                }
                refreshAll()
            } catch (e: Exception) {
                _state.update {
                    it.copy(authLoading = false, authError = e.message ?: "Setup failed")
                }
            }
        }
    }

    fun logout() {
        repo.setAuthToken(null)
        _state.update {
            AdminUiState(
                checkingConfig = false,
                adminConfig = it.adminConfig,
                isAuthenticated = false
            )
        }
    }

    fun selectSection(section: AdminSection) {
        _state.update { it.copy(currentSection = section, statusMessage = null) }
        if (section == AdminSection.ANALYTICS || section == AdminSection.DASHBOARD) {
            refreshAll()
        }
    }

    fun clearStatus() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun setStatus(msg: String, isError: Boolean = false) {
        _state.update { it.copy(statusMessage = msg, statusIsError = isError) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            try {
                val settings = runCatching { repo.fetchSettings() }.getOrDefault(AppSettings())
                val games = runCatching { repo.fetchGames() }.getOrDefault(emptyList())
                val promos = runCatching { repo.fetchPromotions() }.getOrDefault(emptyList())
                val tournaments = runCatching { repo.fetchTournaments() }.getOrDefault(emptyList())
                val users = runCatching { repo.fetchUsers() }.getOrDefault(emptyList())
                val usersMap = users.associateBy { it.uid }
                val withdrawals = runCatching { repo.fetchWithdrawals(usersMap) }.getOrDefault(emptyList())
                val deposits = runCatching { repo.fetchDeposits(usersMap) }.getOrDefault(emptyList())
                val referrals = runCatching { repo.fetchReferrals(usersMap) }.getOrDefault(emptyList())
                val notifs = runCatching { repo.fetchGlobalNotifications() }.getOrDefault(emptyList())
                val counts = runCatching { repo.fetchPlayerParticipationCounts() }.getOrDefault(emptyMap())

                val stats = AdminDashboardStats(
                    totalUsers = users.size,
                    activeTournaments = tournaments.count { it.status == "upcoming" || it.status == "ongoing" },
                    finishedTournaments = tournaments.count { it.status == "result" || it.status == "completed" },
                    pendingWithdrawals = withdrawals.count { it.status == "pending" },
                    completedWithdrawals = withdrawals.count { it.status == "completed" },
                    rejectedWithdrawals = withdrawals.count { it.status == "rejected" },
                    pendingDeposits = deposits.count { it.status == "pending" },
                    pendingReferrals = referrals.count { it.status == "pending" },
                    totalGames = games.size,
                    totalPromotions = promos.size,
                    dailySignups = repo.computeDailySignups(users)
                )
                val analytics = repo.computeAnalytics(users, deposits, tournaments, counts)

                _state.update {
                    it.copy(
                        isBusy = false,
                        settings = settings,
                        games = games,
                        promotions = promos,
                        tournaments = tournaments,
                        users = users,
                        withdrawals = withdrawals,
                        deposits = deposits,
                        referrals = referrals,
                        notifications = notifs,
                        stats = stats,
                        analytics = analytics
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isBusy = false) }
                setStatus(e.message ?: "Failed to load admin data", true)
            }
        }
    }

    // ---- Games ----
    fun saveGame(id: String?, name: String, imageUrl: String) {
        if (name.isBlank()) {
            setStatus("গেমের নাম দিন।", true)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.saveGame(id, name, imageUrl) }
                .onSuccess {
                    setStatus(if (id.isNullOrBlank()) "গেম যোগ হয়েছে!" else "গেম আপডেট হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Error saving game", true)
                }
        }
    }

    fun deleteGame(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.deleteGame(id) }
                .onSuccess {
                    setStatus("গেম ডিলিট হয়েছে।")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Delete failed", true)
                }
        }
    }

    // ---- Promotions ----
    fun savePromotion(id: String?, imageUrl: String, link: String) {
        if (imageUrl.isBlank()) {
            setStatus("Image URL দিন।", true)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.savePromotion(id, imageUrl, link) }
                .onSuccess {
                    setStatus("প্রমোশন সেভ হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Save failed", true)
                }
        }
    }

    fun deletePromotion(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.deletePromotion(id) }
                .onSuccess {
                    setStatus("প্রমোশন ডিলিট হয়েছে।")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Delete failed", true)
                }
        }
    }

    // ---- Tournaments ----
    fun saveTournament(item: TournamentItem, tagsCsv: String) {
        if (item.name.isBlank() || item.gameId.isBlank()) {
            setStatus("গেম ও টুর্নামেন্টের নাম দিন।", true)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.saveTournament(item, tagsCsv) }
                .onSuccess {
                    setStatus(if (item.id.isBlank()) "টুর্নামেন্ট তৈরি হয়েছে!" else "টুর্নামেন্ট আপডেট হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Save failed", true)
                }
        }
    }

    fun deleteTournament(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.deleteTournament(id) }
                .onSuccess {
                    setStatus("টুর্নামেন্ট ডিলিট হয়েছে।")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Delete failed", true)
                }
        }
    }

    fun openRegisteredPlayers(tournament: TournamentItem) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val usersMap = _state.value.users.associateBy { it.uid }
            runCatching { repo.fetchRegisteredPlayers(tournament.id, usersMap) }
                .onSuccess { (_, list) ->
                    _state.update {
                        it.copy(
                            isBusy = false,
                            registeredPlayers = list,
                            registeredPlayersTitle = tournament.name,
                            showRegisteredPlayersModal = true
                        )
                    }
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Failed to load players", true)
                }
        }
    }

    fun dismissRegisteredPlayers() {
        _state.update { it.copy(showRegisteredPlayersModal = false) }
    }

    // ---- Tournament Payout Mgt ----
    fun selectPayoutTournament(tournament: TournamentItem) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, payoutTournament = tournament) }
            val usersMap = _state.value.users.associateBy { it.uid }
            runCatching { repo.fetchRegisteredPlayers(tournament.id, usersMap) }
                .onSuccess { (credited, players) ->
                    val drafts = players.map {
                        PlayerPayoutDraft(
                            uid = it.uid,
                            displayName = it.displayName,
                            gameUid = it.gameUid.ifBlank { "N/A" }
                        )
                    }
                    _state.update {
                        it.copy(
                            isBusy = false,
                            payoutWinningsCredited = credited,
                            payoutDrafts = drafts
                        )
                    }
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Failed to load players", true)
                }
        }
    }

    fun updatePayoutDraft(uid: String, kills: Int, extra: Double, rank: Int) {
        _state.update { s ->
            s.copy(
                payoutDrafts = s.payoutDrafts.map {
                    if (it.uid == uid) it.copy(kills = kills, extraAmount = extra, rank = rank) else it
                }
            )
        }
    }

    fun creditAllWinnings() {
        val t = _state.value.payoutTournament ?: return
        val drafts = _state.value.payoutDrafts
        if (drafts.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.creditTournamentWinnings(t, drafts, _state.value.adminUid) }
                .onSuccess { (cnt, total) ->
                    _state.update { it.copy(payoutWinningsCredited = true) }
                    setStatus("সফলভাবে $cnt জন প্লেয়ারকে ৳${"%.0f".format(total)} পুরস্কার দেওয়া হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Payout failed", true)
                }
        }
    }

    // ---- Users ----
    fun adjustUserBalance(user: AdminUserItem, walletType: String, delta: Double, note: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.updateUserBalance(user, walletType, delta, note, _state.value.adminUid) }
                .onSuccess {
                    setStatus("${user.displayName}-এর ব্যালেন্স আপডেট হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Balance update failed", true)
                }
        }
    }

    fun toggleBlockUser(user: AdminUserItem) {
        val target = if (user.status == "active") "blocked" else "active"
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.setUserStatus(user.uid, target) }
                .onSuccess {
                    setStatus("${user.displayName} এখন $target!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Status update failed", true)
                }
        }
    }

    fun deleteUser(user: AdminUserItem) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.deleteUser(user.uid) }
                .onSuccess {
                    setStatus("${user.displayName} ডিলিট হয়েছে।")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Delete failed", true)
                }
        }
    }

    fun sendUserNotification(uid: String, title: String, message: String, imageUrl: String) {
        if (title.isBlank() || message.isBlank()) {
            setStatus("Title এবং Message দিন।", true)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.sendUserNotification(uid, title, message, imageUrl) }
                .onSuccess {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus("ইউজারের কাছে নোটিফিকেশন পাঠানো হয়েছে!")
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Notification failed", true)
                }
        }
    }

    // ---- Leaderboard Mgt ----
    fun saveLeaderboard(entries: List<Triple<String, Int?, Double?>>) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.saveLeaderboardChanges(entries) }
                .onSuccess {
                    setStatus("লিডারবোর্ড সেভ হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Save failed", true)
                }
        }
    }

    // ---- Notifications ----
    fun sendGlobalNotification(title: String, message: String, imageUrl: String) {
        if (title.isBlank() || message.isBlank()) {
            setStatus("Title এবং Message দিন।", true)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.sendGlobalNotification(title, message, imageUrl) }
                .onSuccess {
                    setStatus("সকল ইউজারের কাছে নোটিফিকেশন পাঠানো হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Send failed", true)
                }
        }
    }

    // ---- Withdrawals ----
    fun processWithdrawal(item: AdminWithdrawalItem, approve: Boolean, noteOrReason: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.processWithdrawal(item, approve, noteOrReason, _state.value.adminUid) }
                .onSuccess {
                    setStatus(if (approve) "উত্তোলন অনুমোদিত হয়েছে!" else "উত্তোলন প্রত্যাখ্যাত ও রিফান্ড হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Action failed", true)
                }
        }
    }

    // ---- Deposits ----
    fun processDeposit(item: AdminDepositItem, approve: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.processDeposit(item, approve, _state.value.adminUid) }
                .onSuccess {
                    setStatus(if (approve) "ডিপোজিট অনুমোদিত হয়েছে!" else "ডিপোজিট প্রত্যাখ্যাত হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Action failed", true)
                }
        }
    }

    // ---- Referrals ----
    fun creditReferral(item: AdminReferralItem) {
        val bonus = _state.value.settings.referralBonus
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.creditReferral(item, bonus, _state.value.adminUid) }
                .onSuccess {
                    setStatus("৳${"%.0f".format(bonus)} রেফারেল বোনাস দেওয়া হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Referral credit failed", true)
                }
        }
    }

    // ---- Theme & Settings ----
    fun saveTheme(theme: Map<String, String>) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.saveTheme(theme) }
                .onSuccess {
                    setStatus("থিম সব ইউজারের জন্য সেভ হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Theme save failed", true)
                }
        }
    }

    fun resetTheme() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.resetTheme() }
                .onSuccess {
                    setStatus("থিম ডিফল্টে রিসেট হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Reset failed", true)
                }
        }
    }

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.saveSettings(settings) }
                .onSuccess {
                    setStatus("সেটিংস সেভ হয়েছে!")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Settings save failed", true)
                }
        }
    }

    fun addDemoData() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            runCatching { repo.addDemoData() }
                .onSuccess { added ->
                    if (added.isEmpty()) setStatus("ডেমো ডেটা আগেই রয়েছে।")
                    else setStatus("যোগ হয়েছে: ${added.joinToString(", ")}")
                    refreshAll()
                }
                .onFailure {
                    _state.update { s -> s.copy(isBusy = false) }
                    setStatus(it.message ?: "Demo data error", true)
                }
        }
    }
}
