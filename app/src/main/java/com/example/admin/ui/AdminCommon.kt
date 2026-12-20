package com.example.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminBorder
import com.example.ui.theme.AdminDanger
import com.example.ui.theme.AdminPrimaryBg
import com.example.ui.theme.AdminSecondaryBg
import com.example.ui.theme.AdminSuccess
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.AdminTextSecondary
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.PoppinsFontFamily

@Composable
fun AdminCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = AdminSecondaryBg,
        border = BorderStroke(1.dp, AdminBorder)
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
fun AdminStatusBanner(message: String, isError: Boolean) {
    val bg = if (isError) Color(0xFF3F1D1D) else Color(0xFF064E3B)
    val fg = if (isError) Color(0xFFFCA5A5) else Color(0xFF6EE7B7)
    val border = if (isError) AdminDanger else AdminSuccess
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            fontFamily = BengaliFontFamily,
            fontSize = 13.sp,
            color = fg
        )
    }
}

@Composable
fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = AdminTextSecondary, fontSize = 12.sp) },
        singleLine = singleLine,
        maxLines = maxLines,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AdminPrimaryBg,
            unfocusedContainerColor = AdminPrimaryBg,
            disabledContainerColor = Color(0xFF2D3748),
            focusedBorderColor = AdminAccent,
            unfocusedBorderColor = AdminBorder,
            focusedTextColor = AdminTextPrimary,
            unfocusedTextColor = AdminTextPrimary,
            cursorColor = AdminAccent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun AdminBadge(text: String, bgColor: Color, textColor: Color = Color.White) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = textColor
        )
    }
}

@Composable
fun AdminSectionHeader(
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = AdminTextPrimary
        )
        trailing?.invoke()
    }
}

@Composable
fun NewUserBarChart(data: List<Pair<String, Int>>) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            if (data.isEmpty()) return@Canvas
            val barCount = data.size
            val gap = 14.dp.toPx()
            val totalGap = gap * (barCount + 1)
            val barW = ((size.width - totalGap) / barCount).coerceAtLeast(8f)

            // Horizontal guide lines
            for (i in 0..3) {
                val y = size.height * (i / 3f)
                drawLine(
                    color = AdminBorder.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            data.forEachIndexed { idx, (_, count) ->
                val ratio = count.toFloat() / maxVal.toFloat()
                val h = (size.height * ratio).coerceAtLeast(4f)
                val x = gap + idx * (barW + gap)
                val y = size.height - h
                drawRoundRect(
                    color = AdminAccent.copy(alpha = 0.8f),
                    topLeft = Offset(x, y),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { (label, count) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminAccent
                    )
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        color = AdminTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AdminEmptyState(text: String) {
    AdminCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = text, fontSize = 13.sp, color = AdminTextSecondary)
        }
    }
}

@Composable
fun AdminPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bgColor: Color = AdminSuccess,
    contentColor: Color = Color.White,
    enabled: Boolean = true
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = contentColor
        ),
        modifier = modifier
    ) {
        Text(text = text, fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun AdminStatTile(
    title: String,
    value: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun AdminSmallSpacer() {
    Spacer(modifier = Modifier.width(8.dp))
}
