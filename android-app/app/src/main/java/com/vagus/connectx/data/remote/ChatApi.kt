package com.vagus.connectx.data.remote
import com.vagus.connectx.data.model.ConversationRequest
import com.vagus.connectx.data.model.ConversationResponse
import com.vagus.connectx.data.model.ConversationsResponse
import com.vagus.connectx.data.model.MessagesResponse
import com.vagus.connectx.data.model.SendMessageRequest
import com.vagus.connectx.data.model.SendMessageResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
interface ChatApi {
    @POST("api/chat/conversations")
    suspend fun createConversation(
        @Header("Authorization") token: String,
        @Body request: ConversationRequest
    ): ConversationResponse
    @GET("api/chat/conversations")
    suspend fun getConversations(
        @Header("Authorization") token: String
    ): ConversationsResponse
    @GET("api/chat/conversations/{conversationId}/messages")
    suspend fun getMessages(
        @Header("Authorization") token: String,
        @Path("conversationId") conversationId: String
    ): MessagesResponse
    @POST("api/chat/conversations/{conversationId}/messages")
    suspend fun sendMessage(
        @Header("Authorization") token: String,
        @Path("conversationId") conversationId: String,
        @Body request: SendMessageRequest
    ): SendMessageResponse
}
