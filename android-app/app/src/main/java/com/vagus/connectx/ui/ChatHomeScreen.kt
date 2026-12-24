package com.vagus.connectx.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
private val CXBlue = Color(0xFF168DE2)
private val CXDeepBlue = Color(0xFF1269B0)
private val CXInk = Color(0xFF172B42)
private val CXMuted = Color(0xFF7C8FA4)
private val CXBackground = Color(0xFFF4F8FD)
private val CXLine = Color(0xFFE4EDF6)
private val CXGreen = Color(0xFF20B77A)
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
        containerColor = CXBackground,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 5.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Chats") },
                    label = { Text("Chats") },
                    colors = cxNavigationColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "People") },
                    label = { Text("People") },
                    colors = cxNavigationColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("◉", fontSize = 21.sp) },
                    label = { Text("Updates") },
                    colors = cxNavigationColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = cxNavigationColors()
                )
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(CXBackground)
                    ) {
                        HomeHeader(
                            userName = state.currentUser?.name ?: "there",
                            onProfile = { selectedTab = 3 },
                            onLogout = onLogout
                        )
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 19.dp)
                        ) {
                            Spacer(Modifier.height(17.dp))
                            OutlinedTextField(
                                value = chatSearch,
                                onValueChange = { chatSearch = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search messages or people") },
                                leadingIcon = {
                                    Text("⌕", color = CXBlue, fontSize = 26.sp)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(17.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CXBlue,
                                    unfocusedBorderColor = CXLine,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = CXInk,
                                    unfocusedTextColor = CXInk
                                )
                            )
                            Spacer(Modifier.height(18.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QuickActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Find people",
                                    subtitle = "Meet someone new",
                                    symbol = "＋",
                                    onClick = { selectedTab = 1 }
                                )
                                QuickActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Your profile",
                                    subtitle = "Edit your details",
                                    symbol = "◎",
                                    onClick = { selectedTab = 3 }
                                )
                            }
                            Spacer(Modifier.height(21.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Active now",
                                        color = CXInk,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${state.onlineUserIds.size} people online",
                                        color = CXMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Surface(
                                    color = Color(0xFFE5F7EF),
                                    shape = RoundedCornerShape(30.dp)
                                ) {
                                    Text(
                                        "LIVE",
                                        color = CXGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = 11.dp,
                                            vertical = 6.dp
                                        )
                                    )
                                }
                            }
                            Spacer(Modifier.height(11.dp))
                            OnlinePeopleStrip(
                                conversations = state.conversations,
                                currentUserId = state.currentUserId,
                                onlineIds = state.onlineUserIds,
                                onFindPeople = { selectedTab = 1 }
                            )
                            Spacer(Modifier.height(21.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Your messages",
                                    color = CXInk,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${state.conversations.size} chats",
                                    color = CXMuted,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.height(11.dp))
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
                                        Modifier.fillMaxWidth().weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = CXBlue)
                                    }
                                }
                                filtered.isEmpty() -> {
                                    EmptyChatsCard(
                                        searching = chatSearch.isNotBlank(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        onFindPeople = { selectedTab = 1 }
                                    )
                                }
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        contentPadding = PaddingValues(bottom = 18.dp)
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
                2 -> UpdatesScreen(
                    onFindPeople = { selectedTab = 1 }
                )
                3 -> ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
@Composable
private fun cxNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = CXBlue,
        selectedTextColor = CXBlue,
        indicatorColor = Color(0xFFE5F3FF),
        unselectedIconColor = CXMuted,
        unselectedTextColor = CXMuted
    )
