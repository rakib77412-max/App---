package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SageMistBackground
import com.example.ui.components.StatusAlertBanner
import com.example.ui.theme.BkashPink
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.PineDark
import com.example.ui.theme.PineMid
import com.example.ui.theme.PineMuted
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.RingOrangeEnd
import com.example.ui.theme.RingOrangeStart
import com.example.ui.theme.WalletCardEnd
import com.example.ui.theme.WalletCardStart
import com.example.ui.theme.WalletGoldText
import com.example.ui.theme.WithdrawMinBg
import com.example.ui.theme.WithdrawMinBorder
import com.example.util.formatTk

@Composable
fun WithdrawScreen(
    winningBalance: Double,
    minWithdraw: Double,
    errorMessage: String?,
    successMessage: String?,
    onSubmitWithdraw: (amount: Double, method: String, mobile: String) -> Unit
) {
    var selectedMethod by rememberSaveable { mutableStateOf("bKash") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        SageMistBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            // Sculpted Deep-Pine Winning Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = PineDark.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(WalletCardStart, PineMid, WalletCardEnd)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(26.dp))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.12f),
                            radius = size.width * 0.55f
                        )
                    )
                }
                Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.linearGradient(listOf(RingOrangeEnd, RingOrangeStart)))
                        )
                        Text(
                            text = "KHELO FREEFIRE",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            color = WalletGoldText
                        )
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    Text("Available Winnings", fontFamily = PoppinsFontFamily, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "BDT ${formatTk(winningBalance)}",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("••••  ••••", fontSize = 15.sp, letterSpacing = 3.sp, color = Color.White.copy(alpha = 0.6f))
                        Text("INSTANT PAY", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.5.sp, color = WalletGoldText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text("Select Payment Method", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PineDark)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WithdrawMethodCard(
                    label = "bKash",
                    iconRes = R.drawable.ic_bkash,
                    accentColor = BkashPink,
                    selected = selectedMethod == "bKash",
                    onClick = { selectedMethod = "bKash" },
                    modifier = Modifier.weight(1f),
                    testTag = "withdraw_method_bkash"
                )
                WithdrawMethodCard(
                    label = "Nagad",
                    iconRes = R.drawable.ic_nagad,
                    accentColor = NagadOrange,
                    selected = selectedMethod == "Nagad",
                    onClick = { selectedMethod = "Nagad" },
                    modifier = Modifier.weight(1f),
                    testTag = "withdraw_method_nagad"
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text("Withdrawal Details", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PineDark)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it },
                placeholder = { Text("Mobile Number", color = PineMuted.copy(alpha = 0.65f)) },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = PineDark) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xE8FFFFFF),
                    focusedBorderColor = PineDark,
                    unfocusedBorderColor = Color.White,
                    focusedTextColor = PineDark,
                    unfocusedTextColor = PineDark,
                    cursorColor = PineDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_mobile_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                placeholder = { Text("Amount to Withdraw", color = PineMuted.copy(alpha = 0.65f)) },
                leadingIcon = { Icon(Icons.Filled.CreditCard, contentDescription = null, tint = PineDark) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xE8FFFFFF),
                    focusedBorderColor = PineDark,
                    unfocusedBorderColor = Color.White,
                    focusedTextColor = PineDark,
                    unfocusedTextColor = PineDark,
                    cursorColor = PineDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_amount_input")
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(WithdrawMinBg)
                    .border(1.dp, WithdrawMinBorder, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = RingOrangeStart, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Minimum withdrawal amount is ৳${formatTk(minWithdraw)}",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF9A3412),
                    fontWeight = FontWeight.Medium
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                StatusAlertBanner(message = errorMessage, isError = true)
            }
            if (!successMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                StatusAlertBanner(message = successMessage, isError = false, isSuccess = true)
            }

            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    onSubmitWithdraw(amt, selectedMethod, mobile)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = Color.White),
                shape = RoundedCornerShape(50),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("withdraw_submit_button")
            ) {
                Text("Request Withdrawal", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun WithdrawMethodCard(
    label: String,
    iconRes: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .shadow(if (selected) 8.dp else 3.dp, RoundedCornerShape(22.dp), ambientColor = PineDark.copy(alpha = 0.12f))
            .clip(RoundedCornerShape(22.dp))
            .background(GlassWhite)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) accentColor else Color.White, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PineDark)
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = accentColor,
                modifier = Modifier.align(Alignment.TopEnd).size(20.dp)
            )
        }
    }
}
