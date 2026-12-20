package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.TournamentItem
import com.example.ui.AppScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BottomNavActivePill
import com.example.ui.theme.BottomNavActiveText
import com.example.ui.theme.BottomNavBg
import com.example.ui.theme.BottomNavInactiveText
import com.example.ui.theme.BottomNavMatchesIcon
import com.example.ui.theme.BottomNavPlayIcon
import com.example.ui.theme.BottomNavProfileIcon
import com.example.ui.theme.BottomNavResultsIcon
import com.example.ui.theme.CardBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBg
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TcJoinedBg
import com.example.ui.theme.TcJoinedBorder
import com.example.ui.theme.TcJoinedText
import com.example.ui.theme.TcProgressStart
import com.example.ui.theme.TcTimerEndedGrey
import com.example.ui.theme.TcTimerGreen
import com.example.ui.theme.TcTimerLiveRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.formatTimeRemaining
import com.example.util.formatTk

/**
 * Clean flat light background matching index.html (`--primary-bg: #F8FAFC`).
 */
@Composable
fun SageMistBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PrimaryBg)
    )
}

@Composable
fun AppTopHeader(
    title: String,
    subtitle: String?,
    showBack: Boolean,
    logoUrl: String,
    balanceText: String,
    unreadCount: Int,
    onBackClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onWalletClick: () -> Unit
) {
    Surface(
        color = SecondaryBg,
        shadowElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(60.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBack) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("header_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    } else {
                        AsyncImage(
                            model = logoUrl.ifBlank { R.drawable.ic_app_icon_fg },
                            placeholder = painterResource(R.drawable.ic_app_icon_fg),
                            error = painterResource(R.drawable.ic_app_icon_fg),
                            contentDescription = "App Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, AccentAmber, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("header_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = TextPrimary,
                                modifier = Modifier.size(23.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-3).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(DangerRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadCount > 9) "9+" else "$unreadCount",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(AccentAmber, AccentAmberLight)))
                            .clickable(onClick = onWalletClick)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("header_wallet_chip")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = "Wallet",
                                tint = Color(0xFF1E293B),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "৳$balanceText",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E293B)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderLight)
        }
    }
}

private data class NavTabSpec(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val iconColor: Color,
    val testTag: String
)

/**
 * Exact bottom navigation bar from index.html (`#EDEEF8` bg, `#D4D6F0` active pill,
 * per-icon colors: Play `#7B7FD4`, Wallet `#E87722`, Results `#22C55E`, Profile `#8B5CF6`).
 */
