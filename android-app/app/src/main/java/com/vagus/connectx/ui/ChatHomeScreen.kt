package com.vagus.connectx.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.data.model.Conversation
private val HomeBlue = Color(0xFF168DE2)
private val HomeInk = Color(0xFF172B42)
private val HomeMuted = Color(0xFF7C8FA4)
private val HomeBackground = Color(0xFFF5F9FD)
private val HomeLine = Color(0xFFE5EDF5)
@Composable
fun ChatHomeScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedConversationId by remember { mutableStateOf<String?>(null) }
    var chatSearch by remember { mutableStateOf("") }
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.loadMyProfile()
        viewModel.loadConversations()
    }
    if (selectedConversationId != null) {
        ConversationScreen(
            conversationId = selectedConversationId!!,
            viewModel = viewModel,
            onBack = {
                selectedConversationId = null
                viewModel.loadConversations()
            }
        )
        return
    }
    Scaffold(
        containerColor = HomeBackground,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Chats") },
                    label = { Text("Chats") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HomeBlue,
                        selectedTextColor = HomeBlue,
                        indicatorColor = Color(0xFFE4F3FF)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "Contacts") },
                    label = { Text("Search") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HomeBlue,
                        selectedTextColor = HomeBlue,
                        indicatorColor = Color(0xFFE4F3FF)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HomeBlue,
                        selectedTextColor = HomeBlue,
                        indicatorColor = Color(0xFFE4F3FF)
                    )
                )
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "CONNECTX",
                                color = HomeBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Messages",
                                color = HomeInk,
                                fontSize = 29.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Your conversations, all in one place.",
                                color = HomeMuted,
                                fontSize = 13.sp
                            )
                        }
                        TextButton(onClick = onLogout) {
                            Text("Log out", color = HomeBlue)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    OutlinedTextField(
                        value = chatSearch,
                        onValueChange = { chatSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search conversations") },
                        leadingIcon = { Text("⌕", fontSize = 26.sp, color = HomeBlue) },
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomeBlue,
                            unfocusedBorderColor = HomeLine,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = HomeInk,
                            unfocusedTextColor = HomeInk
                        )
                    )
                    Spacer(Modifier.height(25.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Recent conversations",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = HomeInk,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${state.conversations.size} chats",
                            color = HomeMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    val filtered = state.conversations.filter { conversation ->
                        val other = conversation.participants.firstOrNull {
                            it.id != state.currentUserId
                        } ?: conversation.participants.firstOrNull()
                        val name = other?.name.orEmpty()
                        val message = conversation.lastMessage?.text.orEmpty()
                        name.contains(chatSearch, ignoreCase = true) ||
                            message.contains(chatSearch, ignoreCase = true)
                    }
                    when {
                        state.isLoading && state.conversations.isEmpty() -> {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = HomeBlue)
                            }
                        }
                        filtered.isEmpty() -> {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("✉", fontSize = 42.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        if (chatSearch.isBlank())
                                            "No conversations yet"
                                        else
                                            "No matching conversations",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HomeInk
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Find someone and start a conversation.",
                                        color = HomeMuted,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 20.dp)
                            ) {
                                items(filtered, key = { it.id }) { conversation ->
                                    HomeConversationRow(
                                        conversation = conversation,
                                        currentUserId = state.currentUserId,
                                        onlineIds = state.onlineUserIds,
                                        onClick = {
                                            selectedConversationId = conversation.id
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                ContactsScreen(
                    viewModel = viewModel,
                    onUserSelected = { userId ->
                        viewModel.openConversation(userId) { conversationId ->
                            selectedConversationId = conversationId
                        }
                    }
                )
            }
            2 -> {
                ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
@Composable
private fun HomeConversationRow(
    conversation: Conversation,
    currentUserId: String?,
    onlineIds: Set<String>,
    onClick: () -> Unit
) {
    val other = conversation.participants.firstOrNull {
        it.id != currentUserId
    } ?: conversation.participants.firstOrNull()
    val name = other?.name ?: "ConnectX user"
    val online = other?.id?.let { onlineIds.contains(it) } == true
    val lastMessage = conversation.lastMessage?.text ?: "Start a conversation"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(17.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(53.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5F3FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name.firstOrNull()?.uppercase() ?: "C",
                        color = HomeBlue,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (online) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22B77A))
                    )
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    color = HomeInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    lastMessage,
                    color = HomeMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text("›", color = HomeBlue, fontSize = 27.sp)
        }
    }
}

