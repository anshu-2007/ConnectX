package com.vagus.connectx.ui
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
private val MessageBlue = Color(0xFF168DE2)
private val MessageInk = Color(0xFF172B42)
private val MessageMuted = Color(0xFF8192A5)
private val MessageBackground = Color(0xFFF5F9FD)
private val MessageIncoming = Color(0xFFFFFFFF)
private val MessageOutgoing = Color(0xFFE0F1FF)
@OptIn(ExperimentalMaterial3Api::class)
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
    val conversation = state.conversations.firstOrNull {
        it.id == conversationId
    }
    val otherUser = conversation?.participants?.firstOrNull {
        it.id != state.currentUserId
    } ?: conversation?.participants?.firstOrNull()
    val otherName = otherUser?.name ?: "ConnectX user"
    val isOnline = otherUser?.id?.let {
        state.onlineUserIds.contains(it)
    } == true
    LaunchedEffect(conversationId) {
        messageText = ""
        viewModel.loadMessages(conversationId)
    }
    DisposableEffect(conversationId) {
        onDispose {
            viewModel.stopTyping(conversationId)
        }
    }
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MessageBackground)
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MessageInk
                    )
                }
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5F3FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        otherName.firstOrNull()?.uppercase() ?: "C",
                        color = MessageBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        otherName,
                        color = MessageInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (isOnline) "Online" else "ConnectX conversation",
                        color = if (isOnline) Color(0xFF16865A) else MessageMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
        val typingName = state.typingUsers[conversationId]
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                state.isLoading && state.messages.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MessageBlue
                    )
                }
                state.messages.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(25.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(65.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE3F2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✉", color = MessageBlue, fontSize = 30.sp)
                        }
                        Spacer(Modifier.height(15.dp))
                        Text(
                            "Start a conversation",
                            color = MessageInk,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Send a message to say hello.",
                            color = MessageMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(
                            top = 17.dp,
                            bottom = 17.dp
                        )
                    ) {
                        items(state.messages) { message ->
                            val isMine =
                                message.sender.id == state.currentUserId
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine)
                                    Arrangement.End
                                else
                                    Arrangement.Start
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 285.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 17.dp,
                                                topEnd = 17.dp,
                                                bottomStart = if (isMine) 17.dp else 5.dp,
                                                bottomEnd = if (isMine) 5.dp else 17.dp
                                            )
                                        )
                                        .background(
                                            if (isMine)
                                                MessageOutgoing
                                            else
                                                MessageIncoming
                                        )
                                        .padding(
                                            horizontal = 14.dp,
                                            vertical = 11.dp
                                        )
                                ) {
                                    if (!isMine) {
                                        Text(
                                            message.sender.name,
                                            color = MessageBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Text(
                                        message.text,
                                        color = MessageInk,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                        if (!typingName.isNullOrBlank()) {
                            item(key = "typing_indicator") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Surface(
                                        color = MessageIncoming,
                                        shape = RoundedCornerShape(
                                            topStart = 17.dp,
                                            topEnd = 17.dp,
                                            bottomStart = 5.dp,
                                            bottomEnd = 17.dp
                                        )
                                    ) {
                                        TypingIndicatorBubble(
                                            modifier = Modifier.padding(
                                                horizontal = 16.dp,
                                                vertical = 12.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!typingName.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(
                            topStart = 5.dp,
                            topEnd = 17.dp,
                            bottomEnd = 17.dp,
                            bottomStart = 17.dp
                        ),
                        shadowElevation = 2.dp
                    ) {
                        TypingIndicatorBubble(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 13.dp
                            )
                        )
                    }
                }
            }
        }
        Surface(
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MessageBackground,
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
                            .padding(horizontal = 17.dp, vertical = 14.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = MessageInk,
                            fontSize = 14.sp
                        ),
                        decorationBox = { innerTextField ->
                            Box {
                                if (messageText.isEmpty()) {
                                    Text(
                                        "Write a message...",
                                        color = MessageMuted,
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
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
                                    listState.animateScrollToItem(
                                        state.messages.size - 1
                                    )
                                }
                            }
                        }
                    },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier
                        .size(49.dp)
                        .clip(CircleShape)
                        .background(
                            if (messageText.isNotBlank())
                                MessageBlue
                            else
                                Color(0xFFD8E5F0)
                        )
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send message",
                        tint = Color.White
                    )
                }
            }
        }
    }
}@Composable
private fun TypingIndicatorBubble(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 500,
                        delayMillis = index * 150
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "typing-dot-$index"
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MessageBlue.copy(alpha = alpha))
            )
        }
    }
}