@Composable
fun KheloBottomNav(
    currentScreen: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val tabs = listOf(
        NavTabSpec(AppScreen.HOME, "Play", Icons.Filled.SportsEsports, BottomNavPlayIcon, "nav_play"),
        NavTabSpec(AppScreen.MY_MATCHES, "Matches", Icons.Filled.EventAvailable, BottomNavMatchesIcon, "nav_matches"),
        NavTabSpec(AppScreen.WALLET, "Wallet", Icons.Filled.AccountBalanceWallet, BottomNavMatchesIcon, "nav_wallet"),
        NavTabSpec(AppScreen.LEADERBOARD, "Results", Icons.Filled.EmojiEvents, BottomNavResultsIcon, "nav_results"),
        NavTabSpec(AppScreen.PROFILE, "Profile", Icons.Filled.Person, BottomNavProfileIcon, "nav_profile")
    )

    Surface(
        color = BottomNavBg,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(72.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isActive = currentScreen == tab.screen ||
                    (tab.screen == AppScreen.HOME && currentScreen == AppScreen.TOURNAMENTS) ||
                    (tab.screen == AppScreen.WALLET && currentScreen == AppScreen.EARNINGS)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(tab.screen) }
                        .padding(vertical = 4.dp)
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isActive) BottomNavActivePill else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tab.iconColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = if (isActive) BottomNavActiveText else BottomNavInactiveText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentCard(
    tournament: TournamentItem,
    isJoined: Boolean,
    nowMs: Long,
    onJoinClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onIdPassClick: () -> Unit,
    onChatClick: () -> Unit
) {
    val isFull = tournament.maxPlayers > 0 && tournament.registeredCount >= tournament.maxPlayers
    val progress = if (tournament.maxPlayers > 0) {
        (tournament.registeredCount.toFloat() / tournament.maxPlayers.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val statusLower = tournament.status.lowercase()
    val isOngoing = statusLower == "ongoing"
    val isResult = statusLower == "result" || statusLower == "completed"

    val countdown = formatTimeRemaining(tournament.startTime, nowMs)
    val timerColor = when {
        isOngoing -> TcTimerLiveRed
        isResult -> TcTimerEndedGrey
        else -> TcTimerGreen
    }
    val timerLabel = when {
        isOngoing -> "LIVE NOW"
        isResult -> "ENDED"
        else -> countdown
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}"),
        shape = RoundedCornerShape(12.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 16:9 Banner image
            AsyncImage(
                model = tournament.bannerUrl.ifBlank { R.drawable.img_game_ff_thumb },
                placeholder = painterResource(R.drawable.img_game_ff_thumb),
                error = painterResource(R.drawable.img_game_ff_thumb),
                contentDescription = tournament.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(PrimaryBg)
            )

            Column(modifier = Modifier.padding(14.dp)) {
                // Header: tags + timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CardTagChip(tournament.mode.ifBlank { "Solo" })
                        if (tournament.map.isNotBlank()) {
                            CardTagChip(tournament.map)
                        }
                        tournament.tags.take(1).forEach { tag ->
                            if (tag.isNotBlank()) CardTagChip(tag)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(timerColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = timerLabel,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = timerColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tournament.name.ifBlank { "Tournament Match" },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                // 3-column stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MatchInfoCell("PRIZE POOL", "৳${formatTk(tournament.prizePool)}", Modifier.weight(1f))
                    MatchInfoCell("PER KILL", "৳${formatTk(tournament.perKillPrize)}", Modifier.weight(1f))
                    MatchInfoCell(
                        "ENTRY FEE",
                        if (tournament.entryFee > 0) "৳${formatTk(tournament.entryFee)}" else "FREE",
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                // Spots progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (tournament.maxPlayers > 0) {
                            "${tournament.registeredCount}/${tournament.maxPlayers} Players Joined"
                        } else {
                            "${tournament.registeredCount} Players Joined"
                        },
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    if (tournament.maxPlayers > 0) {
                        val left = (tournament.maxPlayers - tournament.registeredCount).coerceAtLeast(0)
                        Text(
                            text = if (left == 0) "Full" else "$left spots left",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (left == 0) DangerRed else WarningAmber
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(PrimaryBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(TcProgressStart)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isJoined) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = TcJoinedBg,
                            border = BorderStroke(1.dp, TcJoinedBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = TcJoinedText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Joined",
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = TcJoinedText
                                )
                            }
                        }
                        Button(
                            onClick = onIdPassClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentAmber,
                                contentColor = Color(0xFF1E293B)
                            )
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Room ID", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        IconButton(
                            onClick = onChatClick,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(PrimaryBlue)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Chat",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else if (!isResult) {
                        Button(
                            onClick = onJoinClick,
                            enabled = !isFull && !isOngoing,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFull) Color(0xFFCBD5E1) else AccentAmber,
                                contentColor = Color(0xFF1E293B),
                                disabledContainerColor = Color(0xFFE2E8F0),
                                disabledContentColor = TextSecondary
                            )
                        ) {
                            Text(
                                text = when {
                                    isFull -> "Full"
                                    isOngoing -> "Ongoing"
                                    else -> "Join Now"
                                },
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onDetailsClick,
                        modifier = Modifier
                            .weight(if (isJoined) 0.9f else 1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Details",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardTagChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(PrimaryBg)
            .border(1.dp, BorderLight, RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun MatchInfoCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 10.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = TextPrimary
        )
    }
}

@Composable
fun StatusAlertBanner(
    message: String,
    isError: Boolean,
    isSuccess: Boolean = !isError,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isError -> Color(0xFFFEE2E2)
        isSuccess -> Color(0xFFD1FAE5)
        else -> Color(0xFFFEF3C7)
    }
    val fg = when {
        isError -> Color(0xFFB91C1C)
        isSuccess -> Color(0xFF065F46)
        else -> Color(0xFF92400E)
    }
    val border = when {
        isError -> Color(0xFFFECACA)
        isSuccess -> Color(0xFFA7F3D0)
        else -> Color(0xFFFDE68A)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            fontFamily = PoppinsFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
fun GlobalLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = AccentAmber,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(44.dp)
        )
    }
}
