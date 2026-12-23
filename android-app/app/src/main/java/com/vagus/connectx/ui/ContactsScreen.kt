package com.vagus.connectx.ui
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.data.model.ChatUser
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@Composable
fun ContactsScreen(
    viewModel: ChatViewModel,
    onUserSelected: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val state by viewModel.uiState.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Find People",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                viewModel.searchUsers(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by name or email") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        when {
            search.trim().length < 2 -> {
                Text(
                    "Enter at least 2 characters to find people.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.users.isEmpty() && state.error == null -> {
                Text("No users found.")
            }
            else -> {
                LazyColumn {
                    items(
                        items = state.users,
                        key = { it.id }
                    ) { user ->
                        ContactRow(
                            user = user,
                            isOnline = state.onlineUserIds.contains(user.id),
                            lastSeen = state.lastSeenByUserId[user.id],
                            onClick = { onUserSelected(user.id) }
                        )
                    }
                }
            }
        }
        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
@Composable
private fun ContactRow(
    user: ChatUser,
    isOnline: Boolean,
    lastSeen: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = if (isOnline) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                border = androidx.compose.foundation.BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.surface
                )
            ) {}
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.name,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = user.email,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isOnline) {
                    "Online"
                } else {
                    formatLastSeen(lastSeen)
                },
                fontSize = 12.sp,
                color = if (isOnline) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Text(
            text = "Chat",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
    }
    HorizontalDivider()
}
private fun formatLastSeen(lastSeen: String?): String {
    if (lastSeen.isNullOrBlank()) return "Offline"
    return try {
        val instant = Instant.parse(lastSeen)
        val formatter = DateTimeFormatter
            .ofPattern("dd MMM, h:mm a")
            .withZone(ZoneId.systemDefault())
        "Last seen: ${formatter.format(instant)}"
    } catch (error: Exception) {
        "Offline"
    }
}