@Composable
private fun HomeHeader(
    userName: String,
    onProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "CONNECTX",
                color = CXBlue,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Hey, $userName 👋",
                color = CXInk,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "Stay close, wherever life takes you.",
                color = CXMuted,
                fontSize = 12.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Surface(
                modifier = Modifier
                    .size(43.dp)
                    .clickable(onClick = onProfile),
                shape = CircleShape,
                color = Color(0xFFE5F3FF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        userName.firstOrNull()?.uppercase() ?: "C",
                        color = CXBlue,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            TextButton(
                onClick = onLogout,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
            ) {
                Text("Log out", color = CXMuted, fontSize = 10.sp)
            }
        }
    }
}
@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    symbol: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(17.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(13.dp)) {
            Surface(
                color = Color(0xFFE8F4FF),
                shape = RoundedCornerShape(11.dp)
            ) {
                Text(
                    symbol,
                    color = CXBlue,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(9.dp))
            Text(
                title,
                color = CXInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                subtitle,
                color = CXMuted,
                fontSize = 10.sp
            )
        }
    }
}
@Composable
private fun OnlinePeopleStrip(
    conversations: List<Conversation>,
    currentUserId: String?,
    onlineIds: Set<String>,
    onFindPeople: () -> Unit
) {
    val onlinePeople = conversations
        .flatMap { it.participants }
        .distinctBy { it.id }
        .filter { it.id != currentUserId && onlineIds.contains(it.id) }
        .take(5)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        onlinePeople.forEach { user ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(58.dp)
            ) {
                Box {
                    InitialAvatar(
                        name = user.name,
                        size = 47.dp
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(CXGreen)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    user.name.substringBefore(" "),
                    color = CXMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Surface(
            modifier = Modifier
                .width(58.dp)
                .clickable(onClick = onFindPeople),
            color = Color(0xFFEAF4FD),
            shape = RoundedCornerShape(15.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("＋", color = CXBlue, fontSize = 24.sp)
                Text("Discover", color = CXBlue, fontSize = 9.sp)
            }
        }
    }
}
@Composable
private fun InitialAvatar(
    name: String,
    size: androidx.compose.ui.unit.Dp
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFE5F3FF)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.firstOrNull()?.uppercase() ?: "U",
            color = CXBlue,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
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
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                InitialAvatar(name = name, size = 53.dp)
                if (online) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(CXGreen)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        name,
                        color = CXInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (online) {
                        Text(
                            "ONLINE",
                            color = CXGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    lastMessage,
                    color = CXMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(7.dp))
            Text("›", color = CXBlue, fontSize = 27.sp)
        }
    }
}
@Composable
private fun EmptyChatsCard(
    searching: Boolean,
    modifier: Modifier = Modifier,
    onFindPeople: () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("✉", color = CXBlue, fontSize = 43.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    if (searching) "No matching conversations"
                    else "Your chats start here",
                    color = CXInk,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (searching) "Try another name or message."
                    else "Find a friend and send your first message.",
                    color = CXMuted,
                    fontSize = 12.sp
                )
                if (!searching) {
                    Spacer(Modifier.height(15.dp))
                    Button(
                        onClick = onFindPeople,
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CXBlue
                        )
                    ) {
                        Text("Find people")
                    }
                }
            }
        }
    }
}
@Composable
private fun UpdatesScreen(
    onFindPeople: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CXBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(27.dp))
        Text(
            "YOUR WORLD",
            color = CXBlue,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(7.dp))
        Text(
            "Updates",
            color = CXInk,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "A space for moments from your people.",
            color = CXMuted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(22.dp))
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(21.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(19.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFFE5F3FF),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(
                            "＋",
                            color = CXBlue,
                            fontSize = 27.sp,
                            modifier = Modifier.padding(
                                horizontal = 13.dp,
                                vertical = 7.dp
                            )
                        )
                    }
                    Spacer(Modifier.width(13.dp))
                    Column {
                        Text(
                            "Share a moment",
                            color = CXInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            "Status sharing is coming soon",
                            color = CXMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = CXLine)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Stay connected",
                    color = CXInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Updates will let you share photos, thoughts and little moments with your ConnectX friends.",
                    color = CXMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(15.dp))
        Surface(
            color = Color(0xFFEAF4FD),
            shape = RoundedCornerShape(19.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "MAKE NEW CONNECTIONS",
                    color = CXBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    "Your next conversation could be one search away.",
                    color = CXInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onFindPeople,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Discover people", color = CXBlue)
                }
            }
        }
    }
}