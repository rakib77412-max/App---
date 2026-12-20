package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameItem
import com.example.data.PromotionItem
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderLight
import com.example.ui.theme.CardBg
import com.example.ui.theme.MarqueeOrange
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Clean original index.html Home screen:
 * - Promo banner slider shown ONLY when admin-added promotions exist (no pre-added placeholder banner)
 * - Orange marquee announcement
 * - 2-column Available Games grid (joined matches live exclusively on the My Matches page)
 */
@Composable
fun HomeScreen(
    appName: String,
    telegramHandle: String,
    promotions: List<PromotionItem>,
    games: List<GameItem>,
    isLoading: Boolean,
    onGameClick: (GameItem) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        // Admin-added promotion banners ONLY (no default pre-added banner)
        if (promotions.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(initialPage = 0, pageCount = { promotions.size })

                LaunchedEffect(promotions.size) {
                    if (promotions.size > 1) {
                        while (true) {
                            delay(4000L)
                            val next = (pagerState.currentPage + 1) % promotions.size
                            pagerState.animateScrollToPage(next)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(top = 10.dp, bottom = if (promotions.size > 1) 4.dp else 10.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("promo_banner_pager")
                    ) { page ->
                        val promo = promotions[page]
                        AsyncImage(
                            model = promo.imageUrl,
                            contentDescription = "Promotion banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = promo.link.isNotBlank()) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(promo.link)))
                                    }
                                }
                        )
                    }

                    if (promotions.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(promotions.size) { idx ->
                                val active = idx == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.5.dp)
                                        .size(if (active) 11.dp else 10.dp)
                                        .clip(CircleShape)
                                        .background(if (active) MarqueeOrange else Color(0xFFCCCCCC))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Marquee text (#FF6B00)
        item {
            val marqueeText = "  স্বাগতম $appName-এ! প্রতিদিন Free Fire টুর্নামেন্ট খেলুন এবং জিতে নিন আকর্ষণীয় পুরস্কার! দ্রুত আপডেট ও রুম আইডি-পাসওয়ার্ড পেতে আমাদের টেলিগ্রাম চ্যানেলে জয়েন করুন: @$telegramHandle  •  "
            Text(
                text = marqueeText + marqueeText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MarqueeOrange,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 10.dp)
                    .basicMarquee(iterations = Int.MAX_VALUE)
            )
        }

        // Available Games Title
        item {
            Text(
                text = "Available Games",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = TextPrimary,
                modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 14.dp, bottom = 10.dp)
            )
        }

        // 2-column exact HTML `.game-card` grid
        if (games.isEmpty() && !isLoading) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = CardBg,
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No games available yet.",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(games.chunked(2)) { rowGames ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGames.forEach { game ->
                        HtmlGameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowGames.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HtmlGameCard(
    game: GameItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}"),
        shape = RoundedCornerShape(8.dp),
        color = CardBg,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 2.dp
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = game.imageUrl.ifBlank { R.drawable.img_game_ff_thumb },
                placeholder = painterResource(R.drawable.img_game_ff_thumb),
                error = painterResource(R.drawable.img_game_ff_thumb),
                contentDescription = game.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )
            Text(
                text = game.name,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            )
        }
    }
}
