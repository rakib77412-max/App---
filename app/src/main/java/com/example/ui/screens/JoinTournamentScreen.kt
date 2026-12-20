package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TournamentItem
import com.example.ui.components.SageMistBackground
import com.example.ui.components.StatusAlertBanner
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JoinDashPurple
import com.example.ui.theme.JoinWarningOrange
import com.example.ui.theme.PineDark
import com.example.ui.theme.PineMuted
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RingOrangeStart
import com.example.util.formatTk
import com.example.util.formatTournamentDate

@Composable
fun JoinTournamentScreen(
    tournament: TournamentItem,
    defaultPlayerName: String,
    errorMessage: String?,
    successMessage: String?,
    onConfirmAndPay: (mode: String, players: List<String>) -> Unit
) {
    var step by rememberSaveable(tournament.id) { mutableIntStateOf(1) }
    var selectedMode by rememberSaveable(tournament.id) { mutableStateOf(tournament.mode.ifBlank { "Solo" }) }
    var p1 by rememberSaveable(tournament.id) { mutableStateOf(defaultPlayerName) }
    var p2 by rememberSaveable(tournament.id) { mutableStateOf("") }
    var p3 by rememberSaveable(tournament.id) { mutableStateOf("") }
    var p4 by rememberSaveable(tournament.id) { mutableStateOf("") }
    var localError by rememberSaveable(tournament.id) { mutableStateOf<String?>(null) }

    val multiplier = when (selectedMode) {
        "Squad" -> 4
        "Duo" -> 2
        else -> 1
    }
    val totalFee = tournament.entryFee * multiplier

    Box(modifier = Modifier.fillMaxSize()) {
        SageMistBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = PineDark.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xE8FFFFFF),
                border = BorderStroke(1.2.dp, Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = tournament.name,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PineDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTournamentDate(tournament.startTime),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = PineMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFEEF4F3))
                            .border(1.dp, Color.White, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("WIN PRIZE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PineMuted)
                            Text(
                                text = "৳${formatTk(tournament.prizePool)}",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = RingOrangeStart
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ENTRY FEE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PineMuted)
                            Text(
                                text = "৳${formatTk(totalFee)}",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = PineDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    DashedPineDivider()
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "*অবশ্যই এখানে আপনার গেমের UID-এর নামটি দিয়ে জয়েন করবেন।",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = JoinWarningOrange,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (step == 1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Solo", "Duo", "Squad").forEach { mode ->
                                val active = selectedMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) PineDark else Color(0xFFEAF2F1))
                                        .border(1.dp, if (active) PineDark else Color.White, RoundedCornerShape(50))
                                        .clickable {
                                            selectedMode = mode
                                            localError = null
                                        }
                                        .padding(horizontal = 22.dp, vertical = 10.dp)
                                        .testTag("join_mode_$mode")
                                ) {
                                    Text(
                                        text = mode,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (active) Color.White else PineMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        JoinPlayerInput(p1, { p1 = it; localError = null }, "Player 1 Name", "join_p1_input")
                        if (selectedMode == "Duo" || selectedMode == "Squad") {
                            Spacer(modifier = Modifier.height(10.dp))
                            JoinPlayerInput(p2, { p2 = it; localError = null }, "Player 2 Name", "join_p2_input")
                        }
                        if (selectedMode == "Squad") {
                            Spacer(modifier = Modifier.height(10.dp))
                            JoinPlayerInput(p3, { p3 = it; localError = null }, "Player 3 Name", "join_p3_input")
                            Spacer(modifier = Modifier.height(10.dp))
                            JoinPlayerInput(p4, { p4 = it; localError = null }, "Player 4 Name", "join_p4_input")
                        }

                        if (!localError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            StatusAlertBanner(message = localError!!, isError = false)
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFEEF4F3))
                                .border(1.dp, Color.White, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Mode: $selectedMode", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PineDark)
                            Text("Player 1: $p1", fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = PineDark)
                            if (selectedMode == "Duo" || selectedMode == "Squad") {
                                Text("Player 2: $p2", fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = PineDark)
                            }
                            if (selectedMode == "Squad") {
                                Text("Player 3: $p3", fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = PineDark)
                                Text("Player 4: $p4", fontFamily = PoppinsFontFamily, fontSize = 14.sp, color = PineDark)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        DashedPineDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { step = 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = GlassWhite, contentColor = PineDark),
                                shape = RoundedCornerShape(50),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("join_edit_button")
                            ) {
                                Text("Edit Players", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    val players = when (selectedMode) {
                                        "Squad" -> listOf(p1.trim(), p2.trim(), p3.trim(), p4.trim())
                                        "Duo" -> listOf(p1.trim(), p2.trim())
                                        else -> listOf(p1.trim())
                                    }
                                    onConfirmAndPay(selectedMode, players)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = Color.White),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("join_confirm_pay_button")
                            ) {
                                Text("Confirm & Pay", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            StatusAlertBanner(message = errorMessage, isError = true)
                        }
                        if (!successMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            StatusAlertBanner(message = successMessage, isError = false, isSuccess = true)
                        }
                    }
                }
            }

            if (step == 1) {
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        when {
                            p1.isBlank() -> localError = "Player 1 Name দিন।"
                            selectedMode == "Duo" && p2.isBlank() -> localError = "Player 2 Name দিন।"
                            selectedMode == "Squad" && (p2.isBlank() || p3.isBlank() || p4.isBlank()) -> localError = "সব Player Name দিন।"
                            else -> {
                                localError = null
                                step = 2
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("join_next_button")
                ) {
                    Text("Join Now!", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun JoinPlayerInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = PineMuted.copy(alpha = 0.65f), fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = PineDark, modifier = Modifier.size(19.dp)) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color(0xFFF1F6F5),
            focusedBorderColor = PineDark,
            unfocusedBorderColor = Color.White,
            focusedTextColor = PineDark,
            unfocusedTextColor = PineDark,
            cursorColor = PineDark
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun DashedPineDivider() {
    Canvas(modifier = Modifier.fillMaxWidth().height(2.dp)) {
        drawLine(
            color = JoinDashPurple,
            start = Offset(0f, 1f),
            end = Offset(size.width, 1f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    }
}
