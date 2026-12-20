package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserProfile
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.ProfileBg
import com.example.ui.theme.ProfileGradEnd
import com.example.ui.theme.ProfileGradStart
import com.example.ui.theme.ProfileLogoutRed
import com.example.ui.theme.TextSecondary
import com.example.util.formatTk

/**
 * Exact replica of index.html `.profile-header-bg` & `.menu-list` section,
 * with a clean Admin Panel row for switching directly to the Admin Panel.
 */
@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    onWalletClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onMatchHistoryClick: () -> Unit,
    onReferClick: () -> Unit,
    onRulesClick: () -> Unit,
    onDeveloperClick: () -> Unit,
    showAdminPanel: Boolean = false,
    isAdminSetupPending: Boolean = false,
    onAdminPanelClick: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    val name = userProfile?.displayName?.ifBlank { "Player" } ?: "Player"
    val email = userProfile?.email.orEmpty()
    val depositBal = userProfile?.depositBalance ?: 0.0
    val winBal = userProfile?.winningCash ?: 0.0
    val matches = userProfile?.joinedTournaments?.size ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBg)
            .verticalScroll(rememberScrollState())
            .testTag("profile_screen")
    ) {
        // Blue Indigo Gradient Header matching `.profile-header-bg`
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(Brush.linearGradient(listOf(ProfileGradStart, ProfileGradEnd)))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 28.dp, bottom = 26.dp, start = 20.dp, end = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    AsyncImage(
                        model = userProfile?.photoURL?.ifBlank { R.drawable.img_default_avatar }
                            ?: R.drawable.img_default_avatar,
                        placeholder = painterResource(R.drawable.img_default_avatar),
                        error = painterResource(R.drawable.img_default_avatar),
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onEditProfileClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit Name",
                            tint = ProfileGradStart,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = name,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (email.isNotBlank()) {
                    Text(
                        text = email,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileStatItem("৳${formatTk(depositBal)}", "Deposit", Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.3f)))
                    ProfileStatItem("৳${formatTk(winBal)}", "Winnings", Modifier.weight(1f))
                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.3f)))
                    ProfileStatItem("$matches", "Matches", Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Exact white flat `.menu-list`
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFEEEEEE))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileMenuRow(
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = Color(0xFF5A4BDA),
                    title = "My Wallet",
                    testTag = "profile_my_wallet",
                    onClick = onWalletClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.CurrencyExchange,
                    iconTint = Color(0xFF00C853),
                    title = "Withdraw Money",
                    testTag = "profile_withdraw",
                    onClick = onWithdrawClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.Edit,
                    iconTint = PrimaryBlue,
                    title = "Edit Profile",
                    testTag = "profile_edit",
                    onClick = onEditProfileClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = AccentAmber,
                    title = "Top Players",
                    testTag = "profile_top_players",
                    onClick = onLeaderboardClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.History,
                    iconTint = Color(0xFF8B5CF6),
                    title = "Match History",
                    testTag = "profile_match_history",
                    onClick = onMatchHistoryClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.CardGiftcard,
                    iconTint = Color(0xFFEC4899),
                    title = "Refer & Earn",
                    testTag = "profile_refer",
                    onClick = onReferClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.Description,
                    iconTint = Color(0xFF64748B),
                    title = "নিয়মাবলী",
                    useBengali = true,
                    testTag = "profile_rules",
                    onClick = onRulesClick
                )
                if (showAdminPanel) {
                    ProfileDivider()
                    ProfileMenuRow(
                        icon = Icons.Filled.AdminPanelSettings,
                        iconTint = Color(0xFF0F172A),
                        title = if (isAdminSetupPending) "Admin Panel (Setup)" else "Admin Panel",
                        testTag = "profile_admin_panel",
                        onClick = onAdminPanelClick
                    )
                }
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.Filled.Code,
                    iconTint = Color(0xFF0EA5E9),
                    title = "Developer",
                    testTag = "profile_developer",
                    onClick = onDeveloperClick
                )
                ProfileDivider()
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    iconTint = ProfileLogoutRed,
                    title = "Logout",
                    titleColor = ProfileLogoutRed,
                    showArrow = false,
                    testTag = "profile_logout",
                    onClick = onLogoutClick
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Khelo FreeFire  •  v1.3.0",
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 96.dp)
        )
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEEEEEE))
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    titleColor: Color = Color(0xFF333333),
    useBengali: Boolean = false,
    showArrow: Boolean = true,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(15.dp))
        Text(
            text = title,
            fontFamily = if (useBengali) BengaliFontFamily else PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = titleColor,
            modifier = Modifier.weight(1f)
        )
        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF999999),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
