package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TournamentItem
import com.example.ui.components.TournamentCard
import com.example.ui.theme.BorderLight
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBg
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBg
import com.example.ui.theme.TextSecondary

@Composable
fun TournamentsScreen(
    selectedStatus: String,
    tournaments: List<TournamentItem>,
    joinedIds: Set<String>,
    nowMs: Long,
    onSelectTab: (String) -> Unit,
    onJoinClick: (TournamentItem) -> Unit,
    onDetailsClick: (TournamentItem) -> Unit,
    onIdPassClick: (TournamentItem) -> Unit,
    onChatClick: (TournamentItem) -> Unit
) {
    val tabs = listOf(
        "upcoming" to "Upcoming",
        "ongoing" to "Ongoing",
        "result" to "Results"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBg)
            .padding(horizontal = 15.dp)
            .testTag("tournaments_screen")
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Exact index.html `.tournament-tabs`
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = SecondaryBg,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { (key, label) ->
                    val active = selectedStatus.equals(key, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) PrimaryBlue else Color.Transparent)
                            .clickable { onSelectTab(key) }
                            .testTag("tournament_tab_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (active) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (tournaments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = BorderLight,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No ${selectedStatus.replaceFirstChar { it.uppercase() }} tournaments right now.",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(tournaments, key = { it.id }) { tournament ->
                    TournamentCard(
                        tournament = tournament,
                        isJoined = tournament.id in joinedIds,
                        nowMs = nowMs,
                        onJoinClick = { onJoinClick(tournament) },
                        onDetailsClick = { onDetailsClick(tournament) },
                        onIdPassClick = { onIdPassClick(tournament) },
                        onChatClick = { onChatClick(tournament) }
                    )
                }
            }
        }
    }
}
