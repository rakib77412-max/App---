package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StatusAlertBanner
import com.example.ui.theme.LoginDarkBg
import com.example.ui.theme.LoginInputBg
import com.example.ui.theme.LoginInputBorder
import com.example.ui.theme.LoginRememberAccent
import com.example.ui.theme.PoppinsFontFamily

private enum class AuthMode { SIGN_IN, SIGN_UP, FORGOT }

/**
 * Exact replica of index.html Login screen (`#1A1A1A` dark top + rounded white bottom card).
 */
@Composable
fun LoginScreen(
    rememberedEmail: String,
    errorMessage: String?,
    successMessage: String?,
    onClearMessages: () -> Unit,
    onSignIn: (email: String, password: String, remember: Boolean) -> Unit,
    onSignUp: (name: String, email: String, mobile: String, password: String, agreed: Boolean) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onGoogleSignIn: () -> Unit = {},
    showAdminPanelButton: Boolean = false,
    onOpenAdminPanel: () -> Unit = {}
) {
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var email by remember(rememberedEmail) { mutableStateOf(rememberedEmail) }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(rememberedEmail.isNotBlank()) }
    var agreeTerms by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginDarkBg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .testTag("login_screen")
    ) {
        // Dark #1A1A1A top header matching index.html `.login-dark-top`
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 34.dp)
        ) {
            if (mode != AuthMode.SIGN_IN) {
                IconButton(
                    onClick = {
                        onClearMessages()
                        mode = AuthMode.SIGN_IN
                    },
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Login",
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 64.dp, bottom = 16.dp)
            ) {
                Text(
                    text = when (mode) {
                        AuthMode.SIGN_IN -> "Welcome Back!"
                        AuthMode.SIGN_UP -> "Create Account"
                        AuthMode.FORGOT -> "Reset Password"
                    },
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (mode) {
                        AuthMode.SIGN_IN -> "Sign in to continue playing tournaments"
                        AuthMode.SIGN_UP -> "Register now and claim your welcome bonus"
                        AuthMode.FORGOT -> "We will send a password reset link to your email"
                    },
                    fontFamily = PoppinsFontFamily,
                    fontSize = 14.sp,
                    color = Color(0xFF999999)
                )
            }
        }

        // Rounded white card matching index.html `.login-white-card`
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            if (mode == AuthMode.SIGN_UP) {
                Text(
                    text = "Sign Up",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = Color(0xFF666666),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            if (!errorMessage.isNullOrBlank()) {
                StatusAlertBanner(message = errorMessage, isError = true)
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (!successMessage.isNullOrBlank()) {
                StatusAlertBanner(message = successMessage, isError = false)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (mode == AuthMode.SIGN_UP) {
                LoginField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Full Name",
                    testTag = "signup_name_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
                LoginField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    placeholder = "Mobile Number (e.g. 01XXXXXXXXX)",
                    keyboardType = KeyboardType.Phone,
                    testTag = "signup_mobile_input"
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            LoginField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email Address",
                keyboardType = KeyboardType.Email,
                testTag = "login_email_input"
            )

            if (mode != AuthMode.FORGOT) {
                Spacer(modifier = Modifier.height(12.dp))
                LoginField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible },
                    testTag = "login_password_input"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (mode) {
                AuthMode.SIGN_IN -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { rememberMe = !rememberMe }
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(checkedColor = LoginRememberAccent)
                            )
                            Text(
                                text = "Remember Me",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                color = Color(0xFF444444)
                            )
                        }
                        TextButton(onClick = {
                            onClearMessages()
                            mode = AuthMode.FORGOT
                        }) {
                            Text(
                                text = "Forgot Password?",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onSignIn(email, password, rememberMe) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoginDarkBg,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Sign In",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OrDivider()
                    Spacer(modifier = Modifier.height(14.dp))
                    ContinueWithGoogleButton(onClick = onGoogleSignIn)

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Don't have an account? ",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = Color(0xFF777777)
                        )
                        Text(
                            text = "Register",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF333333),
                            modifier = Modifier
                                .clickable {
                                    onClearMessages()
                                    mode = AuthMode.SIGN_UP
                                }
                                .padding(4.dp)
                        )
                    }
                }

                AuthMode.SIGN_UP -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { agreeTerms = !agreeTerms }
                    ) {
                        Checkbox(
                            checked = agreeTerms,
                            onCheckedChange = { agreeTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = LoginRememberAccent)
                        )
                        Text(
                            text = "I agree to the Terms & Conditions and Fair Play rules.",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFF555555)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onSignUp(fullName, email, mobile, password, agreeTerms) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("signup_submit_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoginDarkBg,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Create Account",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OrDivider()
                    Spacer(modifier = Modifier.height(14.dp))
                    ContinueWithGoogleButton(onClick = onGoogleSignIn)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account? ",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 13.sp,
                            color = Color(0xFF777777)
                        )
                        Text(
                            text = "Sign In",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF333333),
                            modifier = Modifier.clickable {
                                onClearMessages()
                                mode = AuthMode.SIGN_IN
                            }
                        )
                    }
                }

                AuthMode.FORGOT -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onForgotPassword(email) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoginDarkBg,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Send Reset Link",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            if (showAdminPanelButton) {
                Spacer(modifier = Modifier.height(24.dp))
                // Only visible before the first admin ID is set up
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(50))
                        .clickable(onClick = onOpenAdminPanel)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("open_admin_from_login")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Setup Admin Panel",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Setup First Admin ID",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
        Text(
            text = "OR",
            fontFamily = PoppinsFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF9CA3AF),
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
    }
}

@Composable
private fun ContinueWithGoogleButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .border(1.dp, Color(0xFFDADCE0), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("google_signin_button"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoogleLogoIcon(modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Continue with Google",
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color(0xFF1F2937)
        )
    }
}

@Composable
private fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.2f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)
        val style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

        // Blue arc (right)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -35f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Green arc (bottom)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 55f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Yellow arc (left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 150f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Red arc (top)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 220f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Blue horizontal crossbar
        val cy = size.height / 2f
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width / 2f, cy),
            end = Offset(size.width - inset * 0.4f, cy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = PoppinsFontFamily,
                fontSize = 14.sp,
                color = Color(0xFFBBBBBB)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (isPassword && onTogglePassword != null) {
            {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle password",
                        tint = Color(0xFF888888)
                    )
                }
            }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFFAFAFA),
            unfocusedContainerColor = LoginInputBg,
            focusedBorderColor = Color(0xFFBBBBBB),
            unfocusedBorderColor = LoginInputBorder,
            focusedTextColor = Color(0xFF333333),
            unfocusedTextColor = Color(0xFF333333),
            cursorColor = LoginDarkBg
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
