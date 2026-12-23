package com.vagus.connectx.data.repository
import com.vagus.connectx.data.local.TokenStore
import com.vagus.connectx.data.model.AuthRequest
import com.vagus.connectx.data.model.AuthResponse
import com.vagus.connectx.data.remote.AuthApi
class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore
) {
    suspend fun register(
        name: String,
        email: String,
        password: String
    ): AuthResponse {
        val response = authApi.register(
            AuthRequest(name, email, password)
        )
        response.token?.let {
            tokenStore.saveToken(it)
        }
        return response
    }
    suspend fun login(
        email: String,
        password: String
    ): AuthResponse {
        val response = authApi.login(
            AuthRequest(email = email, password = password)
        )
        response.token?.let {
            tokenStore.saveToken(it)
        }
        return response
    }
    suspend fun logout() {
        tokenStore.clearToken()
    }
}
