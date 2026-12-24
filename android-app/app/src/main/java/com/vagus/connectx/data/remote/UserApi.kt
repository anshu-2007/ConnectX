package com.vagus.connectx.data.remote

import com.vagus.connectx.data.model.AuthResponse
import com.vagus.connectx.data.model.SearchUsersResponse
import com.vagus.connectx.data.model.UpdateProfileRequest
import okhttp3.MultipartBody
import retrofit2.http.*

interface UserApi {
    @GET("api/users/search")
    suspend fun searchUsers(
        @Header("Authorization") token: String,
        @Query("search") search: String
    ): SearchUsersResponse

    @GET("api/users/profile")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): AuthResponse

    @PUT("api/users/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): AuthResponse

    @Multipart
    @POST("api/users/avatar")
    suspend fun uploadAvatar(
        @Header("Authorization") token: String,
        @Part avatar: MultipartBody.Part
    ): AuthResponse
}
