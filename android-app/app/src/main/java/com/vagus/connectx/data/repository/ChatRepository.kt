package com.vagus.connectx.data.repository

import android.content.Context
import android.net.Uri
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.model.*
import com.vagus.connectx.data.remote.AuthApi
import com.vagus.connectx.data.remote.ChatApi
import com.vagus.connectx.data.remote.UserApi
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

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
        return userApi.getProfile(getAuthToken())
    }

    suspend fun updateProfile(name: String, bio: String): AuthResponse {
        return userApi.updateProfile(
            getAuthToken(),
            UpdateProfileRequest(name = name, bio = bio)
        )
    }

    suspend fun uploadAvatar(context: Context, imageUri: Uri): AuthResponse {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(imageUri)
            ?: throw IllegalArgumentException("Could not open selected image")
        val bytes = inputStream.readBytes()
        inputStream.close()

        val mimeType = contentResolver.getType(imageUri) ?: "image/jpeg"
        val requestFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("avatar", "profile_picture.jpg", requestFile)

        return userApi.uploadAvatar(getAuthToken(), body)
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
