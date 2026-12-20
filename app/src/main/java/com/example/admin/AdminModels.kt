package com.example.admin

import androidx.compose.runtime.Immutable
import com.example.data.AppSettings
import com.example.data.GameItem
import com.example.data.NotificationItem
import com.example.data.PromotionItem
import com.example.data.TournamentItem

enum class AdminSection(val title: String, val bnTitle: String) {
    DASHBOARD("Dashboard", "ড্যাশবোর্ড"),
    GAMES("Games", "গেমস পরিচালনা"),
    PROMOTIONS("Promotions", "প্রমোশন"),
    TOURNAMENTS("Tournaments", "টুর্নামেন্ট"),
    TOURNAMENT_MGT("Tournament Mgt", "পুরস্কার ব্যবস্থাপনা"),
    LEADERBOARD_MGT("Leaderboard Mgt", "লিডারবোর্ড"),
    USERS("Users", "ব্যবহারকারী"),
    ANALYTICS("User Analytics", "বিশ্লেষণ"),
    NOTIFICATIONS("Notifications", "নোটিফিকেশন"),
    WITHDRAWALS("Withdrawals", "উত্তোলন"),
    DEPOSITS("Deposits", "ডিপোজিট"),
    REFERRALS("Referrals", "রেফারেল"),
    THEME("Theme", "থিম কাস্টমাইজ"),
    SETTINGS("Settings", "সেটিংস")
}

@Immutable
data class AdminConfig(
    val setupComplete: Boolean = false,
    val adminUid: String = ""
)

@Immutable
data class AdminUserItem(
    val uid: String = "",
    val displayName: String = "User",
    val email: String = "",
    val balance: Double = 0.0,
    val depositBalance: Double = 0.0,
    val winningCash: Double = 0.0,
    val bonusCash: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val referralEarnings: Double = 0.0,
    val totalMatches: Int = 0,
    val wonMatches: Int = 0,
    val referralCode: String = "",
    val status: String = "active",
    val createdAt: Long = 0L,
    val lastLogin: Long = 0L,
    val leaderboardRank: Int? = null,
    val leaderboardDisplayEarnings: Double? = null
)

@Immutable
data class AdminWithdrawalItem(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val amount: Double = 0.0,
    val method: String = "",
    val mobile: String = "",
    val status: String = "pending",
    val requestedAt: Long = 0L,
    val processedAt: Long = 0L,
    val adminNote: String = "",
    val reason: String = ""
)

@Immutable
data class AdminDepositItem(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val amount: Double = 0.0,
    val method: String = "",
    val targetNumber: String = "",
    val transactionId: String = "",
    val status: String = "pending",
    val requestedAt: Long = 0L,
    val processedAt: Long = 0L
)

@Immutable
data class AdminReferralItem(
    val id: String = "",
    val referrerUid: String = "",
    val referrerName: String = "",
    val newUserUid: String = "",
    val newUserName: String = "",
    val status: String = "pending",
    val bonusAmount: Double = 0.0,
    val timestamp: Long = 0L
)

@Immutable
data class RegisteredPlayerItem(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val username: String = "",
    val gameUid: String = "",
    val teammateUsername: String = "",
    val teammateGameUid: String = "",
    val joinedAt: Long = 0L
)

@Immutable
data class PlayerPayoutDraft(
    val uid: String,
    val displayName: String,
    val gameUid: String,
    val kills: Int = 0,
    val extraAmount: Double = 0.0,
    val rank: Int = 0
)

@Immutable
data class AdminDashboardStats(
    val totalUsers: Int = 0,
    val activeTournaments: Int = 0,
    val finishedTournaments: Int = 0,
    val pendingWithdrawals: Int = 0,
    val completedWithdrawals: Int = 0,
    val rejectedWithdrawals: Int = 0,
    val pendingDeposits: Int = 0,
    val pendingReferrals: Int = 0,
    val totalGames: Int = 0,
    val totalPromotions: Int = 0,
    val dailySignups: List<Pair<String, Int>> = emptyList()
)

@Immutable
data class AdminAnalytics(
    val topSpenders: List<Pair<AdminUserItem, Double>> = emptyList(),
    val mostActive: List<Pair<AdminUserItem, Int>> = emptyList(),
    val inactiveUsers: List<AdminUserItem> = emptyList()
)

@Immutable
data class AdminUiState(
    val checkingConfig: Boolean = true,
    val adminConfig: AdminConfig = AdminConfig(),
    val isAuthenticated: Boolean = false,
    val adminEmail: String = "",
    val adminUid: String = "",
    val authError: String? = null,
    val authLoading: Boolean = false,

    val currentSection: AdminSection = AdminSection.DASHBOARD,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val statusIsError: Boolean = false,

    val settings: AppSettings = AppSettings(),
    val stats: AdminDashboardStats = AdminDashboardStats(),
    val games: List<GameItem> = emptyList(),
    val promotions: List<PromotionItem> = emptyList(),
    val tournaments: List<TournamentItem> = emptyList(),
    val users: List<AdminUserItem> = emptyList(),
    val withdrawals: List<AdminWithdrawalItem> = emptyList(),
    val deposits: List<AdminDepositItem> = emptyList(),
    val referrals: List<AdminReferralItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val analytics: AdminAnalytics = AdminAnalytics(),

    val registeredPlayers: List<RegisteredPlayerItem> = emptyList(),
    val registeredPlayersTitle: String = "",
    val showRegisteredPlayersModal: Boolean = false,

    val payoutTournament: TournamentItem? = null,
    val payoutWinningsCredited: Boolean = false,
    val payoutDrafts: List<PlayerPayoutDraft> = emptyList()
)
