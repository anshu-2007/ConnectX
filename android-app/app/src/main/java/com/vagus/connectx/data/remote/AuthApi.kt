package com.vagus.connectx.data.remote
import com.vagus.connectx.data.model.AuthRequest
import com.vagus.connectx.data.model.AuthResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(
        @Body request: AuthRequest
    ): AuthResponse
    @POST("api/auth/login")
    suspend fun login(
        @Body request: AuthRequest
    ): AuthResponse
    @GET("api/auth/me")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): AuthResponse
}
