package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.AppSettings
import com.example.data.ChatMessage
import com.example.data.ChatReplyTo
import com.example.data.MatchHistoryItem
import com.example.data.NotificationItem
import com.example.data.TournamentItem
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.EmeraldStart
import com.example.ui.theme.GlassIconBg
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.PineDark
import com.example.ui.theme.PineMuted
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RingAmberSoft
import com.example.ui.theme.RingOrangeEnd
import com.example.ui.theme.RingOrangeStart
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SkyAccent
import com.example.util.formatFullDateTime
import com.example.util.formatRelativeTime
import com.example.util.formatTk

private val SoftInnerBox = Color(0xFFEEF4F3)
private val SoftInnerBorder = Color(0x22062B2E)

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
}

@Composable
private fun ModalCardShell(
    title: String,
    useBengaliTitle: Boolean = false,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF5FFFFFF),
            border = BorderStroke(1.2.dp, GlassWhite),
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        fontFamily = if (useBengaliTitle) BengaliFontFamily else PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = PineDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("modal_close_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(GlassIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = PineDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = SoftInnerBorder)
                content()
            }
        }
    }
}

@Composable
fun MatchDetailsModal(
    tournament: TournamentItem,
    onDismiss: () -> Unit
) {
    ModalCardShell(title = tournament.name.ifBlank { "Match Details" }, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailRow("Mode", tournament.mode)
            DetailRow("Map", tournament.map)
            DetailRow("Start Time", formatFullDateTime(tournament.startTime))
            DetailRow("Entry Fee", if (tournament.entryFee > 0) "৳${formatTk(tournament.entryFee)}" else "Free")
            DetailRow("Prize Pool", "৳${formatTk(tournament.prizePool)}", valueColor = RingOrangeStart)
            DetailRow("Per Kill", "৳${formatTk(tournament.perKillPrize)}", valueColor = SkyAccent)
            DetailRow(
                "Players",
                if (tournament.maxPlayers > 0) "${tournament.registeredCount}/${tournament.maxPlayers}" else "${tournament.registeredCount}"
            )
            DetailRow("Status", tournament.status.uppercase(), valueColor = EmeraldStart)

            if (tournament.prizeDistribution.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Prize Distribution",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PineDark
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RingAmberSoft)
                        .border(1.dp, RingOrangeEnd.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = tournament.prizeDistribution,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = PineDark,
                        lineHeight = 20.sp
                    )
                }
            }

            if (tournament.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rules & Details",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PineDark
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftInnerBox)
                        .border(1.dp, SoftInnerBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = tournament.description,
                        fontFamily = PoppinsFontFamily,
                        fontSize = 13.sp,
                        color = PineMuted,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = GlassWhite)
            ) {
                Text("Close", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = PineDark) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = PineMuted)
        Text(text = value, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = valueColor)
    }
}

