package com.vagus.connectx.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
private val ContactBlue = Color(0xFF168DE2)
private val ContactInk = Color(0xFF172B42)
private val ContactMuted = Color(0xFF7C8FA4)
private val ContactBackground = Color(0xFFF5F9FD)
private val ContactLine = Color(0xFFE1EAF3)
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
            .background(ContactBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(25.dp))
        Text(
            "DISCOVER",
            color = ContactBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(7.dp))
        Text(
            "Find people",
            color = ContactInk,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "Search for people and start a conversation.",
            color = ContactMuted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(23.dp))
        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                viewModel.searchUsers(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by name or email") },
            leadingIcon = {
                Text("⌕", color = ContactBlue, fontSize = 25.sp)
            },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    TextButton(onClick = {
                        search = ""
                        viewModel.searchUsers("")
                    }) {
                        Text("Clear", color = ContactBlue)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ContactBlue,
                unfocusedBorderColor = ContactLine,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = ContactInk,
                unfocusedTextColor = ContactInk
            )
        )
        Spacer(Modifier.height(23.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (search.isBlank()) "Suggested people" else "Search results",
                color = ContactInk,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = Color(0xFFE5F3FF),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text(
                    "${state.users.size} found",
                    color = ContactBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(13.dp))
        when {
            state.isLoading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ContactBlue)
                }
            }
            state.users.isEmpty() -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⌕", color = ContactBlue, fontSize = 45.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (search.isBlank())
                                "No people to display"
                            else
                                "No people found",
                            color = ContactInk,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Try searching with another name or email.",
                            color = ContactMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(state.users, key = { it.id }) { user ->
                        val online = state.onlineUserIds.contains(user.id)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(17.dp),
                            color = Color.White,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    Box(
                                        modifier = Modifier
                                            .size(51.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE5F3FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            user.name.firstOrNull()?.uppercase() ?: "U",
                                            color = ContactBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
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
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        user.name,
                                        color = ContactInk,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        user.email,
                                        color = ContactMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        if (online) "Online" else "Offline",
                                        color = if (online)
                                            Color(0xFF16865A)
                                        else
                                            ContactMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Button(
                                    onClick = { onUserSelected(user.id) },
                                    shape = RoundedCornerShape(11.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 15.dp,
                                        vertical = 8.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ContactBlue
                                    )
                                ) {
                                    Text(
                                        "Message",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
