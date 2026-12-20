package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.WalletAddBtnPurple
import com.example.ui.theme.WalletCardEnd
import com.example.ui.theme.WalletCardStart
import com.example.ui.theme.WalletDarkBg
import com.example.ui.theme.WalletGoldText
import com.example.ui.theme.WalletMatchIconPurple
import com.example.ui.theme.WalletQuickIconBg
import com.example.ui.theme.WalletQuickIconBlue
import com.example.ui.theme.WalletStatPurple
import com.example.ui.theme.WalletSupportGreen
import com.example.ui.theme.WalletTrophyAmber
import com.example.ui.theme.WalletWithdrawGreen
import com.example.ui.theme.WalletYellowLabel
import com.example.util.formatTk

/**
 * Exact replica of index.html `.wallet-redesign-container` section.
 */
@Composable
fun WalletScreen(
    profile: UserProfile,
    onAddMoneyClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    onHowToAddClick: () -> Unit,
    onHowToJoinClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WalletDarkBg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 94.dp)
            .testTag("wallet_screen")
    ) {
        // Purple-Blue gradient card matching `.wallet-gradient-card`
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
                .shadow(8.dp, RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(listOf(WalletCardStart, WalletCardEnd)))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(15.dp))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = WalletGoldText,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MY",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "WALLET",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = WalletGoldText
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "Total Available Balance",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = WalletYellowLabel
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "৳${formatTk(profile.spendableBalance)}",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color.White,
                    letterSpacing = 0.8.sp
                )
            }

            Text(
                text = "SECURE WALLET",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f),
                letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }

        // White stats card matching `.wallet-stats-white-card`
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WalletStatColumn(
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = WalletStatPurple,
                    label = "DEPOSIT CASH",
                    value = "৳${formatTk(profile.depositBalance)}",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(58.dp)
                        .background(Color(0xFFEEEEEE))
                )
                WalletStatColumn(
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = WalletTrophyAmber,
                    label = "WINNING CASH",
                    value = "৳${formatTk(profile.winningCash)}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Action Buttons row matching `.wallet-action-row`
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onAddMoneyClick,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("wallet_add_money_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WalletAddBtnPurple,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Money", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }

            Button(
                onClick = onWithdrawClick,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("wallet_withdraw_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WalletWithdrawGreen,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Withdraw", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
        }

        Text(
            text = "Quick Actions",
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        WalletActionCard(
            icon = Icons.Filled.ReceiptLong,
            iconBg = WalletQuickIconBg,
            iconTint = WalletQuickIconBlue,
            title = "Transaction History",
            subtitle = "View all deposits, winnings & payouts",
            onClick = onTransactionsClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Help & Guides",
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        WalletActionCard(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            iconBg = Color(0xFFF3E8FF),
            iconTint = WalletMatchIconPurple,
            title = "How to Add Money",
            subtitle = "Step-by-step bKash & Nagad guide",
            onClick = onHowToAddClick
        )

        WalletActionCard(
            icon = Icons.Filled.EmojiEvents,
            iconBg = Color(0xFFFEF3C7),
            iconTint = WalletTrophyAmber,
            title = "How to Join Matches",
            subtitle = "Rules, fair play & room details",
            onClick = onHowToJoinClick
        )

        WalletActionCard(
            icon = Icons.Filled.SupportAgent,
            iconBg = Color(0xFFD1FAE5),
            iconTint = WalletSupportGreen,
            title = "Customer Support",
            subtitle = "Chat with admin on WhatsApp",
            onClick = onSupportClick
        )
    }
}

@Composable
private fun WalletStatColumn(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = WalletStatPurple
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 21.sp,
            color = Color(0xFF333333)
        )
    }
}

@Composable
private fun WalletActionCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color(0xFF333333)
                )
                Text(
                    text = subtitle,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.sp,
                    color = Color(0xFF777777)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF999999)
            )
        }
    }
}
