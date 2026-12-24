package com.vagus.connectx.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.model.ChatMessage
import com.vagus.connectx.data.model.ChatUser
import com.vagus.connectx.data.model.Conversation
import com.vagus.connectx.data.model.User
import com.vagus.connectx.data.remote.SocketManager
import com.vagus.connectx.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ChatUiState(
    val users: List<ChatUser> = emptyList(),
    val conversations: List<Conversation> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val currentUserId: String? = null,
    val currentUser: User? = null,
    val onlineUserIds: Set<String> = emptySet(),
    val lastSeenByUserId: Map<String, String> = emptyMap(),
    val typingUsers: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isProfileUpdating: Boolean = false,
    val isAvatarUploading: Boolean = false,
    val profileStatusMessage: String? = null,
    val error: String? = null
)

class ChatViewModel(
    private val repository: ChatRepository,
    private val tokenStore: TokenStore,
    private val socketManager: SocketManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var socketListenerRegistered = false
    private var typingStopJob: Job? = null
    private var typingConversationId: String? = null

    fun loadMyProfile() {
        viewModelScope.launch {
            try {
                val response = repository.getMyProfile()
                _uiState.value = _uiState.value.copy(
                    currentUserId = response.user?.id,
                    currentUser = response.user,
                    error = if (response.user == null) {
                        "Could not load your profile."
                    } else null
                )
                val token = tokenStore.token.first()
                if (!token.isNullOrBlank()) {
                    socketManager.connect(token)
                    if (!socketListenerRegistered) {
                        socketManager.listenForMessages { message ->
                            val current = _uiState.value.messages
                            if (current.none { it.id == message.id }) {
                                _uiState.value = _uiState.value.copy(
                                    messages = current + message
                                )
                            }
                        }
                        socketManager.listenForOnlineUsers { users ->
                            _uiState.value = _uiState.value.copy(
                                onlineUserIds = users
                            )
                        }
                        socketManager.listenForUserStatus { update ->
                            val current = _uiState.value
                            val onlineUsers =
                                current.onlineUserIds.toMutableSet()
                            val lastSeen =
                                current.lastSeenByUserId.toMutableMap()
                            if (update.status == "online") {
                                onlineUsers.add(update.userId)
                                lastSeen.remove(update.userId)
                            } else {
                                onlineUsers.remove(update.userId)
                                update.lastSeen?.let {
                                    lastSeen[update.userId] = it
                                }
                            }
                            _uiState.value = current.copy(
                                onlineUserIds = onlineUsers,
                                lastSeenByUserId = lastSeen
                            )
                        }
                        socketManager.listenForTyping { update ->
                            android.util.Log.d("ConnectX", "ViewModel received typing: $update")
                            val current = _uiState.value
                            val typingUsers =
                                current.typingUsers.toMutableMap()
                            if (update.isTyping) {
                                typingUsers[update.conversationId] =
                                    update.userName
                            } else {
                                typingUsers.remove(update.conversationId)
                            }
                            _uiState.value = current.copy(
                                typingUsers = typingUsers
                            )
                        }
                        socketListenerRegistered = true
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Could not load your profile."
                )
            }
        }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isProfileUpdating = true,
                profileStatusMessage = null,
                error = null
            )
            try {
                val response = repository.updateProfile(name, bio)
                if (response.success && response.user != null) {
                    _uiState.value = _uiState.value.copy(
                        currentUser = response.user,
                        isProfileUpdating = false,
                        profileStatusMessage = response.message ?: "Profile updated successfully!"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isProfileUpdating = false,
                        error = response.message ?: "Could not update profile"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProfileUpdating = false,
                    error = e.message ?: "Could not update profile"
                )
            }
        }
    }

    fun uploadAvatar(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isAvatarUploading = true,
                profileStatusMessage = null,
                error = null
            )
            try {
                val response = repository.uploadAvatar(context, imageUri)
                if (response.success && response.user != null) {
                    _uiState.value = _uiState.value.copy(
                        currentUser = response.user,
                        isAvatarUploading = false,
                        profileStatusMessage = "Profile picture updated successfully!"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isAvatarUploading = false,
                        error = response.message ?: "Could not upload profile picture"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAvatarUploading = false,
                    error = e.message ?: "Could not upload profile picture"
                )
            }
        }
    }

    fun clearProfileStatusMessage() {
        _uiState.value = _uiState.value.copy(profileStatusMessage = null)
    }

    fun searchUsers(query: String) {
        if (query.trim().length < 2) {
            _uiState.value = _uiState.value.copy(
                users = emptyList()
            )
            return
        }
        viewModelScope.launch {
            try {
                val response = repository.searchUsers(query.trim())
                _uiState.value = _uiState.value.copy(
                    users = response.users,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "User search failed"
                )
            }
        }
    }

    fun loadConversations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )
            try {
                val response = repository.getConversations()
                _uiState.value = _uiState.value.copy(
                    conversations = response.conversations,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Could not load conversations"
                )
            }
        }
    }

    fun openConversation(
        userId: String,
        onOpened: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = repository.createConversation(userId)
                val conversationId = response.conversation?.id
                if (response.success && !conversationId.isNullOrBlank()) {
                    onOpened(conversationId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Could not open conversation"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Could not open conversation"
                )
            }
        }
    }

    fun loadMessages(conversationId: String) {
        stopTyping(typingConversationId ?: "")
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )
            try {
                val response = repository.getMessages(conversationId)
                _uiState.value = _uiState.value.copy(
                    messages = response.messages,
                    isLoading = false
                )
                socketManager.joinConversation(conversationId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Could not load messages"
                )
            }
        }
    }

    fun onTyping(conversationId: String, text: String) {
        if (text.isBlank()) {
            stopTyping(conversationId)
            return
        }
        if (typingConversationId != conversationId) {
            typingConversationId?.let {
                stopTyping(it)
            }
            typingConversationId = conversationId
        }
        socketManager.startTyping(conversationId)
        typingStopJob?.cancel()
        typingStopJob = viewModelScope.launch {
            delay(1500)
            stopTyping(conversationId)
        }
    }

    fun stopTyping(conversationId: String) {
        if (conversationId.isBlank()) return
        if (typingConversationId == conversationId) {
            typingStopJob?.cancel()
            typingStopJob = null
            socketManager.stopTyping(conversationId)
            typingConversationId = null
        }
    }

    fun sendMessage(conversationId: String, text: String) {
        if (text.isBlank()) return
        stopTyping(conversationId)
        viewModelScope.launch {
            try {
                if (socketManager.isConnected()) {
                    socketManager.sendMessage(
                        conversationId,
                        text.trim()
                    ) { success, message ->
                        if (!success) {
                            _uiState.value = _uiState.value.copy(
                                error = message ?: "Message could not be sent"
                            )
                        } else {
                            _uiState.value = _uiState.value.copy(error = null)
                        }
                    }
                } else {
                    val response = repository.sendMessage(
                        conversationId,
                        text.trim()
                    )
                    if (response.success) {
                        loadMessages(conversationId)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            error = response.message ?: "Message could not be sent"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Message could not be sent"
                )
            }
        }
    }
    override fun onCleared() {
        typingStopJob?.cancel()
        socketManager.disconnect()
        super.onCleared()
    }
}



