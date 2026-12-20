package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameItem
import com.example.data.PromotionItem
import com.example.data.TournamentItem
import com.example.ui.components.TournamentCard
import com.example.ui.theme.BadgeGold
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderLight
import com.example.ui.theme.CardBg
import com.example.ui.theme.MarqueeOrange
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PrimaryBg
import com.example.ui.theme.TelegramPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Exact replica of index.html Home screen:
 * full-bleed 220dp banner slider + white dots strip + orange marquee + 2-column game cards + My Contests.
 */
@Composable
fun HomeScreen(
    appName: String,
    telegramHandle: String,
    telegramUrl: String,
    promotions: List<PromotionItem>,
    games: List<GameItem>,
    myContests: List<TournamentItem>,
    isLoading: Boolean,
    nowMs: Long,
    onRefresh: () -> Unit,
    onGameClick: (GameItem) -> Unit,
    onJoinClick: (TournamentItem) -> Unit,
    onDetailsClick: (TournamentItem) -> Unit,
    onIdPassClick: (TournamentItem) -> Unit,
    onChatClick: (TournamentItem) -> Unit
) {
    val context = LocalContext.current
    val totalSlides = 1 + promotions.size
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalSlides })

    LaunchedEffect(totalSlides) {
        if (totalSlides > 1) {
            while (true) {
                delay(4000L)
                val next = (pagerState.currentPage + 1) % totalSlides
                pagerState.animateScrollToPage(next)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        // Full-bleed Swiper Banner (exact index.html #promotionSliderEl)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(Color.White)
                        .testTag("promo_banner_pager")
                ) { page ->
                    if (page == 0) {
                        TelegramPromoSlide(
                            telegramHandle = telegramHandle,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl)))
                                }
                            }
                        )
                    } else {
                        val promo = promotions[page - 1]
                        AsyncImage(
                            model = promo.imageUrl,
                            placeholder = painterResource(R.drawable.img_telegram_banner),
                            error = painterResource(R.drawable.img_telegram_banner),
                            contentDescription = "Promotion banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(enabled = promo.link.isNotBlank()) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(promo.link)))
                                    }
                                }
                        )
                    }
                }

                // White pagination dot strip (#FF6B00 active, #CCCCCC inactive)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSlides.coerceAtLeast(1)) { idx ->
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

                // Marquee text below pagination (#FF6B00)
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
                        .padding(vertical = 8.dp)
                        .basicMarquee(iterations = Int.MAX_VALUE)
                )
            }
        }

        // Esports Games Title
        item {
            Text(
                text = "Available Games",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = TextPrimary,
                modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 8.dp, bottom = 10.dp)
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

        // My Contests section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = MarqueeOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "My Contests",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
            }
        }

        if (myContests.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = CardBg,
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Text(
                        text = "You haven't joined any tournaments yet.",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    )
                }
            }
        } else {
            items(myContests, key = { it.id }) { contest ->
                Box(modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)) {
                    TournamentCard(
                        tournament = contest,
                        isJoined = true,
                        nowMs = nowMs,
                        onJoinClick = { onJoinClick(contest) },
                        onDetailsClick = { onDetailsClick(contest) },
                        onIdPassClick = { onIdPassClick(contest) },
                        onChatClick = { onChatClick(contest) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TelegramPromoSlide(
    telegramHandle: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .testTag("telegram_banner_slide")
    ) {
        Image(
            painter = painterResource(R.drawable.img_telegram_banner),
            contentDescription = "Join Telegram",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "JOIN OUR\nTELEGRAM",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "CHANNEL",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = TelegramPink
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.25f))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "@$telegramHandle",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .border(1.dp, BadgeGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "LIVE",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp,
                color = BadgeGold,
                letterSpacing = 1.2.sp
            )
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
