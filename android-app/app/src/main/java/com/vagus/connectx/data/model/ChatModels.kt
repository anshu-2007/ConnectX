package com.vagus.connectx.data.model

import com.google.gson.annotations.SerializedName

data class SearchUsersResponse(
    val success: Boolean,
    val users: List<ChatUser> = emptyList()
)

data class ChatUser(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val bio: String? = null
)

data class ConversationRequest(
    val userId: String
)

data class Conversation(
    @SerializedName("_id")
    val id: String,
    val participants: List<ChatUser>,
    val lastMessage: ChatMessage? = null
)

data class ConversationResponse(
    val success: Boolean,
    val conversation: Conversation? = null
)

data class ConversationsResponse(
    val success: Boolean,
    val conversations: List<Conversation> = emptyList()
)

data class SendMessageRequest(
    val text: String
)

data class ChatMessage(
    @SerializedName("_id")
    val id: String,
    val text: String,
    val sender: ChatUser,
    val createdAt: String? = null
)

data class MessagesResponse(
    val success: Boolean,
    val messages: List<ChatMessage> = emptyList()
)

data class SendMessageResponse(
    val success: Boolean,
    val message: String? = null,
    val data: ChatMessage? = null
)
