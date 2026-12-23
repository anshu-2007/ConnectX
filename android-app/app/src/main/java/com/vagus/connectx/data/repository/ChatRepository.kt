package com.vagus.connectx.data.repository
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.model.*
import com.vagus.connectx.data.remote.AuthApi
import com.vagus.connectx.data.remote.ChatApi
import com.vagus.connectx.data.remote.UserApi
import kotlinx.coroutines.flow.first
class ChatRepository(
    private val chatApi: ChatApi,
    private val userApi: UserApi,
    private val authApi: AuthApi,
    private val tokenStore: TokenStore
) {
    private suspend fun getAuthToken(): String {
        val token = tokenStore.token.first()
        require(!token.isNullOrBlank()) {
            "Please login again."
        }
        return "Bearer $token"
    }
    suspend fun getMyProfile(): AuthResponse {
        return authApi.getProfile(getAuthToken())
    }
    suspend fun searchUsers(search: String): SearchUsersResponse {
        return userApi.searchUsers(getAuthToken(), search)
    }
    suspend fun getConversations(): ConversationsResponse {
        return chatApi.getConversations(getAuthToken())
    }
    suspend fun createConversation(userId: String): ConversationResponse {
        return chatApi.createConversation(
            getAuthToken(),
            ConversationRequest(userId)
        )
    }
    suspend fun getMessages(conversationId: String): MessagesResponse {
        return chatApi.getMessages(getAuthToken(), conversationId)
    }
    suspend fun sendMessage(
        conversationId: String,
        text: String
    ): SendMessageResponse {
        return chatApi.sendMessage(
            getAuthToken(),
            conversationId,
            SendMessageRequest(text)
        )
    }
}
