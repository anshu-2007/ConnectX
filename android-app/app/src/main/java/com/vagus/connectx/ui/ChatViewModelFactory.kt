package com.vagus.connectx.ui
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.remote.RetrofitClient
import com.vagus.connectx.data.remote.SocketManager
import com.vagus.connectx.data.repository.ChatRepository
class ChatViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            val tokenStore = TokenStore(context.applicationContext)
            val repository = ChatRepository(
                chatApi = RetrofitClient.chatApi,
                userApi = RetrofitClient.userApi,
                authApi = RetrofitClient.authApi,
                tokenStore = tokenStore
            )
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(
                repository = repository,
                tokenStore = tokenStore,
                socketManager = SocketManager()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
