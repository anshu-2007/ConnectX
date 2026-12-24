package com.vagus.connectx.data.remote
import com.google.gson.Gson
import com.vagus.connectx.BuildConfig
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
    private val confirmedConversations = mutableSetOf<String>()
    private val joiningConversations = mutableSetOf<String>()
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
            val newSocket = IO.socket(
                BuildConfig.CONNECTX_BASE_URL.trimEnd('/'),
                options
            )
            socket = newSocket
            newSocket.on(Socket.EVENT_CONNECT) {
                android.util.Log.d("ConnectX", "Socket connected")
                synchronized(confirmedConversations) {
                    confirmedConversations.clear()
                }
                synchronized(joinedConversations) {
                    joinedConversations.toList().forEach {
                        requestJoin(newSocket, it)
                    }
                }
            }
            newSocket.on(Socket.EVENT_DISCONNECT) {
                synchronized(confirmedConversations) {
                    confirmedConversations.clear()
                }
                android.util.Log.w("ConnectX", "Socket disconnected")
            }
            newSocket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                android.util.Log.e(
                    "ConnectX",
                    "Socket connection error: ${args.firstOrNull()}"
                )
            }
            newSocket.connect()
        } catch (error: Exception) {
            android.util.Log.e("ConnectX", "Socket initialization failed", error)
        }
    }
    private fun requestJoin(
        currentSocket: Socket,
        conversationId: String,
        afterJoined: (() -> Unit)? = null
    ) {
        synchronized(joiningConversations) {
            if (synchronized(confirmedConversations) {
                    confirmedConversations.contains(conversationId)
                }) {
                afterJoined?.invoke()
                return
            }
            if (!joiningConversations.add(conversationId)) return
        }
        currentSocket.emit(
            "join_conversation",
            JSONObject().put("conversationId", conversationId),
            io.socket.client.Ack { args ->
                val response = args.firstOrNull() as? JSONObject
                val success = response?.optBoolean("success", false) == true
                synchronized(joiningConversations) {
                    joiningConversations.remove(conversationId)
                }
                if (success) {
                    synchronized(confirmedConversations) {
                        confirmedConversations.add(conversationId)
                    }
                    android.util.Log.d(
                        "ConnectX",
                        "Joined conversation: $conversationId"
                    )
                    afterJoined?.invoke()
                } else {
                    android.util.Log.e(
                        "ConnectX",
                        "Conversation join failed: ${response?.optString("message")}"
                    )
                }
            }
        )
    }
    fun joinConversation(conversationId: String) {
        synchronized(joinedConversations) {
            joinedConversations.add(conversationId)
        }
        val currentSocket = socket
        if (currentSocket?.connected() == true) {
            requestJoin(currentSocket, conversationId)
        }
    }
    fun sendMessage(
        conversationId: String,
        text: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val currentSocket = socket
        if (currentSocket?.connected() != true) {
            onResult(false, "Not connected to the server")
            return
        }
        val data = JSONObject()
            .put("conversationId", conversationId)
            .put("text", text)
        currentSocket.emit(
            "send_message",
            data,
            io.socket.client.Ack { args ->
                try {
                    val response = args.firstOrNull() as? JSONObject
                    if (response == null) {
                        onResult(false, "No response from server")
                    } else {
                        val success = response.optBoolean("success", false)
                        onResult(
                            success,
                            if (success) null else response.optString("message")
                        )
                    }
                } catch (error: Exception) {
                    onResult(false, "Message acknowledgement failed")
                }
            }
        )
    }
    fun startTyping(conversationId: String) {
        val currentSocket = socket
        if (currentSocket?.connected() != true) {
            android.util.Log.w("ConnectX", "Typing skipped: socket disconnected")
            return
        }
        val joined = synchronized(confirmedConversations) {
            confirmedConversations.contains(conversationId)
        }
        if (!joined) {
            android.util.Log.d("ConnectX", "Waiting for conversation join before typing")
            requestJoin(currentSocket, conversationId) {
                currentSocket.emit(
                    "typing_start",
                    JSONObject().put("conversationId", conversationId)
                )
                android.util.Log.d("ConnectX", "Typing start sent after room join")
            }
            return
        }
        currentSocket.emit(
            "typing_start",
            JSONObject().put("conversationId", conversationId)
        )
        android.util.Log.d("ConnectX", "Typing start sent")
    }
    fun stopTyping(conversationId: String) {
        val currentSocket = socket
        if (currentSocket?.connected() != true) return
        val joined = synchronized(confirmedConversations) {
            confirmedConversations.contains(conversationId)
        }
        if (!joined) return
        currentSocket.emit(
            "typing_stop",
            JSONObject().put("conversationId", conversationId)
        )
        android.util.Log.d("ConnectX", "Typing stop sent")
    }
    fun listenForMessages(listener: (ChatMessage) -> Unit) {
        socket?.off("new_message")
        socket?.on("new_message") { args ->
            try {
                if (args.isNotEmpty()) {
                    listener(
                        gson.fromJson(args[0].toString(), ChatMessage::class.java)
                    )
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
                            json.getString("conversationId"),
                            json.getString("userId"),
                            json.getString("userName"),
                            json.getBoolean("isTyping")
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
                    for (i in 0 until array.length()) {
                        users.add(array.getString(i))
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
                            json.getString("userId"),
                            json.getString("status"),
                            if (json.isNull("lastSeen")) null
                            else json.optString("lastSeen")
                        )
                    )
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }
    fun isConnected(): Boolean = socket?.connected() == true
    @Synchronized
    fun disconnect() {
        synchronized(joinedConversations) {
            joinedConversations.clear()
        }
        socket?.disconnect()
        socket?.off()
        socket = null
    }
}


