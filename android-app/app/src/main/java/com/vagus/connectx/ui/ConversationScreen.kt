package com.vagus.connectx.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.ui.components.UserAvatar
import kotlinx.coroutines.launch
private val MBackground = Color(0xFF080B18)
private val MCard = Color(0xFF141B30)
private val MBlue = Color(0xFF38BDF8)
private val MPurple = Color(0xFF9B6DFF)
private val MWhite = Color(0xFFF5F6FF)
private val MMuted = Color(0xFF9AA7C2)
@Composable
fun ConversationScreen(
    conversationId: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val conversation = state.conversations.firstOrNull { it.id == conversationId }
    val otherUser = conversation?.participants?.firstOrNull {
        it.id != state.currentUserId
    } ?: conversation?.participants?.firstOrNull()
    val otherName = otherUser?.name ?: "ConnectX user"
    val online = otherUser?.id?.let { state.onlineUserIds.contains(it) } == true
    val typingName = state.typingUsers[conversationId]
    LaunchedEffect(conversationId) {
        messageText = ""
        viewModel.loadMessages(conversationId)
    }
    DisposableEffect(conversationId) {
        onDispose { viewModel.stopTyping(conversationId) }
    }
    LaunchedEffect(state.messages.size, typingName) {
        val last = if (!typingName.isNullOrBlank()) state.messages.size
        else state.messages.size - 1
        if (last >= 0 && state.messages.isNotEmpty()) {
            listState.animateScrollToItem(last)
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(MBackground)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF172B50), Color(0xFF211A43))
                    )
                )
                .padding(horizontal = 10.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = MWhite)
            }
            UserAvatar(
                avatarUrl = otherUser?.avatarUrl,
                name = otherName,
                size = 44.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    otherName,
                    color = MWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    if (online) "Online now" else "ConnectX conversation",
                    color = if (online) Color(0xFF36D9A0) else MMuted,
                    fontSize = 11.sp
                )
            }
            Icon(
                Icons.Default.Lock,
                null,
                tint = MBlue,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isLoading && state.messages.isEmpty() -> {
                    CircularProgressIndicator(
                        Modifier.align(Alignment.Center),
                        color = MBlue
                    )
                }
                state.messages.isEmpty() -> {
                    Column(
                        Modifier.align(Alignment.Center).padding(25.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Forum,
                            null,
                            tint = MPurple,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(Modifier.height(15.dp))
                        Text(
                            "Start a conversation",
                            color = MWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Send a message to say hello.",
                            color = MMuted,
                            fontSize = 13.sp
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp),
                        contentPadding = PaddingValues(vertical = 18.dp)
                    ) {
                        items(state.messages, key = { it.id }) { message ->
                            val mine = message.sender.id == state.currentUserId
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = if (mine) Arrangement.End
                                else Arrangement.Start
                            ) {
                                Column(
                                    Modifier
                                        .widthIn(max = 290.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 19.dp,
                                                topEnd = 19.dp,
                                                bottomStart = if (mine) 19.dp else 5.dp,
                                                bottomEnd = if (mine) 5.dp else 19.dp
                                            )
                                        )
                                        .background(
                                            if (mine) {
                                                Brush.linearGradient(
                                                    listOf(Color(0xFF245A9A), Color(0xFF59439A))
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    listOf(MCard, Color(0xFF1A2440))
                                                )
                                            }
                                        )
                                        .padding(horizontal = 15.dp, vertical = 12.dp)
                                ) {
                                    if (!mine) {
                                        Text(
                                            message.sender.name,
                                            color = MBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(5.dp))
                                    }
                                    Text(
                                        message.text,
                                        color = MWhite,
                                        fontSize = 14.sp,
                                        lineHeight = 21.sp
                                    )
                                }
                            }
                        }
                        if (!typingName.isNullOrBlank()) {
                            item(key = "typing_indicator") {
                                Row(Modifier.fillMaxWidth()) {
                                    Surface(
                                        color = MCard,
                                        shape = RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = 5.dp,
                                            bottomEnd = 18.dp
                                        )
                                    ) {
                                        TypingIndicatorBubble(
                                            Modifier.padding(horizontal = 17.dp, vertical = 13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(
            color = MCard,
            shadowElevation = 12.dp
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF0B1121),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    BasicTextField(
                        value = messageText,
                        onValueChange = {
                            messageText = it
                            viewModel.onTyping(conversationId, it)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .padding(horizontal = 17.dp, vertical = 15.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = MWhite,
                            fontSize = 14.sp
                        ),
                        decorationBox = { inner ->
                            Box {
                                if (messageText.isEmpty()) {
                                    Text("Write a message...", color = MMuted, fontSize = 14.sp)
                                }
                                inner()
                            }
                        }
                    )
                }
                Spacer(Modifier.width(9.dp))
                IconButton(
                    onClick = {
                        val text = messageText.trim()
                        if (text.isNotEmpty()) {
                            viewModel.sendMessage(conversationId, text)
                            messageText = ""
                            viewModel.stopTyping(conversationId)
                            scope.launch {
                                if (state.messages.isNotEmpty()) {
                                    listState.animateScrollToItem(state.messages.size - 1)
                                }
                            }
                        }
                    },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier
                        .size(49.dp)
                        .clip(CircleShape)
                        .background(
                            if (messageText.isNotBlank()) {
                                Brush.linearGradient(listOf(MBlue, MPurple))
                            } else {
                                Brush.linearGradient(listOf(Color(0xFF35405C), Color(0xFF35405C)))
                            }
                        )
                ) {
                    Icon(Icons.Default.Send, null, tint = Color.White)
                }
            }
        }
    }
}
@Composable
private fun TypingIndicatorBubble(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = .25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(500, delayMillis = index * 150),
                    RepeatMode.Reverse
                ),
                label = "typingDot$index"
            )
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MBlue.copy(alpha = alpha))
            )
        }
    }
}