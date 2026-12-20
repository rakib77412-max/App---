package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettings
import com.example.ui.components.SageMistBackground
import com.example.ui.components.StatusAlertBanner
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BkashPink
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.PayHighlightYellow
import com.example.ui.theme.PayNumberYellow
import com.example.ui.theme.PineDark
import com.example.ui.theme.PineMuted
import com.example.ui.theme.PoppinsFontFamily
import com.example.util.formatTk

@Composable
fun RechargeScreen(
    depositBalance: Double,
    settings: AppSettings,
    errorMessage: String?,
    successMessage: String?,
    onSubmitDeposit: (amount: Double, method: String, targetNumber: String, txnId: String) -> Unit
) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableIntStateOf(1) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var selectedMethod by rememberSaveable { mutableStateOf("bKash") }
    var txnId by rememberSaveable { mutableStateOf("") }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    val activeColor = if (selectedMethod == "Nagad") NagadOrange else BkashPink
    val merchantNumber = if (selectedMethod == "Nagad") {
        settings.nagadNumber.ifBlank { settings.upiDetails }
    } else {
        settings.bkashNumber.ifBlank { settings.upiDetails }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SageMistBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (step == 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Deposit Balance", fontFamily = PoppinsFontFamily, fontSize = 13.sp, color = PineMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "৳${formatTk(depositBalance)}",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        color = PineDark
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(26.dp), ambientColor = PineDark.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xE8FFFFFF),
                    border = BorderStroke(1.2.dp, Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Enter Amount",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = PineMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("৳", fontWeight = FontWeight.Bold, fontSize = 30.sp, color = PineDark, modifier = Modifier.padding(end = 6.dp))
                            TextField(
                                value = amountText,
                                onValueChange = {
                                    amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    localError = null
                                },
                                placeholder = {
                                    Text(
                                        "10 - 10000",
                                        fontSize = 24.sp,
                                        color = PineMuted.copy(alpha = 0.4f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp,
                                    color = PineDark,
                                    textAlign = TextAlign.Center
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = PineDark,
                                    unfocusedIndicatorColor = Color(0xFFCBDAD8),
                                    cursorColor = PineDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("recharge_amount_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("সর্বনিম্ন: ৳10", fontFamily = BengaliFontFamily, fontSize = 12.sp, color = PineMuted)
                            Text("সর্বোচ্চ: ৳10000", fontFamily = BengaliFontFamily, fontSize = 12.sp, color = PineMuted)
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        val presets = listOf("50", "100", "200", "500", "1000", "2000")
                        presets.chunked(3).forEach { rowPresets ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowPresets.forEach { preset ->
                                    val selected = amountText == preset
                                    Button(
                                        onClick = {
                                            amountText = preset
                                            localError = null
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) PineDark else Color(0xFFEAF2F1),
                                            contentColor = if (selected) Color.White else PineDark
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (selected) 4.dp else 0.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("recharge_preset_$preset")
                                    ) {
                                        Text("৳$preset", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                if (!localError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    StatusAlertBanner(message = localError!!, isError = false)
                }

                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull()
                        if (amt == null || amt < 10.0 || amt > 10000.0) {
                            localError = "অনুগ্রহ করে ৳10 থেকে ৳10000 এর মধ্যে পরিমাণ দিন।"
                        } else {
                            localError = null
                            step = 2
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PineDark, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("recharge_next_button")
                ) {
                    Text("পরবর্তী →", fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                val amount = amountText.toDoubleOrNull() ?: 0.0
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PaymentMethodTab(
                        label = "bKash",
                        iconRes = R.drawable.ic_bkash,
                        selected = selectedMethod == "bKash",
                        accentColor = BkashPink,
                        onClick = { selectedMethod = "bKash" },
                        modifier = Modifier.weight(1f),
                        testTag = "recharge_tab_bkash"
                    )
                    PaymentMethodTab(
                        label = "Nagad",
                        iconRes = R.drawable.ic_nagad,
                        selected = selectedMethod == "Nagad",
                        accentColor = NagadOrange,
                        onClick = { selectedMethod = "Nagad" },
                        modifier = Modifier.weight(1f),
                        testTag = "recharge_tab_nagad"
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = activeColor.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(activeColor, activeColor.copy(alpha = 0.88f))))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "ট্রান্জেকশন আইডি দিন (৳${formatTk(amount)})",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = txnId,
                        onValueChange = { txnId = it },
                        placeholder = { Text("ট্রান্জেকশন আইডি দিন", fontFamily = BengaliFontFamily, color = Color(0xFF777777)) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color(0xFF111827),
                            unfocusedTextColor = Color(0xFF111827)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recharge_txnid_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    val dialCode = if (selectedMethod == "Nagad") "*167#" else "*247#"
                    val mUpper = selectedMethod.uppercase()
                    PayStepRow("$dialCode ডায়াল করে আপনার $mUpper মোবাইল মেনুতে যান অথবা $mUpper অ্যাপে যান।")
                    PayStepAnnotatedRow(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = PayHighlightYellow, fontWeight = FontWeight.Bold)) { append("Send Money") }
                            append(" - এ ক্লিক করুন।")
                        }
                    )
                    PayStepRow("প্রাপক নম্বর হিসেবে নিচের এই নম্বরটি লিখুন")

                    Row(
                        modifier = Modifier
                            .padding(start = 12.dp, top = 4.dp, bottom = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.22f))
                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = merchantNumber,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = PayNumberYellow,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Payment Number", merchantNumber))
                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = activeColor),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("recharge_copy_number_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    PayStepRow("নিশ্চিত করতে এখন আপনার $selectedMethod মোবাইল মেনু পিন লিখুন।")
                    PayStepRow("এখন উপরের বক্সে আপনার Transaction ID দিন আর নিচের VERIFY বাটনে ক্লিক করুন।")

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onSubmitDeposit(amount, selectedMethod, merchantNumber, txnId) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = activeColor),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("recharge_verify_button")
                    ) {
                        Text(
                            text = "VERIFY PAYMENT",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 1.4.sp
                        )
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

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { step = 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassWhite, contentColor = PineDark),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("recharge_prev_button")
                ) {
                    Text("← পূর্ববর্তী", fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodTab(
    label: String,
    iconRes: Int,
    selected: Boolean,
    accentColor: Color,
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
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
private fun PayStepRow(text: String) {
    Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.padding(top = 6.dp, end = 8.dp).size(7.dp).clip(CircleShape).background(Color.White))
        Text(text = text, fontFamily = BengaliFontFamily, fontSize = 13.sp, color = Color.White, lineHeight = 19.sp)
    }
}

@Composable
private fun PayStepAnnotatedRow(text: AnnotatedString) {
    Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.padding(top = 6.dp, end = 8.dp).size(7.dp).clip(CircleShape).background(Color.White))
        Text(text = text, fontFamily = BengaliFontFamily, fontSize = 13.sp, color = Color.White, lineHeight = 19.sp)
    }
}