@Composable
fun RoomIdPassModal(
    tournament: TournamentItem,
    isJoined: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasCredentials = tournament.roomId.isNotBlank() || tournament.roomPassword.isNotBlank()
    val visible = tournament.showIdPass || tournament.status.equals("ongoing", ignoreCase = true)
    var copiedField by remember { mutableStateOf("") }

    ModalCardShell(title = "Room ID & Password", onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact Match Header Summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftInnerBox)
                    .border(1.dp, SoftInnerBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tournament.name.ifBlank { "Tournament Match" },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PineDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val badgeColor = when {
                        !isJoined -> RoseAlert
                        visible && hasCredentials -> EmeraldStart
                        else -> RingOrangeStart
                    }
                    val badgeLabel = when {
                        !isJoined -> "LOCKED"
                        visible && hasCredentials -> "READY"
                        else -> "WAITING"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = badgeColor
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoomMetaPill(tournament.mode.ifBlank { "Solo" })
                    if (tournament.map.isNotBlank()) RoomMetaPill(tournament.map)
                    if (tournament.startTime > 0L) RoomMetaPill(formatFullDateTime(tournament.startTime))
                }
            }

            when {
                !isJoined -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFFEF2F2))
                            .border(1.dp, RoseAlert.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(RoseAlert.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = RoseAlert,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "শুধুমাত্র জয়েন করা প্লেয়ারদের জন্য",
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = RoseAlert,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "এই টুর্নামেন্টের Room ID এবং Password দেখতে হলে আগে ম্যাচে জয়েন করুন।",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = PineMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
                !visible -> {
                    StatusAlertBanner(
                        message = "ম্যাচ শুরু হওয়ার প্রায় ১৫ মিনিট আগে এখানে বড় করে Room ID ও Password প্রকাশ করা হবে।",
                        isError = false
                    )
                }
                !hasCredentials -> {
                    StatusAlertBanner(
                        message = "অ্যাডমিন এখনো Room ID ও Password আপডেট করেননি। আপডেট হলেই আপনার কাছে নোটিফিকেশন চলে যাবে।",
                        isError = false
                    )
                }
                else -> {
                    // Big Prominent Room ID Card
                    LargeCredentialCard(
                        label = "ROOM ID",
                        value = tournament.roomId.ifBlank { "Not set" },
                        enabled = tournament.roomId.isNotBlank(),
                        copied = copiedField == "id",
                        darkStyle = false,
                        testTag = "copy_room_id_button",
                        onCopy = {
                            copyToClipboard(context, "Room ID", tournament.roomId)
                            copiedField = "id"
                        }
                    )

                    // Big Prominent Password Card (high-contrast dark obsidian + amber accent)
                    LargeCredentialCard(
                        label = "ROOM PASSWORD",
                        value = tournament.roomPassword.ifBlank { "Not set" },
                        enabled = tournament.roomPassword.isNotBlank(),
                        copied = copiedField == "pass",
                        darkStyle = true,
                        testTag = "copy_room_pass_button",
                        onCopy = {
                            copyToClipboard(context, "Room Password", tournament.roomPassword)
                            copiedField = "pass"
                        }
                    )

                    // Quick Copy Both button
                    if (tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                val both = "Room ID: ${tournament.roomId}\nPassword: ${tournament.roomPassword}"
                                copyToClipboard(context, "Room ID & Password", both)
                                copiedField = "both"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("copy_room_both_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, RingOrangeStart)
                        ) {
                            Icon(
                                imageVector = if (copiedField == "both") Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = if (copiedField == "both") EmeraldStart else RingOrangeStart,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (copiedField == "both") "ID & Password Copied!" else "Copy Both (ID & Password)",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (copiedField == "both") EmeraldStart else PineDark
                            )
                        }
                    }

                    // Compact Match Details below credentials
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(RingAmberSoft)
                            .border(1.dp, RingOrangeEnd.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DetailRow("Prize Pool", "৳${formatTk(tournament.prizePool)}", valueColor = RingOrangeStart)
                        DetailRow("Per Kill", "৳${formatTk(tournament.perKillPrize)}", valueColor = SkyAccent)
                        DetailRow(
                            "Entry Fee",
                            if (tournament.entryFee > 0) "৳${formatTk(tournament.entryFee)}" else "FREE"
                        )
                        if (tournament.maxPlayers > 0) {
                            DetailRow("Players", "${tournament.registeredCount}/${tournament.maxPlayers}")
                        }
                    }

                    Text(
                        text = "রুম আইডি ও পাসওয়ার্ড শুধুমাত্র এই ম্যাচে জয়েন করা প্লেয়ারদের জন্য। অন্য কারো সাথে শেয়ার করবেন না।",
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.sp,
                        color = RoseAlert,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = GlassWhite)
            ) {
                Text("Done", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RoomMetaPill(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(1.dp, SoftInnerBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = PineMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LargeCredentialCard(
    label: String,
    value: String,
    enabled: Boolean,
    copied: Boolean,
    darkStyle: Boolean,
    testTag: String,
    onCopy: () -> Unit
) {
    val bgColor = if (darkStyle) Color(0xFF0F172A) else Color.White
    val borderColor = if (darkStyle) RingOrangeStart.copy(alpha = 0.7f) else SoftInnerBorder
    val labelColor = if (darkStyle) Color(0xFFFBBF24) else PineMuted
    val valueColor = if (darkStyle) Color.White else PineDark
    val iconBg = if (darkStyle) Color(0xFF1E293B) else RingAmberSoft

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (darkStyle) Icons.Filled.Lock else Icons.Filled.Key,
                        contentDescription = null,
                        tint = RingOrangeStart,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = labelColor
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when {
                    copied -> EmeraldStart
                    darkStyle -> RingOrangeStart
                    else -> PineDark
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = enabled, onClick = onCopy)
                    .testTag(testTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = "Copy $label",
                        tint = if (darkStyle && !copied) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (darkStyle && !copied) Color(0xFF0F172A) else Color.White
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (darkStyle) Color(0xFF1E293B) else SoftInnerBox)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (darkStyle) 28.sp else 26.sp,
                letterSpacing = if (darkStyle) 2.5.sp else 1.5.sp,
                color = valueColor,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun NotificationsModal(
    notifications: List<NotificationItem>,
    onDismiss: () -> Unit
) {
    ModalCardShell(title = "Notifications", onDismiss = onDismiss) {
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 44.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(GlassIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = PineMuted,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "No notifications yet.",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        color = PineMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (item.isUnread) RingAmberSoft else SoftInnerBox,
                        border = BorderStroke(
                            1.dp,
                            if (item.isUnread) RingOrangeEnd.copy(alpha = 0.6f) else SoftInnerBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.isUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(RingOrangeStart)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = item.title,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PineDark,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatRelativeTime(item.timestamp),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.sp,
                                    color = PineMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.message,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                color = PineMuted,
                                lineHeight = 19.sp
                            )
                            if (item.imageUrl.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchHistoryModal(
    history: List<MatchHistoryItem>,
    isLoading: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SageMistBackground()

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = Color(0xDCFFFFFF),
                    border = BorderStroke(1.dp, GlassWhite),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .height(64.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = GlassWhite,
                            border = BorderStroke(1.dp, SoftInnerBorder),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PineDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Match History",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = PineDark
                        )
                    }
                }

                when {
                    isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PineDark)
                        }
                    }
                    history.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color(0xDCFFFFFF),
                                border = BorderStroke(1.2.dp, GlassWhite)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(GlassIconBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.History,
                                            contentDescription = null,
                                            tint = PineMuted,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        "No match history found.",
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PineDark
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(history, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color(0xE8FFFFFF),
                                    border = BorderStroke(1.2.dp, GlassWhite),
                                    shadowElevation = 3.dp
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.tournamentName.ifBlank { "Tournament Match" },
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = PineDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "+৳${formatTk(item.earnings)}",
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = EmeraldStart
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                                        ) {
                                            HistoryStatChip("RANK", if (item.rank > 0) "#${item.rank}" else "-", RingOrangeStart)
                                            HistoryStatChip("KILLS", "${item.kills}", SkyAccent)
                                            HistoryStatChip("DATE", formatFullDateTime(item.date), PineDark)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatChip(label: String, value: String, valueColor: Color) {
    Column {
        Text(
            label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = PineMuted,
            fontFamily = PoppinsFontFamily
        )
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            fontFamily = PoppinsFontFamily
        )
    }
}

@Composable
fun TournamentChatModal(
    tournament: TournamentItem,
    messages: List<ChatMessage>,
    currentUid: String,
    isLoading: Boolean,
    replyTo: ChatReplyTo?,
    onSelectReply: (ChatReplyTo?) -> Unit,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            SageMistBackground()

            Column(modifier = Modifier.fillMaxSize()) {
                // Frosted light chat header
                Surface(
                    color = Color(0xDCFFFFFF),
                    border = BorderStroke(1.dp, GlassWhite),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .height(64.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_back_button"),
                            shape = CircleShape,
                            color = GlassWhite,
                            border = BorderStroke(1.dp, SoftInnerBorder),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PineDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tournament.name,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PineDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Match Room Chat  •  Tap message to reply",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                color = PineMuted
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        isLoading && messages.isEmpty() -> {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = PineDark
                            )
                        }
                        messages.isEmpty() -> {
                            Text(
                                text = "No messages yet. Say hi to your lobby!",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 14.sp,
                                color = PineMuted,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(messages, key = { it.id }) { msg ->
                                    ChatBubbleItem(
                                        message = msg,
                                        isMine = msg.uid == currentUid,
                                        onTap = {
                                            onSelectReply(
                                                ChatReplyTo(
                                                    originalSenderName = msg.displayName,
                                                    originalMessage = msg.message
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (replyTo != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xE8FFFFFF))
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(34.dp)
                                .background(PineDark, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Replying to ${replyTo.originalSenderName}",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = PineDark
                            )
                            Text(
                                text = replyTo.originalMessage,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                color = PineMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onSelectReply(null) }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Cancel reply",
                                tint = PineMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Rounded pill composer with circular Deep Pine send button
                Surface(
                    color = Color(0xDCFFFFFF),
                    border = BorderStroke(1.dp, GlassWhite),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text("Type a message...", fontSize = 14.sp, color = PineMuted)
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GlassWhite,
                                unfocusedContainerColor = SoftInnerBox,
                                focusedBorderColor = PineDark,
                                unfocusedBorderColor = SoftInnerBorder,
                                focusedTextColor = PineDark,
                                unfocusedTextColor = PineDark,
                                cursorColor = PineDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (inputText.isNotBlank()) PineDark else GlassIconBg)
                                .clickable(enabled = inputText.isNotBlank()) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                                .testTag("chat_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (inputText.isNotBlank()) GlassWhite else PineMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    isMine: Boolean,
    onTap: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clickable(onClick = onTap),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = if (isMine) PineDark else Color(0xF0FFFFFF),
            border = if (isMine) null else BorderStroke(1.dp, GlassWhite),
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                if (!isMine) {
                    Text(
                        text = message.displayName.ifBlank { "Player" },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = RingOrangeStart
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                if (message.replyTo != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isMine) Color.White.copy(alpha = 0.16f) else SoftInnerBox
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .background(if (isMine) Color.White else PineDark)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = message.replyTo.originalSenderName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMine) Color.White else PineDark
                            )
                            Text(
                                text = message.replyTo.originalMessage,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isMine) Color.White.copy(alpha = 0.85f) else PineMuted
                            )
                        }
                    }
                }
                Text(
                    text = message.message,
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    color = if (isMine) Color.White else PineDark,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatRelativeTime(message.timestamp),
                    fontSize = 9.sp,
                    color = if (isMine) Color.White.copy(alpha = 0.65f) else PineMuted,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun EditNameModal(
    currentName: String,
    error: String?,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }

    ModalCardShell(title = "Edit Profile Name", onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GlassWhite,
                    unfocusedContainerColor = SoftInnerBox,
                    focusedBorderColor = PineDark,
                    unfocusedBorderColor = SoftInnerBorder,
                    focusedTextColor = PineDark,
                    unfocusedTextColor = PineDark,
                    focusedLabelColor = PineDark,
                    unfocusedLabelColor = PineMuted,
                    cursorColor = PineDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_name_input")
            )
            if (!error.isNullOrBlank()) {
                StatusAlertBanner(message = error, isError = true)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, SoftInnerBorder)
                ) {
                    Text("Cancel", fontFamily = PoppinsFontFamily, color = PineDark)
                }
                Button(
                    onClick = { onSave(nameInput) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_name_save_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = GlassWhite)
                ) {
                    Text("Save", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PolicyModal(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    ModalCardShell(
        title = title,
        useBengaliTitle = title.any { it in '\u0980'..'\u09FF' },
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Text(
                text = body.ifBlank { "Content unavailable." },
                fontFamily = BengaliFontFamily,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = PineDark
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = GlassWhite)
            ) {
                Text("OK", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReferModal(
    referralCode: String,
    settings: AppSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val safeCode = referralCode.ifBlank { "N/A" }

    ModalCardShell(title = "Refer & Earn", onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(RingOrangeStart, RingOrangeEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Referral Gift",
                    tint = GlassWhite,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = "Invite friends to ${settings.appName}!",
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = PineDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = "They get ৳${formatTk(settings.signupBonus)} bonus on signup and you earn ৳${formatTk(settings.referralBonus)} when they join.",
                fontFamily = PoppinsFontFamily,
                fontSize = 13.sp,
                color = PineMuted,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SoftInnerBox)
                    .border(1.5.dp, PineDark, RoundedCornerShape(18.dp))
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = safeCode,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = PineDark,
                    letterSpacing = 2.5.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (referralCode.isNotBlank()) {
                            copyToClipboard(context, "Referral Code", referralCode)
                        }
                    },
                    enabled = referralCode.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("refer_copy_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PineDark.copy(alpha = 0.45f))
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = PineDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Copy",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PineDark
                    )
                }
                Button(
                    onClick = {
                        val shareMsg = "Join me on ${settings.appName}! Use my referral code $safeCode to get ৳${formatTk(settings.signupBonus)} signup bonus. Play Free Fire tournaments and win real prizes!"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Share Referral Code"))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("refer_share_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = GlassWhite)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
