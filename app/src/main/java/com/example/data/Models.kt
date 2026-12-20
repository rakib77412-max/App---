package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class AppSettings(
    val appName: String = "Khelo FreeFire",
    val logoUrl: String = "",
    val minWithdraw: Double = 100.0,
    val signupBonus: Double = 10.0,
    val referralBonus: Double = 5.0,
    val supportContact: String = "9389660753",
    val bkashNumber: String = "01XXXXXXXXX",
    val nagadNumber: String = "01XXXXXXXXX",
    val upiDetails: String = "01XXXXXXXXX",
    val qrCodeUrl: String = "",
    val telegramHandle: String = "khelofreefire_official",
    val telegramUrl: String = "https://t.me/khelofreefire_official",
    val policyPrivacy: String = "Privacy policy will be updated by admin.",
    val policyTerms: String = "Terms and conditions will be updated by admin.",
    val policyRefund: String = "Refund and cancellation policy will be updated by admin.",
    val policyFairPlay: String = "Fair play policy will be updated by admin.",
    val theme: Map<String, String> = emptyMap()
)

@Immutable
data class PromotionItem(
    val id: String,
    val imageUrl: String,
    val link: String = ""
)

@Immutable
data class GameItem(
    val id: String,
    val name: String,
    val imageUrl: String,
    val order: Int = 0,
    val matchCount: Int = 0
)

@Immutable
data class TournamentItem(
    val id: String,
    val gameId: String,
    val name: String,
    val bannerUrl: String = "",
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKillPrize: Double = 0.0,
    val startTime: Long = 0L,
    val status: String = "upcoming",
    val maxPlayers: Int = 0,
    val registeredCount: Int = 0,
    val mode: String = "Solo",
    val map: String = "Bermuda",
    val tags: List<String> = emptyList(),
    val description: String = "",
    val prizeDistribution: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val showIdPass: Boolean = false
)

@Immutable
data class UserProfile(
    val uid: String = "",
    val displayName: String = "User",
    val username: String = "",
    val email: String = "",
    val photoURL: String = "",
    val gameUid: String = "",
    val depositBalance: Double = 0.0,
    val winningCash: Double = 0.0,
    val bonusCash: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val referralEarnings: Double = 0.0,
    val totalMatches: Int = 0,
    val wonMatches: Int = 0,
    val referralCode: String = "",
    val joinedTournaments: Set<String> = emptySet(),
    val lastCheckedNotifications: Long = 0L,
    val status: String = "active"
) {
    val totalBalance: Double get() = depositBalance + winningCash + bonusCash
    val spendableBalance: Double get() = depositBalance + winningCash
}

@Immutable
data class LeaderboardEntry(
    val uid: String,
    val displayName: String,
    val photoURL: String,
    val rank: Int,
    val displayEarnings: Double
)

@Immutable
data class TransactionItem(
    val id: String,
    val type: String,
    val amount: Double,
    val description: String,
    val timestamp: Long,
    val status: String = "completed"
)

@Immutable
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val imageUrl: String = "",
    val timestamp: Long = 0L,
    val isUnread: Boolean = false
)

@Immutable
data class MatchHistoryItem(
    val id: String,
    val tournamentName: String,
    val rank: Int,
    val kills: Int,
    val earnings: Double,
    val date: Long
)

@Immutable
data class ChatReplyTo(
    val originalSenderName: String,
    val originalMessage: String
)

@Immutable
data class ChatMessage(
    val id: String,
    val uid: String,
    val displayName: String,
    val message: String,
    val timestamp: Long,
    val replyTo: ChatReplyTo? = null
)

@Immutable
data class AuthSession(
    val idToken: String,
    val refreshToken: String,
    val uid: String,
    val email: String
)
