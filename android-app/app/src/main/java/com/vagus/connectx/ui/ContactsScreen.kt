package com.vagus.connectx.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vagus.connectx.ui.components.UserAvatar
private val CBackground = Color(0xFF080B18)
private val CCard = Color(0xFF141B30)
private val CBlue = Color(0xFF38BDF8)
private val CPurple = Color(0xFF9B6DFF)
private val CWhite = Color(0xFFF5F6FF)
private val CMuted = Color(0xFF9AA7C2)
private val CGreen = Color(0xFF36D9A0)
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
            .background(CBackground)
            .padding(horizontal = 19.dp)
    ) {
        Spacer(Modifier.height(23.dp))
        Text(
            "DISCOVER",
            color = CBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp
        )
        Text(
            "Find your people.",
            color = CWhite,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Search for people and start a conversation.",
            color = CMuted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                viewModel.searchUsers(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search name or email...", color = CMuted)
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null, tint = CBlue)
            },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = {
                        search = ""
                        viewModel.searchUsers("")
                    }) {
                        Icon(Icons.Default.Close, null, tint = CMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CWhite,
                unfocusedTextColor = CWhite,
                focusedBorderColor = CBlue,
                unfocusedBorderColor = Color(0xFF303B57),
                focusedContainerColor = CCard,
                unfocusedContainerColor = CCard,
                cursorColor = CBlue
            )
        )
        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (search.length >= 2) "SEARCH RESULTS" else "PEOPLE",
                color = CWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${state.users.size} found",
                color = CMuted,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(12.dp))
        when {
            search.trim().length < 2 -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PersonSearch,
                            null,
                            tint = CPurple,
                            modifier = Modifier.size(62.dp)
                        )
                        Spacer(Modifier.height(13.dp))
                        Text(
                            "Find someone on ConnectX",
                            color = CWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Enter at least 2 characters to search.",
                            color = CMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CBlue)
                }
            }
            state.users.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PersonOff,
                            null,
                            tint = CMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("No people found", color = CWhite, fontWeight = FontWeight.Bold)
                        Text("Try another name or email.", color = CMuted, fontSize = 12.sp)
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 25.dp)
                ) {
                    items(state.users, key = { it.id }) { person ->
                        val online = state.onlineUserIds.contains(person.id)
                        Surface(
                            color = CCard,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .animateContentSize()
                                .border(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(
                                            CPurple.copy(alpha = 0.55f),
                                            CBlue.copy(alpha = 0.25f)
                                        )
                                    ),
                                    RoundedCornerShape(22.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    UserAvatar(
                                        avatarUrl = person.avatarUrl,
                                        name = person.name,
                                        size = 54.dp
                                    )
                                    if (online) {
                                        Box(
                                            Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(CGreen)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(CCard)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(13.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        person.name,
                                        color = CWhite,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        person.email,
                                        color = CMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        if (online) "Online now" else "Connect on ConnectX",
                                        color = if (online) CGreen else CMuted,
                                        fontSize = 10.sp
                                    )
                                }
                                Button(
                                    onClick = { onUserSelected(person.id) },
                                    shape = RoundedCornerShape(13.dp),
                                    contentPadding = PaddingValues(horizontal = 13.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CPurple
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.ChatBubble,
                                        null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Chat", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}