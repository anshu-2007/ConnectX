package com.vagus.connectx
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.ui.AuthScreen
import com.vagus.connectx.ui.AuthViewModel
import com.vagus.connectx.ui.AuthViewModelFactory
import com.vagus.connectx.ui.ChatHomeScreen
import com.vagus.connectx.ui.ChatViewModel
import com.vagus.connectx.ui.ChatViewModelFactory
import com.vagus.connectx.ui.theme.ConnectXTheme
import kotlinx.coroutines.launch
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val authViewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(applicationContext)
        )[AuthViewModel::class.java]
        val chatViewModel = ViewModelProvider(
            this,
            ChatViewModelFactory(applicationContext)
        )[ChatViewModel::class.java]
        setContent {
            ConnectXTheme {
                ConnectXApp(authViewModel, chatViewModel)
            }
        }
    }
}
@Composable
fun ConnectXApp(
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel
) {
    val context = LocalContext.current
    val tokenStore = remember {
        TokenStore(context.applicationContext)
    }
    val token by tokenStore.token.collectAsState(initial = "LOADING")
    val scope = rememberCoroutineScope()
    when {
        token == "LOADING" -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        token.isNullOrBlank() -> {
            AuthScreen(viewModel = authViewModel)
        }
        else -> {
            ChatHomeScreen(
                viewModel = chatViewModel,
                onLogout = {
                    scope.launch {
                        tokenStore.clearToken()
                        authViewModel.resetState()
                    }
                }
            )
        }
    }
}
