package com.vagus.connectx.ui
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.data.model.Conversation
@Composable
fun ChatHomeScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedConversationId by remember { mutableStateOf<String?>(null) }
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.loadMyProfile()
        viewModel.loadConversations()
    }
    selectedConversationId?.let { conversationId ->
        ConversationScreen(
            conversationId = conversationId,
            viewModel = viewModel,
            onBack = {
                selectedConversationId = null
                viewModel.loadConversations()
            }
        )
        return
    }
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "ConnectX",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Stay connected",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onLogout) {
                    Text("Logout")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Chats") },
                    label = { Text("Chats") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "Contacts") },
                    label = { Text("Contacts") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        Text(
                            "Recent Chats",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (state.isLoading) {
                            CircularProgressIndicator()
                        } else if (state.conversations.isEmpty()) {
                            Text(
                                "No conversations yet. Open Contacts to find someone.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn {
                                items(
                                    state.conversations,
                                    key = { it.id }
                                ) { conversation ->
                                    ConversationRow(conversation) {
                                        selectedConversationId = conversation.id
                                    }
                                }
                            }
                        }
                        state.error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Profile",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Profile settings will be added later.")
                    }
                }
            }
        }
    }
}
@Composable
private fun ConversationRow(
    conversation: Conversation,
    onClick: () -> Unit
) {
    val otherUser = conversation.participants.firstOrNull()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    otherUser?.name?.take(1)?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                otherUser?.name ?: "Conversation",
                fontWeight = FontWeight.SemiBold
            )
            Text(
                conversation.lastMessage?.text ?: "Start a conversation",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
        Text(
            "Open",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp
        )
    }
    HorizontalDivider()
}

