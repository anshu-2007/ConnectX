package com.vagus.connectx.ui
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.remote.RetrofitClient
import com.vagus.connectx.data.repository.AuthRepository
class AuthViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            val repository = AuthRepository(
                RetrofitClient.authApi,
                TokenStore(context)
            )
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
