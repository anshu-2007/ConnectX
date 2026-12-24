package com.vagus.connectx.ui
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.ui.components.UserAvatar
import kotlinx.coroutines.launch
private val PBackground = Color(0xFF080B18)
private val PCard = Color(0xFF131A30)
private val PBlue = Color(0xFF38BDF8)
private val PPurple = Color(0xFF9B6DFF)
private val PWhite = Color(0xFFF5F6FF)
private val PMuted = Color(0xFF9AA7C2)
private val PGreen = Color(0xFF36D9A0)
@Composable
fun ProfileScreen(viewModel: ChatViewModel) {
    val state by viewModel.uiState.collectAsState()
    val user = state.currentUser
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var name by remember(user?.name) {
        mutableStateOf(user?.name.orEmpty())
    }
    var bio by remember(user?.bio) {
        mutableStateOf(user?.bio.orEmpty())
    }
    var editing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.uploadAvatar(context, it) }
    }
    val infinite = rememberInfiniteTransition(label = "profileGlow")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "avatarPulse"
    )
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(14000, easing = LinearEasing)
        ),
        label = "ringRotation"
    )
    LaunchedEffect(state.profileStatusMessage, state.error) {
        val message = state.profileStatusMessage ?: state.error
        if (!message.isNullOrBlank()) {
            snackbar.showSnackbar(message)
            if (state.profileStatusMessage != null) {
                viewModel.clearProfileStatusMessage()
            }
        }
    }
    Scaffold(
        containerColor = PBackground,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp)
        ) {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "CONNECTX",
                        color = PBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        "Your profile",
                        color = PWhite,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    color = PCard,
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        null,
                        tint = PPurple,
                        modifier = Modifier.padding(11.dp)
                    )
                }
            }
            Spacer(Modifier.height(25.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF182B50),
                                Color(0xFF24204C),
                                Color(0xFF15182E)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(PBlue.copy(alpha = .7f), PPurple.copy(alpha = .7f))
                        ),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(172.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size((150 * pulse).dp)
                                .clip(CircleShape)
                                .background(PPurple.copy(alpha = .10f))
                        )
                        Box(
                            Modifier
                                .size(156.dp)
                                .rotate(rotation)
                                .border(
                                    2.dp,
                                    Brush.sweepGradient(
                                        listOf(
                                            PBlue,
                                            PPurple,
                                            Color.Transparent,
                                            PBlue
                                        )
                                    ),
                                    CircleShape
                                )
                        )
                        Box(
                            Modifier
                                .size(136.dp)
                                .border(3.dp, PBlue, CircleShape)
                                .padding(5.dp)
                        ) {
                            UserAvatar(
                                avatarUrl = user?.avatarUrl,
                                name = user?.name ?: "ConnectX",
                                size = 126.dp,
                                fontSize = 40.sp
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(43.dp)
                                .clickable {
                                    picker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                            color = PPurple,
                            shape = CircleShape,
                            shadowElevation = 8.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.isAvatarUploading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(21.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.CameraAlt,
                                        null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        user?.name ?: "ConnectX Member",
                        color = PWhite,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        user?.email ?: "Your email address",
                        color = PMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(15.dp))
                    Surface(
                        color = PGreen.copy(alpha = .13f),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Verified,
                                null,
                                tint = PGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                "CONNECTX MEMBER",
                                color = PGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Text(
                        user?.bio?.takeIf { it.isNotBlank() }
                            ?: "Your story starts here. Add a bio to introduce yourself.",
                        color = Color(0xFFD4D9EB),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "YOUR CONNECTX",
                color = PMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Forum,
                    value = state.conversations.size.toString(),
                    label = "Chats",
                    color = PBlue
                )
                ProfileStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Circle,
                    value = state.onlineUserIds.size.toString(),
                    label = "Online",
                    color = PGreen
                )
                ProfileStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.People,
                    value = state.users.size.toString(),
                    label = "People",
                    color = PPurple
                )
            }
            Spacer(Modifier.height(27.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Personal details",
                        color = PWhite,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Manage your identity",
                        color = PMuted,
                        fontSize = 12.sp
                    )
                }
                TextButton(onClick = { editing = !editing }) {
                    Icon(
                        if (editing) Icons.Default.Close else Icons.Default.Edit,
                        null,
                        tint = PBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (editing) "Cancel" else "Edit",
                        color = PBlue
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            AnimatedVisibility(visible = editing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(PCard)
                        .padding(18.dp)
                        .animateContentSize()
                ) {
                    ProfileInput(
                        label = "Display name",
                        value = name,
                        onValueChange = { name = it }
                    )
                    Spacer(Modifier.height(14.dp))
                    ProfileInput(
                        label = "About you",
                        value = bio,
                        onValueChange = { bio = it },
                        maxLines = 4
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${bio.length}/200 characters",
                        color = PMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.End)
                    )
                    Spacer(Modifier.height(15.dp))
                    Button(
                        onClick = {
                            if (name.trim().length >= 2 && bio.length <= 200) {
                                viewModel.updateProfile(name.trim(), bio.trim())
                                editing = false
                            } else {
                                scope.launch {
                                    snackbar.showSnackbar(
                                        "Name must contain at least 2 characters."
                                    )
                                }
                            }
                        },
                        enabled = !state.isProfileUpdating &&
                            name.trim().length >= 2 &&
                            bio.length <= 200,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PPurple
                        )
                    ) {
                        if (state.isProfileUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Save, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save changes", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            AnimatedVisibility(visible = !editing) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    ProfileDetail(
                        Icons.Default.Person,
                        "Full name",
                        user?.name ?: "Not available"
                    )
                    ProfileDetail(
                        Icons.Default.Email,
                        "Email address",
                        user?.email ?: "Not available"
                    )
                    ProfileDetail(
                        Icons.Default.Info,
                        "About",
                        user?.bio?.takeIf { it.isNotBlank() } ?: "No bio added yet"
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Surface(
                color = PCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Security,
                        null,
                        tint = PBlue,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Your privacy matters",
                            color = PWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            "Your account details are managed securely.",
                            color = PMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "CONNECTX  •  CONNECT WITHOUT DISTANCE",
                color = PMuted.copy(alpha = .7f),
                fontSize = 9.sp,
                letterSpacing = 1.3.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
@Composable
private fun ProfileStat(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    val numericValue = value.toIntOrNull() ?: 0
    val animatedValue by animateIntAsState(
        targetValue = numericValue,
        animationSpec = tween(1100, easing = FastOutSlowInEasing),
        label = "profileStatCount"
    )
    Surface(
        modifier = modifier
            .animateContentSize()
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(color.copy(alpha = .65f), Color.Transparent)
                ),
                RoundedCornerShape(20.dp)
            ),
        color = PCard,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 17.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(9.dp))
            Text(animatedValue.toString(), color = PWhite, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = PMuted, fontSize = 11.sp)
        }
    }
}
@Composable
private fun ProfileDetail(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Surface(
        color = PCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(PPurple.copy(alpha = .40f), PBlue.copy(alpha = .15f))
                ),
                RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = PPurple.copy(alpha = .15f), shape = RoundedCornerShape(13.dp)) {
                Icon(icon, null, tint = PPurple, modifier = Modifier.padding(11.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column {
                Text(title, color = PMuted, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(value, color = PWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
@Composable
private fun ProfileInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    maxLines: Int = 1
) {
    Column {
        Text(label, color = PMuted, fontSize = 12.sp)
        Spacer(Modifier.height(7.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            maxLines = maxLines,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PWhite,
                unfocusedTextColor = PWhite,
                focusedBorderColor = PBlue,
                unfocusedBorderColor = Color(0xFF35405C),
                focusedContainerColor = Color(0xFF0C1223),
                unfocusedContainerColor = Color(0xFF0C1223),
                cursorColor = PBlue
            )
        )
    }
}