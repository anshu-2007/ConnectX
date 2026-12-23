package com.vagus.connectx.data.remote
import com.google.gson.Gson
import com.vagus.connectx.data.model.ChatMessage
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONArray
import org.json.JSONObject
data class PresenceUpdate(
    val userId: String,
    val status: String,
    val lastSeen: String? = null
)
data class TypingUpdate(
    val conversationId: String,
    val userId: String,
    val userName: String,
    val isTyping: Boolean
)
class SocketManager {
    private var socket: Socket? = null
    private val gson = Gson()
    private val joinedConversations = mutableSetOf<String>()
    companion object {
        private const val SOCKET_URL = "http://10.0.2.2:5000"
    }
    @Synchronized
    fun connect(token: String) {
        if (socket != null) return
        try {
            val options = IO.Options().apply {
                auth = mapOf("token" to token)
                reconnection = true
                reconnectionAttempts = Int.MAX_VALUE
                reconnectionDelay = 1000
            }
            val newSocket = IO.socket(SOCKET_URL, options)
            socket = newSocket
            newSocket.on(Socket.EVENT_CONNECT) {
                android.util.Log.d("ConnectX", "Socket connected")
                synchronized(joinedConversations) {
                    joinedConversations.forEach { conversationId ->
                        val data = JSONObject()
                            .put("conversationId", conversationId)
                        newSocket.emit("join_conversation", data)
                    }
                }
            }
            newSocket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                android.util.Log.e(
                    "ConnectX",
                    "Socket connection error: ${args.firstOrNull()}"
                )
            }
            newSocket.connect()
        } catch (error: Exception) {
            error.printStackTrace()
        }
    }
    fun joinConversation(conversationId: String) {
        synchronized(joinedConversations) {
            joinedConversations.add(conversationId)
        }
        if (socket?.connected() == true) {
            val data = JSONObject()
                .put("conversationId", conversationId)
            socket?.emit("join_conversation", data)
        }
    }
    fun sendMessage(conversationId: String, text: String) {
        val data = JSONObject()
            .put("conversationId", conversationId)
            .put("text", text)
        socket?.emit("send_message", data)
    }
    fun startTyping(conversationId: String) {
        val data = JSONObject()
            .put("conversationId", conversationId)
        socket?.emit("typing_start", data)
    }
    fun stopTyping(conversationId: String) {
        val data = JSONObject()
            .put("conversationId", conversationId)
        socket?.emit("typing_stop", data)
    }
    fun listenForMessages(listener: (ChatMessage) -> Unit) {
        socket?.off("new_message")
        socket?.on("new_message") { args ->
            try {
                if (args.isNotEmpty()) {
                    val message = gson.fromJson(
                        args[0].toString(),
                        ChatMessage::class.java
                    )
                    listener(message)
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }
    fun listenForTyping(listener: (TypingUpdate) -> Unit) {
        socket?.off("user_typing")
        socket?.on("user_typing") { args ->
            try {
                if (args.isNotEmpty()) {
                    val json = JSONObject(args[0].toString())
                    listener(
                        TypingUpdate(
                            conversationId = json.getString("conversationId"),
                            userId = json.getString("userId"),
                            userName = json.getString("userName"),
                            isTyping = json.getBoolean("isTyping")
                        )
                    )
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }
    fun listenForOnlineUsers(listener: (Set<String>) -> Unit) {
        socket?.off("online_users")
        socket?.on("online_users") { args ->
            try {
                if (args.isNotEmpty()) {
                    val array = JSONArray(args[0].toString())
                    val users = mutableSetOf<String>()
                    for (index in 0 until array.length()) {
                        users.add(array.getString(index))
                    }
                    listener(users)
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }
    fun listenForUserStatus(listener: (PresenceUpdate) -> Unit) {
        socket?.off("user_status_changed")
        socket?.on("user_status_changed") { args ->
            try {
                if (args.isNotEmpty()) {
                    val json = JSONObject(args[0].toString())
                    listener(
                        PresenceUpdate(
                            userId = json.getString("userId"),
                            status = json.getString("status"),
                            lastSeen = if (json.isNull("lastSeen")) {
                                null
                            } else {
                                json.optString("lastSeen")
                            }
                        )
                    )
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }
    fun isConnected(): Boolean {
        return socket?.connected() == true
    }
    @Synchronized
    fun disconnect() {
        joinedConversations.clear()
        socket?.disconnect()
        socket?.off()
        socket = null
    }
}
