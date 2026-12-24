package com.vagus.connectx.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private val SkyBlue = Color(0xFF168DE2)
private val DeepBlue = Color(0xFF1269B0)
private val PageWhite = Color(0xFFF5F9FD)
private val Ink = Color(0xFF172B42)
private val Muted = Color(0xFF71849A)
private val Line = Color(0xFFDCE7F1)
@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val state by viewModel.uiState.collectAsState()
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PageWhite
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(54.dp))
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(SkyBlue, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "C",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "ConnectX",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    "Conversations that bring people closer.",
                    color = Muted,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(38.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(25.dp),
                    color = Color.White,
                    shadowElevation = 5.dp
                ) {
                    Column(
                        modifier = Modifier.padding(23.dp)
                    ) {
                        Text(
                            if (isLogin) "Welcome back" else "Create your account",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(
                            if (isLogin)
                                "Sign in to continue your conversations."
                            else
                                "Join ConnectX and stay connected.",
                            color = Muted,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(25.dp))
                        if (!isLogin) {
                            AuthField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Full name",
                                placeholder = "Enter your name"
                            )
                            Spacer(Modifier.height(17.dp))
                        }
                        AuthField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email address",
                            placeholder = "name@example.com",
                            keyboardType = KeyboardType.Email
                        )
                        Spacer(Modifier.height(17.dp))
                        AuthField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            placeholder = "Enter your password",
                            keyboardType = KeyboardType.Password,
                            visualTransformation = if (showPassword)
                                VisualTransformation.None
                            else
                                PasswordVisualTransformation(),
                            trailing = {
                                TextButton(
                                    onClick = { showPassword = !showPassword }
                                ) {
                                    Text(
                                        if (showPassword) "Hide" else "Show",
                                        color = SkyBlue
                                    )
                                }
                            }
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (isLogin) {
                                    viewModel.login(email.trim(), password)
                                } else {
                                    viewModel.register(
                                        name.trim(),
                                        email.trim(),
                                        password
                                    )
                                }
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SkyBlue,
                                disabledContainerColor = SkyBlue.copy(alpha = 0.5f)
                            )
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    if (isLogin) "Sign in" else "Create account",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (!state.message.isNullOrBlank()) {
                            Spacer(Modifier.height(15.dp))
                            Text(
                                state.message.orEmpty(),
                                color = if (state.isSuccess)
                                    Color(0xFF16865A)
                                else
                                    Color(0xFFD44848),
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(15.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isLogin) "New to ConnectX? "
                                else "Already have an account? ",
                                color = Muted,
                                fontSize = 13.sp
                            )
                            TextButton(
                                onClick = {
                                    isLogin = !isLogin
                                    viewModel.resetState()
                                }
                            ) {
                                Text(
                                    if (isLogin) "Create account" else "Sign in",
                                    color = SkyBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(25.dp))
                Text(
                    "Simple. Private. Connected.",
                    color = Muted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(35.dp))
            }
        }
    }
}
@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    Column {
        Text(
            label,
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, color = Muted.copy(alpha = 0.7f))
            },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            trailingIcon = trailing,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SkyBlue,
                unfocusedBorderColor = Line,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = SkyBlue,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}
