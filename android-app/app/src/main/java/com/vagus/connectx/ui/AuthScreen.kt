package com.vagus.connectx.ui

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private val ABackground = Color(0xFF080B18)
private val ACard = Color(0xFF141B30)
private val ABlue = Color(0xFF38BDF8)
private val APurple = Color(0xFF9B6DFF)
private val AWhite = Color(0xFFF5F6FF)
private val AMuted = Color(0xFF9AA7C2)
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val state by viewModel.uiState.collectAsState()
    val infinite = rememberInfiniteTransition(label = "auth")
    val pulse by infinite.animateFloat(
        initialValue = .92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            tween(1600),
            RepeatMode.Reverse
        ),
        label = "authPulse"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF101B38),
                        ABackground,
                        Color(0xFF17112F)
                    )
                )
        )
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 65.dp, end = 20.dp)
                .size((130 * pulse).dp)
                .clip(CircleShape)
                .background(APurple.copy(alpha = .08f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 23.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(65.dp))
            Box(
                modifier = Modifier
                    .size((82 * pulse).dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(
                        Brush.linearGradient(listOf(ABlue, APurple))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "C",
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "CONNECTX",
                color = AWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Text(
                "CONNECT WITHOUT DISTANCE",
                color = ABlue,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(34.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ACard.copy(alpha = .96f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(Modifier.padding(22.dp)) {
                    AnimatedContent(
                        targetState = isLogin,
                        transitionSpec = {
                            fadeIn(tween(250)) togetherWith fadeOut(tween(150))
                        },
                        label = "authHeading"
                    ) { login ->
                        Column {
                            Text(
                                if (login) "Welcome back" else "Create account",
                                color = AWhite,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (login)
                                    "Sign in and reconnect with your people."
                                else
                                    "Join ConnectX and start connecting.",
                                color = AMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(23.dp))
                    AnimatedContent(
                        targetState = isLogin,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "authFields"
                    ) { login ->
                        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                            if (!login) {
                                AuthInput(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Full name",
                                    icon = Icons.Default.Person
                                )
                            }
                            AuthInput(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email address",
                                icon = Icons.Default.Email,
                                keyboardType = KeyboardType.Email
                            )
                            AuthInput(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                icon = Icons.Default.Lock,
                                password = true,
                                showPassword = showPassword,
                                onTogglePassword = { showPassword = !showPassword }
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if (isLogin) {
                                viewModel.login(email.trim(), password)
                            } else {
                                viewModel.register(name.trim(), email.trim(), password)
                            }
                        },
                        enabled = !state.isLoading &&
                            email.isNotBlank() &&
                            password.isNotBlank() &&
                            (isLogin || name.trim().length >= 2),
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = Color(0xFF343B50)
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(listOf(ABlue, APurple))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (isLogin) "SIGN IN" else "CREATE ACCOUNT",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Icon(
                                        Icons.Default.ArrowForward,
                                        null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (state.message.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            state.message,
                            color = if (state.isSuccess) Color(0xFF36D9A0)
                            else Color(0xFFFF8A9B),
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(19.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isLogin) "New to ConnectX?" else "Already a member?",
                            color = AMuted,
                            fontSize = 12.sp
                        )
                        TextButton(onClick = {
                            isLogin = !isLogin
                            viewModel.resetState()
                        }) {
                            Text(
                                if (isLogin) "Create account" else "Sign in",
                                color = ABlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "YOUR PEOPLE. YOUR CONVERSATIONS. ONE PLACE.",
                color = AMuted,
                fontSize = 9.sp,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}
@Composable
private fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = ABlue) },
        trailingIcon = if (password) {
            {
                IconButton(onClick = { onTogglePassword?.invoke() }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        null,
                        tint = AMuted
                    )
                }
            }
        } else null,
        visualTransformation = if (password && !showPassword)
            PasswordVisualTransformation()
        else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AWhite,
            unfocusedTextColor = AWhite,
            focusedBorderColor = ABlue,
            unfocusedBorderColor = Color(0xFF35405C),
            focusedLabelColor = ABlue,
            unfocusedLabelColor = AMuted,
            focusedContainerColor = Color(0xFF0D1427),
            unfocusedContainerColor = Color(0xFF0D1427),
            cursorColor = ABlue
        )
    )
}